package com.github.bumblebee202111.doubean.feature.subjects.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.bumblebee202111.doubean.model.subject.MarkableSubject
import com.github.bumblebee202111.doubean.model.subject.Rating
import com.github.bumblebee202111.doubean.model.subject.SubjectInterestStatus
import com.github.bumblebee202111.doubean.ui.common.subject.SubjectCurrentStatusIconVector
import com.github.bumblebee202111.doubean.ui.common.subject.SubjectSingleInterestButtonContent
import com.github.bumblebee202111.doubean.ui.common.subject.SubjectStatusActionIconsMap
import com.github.bumblebee202111.doubean.ui.component.DoubeanTextButton
import kotlin.math.roundToInt

private val ConnectedOuterCorner = 8.dp
private val ConnectedInnerCorner = 3.dp

@Composable
fun SubjectInterestButtons(
    subject: MarkableSubject,
    onUpdateStatus: (newStatus: SubjectInterestStatus, rating: Int?) -> Unit,
) {
    var pendingStatus by remember { mutableStateOf<SubjectInterestStatus?>(null) }

    if (pendingStatus != null) {
        val currentRating = subject.interest?.rating?.let {
            if (it is Rating.NonNull) (it.value / it.max * 5).roundToInt() else 0
        } ?: 0

        SubjectRatingDialog(
            initialRating = currentRating,
            onDismissRequest = { pendingStatus = null },
            onConfirm = { rating ->
                onUpdateStatus(pendingStatus!!, rating)
                pendingStatus = null
            }
        )
    }

    val interestStatuses = remember(subject.type) {
        subject.type.statuses.filter { it != SubjectInterestStatus.MARK_STATUS_UNMARK }
    }
    val pressedShape = MaterialTheme.shapes.extraSmall
    val checkedShape = MaterialTheme.shapes.small

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        ) {
            interestStatuses.forEachIndexed { index, status ->
                val isSelected = status == subject.interest?.status
                val shapes = when {
                    interestStatuses.size == 1 -> ButtonGroupDefaults.connectedLeadingButtonShapes(
                        shape = checkedShape,
                        pressedShape = pressedShape,
                        checkedShape = checkedShape,
                    )

                    index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes(
                        shape = RoundedCornerShape(
                            topStart = ConnectedOuterCorner,
                            bottomStart = ConnectedOuterCorner,
                            topEnd = ConnectedInnerCorner,
                            bottomEnd = ConnectedInnerCorner,
                        ),
                        pressedShape = pressedShape,
                        checkedShape = checkedShape,
                    )

                    index == interestStatuses.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes(
                        shape = RoundedCornerShape(
                            topStart = ConnectedInnerCorner,
                            bottomStart = ConnectedInnerCorner,
                            topEnd = ConnectedOuterCorner,
                            bottomEnd = ConnectedOuterCorner,
                        ),
                        pressedShape = pressedShape,
                        checkedShape = checkedShape,
                    )

                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes(
                        shape = RoundedCornerShape(ConnectedInnerCorner),
                        pressedShape = pressedShape,
                        checkedShape = checkedShape,
                    )
                }

                FilledTonalToggleButton(
                    checked = isSelected,
                    onCheckedChange = {
                        if (status in setOf(
                                SubjectInterestStatus.MARK_STATUS_DOING,
                                SubjectInterestStatus.MARK_STATUS_DONE
                            )
                        ) {
                            pendingStatus = status
                        } else if (!isSelected) {
                            onUpdateStatus(status, null)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shapes = shapes,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    val icon =
                        if (isSelected) SubjectCurrentStatusIconVector
                        else SubjectStatusActionIconsMap.getValue(status).asVector()
                    val textResId = if (isSelected) {
                        subject.type.statusTextResIds.getValue(status)
                    } else {
                        subject.type.statusActionTextResIds.getValue(status)
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(ToggleButtonDefaults.IconSpacing))
                    Text(
                        text = stringResource(id = textResId),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        if (subject.interest != null && subject.interest?.status != SubjectInterestStatus.MARK_STATUS_UNMARK) {
            SubjectInterestUnmarkButton(subject = subject, onUpdateStatus = onUpdateStatus)
        }
    }
}

@Composable
fun SubjectInterestUnmarkButton(
    subject: MarkableSubject,
    onUpdateStatus: (newStatus: SubjectInterestStatus, rating: Int?) -> Unit,
) {
    DoubeanTextButton(onClick = {
        onUpdateStatus(SubjectInterestStatus.MARK_STATUS_UNMARK, null)
    }) {
        SubjectSingleInterestButtonContent(
            iconVector = SubjectStatusActionIconsMap.getValue(SubjectInterestStatus.MARK_STATUS_UNMARK)
                .asVector(),
            textResId = subject.type.statusActionTextResIds.getValue(SubjectInterestStatus.MARK_STATUS_UNMARK)
        )
    }
}