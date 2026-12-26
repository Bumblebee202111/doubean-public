package com.github.bumblebee202111.doubean.feature.groups.topic

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.LastPage
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Label
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.core.theme.DoubeanTheme
import com.github.bumblebee202111.doubean.ui.component.DoubeanButton
import com.github.bumblebee202111.doubean.ui.component.DoubeanOutlinedButton
import com.github.bumblebee202111.doubean.ui.component.doubeanConnectedButtonShapes
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JumpToCommentSheet(
    currentCommentIndex: Int,
    commentCount: Int,
    onDismissRequest: () -> Unit,
    onJumpToComment: (newCommentIndex: Int) -> Unit,
) {
    if (commentCount <= 1) {
        LaunchedEffect(Unit) {
            onDismissRequest()
        }
        return
    }

    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val scope = rememberCoroutineScope()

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
        JumpToCommentContent(
            initialCommentIndex = currentCommentIndex,
            commentCount = commentCount,
            onCancel = { dismissSheet(onDismissRequest) },
            onConfirm = { targetIndex ->
                dismissSheet { onJumpToComment(targetIndex) }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JumpToCommentContent(
    initialCommentIndex: Int,
    commentCount: Int,
    onCancel: () -> Unit,
    onConfirm: (newCommentIndex: Int) -> Unit,
) {
    val maxCommentIndex = (commentCount - 1).coerceAtLeast(1)
    val clampedInitialIndex = initialCommentIndex.coerceIn(0, maxCommentIndex)
    val sliderState = rememberSliderState(
        value = clampedInitialIndex.toFloat(),
        steps = 0,
        trackRange = 0f..maxCommentIndex.toFloat(),
    )
    val selectedIndex = sliderState.value.roundToInt().coerceIn(0, maxCommentIndex)
    val interactionSource = remember { MutableInteractionSource() }

    val quickStepColors = ButtonDefaults.filledTonalButtonColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 16.dp),
    ) {
        Text(
            text = stringResource(R.string.jump_to_comment),
            style = MaterialTheme.typography.titleLargeEmphasized,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = "${selectedIndex + 1}",
                style = MaterialTheme.typography.headlineMediumEmphasized.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = " / $commentCount",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Slider(
            state = sliderState,
            onValueChange = { sliderState.value = it },
            interactionSource = interactionSource,
            modifier = Modifier.fillMaxWidth(),
            thumb = {
                Label(
                    label = {
                        PlainTooltip {
                            Text("#${selectedIndex + 1}")
                        }
                    },
                    interactionSource = interactionSource,
                ) {
                    SliderDefaults.Thumb(interactionSource = interactionSource)
                }
            },
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        ) {
            QuickStepButton(
                index = 0,
                icon = Icons.Filled.FirstPage,
                contentDescription = stringResource(R.string.first_comment),
                enabled = selectedIndex > 0,
                colors = quickStepColors,
                onClick = { sliderState.value = 0f },
                modifier = Modifier.weight(1f),
            )
            QuickStepButton(
                index = 1,
                icon = Icons.Filled.Remove,
                contentDescription = stringResource(R.string.previous_comment),
                enabled = selectedIndex > 0,
                colors = quickStepColors,
                onClick = { sliderState.value = (selectedIndex - 1).coerceAtLeast(0).toFloat() },
                modifier = Modifier.weight(1f),
            )
            QuickStepButton(
                index = 2,
                icon = Icons.Filled.Add,
                contentDescription = stringResource(R.string.next_comment),
                enabled = selectedIndex < maxCommentIndex,
                colors = quickStepColors,
                onClick = {
                    sliderState.value = (selectedIndex + 1).coerceAtMost(maxCommentIndex).toFloat()
                },
                modifier = Modifier.weight(1f),
            )
            QuickStepButton(
                index = 3,
                icon = Icons.Filled.LastPage,
                contentDescription = stringResource(R.string.last_comment),
                enabled = selectedIndex < maxCommentIndex,
                colors = quickStepColors,
                onClick = { sliderState.value = maxCommentIndex.toFloat() },
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DoubeanOutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.action_cancel))
            }
            DoubeanButton(
                onClick = { onConfirm(selectedIndex) },
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.action_jump))
            }
        }
    }
}

@Composable
private fun QuickStepButton(
    index: Int,
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    colors: androidx.compose.material3.ButtonColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        shapes = doubeanConnectedButtonShapes(index = index, count = 4),
        colors = colors,
        contentPadding = PaddingValues(vertical = 8.dp),
        modifier = modifier,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun JumpToCommentSmallPreview() {
    DoubeanTheme {
        Surface {
            JumpToCommentContent(
                initialCommentIndex = 1,
                commentCount = 5,
                onCancel = {},
                onConfirm = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun JumpToCommentLargePreview() {
    DoubeanTheme {
        Surface {
            JumpToCommentContent(
                initialCommentIndex = 127,
                commentCount = 1000,
                onCancel = {},
                onConfirm = {},
            )
        }
    }
}