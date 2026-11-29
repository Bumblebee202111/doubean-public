package com.github.bumblebee202111.doubean.feature.subjects.common

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.bumblebee202111.doubean.model.subject.SubjectReviewList
import com.github.bumblebee202111.doubean.model.subject.SubjectType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectScaffold(
    reviewsSheetContent: @Composable ColumnScope.() -> Unit,
    topBar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit,
) {
    val bottomSheetState = rememberBottomSheetState(
        initialValue = SheetValue.PartiallyExpanded,
        enabledValues = setOf(SheetValue.PartiallyExpanded, SheetValue.Expanded),
    )
    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = bottomSheetState,
    )
    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        modifier = modifier,
        sheetContent = reviewsSheetContent,
        sheetPeekHeight = 128.dp,
        topBar = topBar,
        content = content
    )
}

@Composable
fun SubjectReviewsSheetContent(
    subjectType: SubjectType,
    reviews: SubjectReviewList,
    onReviewClick: (reviewId: String) -> Unit,
    onUserClick: (userId: String) -> Unit,
) {
    SubjectInfoReviewsModuleItemContent(
        subjectType = subjectType,
        reviews = reviews,
        onReviewClick = onReviewClick,
        onUserClick = onUserClick
    )
}