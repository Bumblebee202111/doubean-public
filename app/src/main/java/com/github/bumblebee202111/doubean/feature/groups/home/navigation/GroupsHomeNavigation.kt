package com.github.bumblebee202111.doubean.feature.groups.home.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.github.bumblebee202111.doubean.feature.groups.home.GroupsHomeScreen
import kotlinx.serialization.Serializable

@Serializable
data object GroupsHomeNavKey : NavKey

fun EntryProviderScope<NavKey>.groupsHomeEntry(
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onGroupClick: (groupId: String, tabId: String?) -> Unit,
    onTopicClick: (uri: String) -> Unit,
    metadata: Map<String, Any> = emptyMap(),
) = entry<GroupsHomeNavKey>(metadata = metadata) {
    GroupsHomeScreen(
        onMenuClick = onMenuClick,
        onSearchClick = onSearchClick,
        onNotificationsClick = onNotificationsClick,
        onGroupClick = onGroupClick,
        onTopicClick = onTopicClick
    )
}