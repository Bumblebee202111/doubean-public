package com.github.bumblebee202111.doubean.ui.common.group

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.model.group.TopicSortBy
import com.github.bumblebee202111.doubean.ui.component.DoubeanTextButton
import com.github.bumblebee202111.doubean.ui.component.RadioButtonItem
import com.github.bumblebee202111.doubean.ui.component.SelectionDialog

@Composable
fun TopicSortByDialog(
    selected: TopicSortBy?,
    onDismissRequest: () -> Unit,
    onSelect: (TopicSortBy) -> Unit,
) {
    SelectionDialog(
        onDismissRequest = onDismissRequest,
        title = stringResource(R.string.sort_by_title),
        buttons = {
            DoubeanTextButton(onClick = onDismissRequest) {
                Text(stringResource(R.string.action_cancel))
            }
        },
        content = {
            SortTopicsByOption.entries.forEach { option ->
                RadioButtonItem(
                    label = stringResource(option.textRes),
                    selected = selected == option.sortBy,
                    onSelect = {
                        onSelect(option.sortBy)
                        onDismissRequest()
                    },
                )
            }
        },
    )
}