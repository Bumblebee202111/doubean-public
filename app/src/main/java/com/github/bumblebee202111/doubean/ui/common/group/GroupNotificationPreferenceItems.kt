package com.github.bumblebee202111.doubean.ui.common.group

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.model.group.GroupNotificationPreferences
import com.github.bumblebee202111.doubean.ui.component.ClickablePreferenceItem
import com.github.bumblebee202111.doubean.ui.component.ContentPreferenceItem
import com.github.bumblebee202111.doubean.ui.component.PreferenceGroupScope
import com.github.bumblebee202111.doubean.ui.component.SwitchPreferenceItem
import com.github.bumblebee202111.doubean.ui.component.preferenceItemColors

fun PreferenceGroupScope.groupNotificationOptionItems(
    preferences: GroupNotificationPreferences,
    onNotifyOnUpdatesChange: (Boolean) -> Unit,
    onSortByClick: () -> Unit,
    onSortInfoClick: () -> Unit,
    onMaxTopicNotificationsPerFetchChange: (Int) -> Unit,
    enabled: Boolean = true,
    itemColors: @Composable () -> ListItemColors = { preferenceItemColors() },
) {
    item { index, count ->
        SwitchPreferenceItem(
            title = stringResource(R.string.notify_on_updates_title),
            checked = preferences.notifyOnUpdates,
            onCheckedChange = onNotifyOnUpdatesChange,
            enabled = enabled,
            shapes = ListItemDefaults.segmentedShapes(index, count),
            colors = itemColors(),
        )
    }
    item { index, count ->
        val sortSummaryRes =
            SortTopicsByOption.entries.first { it.sortBy == preferences.sortBy }.textRes
        ClickablePreferenceItem(
            title = stringResource(R.string.sort_by_title),
            summary = stringResource(sortSummaryRes),
            onClick = onSortByClick,
            onInfoClick = onSortInfoClick,
            enabled = enabled,
            shapes = ListItemDefaults.segmentedShapes(index, count),
            colors = itemColors(),
        )
    }
    item { index, count ->
        ContentPreferenceItem(
            title = stringResource(R.string.max_topic_notifications_per_fetch_title),
            enabled = enabled,
            shapes = ListItemDefaults.segmentedShapes(index, count),
            colors = itemColors(),
        ) {
            MaxTopicNotificationsPerFetchSelector(
                value = preferences.maxTopicNotificationsPerFetch,
                onValueChange = onMaxTopicNotificationsPerFetchChange,
                enabled = enabled,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}