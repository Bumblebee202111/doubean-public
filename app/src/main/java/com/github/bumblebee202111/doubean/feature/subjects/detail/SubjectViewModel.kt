package com.github.bumblebee202111.doubean.feature.subjects.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.bumblebee202111.doubean.data.auth.AuthRepository
import com.github.bumblebee202111.doubean.data.doulist.DouListRepository
import com.github.bumblebee202111.doubean.data.itemdoulist.ItemDouListRepository
import com.github.bumblebee202111.doubean.data.subject.SubjectCommonRepository
import com.github.bumblebee202111.doubean.data.usersubject.UserSubjectRepository
import com.github.bumblebee202111.doubean.feature.subjects.common.InterestSortType
import com.github.bumblebee202111.doubean.model.AppResult
import com.github.bumblebee202111.doubean.model.common.CollectType
import com.github.bumblebee202111.doubean.model.doulist.ItemDouList
import com.github.bumblebee202111.doubean.model.subject.BookDetail
import com.github.bumblebee202111.doubean.model.subject.MovieDetail
import com.github.bumblebee202111.doubean.model.subject.MusicDetail
import com.github.bumblebee202111.doubean.model.subject.SubjectInterest
import com.github.bumblebee202111.doubean.model.subject.SubjectInterestStatus
import com.github.bumblebee202111.doubean.model.subject.SubjectInterestWithUserList
import com.github.bumblebee202111.doubean.model.subject.SubjectType
import com.github.bumblebee202111.doubean.model.subject.SubjectWithInterest
import com.github.bumblebee202111.doubean.model.subject.TvDetail
import com.github.bumblebee202111.doubean.ui.common.SnackbarManager
import com.github.bumblebee202111.doubean.ui.common.collection.CollectionHandler
import com.github.bumblebee202111.doubean.ui.util.asUiMessage
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = SubjectViewModel.Factory::class)
class SubjectViewModel @AssistedInject constructor(
    private val subjectCommonRepository: SubjectCommonRepository,
    private val userSubjectRepository: UserSubjectRepository,
    private val authRepository: AuthRepository,
    itemDouListRepository: ItemDouListRepository,
    douListRepository: DouListRepository,
    private val snackbarManager: SnackbarManager,
    @Assisted val subjectId: String,
    @Assisted val subjectType: SubjectType,
) : ViewModel() {

    private val _uiState = MutableStateFlow<SubjectUiState>(SubjectUiState.Loading)
    val uiState: StateFlow<SubjectUiState> = _uiState.asStateFlow()

    private var loadDataJob: Job? = null
    private var interestSortJob: Job? = null
    private var updateStatusJob: Job? = null

    private val collectionHandler = CollectionHandler(
        scope = viewModelScope,
        itemDouListRepository = itemDouListRepository,
        douListRepository = douListRepository,
        snackbarManager = snackbarManager
    )

    val collectDialogUiState = collectionHandler.collectDialogUiState
    val showCreateDouListDialog = collectionHandler.showCreateDialogEvent

    private var currentInterestSortType = InterestSortType.DEFAULT

    init {
        viewModelScope.launch {
            authRepository.loggedInUserId
                .distinctUntilChanged()
                .collect { userId ->
                    triggerDataLoad(userId != null)
                }
        }
    }

    private fun triggerDataLoad(isLoggedIn: Boolean) {
        loadDataJob?.cancel()
        interestSortJob?.cancel()
        updateStatusJob?.cancel()
        loadDataJob = viewModelScope.launch {
            _uiState.value = SubjectUiState.Loading

            val detailResultDeferred =
                async { subjectCommonRepository.getSubjectDetail(subjectType, subjectId) }
            val recommendationsDeferred =
                async { subjectCommonRepository.getSubjectRelatedItems(subjectType, subjectId) }
            val reviewsResultDeferred =
                async { subjectCommonRepository.getSubjectReviews(subjectType, subjectId) }

            val photosResultDeferred =
                if (subjectType == SubjectType.MOVIE || subjectType == SubjectType.TV) {
                    async { subjectCommonRepository.getSubjectPhotos(subjectType, subjectId) }
                } else null

            val bookVersionsDeferred =
                if (subjectType == SubjectType.BOOK) {
                    async { subjectCommonRepository.getBookVersions(subjectId) }
                } else null

            val detailResult = detailResultDeferred.await()
            if (detailResult is AppResult.Error) {
                _uiState.value = SubjectUiState.Error(detailResult.error.asUiMessage())
                return@launch
            }

            val subject = (detailResult as AppResult.Success).data

            val hasCelebrities = when (subject) {
                is MovieDetail -> subject.actorNames.isNotEmpty() || subject.directorNames.isNotEmpty()
                is TvDetail -> subject.actorNames.isNotEmpty() || subject.directorNames.isNotEmpty()
                else -> false
            }

            val creditListResultDeferred =
                if (hasCelebrities) {
                    async { subjectCommonRepository.getSubjectCreditList(subjectType, subjectId) }
                } else null

            val interestStatus =
                if (subject.isReleased) SubjectInterestStatus.MARK_STATUS_DONE else SubjectInterestStatus.MARK_STATUS_MARK

            val interestsResultDeferred = async {
                fetchInterests(
                    subjectType,
                    subjectId,
                    currentInterestSortType,
                    interestStatus
                )
            }

            val interestResult = interestsResultDeferred.await()
            val recommendationsResult = recommendationsDeferred.await()
            val reviewsResult = reviewsResultDeferred.await()
            val photosResult = photosResultDeferred?.await()
            val creditListResult = creditListResultDeferred?.await()
            val bookVersionsResult = bookVersionsDeferred?.await()

            val results = listOfNotNull(
                interestResult, recommendationsResult, reviewsResult, photosResult, creditListResult
            )

            val firstError = results.filterIsInstance<AppResult.Error>().firstOrNull()

            if (firstError != null) {
                _uiState.value = SubjectUiState.Error(firstError.error.asUiMessage())
            } else {
                _uiState.value = SubjectUiState.Success(
                    subject = subject,
                    creditList = (creditListResult as? AppResult.Success)?.data,
                    photos = (photosResult as? AppResult.Success)?.data,
                    interests = (interestResult as AppResult.Success).data,
                    interestSortType = currentInterestSortType,
                    recommendations = (recommendationsResult as AppResult.Success).data,
                    reviews = (reviewsResult as AppResult.Success).data,
                    bookVersions = (bookVersionsResult as? AppResult.Success)?.data,
                    isLoggedIn = isLoggedIn
                )
            }
        }
    }

    private suspend fun fetchInterests(
        type: SubjectType,
        id: String,
        sortType: InterestSortType,
        status: SubjectInterestStatus,
    ): AppResult<SubjectInterestWithUserList> {
        return when (sortType) {
            InterestSortType.DEFAULT -> userSubjectRepository.getSubjectFollowingHotInterests(
                type,
                id,
                status
            )

            InterestSortType.HOT -> userSubjectRepository.getSubjectHotInterests(type, id, status)
        }
    }

    fun toggleInterestSortType(sortType: InterestSortType) {
        val currentState = _uiState.value as? SubjectUiState.Success ?: return
        if (currentInterestSortType == sortType) return

        val previousSortType = currentInterestSortType
        currentInterestSortType = sortType

        interestSortJob?.cancel()
        interestSortJob = viewModelScope.launch {
            val subject = currentState.subject
            val interestStatus =
                if (subject.isReleased) SubjectInterestStatus.MARK_STATUS_DONE else SubjectInterestStatus.MARK_STATUS_MARK

            when (val result = fetchInterests(subjectType, subjectId, sortType, interestStatus)) {
                is AppResult.Success -> {
                    _uiState.update { state ->
                        if (state is SubjectUiState.Success) {
                            state.copy(
                                interests = result.data,
                                interestSortType = sortType
                            )
                        } else {
                            state
                        }
                    }
                }

                is AppResult.Error -> {
                    currentInterestSortType = previousSortType
                    snackbarManager.showMessage(result.error.asUiMessage())
                }
            }
        }
    }

    fun refreshData() {
        viewModelScope.launch {
            val currentLoginStatus = authRepository.loggedInUserId.first() != null
            triggerDataLoad(currentLoginStatus)
        }
    }

    fun updateStatus(newStatus: SubjectInterestStatus, rating: Int? = null) {
        val currentSuccessState = _uiState.value as? SubjectUiState.Success ?: return
        if (!currentSuccessState.isLoggedIn) return

        val subjectIdToUpdate = currentSuccessState.subject.id
        val subjectTypeToUpdate = currentSuccessState.subject.type

        updateStatusJob?.cancel()
        updateStatusJob = viewModelScope.launch {
            val result: AppResult<Any> = when (newStatus) {
                SubjectInterestStatus.MARK_STATUS_UNMARK ->
                    userSubjectRepository.unmarkSubject(subjectTypeToUpdate, subjectIdToUpdate)

                else ->
                    userSubjectRepository.addSubjectToInterests(
                        type = subjectTypeToUpdate,
                        id = subjectIdToUpdate,
                        newStatus = newStatus,
                        rating = rating
                    )
            }

            when (result) {
                is AppResult.Success -> {
                    _uiState.update { state ->
                        if (state is SubjectUiState.Success) {
                            val currentSubject = state.subject
                            val confirmedInterest: SubjectInterest? =
                                when (val data = result.data) {
                                    is SubjectInterest -> data
                                    is SubjectWithInterest<*> -> data.interest
                                    else -> currentSubject.interest
                                }
                            val updatedSubject = when (currentSubject) {
                                is MovieDetail -> currentSubject.copy(interest = confirmedInterest)
                                is TvDetail -> currentSubject.copy(interest = confirmedInterest)
                                is BookDetail -> currentSubject.copy(interest = confirmedInterest)
                                is MusicDetail -> currentSubject.copy(interest = confirmedInterest)
                            }
                            state.copy(subject = updatedSubject)
                        } else {
                            state
                        }
                    }
                }

                is AppResult.Error -> {
                    snackbarManager.showMessage(result.error.asUiMessage())
                }
            }
        }
    }

    fun collect() = collectionHandler.showCollectDialog(subjectType.toCollectType(), subjectId)
    fun dismissCollectDialog() = collectionHandler.dismissCollectDialog()
    fun showCreateDialog() = collectionHandler.showCreateDialog()
    fun dismissCreateDialog() = collectionHandler.dismissCreateDialog()

    fun createAndCollect(title: String) {
        viewModelScope.launch {
            collectionHandler.createAndCollect(title, subjectType.toCollectType(), subjectId)
        }
    }

    fun toggleCollection(douList: ItemDouList) {
        viewModelScope.launch {
            collectionHandler.toggleCollection(subjectType.toCollectType(), subjectId, douList)
        }
    }

    private fun SubjectType.toCollectType(): CollectType {
        return when (this) {
            SubjectType.MOVIE -> CollectType.MOVIE
            SubjectType.TV -> CollectType.TV
            SubjectType.BOOK -> CollectType.BOOK
            SubjectType.MUSIC -> CollectType.MUSIC
            else -> throw IllegalArgumentException()
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(subjectId: String, subjectType: SubjectType): SubjectViewModel
    }
}