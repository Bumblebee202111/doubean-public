package com.github.bumblebee202111.doubean.feature.groups.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.bumblebee202111.doubean.data.auth.AuthRepository
import com.github.bumblebee202111.doubean.data.group.GroupRepository
import com.github.bumblebee202111.doubean.data.group.GroupTopicRepository
import com.github.bumblebee202111.doubean.data.group.UserGroupRepository
import com.github.bumblebee202111.doubean.model.AppResult
import com.github.bumblebee202111.doubean.model.CachedAppResult
import com.github.bumblebee202111.doubean.ui.common.SnackbarManager
import com.github.bumblebee202111.doubean.ui.stateInUi
import com.github.bumblebee202111.doubean.ui.util.asUiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class GroupsHomeViewModel @Inject constructor(
    groupRepository: GroupRepository,
    userGroupRepository: UserGroupRepository,
    topicRepository: GroupTopicRepository,
    authRepository: AuthRepository,
    private val snackbarManager: SnackbarManager,
) : ViewModel() {

    private val joinedGroupsRetryTrigger = MutableStateFlow(0)
    val joinedGroupsUiState: StateFlow<JoinedGroupsUiState> = combine(
        authRepository.loggedInUserId,
        joinedGroupsRetryTrigger
    ) { userId, _ -> userId }.flatMapLatest { userId ->
        when (userId) {
            null -> flowOf(JoinedGroupsUiState(isLoading = false))
            else -> {
                var errorShown = false
                userGroupRepository.getUserJoinedGroups(userId).map { result ->
                    when (result) {
                        is CachedAppResult.Error -> {
                            val errorMessage = result.error.asUiMessage()
                            val hasCache = !result.cache.isNullOrEmpty()
                            if (hasCache && !errorShown) {
                                errorShown = true
                                snackbarManager.showMessage(errorMessage)
                            }
                            JoinedGroupsUiState(
                                isLoading = false,
                                groups = result.cache,
                                errorMessage = if (hasCache) null else errorMessage
                            )
                        }

                        is CachedAppResult.Loading -> {
                            JoinedGroupsUiState(groups = result.cache)
                        }

                        is CachedAppResult.Success -> {
                            JoinedGroupsUiState(isLoading = false, groups = result.data)
                        }
                    }
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, JoinedGroupsUiState())

    val pinnedTabs =
        groupRepository.getPinnedTabs().stateInUi()

    private val isLoggedIn: Flow<Boolean> = authRepository.isLoggedIn()

    private val dayRankingRetryTrigger = MutableStateFlow(0)

    val dayRankingUiState: StateFlow<DayRankingUiState> = combine(
        isLoggedIn,
        dayRankingRetryTrigger
    ) { isLoggedIn, _ -> isLoggedIn }.flatMapLatest { isLoggedIn ->
        if (isLoggedIn) {
            flowOf<DayRankingUiState>(DayRankingUiState.Hidden)
        } else {
            flow {
                emit(DayRankingUiState.Loading)
                when (val result = groupRepository.getDayRanking()) {
                    is AppResult.Error -> {
                        emit(DayRankingUiState.Error(errorMessage = result.error.asUiMessage()))
                    }

                    is AppResult.Success -> {
                        emit(DayRankingUiState.Success(result.data))
                    }
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, DayRankingUiState.Loading)

    private val recentTopicsFeedRetryTrigger = MutableStateFlow(0)
    val recentTopicsFeedUiState: StateFlow<RecentTopicsFeedUiState> = combine(
        authRepository.loggedInUserId,
        recentTopicsFeedRetryTrigger
    ) { userId, _ -> userId }.flatMapLatest { userId ->
        when (userId) {
            null -> flowOf(RecentTopicsFeedUiState(isLoading = false, topics = null))
            else -> {
                var errorShown = false
                topicRepository.getRecentTopicsFeed()
                    .map { result ->
                        when (result) {
                            is CachedAppResult.Loading -> RecentTopicsFeedUiState(
                                isLoading = true,
                                topics = result.cache
                            )

                            is CachedAppResult.Error -> {
                                val errorMessage = result.error.asUiMessage()
                                val hasCache = !result.cache.isNullOrEmpty()
                                if (hasCache && !errorShown) {
                                    errorShown = true
                                    snackbarManager.showMessage(errorMessage)
                                }
                                RecentTopicsFeedUiState(
                                    isLoading = false,
                                    topics = result.cache,
                                    errorMessage = if (hasCache) null else errorMessage
                                )
                            }

                            is CachedAppResult.Success -> RecentTopicsFeedUiState(
                                isLoading = false,
                                topics = result.data
                            )
                        }
                    }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, RecentTopicsFeedUiState(isLoading = true))

    fun retryJoinedGroups() {
        joinedGroupsRetryTrigger.value++
    }

    fun retryRecentTopicsFeed() {
        recentTopicsFeedRetryTrigger.value++
    }

    fun retryDayRanking() {
        dayRankingRetryTrigger.value++
    }
}
