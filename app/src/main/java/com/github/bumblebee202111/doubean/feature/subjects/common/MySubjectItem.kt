package com.github.bumblebee202111.doubean.feature.subjects.common

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.core.theme.DoubeanTheme
import com.github.bumblebee202111.doubean.model.subject.Rating
import com.github.bumblebee202111.doubean.model.subject.Subject
import com.github.bumblebee202111.doubean.model.subject.SubjectType
import com.github.bumblebee202111.doubean.model.subject.SubjectWithInterest
import com.github.bumblebee202111.doubean.ui.component.DoubeanRatingBar
import com.github.bumblebee202111.doubean.ui.component.DoubeanRatingBarSize

enum class MySubjectGridRatingMode {
    PERSONAL,
    PUBLIC,
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun <T : Subject> MySubjectItem(
    subject: SubjectWithInterest<T>,
    ratingMode: MySubjectGridRatingMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
) {
    val haptics = LocalHapticFeedback.current
    val isSquare = subject.subject.type == SubjectType.MUSIC
    val personalRating = subject.interest.rating as? Rating.NonNull

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraSmall)
            .combinedClickable(
                onClick = onClick,
                onLongClick = if (onLongClick != null) {
                    {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongClick()
                    }
                } else {
                    null
                }
            )
    ) {
        AsyncImage(
            model = subject.subject.imageUrl,
            contentDescription = subject.subject.title,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(if (isSquare) 1f else 5f / 7f)
                .clip(MaterialTheme.shapes.extraSmall)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentScale = ContentScale.Crop,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subject.subject.title,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier.heightIn(min = 18.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            when (ratingMode) {
                MySubjectGridRatingMode.PERSONAL -> {
                    if (personalRating != null && personalRating.value > 0f && personalRating.max > 0) {
                        DoubeanRatingBar(
                            rating = (personalRating.value / personalRating.max * 5f).coerceIn(
                                0f,
                                5f
                            ),
                            size = DoubeanRatingBarSize.Small,
                        )
                    }
                }

                MySubjectGridRatingMode.PUBLIC -> {
                    PublicScoreCompact(rating = subject.subject.rating)
                }
            }
        }
    }
}

@Composable
private fun PublicScoreCompact(rating: Rating) {
    when (rating) {
        is Rating.NonNull -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = DoubeanTheme.extendedColors.ratingStar,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "%.1f".format(rating.value),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }

        is Rating.Null -> {
            Text(
                text = rating.reason.takeIf { it.isNotBlank() }
                    ?: stringResource(R.string.rating_zero),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}