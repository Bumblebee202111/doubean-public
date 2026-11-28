package com.github.bumblebee202111.doubean.feature.subjects.interests

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.feature.subjects.common.MySubjectItem
import com.github.bumblebee202111.doubean.feature.subjects.common.MySubjectItemMore
import com.github.bumblebee202111.doubean.model.subject.Subject
import com.github.bumblebee202111.doubean.model.subject.SubjectInterestStatus
import com.github.bumblebee202111.doubean.model.subject.SubjectType
import com.github.bumblebee202111.doubean.model.subject.SubjectWithInterest
import com.github.bumblebee202111.doubean.ui.common.subject.SubjectItemImage
import com.github.bumblebee202111.doubean.ui.component.BackButton
import com.github.bumblebee202111.doubean.ui.component.DoubeanTopAppBar
import com.github.bumblebee202111.doubean.ui.component.FullScreenErrorWithRetry
import com.github.bumblebee202111.doubean.ui.component.FullScreenLoadingIndicator
import kotlinx.coroutines.launch

@Composable
fun InterestsScreen(
    onBackClick: () -> Unit,
    onSubjectClick: (id: String, type: SubjectType) -> Unit,
    viewModel: InterestsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.interestsUiState.collectAsStateWithLifecycle()
    val moreInterestPagingItems = viewModel.moreInterestsPagingData.collectAsLazyPagingItems()
    InterestsScreen(
        uiState = uiState,
        moreInterestPagingItems = moreInterestPagingItems,
        onBackClick = onBackClick,
        onSubjectClick = onSubjectClick,
        onUpdateInterestStatus = viewModel::onUpdateInterestStatus,
        onRetryClick = viewModel::retry
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterestsScreen(
    uiState: InterestsUiState,
    moreInterestPagingItems: LazyPagingItems<SubjectWithInterest<Subject>>,
    onBackClick: () -> Unit,
    onSubjectClick: (id: String, type: SubjectType) -> Unit,
    onUpdateInterestStatus: (subject: SubjectWithInterest<*>, newStatus: SubjectInterestStatus, rating: Int?) -> Unit,
    onRetryClick: () -> Unit,
) {

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            DoubeanTopAppBar(
                titleText = stringResource(
                    id = R.string.title_my_subject,
                    (uiState as? InterestsUiState.Success)?.title ?: "",
                ),
                navigationIcon = {
                    BackButton(onClick = onBackClick)
                },
                scrollBehavior = scrollBehavior,
            )
        }
    ) { innerPadding ->
        when (uiState) {
            is InterestsUiState.Success -> {

                val lazyListState = rememberLazyListState()
                val coroutineScope = rememberCoroutineScope()
                val onSubjectClickAction: (SubjectWithInterest<*>) -> Unit = {
                    if (it.subject.type != SubjectType.UNSUPPORTED) {
                        onSubjectClick(it.subject.id, it.subject.type)
                    }
                }
                val onMoreClick: () -> Unit = {
                    coroutineScope.launch {
                        lazyListState.animateScrollToItem(uiState.statusesAndInterests.size)
                    }
                }
                LazyColumn(
                    modifier = Modifier.padding(bottom = 8.dp),
                    state = lazyListState,
                    contentPadding = innerPadding
                ) {
                    items(
                        items = uiState.statusesAndInterests,
                        key = { it.first.titleEng }) { interest ->
                        InterestsSectionTitleText(
                            text = "${interest.first.title}（${interest.first.count}）"
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items(items = interest.second, key = { it.subject.id }) {
                                MySubjectItem(
                                    subject = it,
                                    isLoggedIn = uiState.isLoggedIn,
                                    onClick = { onSubjectClickAction(it) },
                                    onUpdateStatus = onUpdateInterestStatus
                                )
                            }
                            val moreSubjectCount = interest.first.count - interest.second.size
                            if (moreSubjectCount > 0) {
                                item {
                                    MySubjectItemMore(
                                        moreCount = moreSubjectCount,
                                        onClick = onMoreClick
                                    )
                                }
                            }

                        }
                        if (interest != uiState.statusesAndInterests.last()) {
                            Spacer(modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.size(12.dp))
                    }

                    if (uiState.hasMore) {
                        
                        item {
                            InterestsSectionTitleText(stringResource(R.string.more))
                        }
                        items(
                            count = moreInterestPagingItems.itemCount,
                            key = moreInterestPagingItems.itemKey { it.id }) { index ->
                            moreInterestPagingItems[index]?.let {
                                SubjectArchiveItem(
                                    subject = it,
                                    onClick = { onSubjectClickAction(it) })
                            }
                        }
                    }


                }
            }


            is InterestsUiState.Error -> {
                FullScreenErrorWithRetry(
                    message = stringResource(R.string.error_loading_failed),
                    onRetryClick = onRetryClick,
                    contentPadding = PaddingValues()
                )
            }

            InterestsUiState.Loading -> {
                FullScreenLoadingIndicator(contentPadding = PaddingValues())
            }
        }
    }
}


@Composable
private fun InterestsSectionTitleText(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(horizontal = 16.dp),
        style = MaterialTheme.typography.titleMedium
    )
}

@Composable
private fun SubjectArchiveItem(subject: SubjectWithInterest<*>, onClick: () -> Unit) {
    Row(
        Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable(onClick = onClick)
    ) {
        SubjectItemImage(
            url = subject.subject.imageUrl,
            isSquare = subject.type == SubjectType.MUSIC
        )
        Spacer(Modifier.width(16.dp))
        Column {
            
            Text(
                text = stringResource(
                    subject.type.statusActionTextResIds.getValue(subject.interest.status)
                ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            
            Text(
                text = subject.subject.title,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}