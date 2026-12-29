package com.github.bumblebee202111.doubean.ui.common.subject

import androidx.annotation.DrawableRes
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.model.subject.SubjectInterestStatus

val SubjectStatusActionIconResMap: Map<SubjectInterestStatus, Int> =
    mapOf(
        SubjectInterestStatus.MARK_STATUS_MARK to R.drawable.ic_add,
        SubjectInterestStatus.MARK_STATUS_DOING to R.drawable.ic_progress_activity,
        SubjectInterestStatus.MARK_STATUS_DONE to R.drawable.ic_check,
        SubjectInterestStatus.MARK_STATUS_UNMARK to R.drawable.ic_remove,
    )

@DrawableRes
val SubjectCurrentStatusIconRes: Int = R.drawable.ic_check_circle