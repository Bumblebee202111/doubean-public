package com.github.bumblebee202111.doubean.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

private val ConnectedOuterCorner = 8.dp
private val ConnectedInnerCorner = 3.dp

@Composable
private fun doubeanButtonShapes(): ButtonShapes = ButtonDefaults.shapes(
    shape = MaterialTheme.shapes.small,
    pressedShape = MaterialTheme.shapes.extraSmall,
)

@Composable
private fun connectedSegmentShape(
    index: Int,
    count: Int,
): Shape = when {
    count <= 1 -> MaterialTheme.shapes.small
    index == 0 -> RoundedCornerShape(
        topStart = ConnectedOuterCorner,
        bottomStart = ConnectedOuterCorner,
        topEnd = ConnectedInnerCorner,
        bottomEnd = ConnectedInnerCorner,
    )

    index == count - 1 -> RoundedCornerShape(
        topStart = ConnectedInnerCorner,
        bottomStart = ConnectedInnerCorner,
        topEnd = ConnectedOuterCorner,
        bottomEnd = ConnectedOuterCorner,
    )

    else -> RoundedCornerShape(ConnectedInnerCorner)
}

@Composable
fun doubeanConnectedButtonShapes(
    index: Int,
    count: Int,
): ButtonShapes = ButtonDefaults.shapes(
    shape = connectedSegmentShape(index, count),
    pressedShape = MaterialTheme.shapes.extraSmall,
)

@Composable
fun doubeanConnectedToggleButtonShapes(
    index: Int,
    count: Int,
): ToggleButtonShapes {
    val shape = connectedSegmentShape(index, count)
    val pressedShape = MaterialTheme.shapes.extraSmall
    val checkedShape = MaterialTheme.shapes.small
    return when {
        count <= 1 || index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes(
            shape = shape,
            pressedShape = pressedShape,
            checkedShape = checkedShape,
        )

        index == count - 1 -> ButtonGroupDefaults.connectedTrailingButtonShapes(
            shape = shape,
            pressedShape = pressedShape,
            checkedShape = checkedShape,
        )

        else -> ButtonGroupDefaults.connectedMiddleButtonShapes(
            shape = shape,
            pressedShape = pressedShape,
            checkedShape = checkedShape,
        )
    }
}

@Composable
fun DoubeanButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        shapes = doubeanButtonShapes(),
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        border = border,
        contentPadding = contentPadding,
        content = content
    )
}

@Composable
fun DoubeanTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    FilledTonalButton(
        onClick = onClick,
        shapes = doubeanButtonShapes(),
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        border = border,
        contentPadding = contentPadding,
        content = content
    )
}

@Composable
fun DoubeanOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(),
    border: BorderStroke? = ButtonDefaults.outlinedButtonBorder(enabled),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        shapes = doubeanButtonShapes(),
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        border = border,
        contentPadding = contentPadding,
        content = content
    )
}

@Composable
fun DoubeanTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.textButtonColors(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    TextButton(
        onClick = onClick,
        shapes = doubeanButtonShapes(),
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        border = border,
        contentPadding = contentPadding,
        content = content
    )
}

@Composable
@ReadOnlyComposable
fun SegmentedButtonDefaults.doubeanItemShape(
    index: Int,
    count: Int,
    baseShape: CornerBasedShape = MaterialTheme.shapes.small,
): Shape = itemShape(index, count, baseShape)

@Composable
fun InfoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String,
    enabled: Boolean = true,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = contentDescription,
            modifier = Modifier.size(18.dp),
            tint = if (enabled) tint else LocalContentColor.current,
        )
    }
}