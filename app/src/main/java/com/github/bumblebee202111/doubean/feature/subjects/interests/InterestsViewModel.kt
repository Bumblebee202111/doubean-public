@file:OptIn(ExperimentalCoroutinesApi::class)

package com.github.bumblebee202111.doubean.feature.subjects.interests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import androidx.paging.map
import com.github.bumblebee202111.doubean.data.auth.AuthRepository
import com.github.bumblebee202111.doubean.data.usersubject.UserSubjectRepository
import com.github.bumblebee202111.doubean.model.AppResult
import com.github.bumblebee202111.doubean.model.subject.Subject
import com.github.bumblebee202111.doubean.model.subject.SubjectInterestStatus
import com.github.bumblebee202111.doubean.model.subject.SubjectType
import com.github.bumblebee202111.doubean.model.subject.SubjectWithInterest
import com.github.bumblebee202111.doubean.ui.common.SnackbarManager
import com.github.bumblebee202111.doubean.ui.stateInUi
import com.github.bumblebee202111.doubean.ui.util.asUiMessage
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = InterestsViewModel.Factory::class)
class InterestsViewModel @AssistedInject constructor(
    private val userSubjectRepository: UserSubjectRepository,
    authRepository: AuthRepository,
    private val snackbarManager: SnackbarManager,
    @Assisted val userId: String,
    @Assisted val subjectType: SubjectType,
) : ViewModel() {

    val statuses: List<SubjectInterestStatus> = listOf(
        SubjectInterestStatus.MARK_STATUS_DONE,
        SubjectInterestStatus.MARK_STATUS_DOING,
        SubjectInterestStatus.MARK_STATUS_MARK,
    )

    val isOwnProfile: StateFlow<Boolean> = authRepository.loggedInUserId
        .map { loggedInId -> loggedInId != null && loggedInId == userId }
        .stateInUi(false)

    private val _statusCounts = MutableStateFlow<Map<SubjectInterestStatus, Int>>(emptyMap())
    val statusCounts: StateFlow<Map<SubjectInterestStatus, Int>> = _statusCounts.asStateFlow()

    private val _localChangesByTab =
        MutableStateFlow<Map<SubjectInterestStatus, Map<SubjectKey, LocalInterestChange>>>(emptyMap())
    private val tabRefreshTriggers = statuses.associateWith { MutableStateFlow(0) }
    private var refreshCountsJob: Job? = null

    val pagingFlows: Map<SubjectInterestStatus, Flow<PagingData<SubjectWithInterest<Subject>>>> =
        statuses.associateWith { status ->
            val refreshTrigger = tabRefreshTriggers.getValue(status)
            refreshTrigger
                .flatMapLatest {
                    userSubjectRepository.getUserInterestsPagingData(
                        userId = userId,
                        subjectType = subjectType,
                        status = status,
                        onTotalFetched = { total ->
                            _localChangesByTab.update { it - status }
                            _statusCounts.update { it + (status to total) }
                        }
                    )
                }
                .cachedIn(viewModelScope)
                .combine(_localChangesByTab) { pagingData, changesByTab ->
                    val changes = changesByTab[status].orEmpty()
                    if (changes.isEmpty()) {
                        pagingData
                    } else {
                        pagingData
                            .map { item ->
                                when (val change = changes[SubjectKey(item.type, item.id)]) {
                                    is LocalInterestChange.Updated -> change.item
                                    else -> item
                                }
                            }
                            .filter { item ->
                                when (val change = changes[SubjectKey(item.type, item.id)]) {
                                    LocalInterestChange.Removed -> false
                                    is LocalInterestChange.Updated -> change.item.interest.status == status
                                    null -> true
                                }
                            }
                    }
                }
                .cachedIn(viewModelScope)
        }

    init {
        refreshStatusCounts()
    }

    fun refreshStatusCounts() {
        refreshCountsJob?.cancel()
        refreshCountsJob = viewModelScope.launch {
            val result = userSubjectRepository.getUserSubjects(userId)
            if (result is AppResult.Success) {
                val matched = result.data.firstOrNull { it.type == subjectType } ?: return@launch
                val counts = matched.interests.associate { it.status to it.count }
                _statusCounts.update { current -> current + counts }
            }
        }
    }

    fun onUpdateInterestStatus(
        subjectWithInterest: SubjectWithInterest<*>,
        newStatus: SubjectInterestStatus,
        rating: Int?,
    ) {
        if (!isOwnProfile.value) return
        val oldStatus = subjectWithInterest.interest.status
        val key = SubjectKey(subjectWithInterest.type, subjectWithInterest.id)

        viewModelScope.launch {
            if (newStatus == SubjectInterestStatus.MARK_STATUS_UNMARK) {
                when (val result = userSubjectRepository.unmarkSubject(
                    type = subjectWithInterest.type,
                    id = subjectWithInterest.id
                )) {
                    is AppResult.Success -> {
                        putTabChange(oldStatus, key, LocalInterestChange.Removed)
                        adjustCount(oldStatus, -1)
                    }

                    is AppResult.Error -> {
                        snackbarManager.showMessage(result.error.asUiMessage())
                    }
                }
            } else {
                when (val result = userSubjectRepository.addSubjectToInterests(
                    type = subjectWithInterest.type,
                    id = subjectWithInterest.id,
                    newStatus = newStatus,
                    rating = rating
                )) {
                    is AppResult.Success -> {
                        val updated = result.data
                        if (oldStatus == newStatus) {
                            putTabChange(oldStatus, key, LocalInterestChange.Updated(updated))
                        } else {
                            putTabChange(oldStatus, key, LocalInterestChange.Removed)
                            adjustCount(oldStatus, -1)
                            adjustCount(newStatus, +1)
                            tabRefreshTriggers[newStatus]?.let { it.value++ }
                        }
                    }

                    is AppResult.Error -> {
                        snackbarManager.showMessage(result.error.asUiMessage())
                    }
                }
            }
        }
    }

    private fun putTabChange(
        status: SubjectInterestStatus,
        key: SubjectKey,
        change: LocalInterestChange,
    ) {
        _localChangesByTab.update { current ->
            val tabChanges = current[status].orEmpty() + (key to change)
            current + (status to tabChanges)
        }
    }

    private fun adjustCount(status: SubjectInterestStatus, delta: Int) {
        _statusCounts.update { counts ->
            val current = counts[status] ?: return@update counts
            counts + (status to (current + delta).coerceAtLeast(0))
        }
    }

    private data class SubjectKey(val type: SubjectType, val id: String)

    private sealed interface LocalInterestChange {
        data class Updated(val item: SubjectWithInterest<Subject>) : LocalInterestChange
        data object Removed : LocalInterestChange
    }

    @AssistedFactory
    interface Factory {
        fun create(userId: String, subjectType: SubjectType): InterestsViewModel
    }
}