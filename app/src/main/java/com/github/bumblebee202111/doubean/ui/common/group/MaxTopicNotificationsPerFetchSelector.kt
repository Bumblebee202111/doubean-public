package com.github.bumblebee202111.doubean.ui.common.group

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.bumblebee202111.doubean.core.theme.DoubeanTheme
import com.github.bumblebee202111.doubean.ui.component.doubeanConnectedToggleButtonShapes

private val MaxTopicNotificationOptions = (1..5).toList()

@Composable
fun MaxTopicNotificationsPerFetchSelector(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val selectedValue = value.coerceIn(
        MaxTopicNotificationOptions.first(),
        MaxTopicNotificationOptions.last(),
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        MaxTopicNotificationOptions.forEachIndexed { index, option ->
            val isSelected = selectedValue == option
            FilledTonalToggleButton(
                checked = isSelected,
                onCheckedChange = { checked ->
                    if (checked) {
                        onValueChange(option)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .semantics { role = Role.RadioButton },
                enabled = enabled,
                shapes = doubeanConnectedToggleButtonShapes(
                    index = index,
                    count = MaxTopicNotificationOptions.size,
                ),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
            ) {
                Text(
                    text = option.toString(),
                    maxLines = 1,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MaxTopicNotificationsPerFetchSelectorPreview() {
    DoubeanTheme {
        Surface {
            MaxTopicNotificationsPerFetchSelector(
                value = 3,
                onValueChange = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}