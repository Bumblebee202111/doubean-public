package com.github.bumblebee202111.doubean.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.bumblebee202111.doubean.R

class PreferenceGroupScope {
    internal val items = mutableListOf<@Composable (index: Int, count: Int) -> Unit>()

    fun item(content: @Composable (index: Int, count: Int) -> Unit) {
        items += content
    }
}

@Composable
fun PreferenceGroup(
    modifier: Modifier = Modifier,
    content: PreferenceGroupScope.() -> Unit,
) {
    val scope = PreferenceGroupScope().apply(content)
    val count = scope.items.size
    if (count == 0) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        scope.items.forEachIndexed { index, item ->
            item(index, count)
        }
    }
}

@Composable
fun preferenceItemColors(
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
): ListItemColors = ListItemDefaults.segmentedColors(
    containerColor = containerColor,
    contentColor = contentColor,
    disabledContainerColor = containerColor,
)

@Composable
fun PreferenceCategoryHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)
    )
}

@Composable
fun SwitchPreferenceItem(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    summary: String? = null,
    onInfoClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: ListItemShapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
    colors: ListItemColors = preferenceItemColors(),
) {
    SegmentedListItem(
        onClick = { onCheckedChange(!checked) },
        shapes = shapes,
        modifier = modifier,
        enabled = enabled,
        supportingContent = summary?.let { { Text(it) } },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
            )
        },
        colors = colors,
        content = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (onInfoClick != null) {
                    InfoButton(
                        onClick = onInfoClick,
                        enabled = enabled,
                        contentDescription = stringResource(R.string.more_info),
                    )
                }
            }
        },
    )
}

@Composable
fun ClickablePreferenceItem(
    title: String,
    onClick: () -> Unit,
    summary: String? = null,
    trailingContent: @Composable (() -> Unit)? = null,
    onInfoClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: ListItemShapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
    colors: ListItemColors = preferenceItemColors(),
) {
    SegmentedListItem(
        onClick = onClick,
        shapes = shapes,
        modifier = modifier,
        enabled = enabled,
        supportingContent = summary?.let { { Text(it) } },
        trailingContent = trailingContent,
        colors = colors,
        content = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (onInfoClick != null) {
                    InfoButton(
                        onClick = onInfoClick,
                        enabled = enabled,
                        contentDescription = stringResource(R.string.more_info),
                    )
                }
            }
        },
    )
}

@Composable
fun ContentPreferenceItem(
    title: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onInfoClick: (() -> Unit)? = null,
    shapes: ListItemShapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
    colors: ListItemColors = preferenceItemColors(),
    supportingContent: @Composable () -> Unit,
) {
    SegmentedListItem(
        shapes = shapes,
        modifier = modifier,
        enabled = enabled,
        supportingContent = supportingContent,
        colors = colors,
        content = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (onInfoClick != null) {
                    InfoButton(
                        onClick = onInfoClick,
                        enabled = enabled,
                        contentDescription = stringResource(R.string.more_info),
                    )
                }
            }
        },
    )
}

@Composable
fun DangerButtonPreferenceItem(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DoubeanOutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.error
        )
    ) {
        Text(
            text = title,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun PreferenceDivider() {
    DoubeanHorizontalDivider(
        modifier = Modifier.padding(vertical = 8.dp),
    )
}

@Composable
fun RadioButtonItem(
    label: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onSelect)
            .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 16.dp),
        )
    }
}

@Composable
fun CheckboxItem(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            },
            modifier = Modifier.padding(start = 16.dp),
        )
    }
}

@Preview
@Composable
fun PreferenceComponentsPreview() {
    MaterialTheme {
        Column(modifier = Modifier.padding(vertical = 16.dp)) {
            PreferenceCategoryHeader(title = "General Settings")
            PreferenceGroup {
                item { index, count ->
                    SwitchPreferenceItem(
                        title = "Enable Notifications",
                        checked = true,
                        onCheckedChange = {},
                        summary = "Receive app notifications",
                        shapes = ListItemDefaults.segmentedShapes(index, count),
                    )
                }
            }

            PreferenceCategoryHeader(title = "About")
            PreferenceGroup {
                item { index, count ->
                    ClickablePreferenceItem(
                        title = "App Version",
                        trailingContent = { Text("1.0.0 (100)") },
                        onClick = {},
                        shapes = ListItemDefaults.segmentedShapes(index, count),
                    )
                }
                item { index, count ->
                    ClickablePreferenceItem(
                        title = "Rate App",
                        summary = "Share your feedback",
                        onClick = {},
                        shapes = ListItemDefaults.segmentedShapes(index, count),
                    )
                }
            }

            PreferenceCategoryHeader(title = "Support")
            PreferenceGroup {
                item { index, count ->
                    ClickablePreferenceItem(
                        title = "Contact Us",
                        onClick = {},
                        trailingContent = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null
                            )
                        },
                        shapes = ListItemDefaults.segmentedShapes(index, count),
                    )
                }
            }
        }
    }
}