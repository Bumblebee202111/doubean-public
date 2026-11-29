package com.github.bumblebee202111.doubean.feature.groups.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.feature.groups.shared.dayRankingItems
import com.github.bumblebee202111.doubean.model.group.GroupItemWithIntroInfo
import com.github.bumblebee202111.doubean.model.search.SearchHistory
import com.github.bumblebee202111.doubean.ui.common.group.SearchResultGroupItem
import com.github.bumblebee202111.doubean.ui.common.search.searchHistory
import com.github.bumblebee202111.doubean.ui.component.DoubeanAppBarWithSearch
import com.github.bumblebee202111.doubean.ui.component.FullScreenEmpty
import com.github.bumblebee202111.doubean.ui.component.FullScreenErrorWithRetry
import com.github.bumblebee202111.doubean.ui.component.FullScreenLoadingIndicator
import com.github.bumblebee202111.doubean.ui.component.PagingAppendFooter
import com.github.bumblebee202111.doubean.ui.component.SectionErrorWithRetry
import com.github.bumblebee202111.doubean.ui.component.SectionLoadingIndicator
import com.github.bumblebee202111.doubean.ui.util.toUiMessage

@Composable
fun GroupsSearchScreen(
    onGroupClick: (String) -> Unit,
    onBackClick: () -> Unit,
    viewModel: GroupsSearchViewModel = hiltViewModel(),
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val history by viewModel.searchHistory.collectAsStateWithLifecycle()
    val groupPagingItems = viewModel.results.collectAsLazyPagingItems()
    val dayRankingUiState by viewModel.dayRankingUiState.collectAsStateWithLifecycle()
    GroupsSearchScreen(
        query = query,
        history = history,
        groupPagingItems = groupPagingItems,
        dayRankingUiState = dayRankingUiState,
        onQueryChange = viewModel::onQueryChange,
        onSearchTriggered = viewModel::onSearchTriggered,
        onDeleteHistoryItem = viewModel::onDeleteHistoryItem,
        onClearHistory = viewModel::onClearHistory,
        onGroupClick = onGroupClick,
        onBackClick = onBackClick,
        onRetryDayRanking = viewModel::retryDayRanking,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupsSearchScreen(
    query: String,
    history: List<SearchHistory>,
    groupPagingItems: LazyPagingItems<GroupItemWithIntroInfo>,
    dayRankingUiState: DayRankingUiState,
    onQueryChange: (String) -> Unit,
    onSearchTriggered: (String) -> Unit,
    onDeleteHistoryItem: (String) -> Unit,
    onClearHistory: () -> Unit,
    onGroupClick: (String) -> Unit,
    onBackClick: () -> Unit,
    onRetryDayRanking: () -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    val onSearchAndHideKeyboard = { searchInput: String ->
        keyboardController?.hide()
        onSearchTriggered(searchInput)
    }

    Scaffold(
        topBar = {
            DoubeanAppBarWithSearch(
                query = query,
                onQueryChange = onQueryChange,
                onSearch = onSearchAndHideKeyboard,
                onBackClick = onBackClick,
                placeholderText = stringResource(R.string.search_groups_hint)
            )
        }) { innerPadding ->
        when {
            query.isBlank() -> {
                LazyColumn(
                    modifier = Modifier.padding(top = innerPadding.calculateTopPadding()),
                    contentPadding = PaddingValues(
                        bottom = innerPadding.calculateBottomPadding() + 12.dp,
                        start = innerPadding.calculateStartPadding(LayoutDirection.Ltr),
                        end = innerPadding.calculateEndPadding(LayoutDirection.Ltr)
                    )
                ) {
                    searchHistory(
                        history = history,
                        onHistoryClick = onSearchAndHideKeyboard,
                        onDeleteClick = onDeleteHistoryItem,
                        onClearAllClick = onClearHistory
                    )
                    item {
                        Text(
                            text = stringResource(R.string.title_day_ranking),
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                            style = MaterialTheme.typography.titleMediumEmphasized
                        )
                    }

                    when (dayRankingUiState) {
                        is DayRankingUiState.Loading -> {
                            item {
                                SectionLoadingIndicator(height = 120.dp)
                            }
                        }

                        is DayRankingUiState.Error -> {
                            item {
                                SectionErrorWithRetry(
                                    message = dayRankingUiState.errorMessage.getString(),
                                    onRetryClick = onRetryDayRanking
                                )
                            }
                        }

                        is DayRankingUiState.Success -> {
                            dayRankingItems(dayRankingUiState.items, onGroupClick)
                        }
                    }
                }
            }

            else -> {
                when (val refreshState = groupPagingItems.loadState.refresh) {
                    is LoadState.Loading -> {
                        FullScreenLoadingIndicator(contentPadding = innerPadding)
                    }

                    is LoadState.Error -> {
                        val errorMessage = refreshState.toUiMessage()
                        FullScreenErrorWithRetry(
                            message = errorMessage.getString(),
                            onRetryClick = { groupPagingItems.retry() },
                            contentPadding = innerPadding
                        )
                    }

                    else -> {
                        if (groupPagingItems.itemCount == 0) {
                            FullScreenEmpty(
                                message = stringResource(R.string.empty_search_result),
                                contentPadding = innerPadding
                            )
                        } else {
                            GroupList(
                                modifier = Modifier.padding(top = innerPadding.calculateTopPadding()),
                                groupPagingItems = groupPagingItems,
                                contentPadding = PaddingValues(
                                    bottom = innerPadding.calculateBottomPadding() + 12.dp
                                ),
                                onGroupClick = onGroupClick
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GroupList(
    modifier: Modifier,
    groupPagingItems: LazyPagingItems<GroupItemWithIntroInfo>,
    onGroupClick: (String) -> Unit,
    contentPadding: PaddingValues,
) {
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(400.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = {
            items(
                count = groupPagingItems.itemCount,
                key = groupPagingItems.itemKey { it.id },
                contentType = groupPagingItems.itemContentType { "groupPagingItem" }) { index ->
                val group = groupPagingItems[index]
                SearchResultGroupItem(group = group, onClick = {
                    group?.let { onGroupClick(it.id) }
                })
            }

            item(
                key = "append_state",
                span = StaggeredGridItemSpan.FullLine,
            ) {
                PagingAppendFooter(
                    loadState = groupPagingItems.loadState.append,
                    onRetryClick = { groupPagingItems.retry() },
                )
            }
        },
    )
}