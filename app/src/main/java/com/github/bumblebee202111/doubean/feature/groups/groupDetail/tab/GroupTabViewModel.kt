package com.github.bumblebee202111.doubean.feature.groups.groupdetail.tab

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.data.group.GroupRepository
import com.github.bumblebee202111.doubean.data.prefs.PreferenceStorage
import com.github.bumblebee202111.doubean.model.group.GroupNotificationPreferences
import com.github.bumblebee202111.doubean.model.group.TopicSortBy
import com.github.bumblebee202111.doubean.ui.common.SnackbarManager
import com.github.bumblebee202111.doubean.ui.model.toUiMessage
import com.github.bumblebee202111.doubean.ui.stateInUi
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel(assistedFactory = GroupTabViewModel.Factory::class)
class GroupTabViewModel @AssistedInject constructor(
    @Assisted("groupId") val groupId: String,
    @Assisted("tabId") val tabId: String?,
    private val groupRepository: GroupRepository,
    private val preferenceStorage: PreferenceStorage,
    private val snackbarManager: SnackbarManager,
) : ViewModel() {

    private val _sortBy = MutableStateFlow(TopicSortBy.NEW_LAST_CREATED)
    val sortBy = _sortBy.asStateFlow()
    val defaultNotificationPreferences =
        preferenceStorage.defaultGroupNotificationPreferences

    @OptIn(ExperimentalCoroutinesApi::class)
    val topicsPagingData =
        _sortBy.flatMapLatest { sortBy ->
            groupRepository.getTopicsPagingData(
                groupId = groupId,
                tagId = tabId,
                sortBy = sortBy
            )
        }.cachedIn(viewModelScope)

    fun updateSortBy(topicSortBy: TopicSortBy) {
        _sortBy.value = topicSortBy
    }

    val isPinned =
        (tabId?.let { groupRepository.isTabPinned(it) } ?: emptyFlow()).stateInUi()

    val topicNotificationPreferences = (tabId?.let {
        combine(
            groupRepository.getTabNotificationPreferences(it),
            defaultNotificationPreferences
        ) { created, default ->
            return@combine created ?: default
        }
    } ?: emptyFlow()).stateInUi()

    fun pinTab(
        groupName: String?,
        groupAvatar: String?,
        tabName: String,
    ) {
        val tabId = tabId ?: return
        viewModelScope.launch {
            groupRepository.pinTab(
                groupId = groupId,
                tabId = tabId,
                groupName = groupName,
                groupAvatar = groupAvatar,
                tabName = tabName,
            )
            snackbarManager.showMessage(R.string.tab_pinned.toUiMessage())
        }
    }

    fun unpinTab() {
        val tabId = tabId ?: return
        viewModelScope.launch {
            groupRepository.unpinTab(tabId)
            snackbarManager.showMessage(R.string.tab_unpinned.toUiMessage())
        }
    }

    fun saveNotificationPreferences(
        preferences: GroupNotificationPreferences,
    ) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                if (tabId != null) {
                    groupRepository.updateTabNotificationPreferences(
                        groupId = groupId,
                        tabId = tabId,
                        preference = preferences
                    )
                }
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(
            @Assisted("groupId") groupId: String,
            @Assisted("tabId") tabId: String?,
        ): GroupTabViewModel
    }
}