package com.github.bumblebee202111.doubean.ui.common.subject

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.github.bumblebee202111.doubean.core.theme.DoubeanTheme
import com.github.bumblebee202111.doubean.feature.subjects.common.SubjectRatingBar
import com.github.bumblebee202111.doubean.feature.subjects.common.SubjectRatingBarSize
import com.github.bumblebee202111.doubean.feature.subjects.common.SubjectTypeLabel
import com.github.bumblebee202111.doubean.model.subject.Book
import com.github.bumblebee202111.doubean.model.subject.Rating
import com.github.bumblebee202111.doubean.model.subject.Subject
import com.github.bumblebee202111.doubean.model.subject.SubjectType

@Composable
fun SubjectItem(
    basicContent: @Composable RowScope.() -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    rankContent: (@Composable () -> Unit)? = null,
    interestButton: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                onClick?.let {
                    Modifier.clickable(onClick = onClick)
                } ?: Modifier
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (rankContent != null) {
            rankContent()
            Spacer(modifier = Modifier.size(8.dp))
        }
        basicContent()
        if (interestButton != null) {
            Spacer(modifier = Modifier.size(4.dp))
            interestButton()
        }
    }
}

@Composable
fun RowScope.SubjectItemBasicContent(subject: Subject, showType: Boolean = false) {
    SubjectItemImage(
        url = subject.imageUrl,
        isSquare = subject.type == SubjectType.MUSIC
    )
    Spacer(modifier = Modifier.size(8.dp))
    SubjectItemColumn(subject = subject, showType = showType)
}


@Composable
fun RowScope.SubjectItemColumn(
    subject: Subject,
    showType: Boolean = false,
) {
    with(subject) {
        SubjectItemColumn(
            title = title,
            rating = rating,
            cardSubtitle = cardSubtitle,
            type = subject.type,
            subtitle = (subject as? Book)?.subtitle,
            showType = showType
        )
    }
}

@Composable
internal fun RowScope.SubjectItemColumn(
    title: String,
    rating: Rating,
    cardSubtitle: String,
    type: SubjectType,
    subtitle: String? = null,
    showType: Boolean = false,
) {
    Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.titleSmall,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
            }
        }
        SubjectRatingBar(rating = rating, size = SubjectRatingBarSize.Compact)
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showType) {
                SubjectTypeLabel(type = type)
                Spacer(modifier = Modifier.size(4.dp))
            }
            Text(
                text = cardSubtitle,
                style = MaterialTheme.typography.bodySmall,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )
        }

    }

}

@Composable
fun SubjectItemImage(
    url: String,
    isSquare: Boolean = false,
) {
    val sizeModifier = if (isSquare) {
        Modifier.size(50.dp)
    } else {
        Modifier.size(width = 50.dp, height = 70.dp)
    }
    AsyncImage(
        model = url,
        contentDescription = null,
        modifier = sizeModifier
            .clip(MaterialTheme.shapes.extraSmall)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentScale = ContentScale.Crop
    )
}

@Composable
fun SubjectItemRank(
    rankValue: Int,
    listSize: Int,
    highlightTopThree: Boolean = false,
) {
    val rankTextLength = listSize.toString().length
    val rankText = rankValue.toString().padStart(rankTextLength)
    val extendedColors = DoubeanTheme.extendedColors
    val rankColor = if (highlightTopThree) {
        when (rankValue) {
            1 -> extendedColors.rankFirst
            2 -> extendedColors.rankSecond
            3 -> extendedColors.rankThird
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        }
    } else {
        Color.Unspecified
    }
    Text(
        text = rankText,
        style = if (highlightTopThree && rankValue in 1..3) {
            MaterialTheme.typography.bodyMediumEmphasized
        } else {
            MaterialTheme.typography.bodyMedium
        },
        color = rankColor,
        fontFamily = FontFamily.Monospace
    )
}