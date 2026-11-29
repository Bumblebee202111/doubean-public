package com.github.bumblebee202111.doubean.feature.notifications

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.feature.groups.shared.TopicItem
import com.github.bumblebee202111.doubean.feature.groups.shared.TopicItemHeader
import com.github.bumblebee202111.doubean.model.group.TopicItemWithGroup
import com.github.bumblebee202111.doubean.ui.component.BackButton
import com.github.bumblebee202111.doubean.ui.component.DoubeanHorizontalDivider
import com.github.bumblebee202111.doubean.ui.component.DoubeanTopAppBar
import com.github.bumblebee202111.doubean.ui.component.FullScreenEmpty
import com.github.bumblebee202111.doubean.ui.component.InfoButton
import com.github.bumblebee202111.doubean.ui.component.InfoDialog

@Composable
fun NotificationsScreen(
    onBackClick: () -> Unit,
    onTopicClick: (uri: String) -> Unit,
    onGroupClick: (groupId: String) -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: NotificationsViewModel = hiltViewModel(),
) {
    val notificationPagingItems = viewModel.notifications.collectAsLazyPagingItems()
    NotificationsScreen(
        notificationPagingItems = notificationPagingItems,
        onTopicClick = onTopicClick,
        onGroupClick = onGroupClick,
        onBackClick = onBackClick,
        onSettingsClick = onSettingsClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    notificationPagingItems: LazyPagingItems<TopicItemWithGroup>,
    onBackClick: () -> Unit,
    onTopicClick: (uri: String) -> Unit,
    onGroupClick: (groupId: String) -> Unit,
    onSettingsClick: () -> Unit,
) {
    var showInfoDialog by remember { mutableStateOf(false) }

    if (showInfoDialog) {
        InfoDialog(
            onDismissRequest = { showInfoDialog = false },
            title = stringResource(R.string.notifications_info_title),
            text = stringResource(R.string.notifications_info_body)
        )
    }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            DoubeanTopAppBar(
                titleText = stringResource(R.string.title_notifications),
                navigationIcon = {
                    BackButton(onClick = onBackClick)
                },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = null
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        }
    ) { innerPadding ->
        val isEmpty = notificationPagingItems.itemCount == 0 &&
                notificationPagingItems.loadState.refresh is LoadState.NotLoading
        if (isEmpty) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                GroupNotificationsHeader(onInfoClick = { showInfoDialog = true })
                FullScreenEmpty(
                    message = stringResource(R.string.empty_notifications),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = innerPadding,
            ) {
                item(key = "header") {
                    GroupNotificationsHeader(onInfoClick = { showInfoDialog = true })
                }
                items(
                    notificationPagingItems.itemCount,
                    notificationPagingItems.itemKey { it.id },
                    notificationPagingItems.itemContentType { "notification" }) { index ->
                    TopicItem(
                        topicItemWithGroup = notificationPagingItems[index],
                        header = TopicItemHeader.Group(onGroupClick = onGroupClick),
                        onTopicClick = onTopicClick,
                    )
                    if (index < notificationPagingItems.itemCount - 1) {
                        DoubeanHorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupNotificationsHeader(
    onInfoClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(id = R.string.group_notifications_header),
            style = MaterialTheme.typography.titleMediumEmphasized,
        )
        InfoButton(
            onClick = onInfoClick,
            contentDescription = stringResource(R.string.notifications_info_title)
        )
    }
}
