package com.github.bumblebee202111.doubean.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
            .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp)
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
    colors: ListItemColors = ListItemDefaults.colors(),
) {
    ListItem(
        headlineContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (onInfoClick != null) {
                    InfoButton(
                        onClick = onInfoClick,
                        contentDescription = stringResource(R.string.more_info),
                    )
                }
            }
        },
        supportingContent = summary?.let { { Text(it) } },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
            )
        },
        colors = colors,
        modifier = modifier.clickable { onCheckedChange(!checked) },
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
    colors: ListItemColors = ListItemDefaults.colors(),
) {
    ListItem(
        headlineContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (onInfoClick != null) {
                    InfoButton(
                        onClick = onInfoClick,
                        contentDescription = stringResource(R.string.more_info),
                    )
                }
            }
        },
        supportingContent = summary?.let { { Text(it) } },
        trailingContent = trailingContent,
        colors = colors,
        modifier = modifier.clickable(onClick = onClick),
    )
}

@Composable
fun DangerButtonPreferenceItem(title: String, onClick: () -> Unit) {
    DoubeanOutlinedButton(
        onClick = onClick,
        modifier = Modifier.padding(horizontal = 16.dp),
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

@Preview
@Composable
fun PreferenceComponentsPreview() {
    MaterialTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            PreferenceCategoryHeader(title = "General Settings")
            SwitchPreferenceItem(
                title = "Enable Notifications",
                checked = true,
                onCheckedChange = {},
                summary = "Receive app notifications"
            )
            PreferenceDivider()

            PreferenceCategoryHeader(title = "About")
            ClickablePreferenceItem(
                title = "App Version",
                trailingContent = { Text("1.0.0 (100)") },
                onClick = {}
            )
            ClickablePreferenceItem(
                title = "Rate App",
                summary = "Share your feedback",
                onClick = {}
            )
            PreferenceDivider()

            PreferenceCategoryHeader(title = "Support")
            ClickablePreferenceItem(
                title = "Contact Us",
                onClick = {},
                trailingContent = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null
                    )
                }
            )
        }
    }
}