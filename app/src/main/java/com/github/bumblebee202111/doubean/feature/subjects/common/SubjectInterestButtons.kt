package com.github.bumblebee202111.doubean.feature.subjects.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.bumblebee202111.doubean.model.subject.MarkableSubject
import com.github.bumblebee202111.doubean.model.subject.Rating
import com.github.bumblebee202111.doubean.model.subject.SubjectInterestStatus
import com.github.bumblebee202111.doubean.ui.common.subject.SubjectCurrentStatusIconRes
import com.github.bumblebee202111.doubean.ui.common.subject.SubjectSingleInterestButtonContent
import com.github.bumblebee202111.doubean.ui.common.subject.SubjectStatusActionIconResMap
import com.github.bumblebee202111.doubean.ui.component.DoubeanTextButton
import com.github.bumblebee202111.doubean.ui.component.doubeanConnectedToggleButtonShapes
import kotlin.math.roundToInt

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

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        ) {
            interestStatuses.forEachIndexed { index, status ->
                val isSelected = status == subject.interest?.status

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
                    shapes = doubeanConnectedToggleButtonShapes(
                        index = index,
                        count = interestStatuses.size,
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    val iconResId =
                        if (isSelected) SubjectCurrentStatusIconRes
                        else SubjectStatusActionIconResMap.getValue(status)
                    val textResId = if (isSelected) {
                        subject.type.statusTextResIds.getValue(status)
                    } else {
                        subject.type.statusActionTextResIds.getValue(status)
                    }
                    Icon(
                        painter = painterResource(iconResId),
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
            iconResId = SubjectStatusActionIconResMap.getValue(SubjectInterestStatus.MARK_STATUS_UNMARK),
            textResId = subject.type.statusActionTextResIds.getValue(SubjectInterestStatus.MARK_STATUS_UNMARK)
        )
    }
}