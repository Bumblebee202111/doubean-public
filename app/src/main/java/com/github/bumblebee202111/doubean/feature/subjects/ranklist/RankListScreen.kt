package com.github.bumblebee202111.doubean.feature.subjects.ranklist

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.feature.subjects.common.rankList
import com.github.bumblebee202111.doubean.model.subject.Subject
import com.github.bumblebee202111.doubean.model.subject.SubjectType
import com.github.bumblebee202111.doubean.model.subject.SubjectWithRankAndInterest
import com.github.bumblebee202111.doubean.ui.component.BackButton
import com.github.bumblebee202111.doubean.ui.component.DoubeanTopAppBar
import com.github.bumblebee202111.doubean.ui.component.FullScreenErrorWithRetry
import com.github.bumblebee202111.doubean.ui.component.FullScreenLoadingIndicator

@Composable
fun RankListScreen(
    onBackClick: () -> Unit,
    onSubjectClick: (id: String, type: SubjectType) -> Unit,
    viewModel: RankListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.rankListUiState.collectAsStateWithLifecycle()
    val items = viewModel.itemsPagingData.collectAsLazyPagingItems()
    RankListScreen(
        uiState = uiState,
        items = items,
        onMarkSubject = viewModel::onMarkSubject,
        onBackClick = onBackClick,
        onSubjectClick = onSubjectClick,
        onRetryClick = viewModel::retry
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankListScreen(
    uiState: RankListUiState,
    items: LazyPagingItems<SubjectWithRankAndInterest<out Subject>>,
    onMarkSubject: (subject: SubjectWithRankAndInterest<*>) -> Unit,
    onBackClick: () -> Unit,
    onSubjectClick: (id: String, type: SubjectType) -> Unit,
    onRetryClick: () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            RankListTopBar(
                onBackClick = onBackClick,
                scrollBehavior = scrollBehavior,
            )
        }
    ) { innerPadding ->
        when (uiState) {
            is RankListUiState.Error -> {
                FullScreenErrorWithRetry(
                    message = uiState.message.getString(),
                    onRetryClick = onRetryClick,
                    contentPadding = innerPadding
                )
            }

            RankListUiState.Loading -> {
                FullScreenLoadingIndicator(contentPadding = innerPadding)
            }

            is RankListUiState.Success -> {
                LazyColumn(Modifier.fillMaxWidth(), contentPadding = innerPadding) {
                    with(uiState) {
                        rankList(
                            subjectCollection = rankList,
                            subjectCollectionItems = items,
                            isLoggedIn = isLoggedIn,
                            onSubjectClick = onSubjectClick,
                            onMarkClick = onMarkSubject
                        )
                    }

                }
            }
        }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RankListTopBar(
    onBackClick: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    DoubeanTopAppBar(
        titleResId = R.string.title_subject_rank_list,
        navigationIcon = {
            BackButton(onClick = onBackClick)
        },
        scrollBehavior = scrollBehavior,
    )
}