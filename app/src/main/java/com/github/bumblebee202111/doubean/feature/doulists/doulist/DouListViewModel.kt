package com.github.bumblebee202111.doubean.feature.doulists.doulist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.bumblebee202111.doubean.data.auth.AuthRepository
import com.github.bumblebee202111.doubean.data.doulist.DouListRepository
import com.github.bumblebee202111.doubean.data.usersubject.UserSubjectRepository
import com.github.bumblebee202111.doubean.feature.doulists.common.DouListStateHelper
import com.github.bumblebee202111.doubean.model.AppResult
import com.github.bumblebee202111.doubean.model.subject.MarkableSubject
import com.github.bumblebee202111.doubean.model.subject.SubjectInterestStatus
import com.github.bumblebee202111.doubean.model.subject.SubjectType
import com.github.bumblebee202111.doubean.ui.common.SnackbarManager
import com.github.bumblebee202111.doubean.ui.stateInUi
import com.github.bumblebee202111.doubean.ui.util.asUiMessage
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = DouListViewModel.Factory::class)
class DouListViewModel @AssistedInject constructor(
    private val douListRepository: DouListRepository,
    private val userSubjectRepository: UserSubjectRepository,
    authRepository: AuthRepository,
    private val snackbarManager: SnackbarManager,
    @Assisted val douListId: String,
) : ViewModel() {
    private val _uiState = MutableStateFlow(DouListUiState())
    val uiState: StateFlow<DouListUiState> = _uiState.asStateFlow()

    val isLoggedIn = authRepository.isLoggedIn().stateInUi(false)

    private val _showEditDialog = MutableStateFlow(false)
    val showEditDialog = _showEditDialog.asStateFlow()

    private val retryTrigger = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            combine(
                authRepository.loggedInUserId,
                retryTrigger,
            ) { loggedInUserId, _ -> loggedInUserId }.collectLatest { loggedInUserId ->
                loadDouListDetails(loggedInUserId)
            }
        }
    }

    fun fetchDouListDetails() {
        retryTrigger.value++
    }

    private suspend fun loadDouListDetails(loggedInUserId: String?) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        val (detailResult, postsResult) = coroutineScope {
            val detailDeferred = async { douListRepository.getDouList(douListId) }
            val postsDeferred = async { douListRepository.getDouListPosts(douListId) }
            detailDeferred.await() to postsDeferred.await()
        }

        val listDetail = (detailResult as? AppResult.Success)?.data
        val listItems = (postsResult as? AppResult.Success)?.data
        val firstError = listOf(detailResult, postsResult)
            .filterIsInstance<AppResult.Error>()
            .firstOrNull()
        val finalErrorMessage = firstError?.error?.asUiMessage()

        val resolvedDouList = listDetail ?: _uiState.value.douList
        if (firstError != null && resolvedDouList != null && finalErrorMessage != null) {
            snackbarManager.showMessage(finalErrorMessage)
        }

        _uiState.update {
            val isOwner =
                (resolvedDouList?.owner?.id == loggedInUserId) && (loggedInUserId != null)
            it.copy(
                douList = resolvedDouList,
                items = listItems ?: it.items,
                isLoading = false,
                errorMessage = if (firstError != null && resolvedDouList == null) finalErrorMessage else null,
                isOwner = isOwner
            )
        }
    }

    fun markSubject(subject: MarkableSubject) {
        if (subject.type != SubjectType.UNSUPPORTED) {
            viewModelScope.launch {
                when (val result = userSubjectRepository.addSubjectToInterests(
                    type = subject.type,
                    id = subject.id,
                    newStatus = SubjectInterestStatus.MARK_STATUS_MARK
                )) {
                    is AppResult.Success -> {
                        val updatedSubjectWithInterest = result.data
                        _uiState.update { currentUiState ->
                            currentUiState.copy(
                                items = DouListStateHelper.getUpdatedListWithNewInterest(
                                    currentItems = currentUiState.items,
                                    updatedSubjectWithInterest = updatedSubjectWithInterest
                                ),
                            )
                        }
                    }

                    is AppResult.Error -> {
                        snackbarManager.showMessage(result.error.asUiMessage())
                    }
                }
            }
        }
    }


    fun onShowEditDialog() {
        _showEditDialog.value = true
    }

    fun onDismissEditDialog() {
        _showEditDialog.value = false
    }

    fun updateTitle(newTitle: String) {
        val originalDouList = (_uiState.value.douList) ?: return
        viewModelScope.launch {
            val result = douListRepository.updateDouList(
                douListId = originalDouList.id,
                title = newTitle,
                desc = originalDouList.intro,
                isPrivate = originalDouList.isPrivate
            )
            when (result) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(douList = result.data) }
                    onDismissEditDialog()
                }

                is AppResult.Error -> {
                    snackbarManager.showMessage(result.error.asUiMessage())
                }
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(douListId: String): DouListViewModel
    }
}