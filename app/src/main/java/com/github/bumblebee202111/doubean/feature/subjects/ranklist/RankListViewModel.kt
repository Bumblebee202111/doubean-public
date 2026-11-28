@file:OptIn(ExperimentalCoroutinesApi::class)

package com.github.bumblebee202111.doubean.feature.subjects.ranklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import androidx.paging.map
import com.github.bumblebee202111.doubean.data.auth.AuthRepository
import com.github.bumblebee202111.doubean.data.subject.SubjectCollectionRepository
import com.github.bumblebee202111.doubean.data.usersubject.UserSubjectRepository
import com.github.bumblebee202111.doubean.model.AppResult
import com.github.bumblebee202111.doubean.model.subject.SubjectCollection
import com.github.bumblebee202111.doubean.model.subject.SubjectInterest
import com.github.bumblebee202111.doubean.model.subject.SubjectInterestStatus
import com.github.bumblebee202111.doubean.model.subject.SubjectWithRankAndInterest
import com.github.bumblebee202111.doubean.ui.common.SnackbarManager
import com.github.bumblebee202111.doubean.ui.stateInUi
import com.github.bumblebee202111.doubean.ui.util.asUiMessage
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = RankListViewModel.Factory::class)
class RankListViewModel @AssistedInject constructor(
    private val subjectCollectionRepository: SubjectCollectionRepository,
    private val userSubjectRepository: UserSubjectRepository,
    authRepository: AuthRepository,
    private val snackbarManager: SnackbarManager,
    @Assisted val collectionId: String,
) : ViewModel() {

    private val rankListResult = MutableStateFlow<AppResult<SubjectCollection>?>(null)
    private var loadJob: Job? = null

    private val updatedInterests = MutableStateFlow<Map<String, SubjectInterest>>(emptyMap())
    val itemsPagingData = authRepository.loggedInUserId
        .flatMapLatest {
            updatedInterests.value = emptyMap()
            subjectCollectionRepository.getSubjectCollectionItemsPagingData(
                collectionId = collectionId,
                onFirstPageLoaded = { updatedInterests.value = emptyMap() }
            )
        }
        .cachedIn(viewModelScope)
        .combine(updatedInterests) { pagingData, updates ->
            if (updates.isEmpty()) {
                pagingData
            } else {
                pagingData.map { pagingDataItem ->
                    updates[pagingDataItem.id]?.let {
                        pagingDataItem.copy(interest = it)
                    } ?: pagingDataItem
                }
            }
        }.cachedIn(viewModelScope)

    private val isLoggedIn = authRepository.isLoggedIn()

    val rankListUiState: StateFlow<RankListUiState> = combine(
        rankListResult,
        isLoggedIn
    ) { rankListResult, isLoggedIn ->
        when (rankListResult) {
            null -> RankListUiState.Loading
            is AppResult.Success -> {
                RankListUiState.Success(
                    rankList = rankListResult.data,
                    isLoggedIn = isLoggedIn
                )
            }

            is AppResult.Error -> {
                RankListUiState.Error(rankListResult.error.asUiMessage())
            }
        }
    }.stateInUi(RankListUiState.Loading)

    init {
        loadRankList()
    }

    private fun loadRankList() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            rankListResult.value = null
            rankListResult.value = subjectCollectionRepository.getSubjectCollection(collectionId)
        }
    }

    fun onMarkSubject(subject: SubjectWithRankAndInterest<*>) {
        viewModelScope.launch {
            val result = userSubjectRepository.addSubjectToInterests(
                type = subject.type,
                id = subject.id,
                newStatus = SubjectInterestStatus.MARK_STATUS_MARK
            )
            when (result) {
                is AppResult.Success -> {
                    val updatedItem = result.data
                    updatedInterests.update { it + (updatedItem.id to updatedItem.interest) }
                }

                is AppResult.Error -> {
                    snackbarManager.showMessage(result.error.asUiMessage())
                }
            }
        }
    }

    fun retry() {
        loadRankList()
    }

    @AssistedFactory
    interface Factory {
        fun create(collectionId: String): RankListViewModel
    }
}