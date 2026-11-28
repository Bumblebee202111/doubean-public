package com.github.bumblebee202111.doubean.ui.common.subject

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.github.bumblebee202111.doubean.model.subject.SubjectInterest
import com.github.bumblebee202111.doubean.model.subject.SubjectInterestStatus
import com.github.bumblebee202111.doubean.model.subject.SubjectType
import com.github.bumblebee202111.doubean.ui.component.DoubeanTonalButton

@Composable
fun SubjectSimpleInterestButton(
    subjectType: SubjectType,
    interest: SubjectInterest,
    modifier: Modifier = Modifier,
    onMarkClick: () -> Unit,
) {
    when (val status = interest.status) {
        SubjectInterestStatus.MARK_STATUS_UNMARK -> {
            DoubeanTonalButton(onClick = onMarkClick, modifier = modifier) {
                SubjectSingleInterestButtonContent(
                    iconVector = SubjectStatusActionIconsMap.getValue(
                        SubjectInterestStatus.MARK_STATUS_MARK
                    ).asVector(),
                    textResId = subjectType.statusActionTextResIds[SubjectInterestStatus.MARK_STATUS_MARK]
                )
            }
        }

        else -> {
            DoubeanTonalButton(onClick = { }, modifier = modifier, enabled = false) {
                SubjectSingleInterestButtonContent(
                    iconVector = SubjectCurrentStatusIconVector,
                    textResId = subjectType.statusTextResIds.getValue(status)
                )
            }
        }
    }
}

@Composable
fun SubjectSingleInterestButtonContent(iconVector: ImageVector, textResId: Int?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = iconVector,
            contentDescription = null
        )
        if (textResId != null) {
            Text(
                text = stringResource(id = textResId),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}