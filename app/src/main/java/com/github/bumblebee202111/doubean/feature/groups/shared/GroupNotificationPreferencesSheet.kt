package com.github.bumblebee202111.doubean.feature.groups.shared

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.model.group.GroupNotificationPreferences
import com.github.bumblebee202111.doubean.ui.common.group.TopicSortByDialog
import com.github.bumblebee202111.doubean.ui.common.group.groupNotificationOptionItems
import com.github.bumblebee202111.doubean.ui.component.DoubeanButton
import com.github.bumblebee202111.doubean.ui.component.DoubeanOutlinedButton
import com.github.bumblebee202111.doubean.ui.component.InfoDialog
import com.github.bumblebee202111.doubean.ui.component.PreferenceGroup
import com.github.bumblebee202111.doubean.ui.component.SwitchPreferenceItem
import com.github.bumblebee202111.doubean.ui.component.preferenceItemColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupNotificationPreferencesSheet(
    @StringRes titleTextResId: Int,
    initialPreference: GroupNotificationPreferences,
    onDismissRequest: () -> Unit,
    onConfirmation: (preferencesToSave: GroupNotificationPreferences) -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val scope = rememberCoroutineScope()

    var preferences by remember(initialPreference) { mutableStateOf(initialPreference) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var showSortInfoDialog by remember { mutableStateOf(false) }
    var showSortByDialog by remember { mutableStateOf(false) }

    fun dismissSheet(afterHide: () -> Unit) {
        scope.launch { sheetState.hide() }.invokeOnCompletion {
            if (!sheetState.isVisible) {
                afterHide()
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
    ) {
        val sheetItemColors = preferenceItemColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        )
        val masterItemColors = if (preferences.notificationsEnabled) {
            preferenceItemColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        } else {
            sheetItemColors
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp),
        ) {
            Text(
                text = stringResource(id = titleTextResId),
                style = MaterialTheme.typography.titleLargeEmphasized,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )

            Spacer(modifier = Modifier.height(12.dp))

            PreferenceGroup {
                item { index, count ->
                    SwitchPreferenceItem(
                        title = stringResource(R.string.enable_topic_notifications_title),
                        checked = preferences.notificationsEnabled,
                        onCheckedChange = {
                            preferences = preferences.copy(notificationsEnabled = it)
                        },
                        onInfoClick = { showInfoDialog = true },
                        shapes = ListItemDefaults.segmentedShapes(index, count),
                        colors = masterItemColors,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            PreferenceGroup {
                groupNotificationOptionItems(
                    preferences = preferences,
                    onNotifyOnUpdatesChange = {
                        preferences = preferences.copy(notifyOnUpdates = it)
                    },
                    onSortByClick = { showSortByDialog = true },
                    onSortInfoClick = { showSortInfoDialog = true },
                    onMaxTopicNotificationsPerFetchChange = {
                        preferences = preferences.copy(maxTopicNotificationsPerFetch = it)
                    },
                    enabled = preferences.notificationsEnabled,
                    itemColors = { sheetItemColors },
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DoubeanOutlinedButton(
                    onClick = { dismissSheet(onDismissRequest) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(id = R.string.action_cancel))
                }
                DoubeanButton(
                    onClick = { dismissSheet { onConfirmation(preferences) } },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(id = R.string.action_save))
                }
            }
        }
    }

    if (showInfoDialog) {
        InfoDialog(
            onDismissRequest = { showInfoDialog = false },
            title = stringResource(R.string.notifications_info_title),
            text = stringResource(R.string.notifications_info_body),
        )
    }

    if (showSortInfoDialog) {
        InfoDialog(
            onDismissRequest = { showSortInfoDialog = false },
            title = stringResource(R.string.sort_topics_info_title),
            text = stringResource(R.string.sort_topics_info_body),
        )
    }

    if (showSortByDialog) {
        TopicSortByDialog(
            selected = preferences.sortBy,
            onDismissRequest = { showSortByDialog = false },
            onSelect = { preferences = preferences.copy(sortBy = it) },
        )
    }
}