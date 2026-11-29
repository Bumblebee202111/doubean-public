package com.github.bumblebee202111.doubean.feature.groups.groupdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.bumblebee202111.doubean.data.group.GroupRepository
import com.github.bumblebee202111.doubean.data.group.UserGroupRepository
import com.github.bumblebee202111.doubean.data.prefs.PreferenceStorage
import com.github.bumblebee202111.doubean.model.AppResult
import com.github.bumblebee202111.doubean.model.CachedAppResult
import com.github.bumblebee202111.doubean.model.group.GroupNotificationPreferences
import com.github.bumblebee202111.doubean.ui.common.SnackbarManager
import com.github.bumblebee202111.doubean.ui.util.asUiMessage
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel(assistedFactory = GroupDetailViewModel.Factory::class)
class GroupDetailViewModel @AssistedInject constructor(
    private val groupRepository: GroupRepository,
    private val userGroupRepository: UserGroupRepository,
    preferenceStorage: PreferenceStorage,
    private val snackBarManager: SnackbarManager,
    @Assisted("groupId") val groupId: String,
    @Assisted("initialTabId") val initialTabId: String?,
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)
    private val isSubscribedOverride = MutableStateFlow<Boolean?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val groupResult = retryTrigger.flatMapLatest {
        groupRepository.getGroup(groupId)
    }

    private val notificationPreferences =
        groupRepository.getGroupNotificationPreferences(groupId)
    private val defaultNotificationPreferences =
        preferenceStorage.defaultGroupNotificationPreferences

    val uiState: StateFlow<GroupDetailUiState> = combine(
        groupResult,
        notificationPreferences,
        defaultNotificationPreferences,
        isSubscribedOverride,
    ) { groupDetailResult, notificationPreferences, defaultNotificationPreferences, subscribedOverride ->
        val uiNotificationPreferences =
            notificationPreferences ?: defaultNotificationPreferences
        when (groupDetailResult) {
            is CachedAppResult.Error -> {
                GroupDetailUiState(
                    notificationPreferences = uiNotificationPreferences,
                    errorMessage = groupDetailResult.error.asUiMessage(),
                    cachedGroup = groupDetailResult.cache
                )
            }

            is CachedAppResult.Loading -> {
                GroupDetailUiState(
                    notificationPreferences = uiNotificationPreferences,
                    isLoading = true,
                    cachedGroup = groupDetailResult.cache
                )
            }

            is CachedAppResult.Success -> {
                val group = if (subscribedOverride != null) {
                    groupDetailResult.data.copy(isSubscribed = subscribedOverride)
                } else {
                    groupDetailResult.data
                }
                GroupDetailUiState(
                    notificationPreferences = uiNotificationPreferences,
                    group = group
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = GroupDetailUiState(),
    )

    fun retry() {
        isSubscribedOverride.value = null
        retryTrigger.value++
    }

    fun subscribe() {
        viewModelScope.launch {
            when (val result = userGroupRepository.subscribeGroup(groupId)) {
                is AppResult.Error -> {
                    snackBarManager.showMessage(result.error.asUiMessage())
                }

                is AppResult.Success -> {
                    isSubscribedOverride.value = true
                }
            }
        }
    }

    fun unsubscribe() {
        viewModelScope.launch {
            when (val result = userGroupRepository.unsubscribeGroup(groupId)) {
                is AppResult.Error -> {
                    snackBarManager.showMessage(result.error.asUiMessage())
                }

                is AppResult.Success -> {
                    isSubscribedOverride.value = false
                }
            }
        }
    }

    fun saveNotificationPreferences(
        preference: GroupNotificationPreferences,
    ) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                groupRepository.updateGroupNotificationPreferences(
                    groupId = groupId,
                    preference = preference
                )
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(
            @Assisted("groupId") groupId: String,
            @Assisted("initialTabId") initialTabId: String?,
        ): GroupDetailViewModel
    }
}
