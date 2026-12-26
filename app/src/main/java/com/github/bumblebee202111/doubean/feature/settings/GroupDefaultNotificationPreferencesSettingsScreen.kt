package com.github.bumblebee202111.doubean.feature.settings

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.model.group.GroupNotificationPreferences
import com.github.bumblebee202111.doubean.model.group.TopicSortBy
import com.github.bumblebee202111.doubean.ui.common.group.TopicSortByDialog
import com.github.bumblebee202111.doubean.ui.common.group.groupNotificationOptionItems
import com.github.bumblebee202111.doubean.ui.component.BackButton
import com.github.bumblebee202111.doubean.ui.component.DoubeanTopAppBar
import com.github.bumblebee202111.doubean.ui.component.InfoDialog
import com.github.bumblebee202111.doubean.ui.component.PreferenceGroup

@Composable
fun GroupDefaultNotificationsPreferencesSettingsScreen(
    onBackClick: () -> Unit,
    viewModel: GroupDefaultNotificationPreferencesSettingsViewModel = hiltViewModel(),
) {
    val defaultGroupNotificationPreferences by viewModel.defaultGroupNotificationPreferences.collectAsStateWithLifecycle()
    GroupDefaultNotificationsPreferencesSettingsScreen(
        preferences = defaultGroupNotificationPreferences,
        toggleNotifyOnUpdates = viewModel::toggleNotifyOnUpdates,
        setSortBy = viewModel::setSortBy,
        setMaxTopicNotificationsPerFetch = viewModel::setMaxTopicNotificationsPerFetch,
        onBackClick = onBackClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupDefaultNotificationsPreferencesSettingsScreen(
    preferences: GroupNotificationPreferences?,
    toggleNotifyOnUpdates: () -> Unit,
    setSortBy: (TopicSortBy) -> Unit,
    setMaxTopicNotificationsPerFetch: (Int) -> Unit,
    onBackClick: () -> Unit,
) {
    var showSortByDialog by remember { mutableStateOf(false) }
    var showSortInfoDialog by remember { mutableStateOf(false) }

    if (showSortInfoDialog) {
        InfoDialog(
            onDismissRequest = { showSortInfoDialog = false },
            title = stringResource(R.string.sort_topics_info_title),
            text = stringResource(R.string.sort_topics_info_body),
        )
    }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            DoubeanTopAppBar(
                titleResId = R.string.group_default_notification_preferences_settings_title,
                navigationIcon = {
                    BackButton(onClick = onBackClick)
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        if (preferences != null) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = innerPadding.calculateStartPadding(layoutDirection),
                    top = innerPadding.calculateTopPadding() + 12.dp,
                    end = innerPadding.calculateEndPadding(layoutDirection),
                    bottom = innerPadding.calculateBottomPadding() + 24.dp,
                ),
            ) {
                item(key = "notification_defaults") {
                    PreferenceGroup {
                        groupNotificationOptionItems(
                            preferences = preferences,
                            onNotifyOnUpdatesChange = { toggleNotifyOnUpdates() },
                            onSortByClick = { showSortByDialog = true },
                            onSortInfoClick = { showSortInfoDialog = true },
                            onMaxTopicNotificationsPerFetchChange = setMaxTopicNotificationsPerFetch,
                        )
                    }
                }
            }

            if (showSortByDialog) {
                TopicSortByDialog(
                    selected = preferences.sortBy,
                    onDismissRequest = { showSortByDialog = false },
                    onSelect = setSortBy,
                )
            }
        }
    }
}
