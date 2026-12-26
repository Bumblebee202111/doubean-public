package com.github.bumblebee202111.doubean.feature.groups.groupdetail.tab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationAdd
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButtonColors
import androidx.compose.material3.IconToggleButtonShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.feature.groups.shared.GroupNotificationPreferencesSheet
import com.github.bumblebee202111.doubean.feature.groups.shared.SortTopicsByDropDownMenu
import com.github.bumblebee202111.doubean.feature.groups.shared.TopicItem
import com.github.bumblebee202111.doubean.feature.groups.shared.TopicItemHeader
import com.github.bumblebee202111.doubean.model.group.GroupDetail
import com.github.bumblebee202111.doubean.model.group.GroupNotificationPreferences
import com.github.bumblebee202111.doubean.model.group.TopicItem
import com.github.bumblebee202111.doubean.model.group.TopicSortBy
import com.github.bumblebee202111.doubean.model.group.toSimpleGroup
import com.github.bumblebee202111.doubean.ui.component.DoubeanHorizontalDivider
import com.github.bumblebee202111.doubean.ui.component.FullScreenEmpty
import com.github.bumblebee202111.doubean.ui.component.FullScreenErrorWithRetry
import com.github.bumblebee202111.doubean.ui.component.InfoButton
import com.github.bumblebee202111.doubean.ui.component.InfoDialog
import com.github.bumblebee202111.doubean.ui.component.PagingAppendFooter
import com.github.bumblebee202111.doubean.ui.util.toUiMessage
import com.github.bumblebee202111.doubean.util.ShareUtil

@Composable
fun GroupTab(
    groupId: String,
    tabId: String?,
    group: GroupDetail?,
    isPullToRefreshEnabled: Boolean,
    onTopicClick: (uri: String) -> Unit,
    onUserClick: (userId: String) -> Unit,
    viewModel: GroupTabViewModel = hiltViewModel<GroupTabViewModel, GroupTabViewModel.Factory>(
        creationCallback = { factory ->
            factory.create(groupId, tabId)
        },
        key = groupId + tabId
    ),
    contentPadding: PaddingValues = PaddingValues(),
) {
    val topicPagingItems = viewModel.topicsPagingData.collectAsLazyPagingItems()
    val isPinned by viewModel.isPinned.collectAsStateWithLifecycle()
    val topicNotificationPreferences by viewModel.topicNotificationPreferences.collectAsStateWithLifecycle()
    val sortBy by viewModel.sortBy.collectAsStateWithLifecycle()
    GroupTab(
        tabId = tabId,
        isPinned = isPinned,
        topicNotificationPreferences = topicNotificationPreferences,
        topicPagingItems = topicPagingItems,
        sortBy = sortBy,
        group = group,
        isPullToRefreshEnabled = isPullToRefreshEnabled,
        updateSortBy = viewModel::updateSortBy,
        unpinTab = viewModel::unpinTab,
        pinTab = viewModel::pinTab,
        saveNotificationsPreference = viewModel::saveNotificationPreferences,
        onTopicClick = onTopicClick,
        onUserClick = onUserClick,
        contentPadding = contentPadding
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupTab(
    tabId: String?,
    isPinned: Boolean?,
    topicNotificationPreferences: GroupNotificationPreferences?,
    topicPagingItems: LazyPagingItems<TopicItem>,
    sortBy: TopicSortBy?,
    group: GroupDetail?,
    isPullToRefreshEnabled: Boolean,
    updateSortBy: (topicSortBy: TopicSortBy) -> Unit,
    unpinTab: () -> Unit,
    pinTab: (groupName: String?, groupAvatar: String?, tabName: String) -> Unit,
    saveNotificationsPreference: (preferences: GroupNotificationPreferences) -> Unit,
    onTopicClick: (uri: String) -> Unit,
    onUserClick: (userId: String) -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {

    var showNotificationPreferencesSheet by remember { mutableStateOf(false) }

    val isRefreshing = topicPagingItems.loadState.refresh is LoadState.Loading

    val pullToRefreshState = rememberPullToRefreshState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pullToRefresh(
                isRefreshing = isRefreshing,
                state = pullToRefreshState,
                onRefresh = { topicPagingItems.refresh() },
                enabled = isPullToRefreshEnabled,
            )
    ) {
        when (val refreshState = topicPagingItems.loadState.refresh) {
            is LoadState.Error -> {
                FullScreenErrorWithRetry(
                    message = refreshState.toUiMessage().getString(),
                    onRetryClick = { topicPagingItems.retry() },
                    contentPadding = contentPadding
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentPadding = contentPadding
                ) {

                    if (group != null) {
                        tabActionsItem(
                            tabId = tabId,
                            isPinned = isPinned,
                            topicNotificationPreferences = topicNotificationPreferences,
                            group = group,
                            sortBy = sortBy,
                            onOpenNotificationPreferencesSheet = {
                                showNotificationPreferencesSheet = true
                            },
                            onSortByClick = updateSortBy,
                            unpinTab = unpinTab,
                            pinTab = pinTab
                        )
                    }

                    if (topicPagingItems.itemCount == 0 && !isRefreshing) {
                        item {
                            FullScreenEmpty(
                                message = stringResource(R.string.empty_content_title),
                                contentPadding = PaddingValues(top = 128.dp)
                            )
                        }
                    } else {
                        topicItems(
                            topicPagingItems = topicPagingItems,
                            group = group,
                            onTopicClick = onTopicClick,
                            onUserClick = onUserClick
                        )
                    }

                    item(key = "append_state") {
                        PagingAppendFooter(
                            loadState = topicPagingItems.loadState.append,
                            onRetryClick = { topicPagingItems.retry() }
                        )
                    }
                }
            }
        }

        PullToRefreshDefaults.Indicator(
            modifier = Modifier.align(Alignment.TopCenter),
            isRefreshing = isRefreshing,
            state = pullToRefreshState
        )

        if (showNotificationPreferencesSheet) {
            group?.tabs?.find { it.id == tabId }?.let {
                if (topicNotificationPreferences != null) {
                    GroupNotificationPreferencesSheet(
                        titleTextResId = R.string.tab_notification_preferences,
                        initialPreference = topicNotificationPreferences,
                        onDismissRequest = {
                            showNotificationPreferencesSheet = false
                        },
                    ) { preferencesToSave ->
                        saveNotificationsPreference(preferencesToSave)
                        showNotificationPreferencesSheet = false
                    }
                }
            }
        }
    }
}

private fun LazyListScope.tabActionsItem(
    tabId: String?,
    isPinned: Boolean?,
    topicNotificationPreferences: GroupNotificationPreferences?,
    group: GroupDetail,
    sortBy: TopicSortBy?,
    onOpenNotificationPreferencesSheet: () -> Unit,
    onSortByClick: (topicSortBy: TopicSortBy) -> Unit,
    unpinTab: () -> Unit,
    pinTab: (groupName: String?, groupAvatar: String?, tabName: String) -> Unit,
) {

    item(
        key = "tab_actions", contentType = "tab_actions"
    ) {
        val context = LocalContext.current

        var showSortInfoDialog by remember { mutableStateOf(false) }

        if (showSortInfoDialog) {
            InfoDialog(
                onDismissRequest = { showSortInfoDialog = false },
                title = stringResource(R.string.sort_topics_info_title),
                text = stringResource(R.string.sort_topics_info_body)
            )
        }

        Row(
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f, fill = false),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SortTopicsByDropDownMenu(
                    initialSortBy = sortBy ?: TopicSortBy.NEW_LAST_CREATED,
                    onSortBySelected = onSortByClick
                )
                InfoButton(
                    onClick = { showSortInfoDialog = true },
                    contentDescription = stringResource(R.string.sort_topics_info_title)
                )
            }
            Spacer(Modifier.weight(1f))
            val tab = group.tabs.firstOrNull { it.id == tabId }
            if (tab != null && isPinned != null && topicNotificationPreferences != null) {
                val neutralContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                val neutralContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                val toggleColors = IconButtonDefaults.filledTonalIconToggleButtonColors(
                    containerColor = neutralContainerColor,
                    contentColor = neutralContentColor,
                    checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                val toggleShapes = IconButtonDefaults.toggleableShapes(
                    shape = CircleShape,
                    pressedShape = MaterialTheme.shapes.small,
                    checkedShape = MaterialTheme.shapes.medium,
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isPinned || topicNotificationPreferences.notificationsEnabled) {
                        TabNotificationsButton(
                            notificationsEnabled = topicNotificationPreferences.notificationsEnabled,
                            colors = toggleColors,
                            shapes = toggleShapes,
                            onOpenPreferencesDialog = onOpenNotificationPreferencesSheet,
                        )
                    }
                    FilledTonalIconToggleButton(
                        checked = isPinned,
                        onCheckedChange = {
                            if (isPinned) {
                                unpinTab()
                            } else {
                                pinTab(group.name, group.avatar, tab.name.orEmpty())
                            }
                        },
                        shapes = toggleShapes,
                        colors = toggleColors,
                    ) {
                        Icon(
                            imageVector = if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = if (isPinned) {
                                stringResource(R.string.unpin_tab)
                            } else {
                                stringResource(R.string.pin_tab)
                            },
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    FilledTonalIconButton(
                        onClick = {
                            val shareText = buildString {
                                append(group.name + "|")
                                append(tab.name)
                                group.sharingUrl?.let { sharingUrl ->
                                    append(" $sharingUrl\r\n")
                                }
                            }
                            ShareUtil.share(context, shareText)
                        },
                        shapes = IconButtonDefaults.shapes(
                            shape = CircleShape,
                            pressedShape = MaterialTheme.shapes.small,
                        ),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = neutralContainerColor,
                            contentColor = neutralContentColor,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = stringResource(R.string.share),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun LazyListScope.topicItems(
    topicPagingItems: LazyPagingItems<TopicItem>,
    group: GroupDetail?,
    onTopicClick: (uri: String) -> Unit,
    onUserClick: (userId: String) -> Unit,
) {
    items(
        count = topicPagingItems.itemCount,
        key = topicPagingItems.itemKey { it.id },
        contentType = topicPagingItems.itemContentType { "topicItem" }
    ) { index ->
        val topic = topicPagingItems[index]
        TopicItem(
            topic = topic,
            group = group?.toSimpleGroup(),
            header = TopicItemHeader.Author(onAuthorClick = onUserClick),
            onTopicClick = onTopicClick,
        )
        if (index != topicPagingItems.itemCount - 1) {
            DoubeanHorizontalDivider()
        }
    }
}

@Composable
private fun TabNotificationsButton(
    notificationsEnabled: Boolean,
    colors: IconToggleButtonColors,
    shapes: IconToggleButtonShapes,
    onOpenPreferencesDialog: () -> Unit,
) {
    FilledTonalIconToggleButton(
        checked = notificationsEnabled,
        onCheckedChange = { onOpenPreferencesDialog() },
        shapes = shapes,
        colors = colors,
    ) {
        Icon(
            imageVector = if (notificationsEnabled) {
                Icons.Default.Notifications
            } else {
                Icons.Default.NotificationAdd
            },
            contentDescription = stringResource(R.string.tab_notification_preferences),
            modifier = Modifier.size(18.dp),
        )
    }
}