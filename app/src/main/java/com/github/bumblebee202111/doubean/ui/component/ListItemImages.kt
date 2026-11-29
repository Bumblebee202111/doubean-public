package com.github.bumblebee202111.doubean.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.github.bumblebee202111.doubean.model.SizedImage

@Composable
fun ListItemImages(
    images: List<SizedImage>,
    modifier: Modifier = Modifier,
    onImageClick: (imageUrl: SizedImage) -> Unit = {},
) {
    if (images.isEmpty()) return

    val singleImageShape = MaterialTheme.shapes.small
    val gridShape = MaterialTheme.shapes.medium
    val placeholderColor = MaterialTheme.colorScheme.surfaceContainerHigh

    if (images.size == 1) {
        BoxWithConstraints(modifier = modifier) {
            val image = images[0]
            val normal = image.normal
            val goldenWidth = this.maxWidth * 0.618f
            val sizeModifier = if (normal.width > 0 && normal.height > 0) {
                val density = LocalDensity.current
                val originalWidthDp = with(density) { normal.width.toDp() }
                val originalHeightDp = with(density) { normal.height.toDp() }
                val scale = (goldenWidth / originalWidthDp).coerceAtMost(1f)
                val displayWidth = originalWidthDp * scale
                val displayHeight = originalHeightDp * scale
                Modifier
                    .width(displayWidth.coerceAtMost(this.maxWidth))
                    .height(displayHeight.coerceAtMost(this.maxHeight))
            } else {
                Modifier
                    .width(goldenWidth)
                    .aspectRatio(4f / 3f)
            }
            AsyncImage(
                model = normal.url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = sizeModifier
                    .clip(singleImageShape)
                    .background(placeholderColor)
                    .clickable { onImageClick(image) }
            )
        }
    } else {
        Row(
            modifier = modifier.clip(gridShape),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            images.take(3).forEach { image ->
                AsyncImage(
                    model = image.normal.url,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .background(placeholderColor)
                        .clickable { onImageClick(image) }
                )
            }
        }
    }
}