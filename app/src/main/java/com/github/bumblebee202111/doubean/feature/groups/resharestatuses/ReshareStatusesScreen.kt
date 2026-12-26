package com.github.bumblebee202111.doubean.feature.groups.resharestatuses

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.feature.groups.shared.TopicActivityItemUserProfileImage
import com.github.bumblebee202111.doubean.model.group.GroupTopicCommentReshareItem
import com.github.bumblebee202111.doubean.ui.component.BackButton
import com.github.bumblebee202111.doubean.ui.component.DateTimeText
import com.github.bumblebee202111.doubean.ui.component.DoubeanHorizontalDivider
import com.github.bumblebee202111.doubean.ui.component.DoubeanTopAppBar
import com.github.bumblebee202111.doubean.ui.component.FullScreenEmpty
import com.github.bumblebee202111.doubean.ui.component.FullScreenErrorWithRetry
import com.github.bumblebee202111.doubean.ui.component.FullScreenLoadingIndicator
import com.github.bumblebee202111.doubean.ui.component.PagingAppendFooter
import com.github.bumblebee202111.doubean.ui.component.UserNameText
import com.github.bumblebee202111.doubean.ui.util.toUiMessage
import com.github.bumblebee202111.doubean.util.DateTimeStyle
import com.github.bumblebee202111.doubean.util.toRelativeString

@Composable
fun ReshareStatusesScreen(
    onBackClick: () -> Unit,
    onUserClick: (id: String) -> Unit,
    viewModel: ReshareStatusesViewModel,
) {
    val reshareStatusLazyPagingItems =
        viewModel.reshareStatusesPagingData.collectAsLazyPagingItems()
    ReshareStatusesScreen(
        reshareStatusLazyPagingItems = reshareStatusLazyPagingItems,
        onBackClick = onBackClick,
        onUserClick = onUserClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReshareStatusesScreen(
    reshareStatusLazyPagingItems: LazyPagingItems<GroupTopicCommentReshareItem>,
    onBackClick: () -> Unit,
    onUserClick: (id: String) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val layoutDirection = LocalLayoutDirection.current

    Scaffold(
        topBar = {
            DoubeanTopAppBar(
                titleResId = R.string.title_reshare_statuses,
                navigationIcon = {
                    BackButton(onClick = onBackClick)
                },
                scrollBehavior = scrollBehavior,
            )
        },
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection)
    ) { innerPadding ->
        val refreshState = reshareStatusLazyPagingItems.loadState.refresh
        val isRefreshing =
            refreshState is LoadState.Loading && reshareStatusLazyPagingItems.itemCount > 0
        val bottomPadding = innerPadding.calculateBottomPadding()
        val statePadding = PaddingValues(bottom = bottomPadding)

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { reshareStatusLazyPagingItems.refresh() },
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    start = innerPadding.calculateStartPadding(layoutDirection),
                    end = innerPadding.calculateEndPadding(layoutDirection),
                )
        ) {
            when {
                refreshState is LoadState.Loading && reshareStatusLazyPagingItems.itemCount == 0 -> {
                    FullScreenLoadingIndicator(contentPadding = statePadding)
                }

                refreshState is LoadState.Error && reshareStatusLazyPagingItems.itemCount == 0 -> {
                    FullScreenErrorWithRetry(
                        message = refreshState.toUiMessage().getString(),
                        onRetryClick = { reshareStatusLazyPagingItems.retry() },
                        contentPadding = statePadding,
                    )
                }

                refreshState is LoadState.NotLoading && reshareStatusLazyPagingItems.itemCount == 0 -> {
                    FullScreenEmpty(
                        message = stringResource(R.string.empty_reshare_list),
                        contentPadding = statePadding,
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = bottomPadding),
                    ) {
                        items(
                            count = reshareStatusLazyPagingItems.itemCount,
                            key = reshareStatusLazyPagingItems.itemKey { it.id },
                            contentType = reshareStatusLazyPagingItems.itemContentType { "reshareStatus" },
                        ) { index ->
                            val reshareStatus = reshareStatusLazyPagingItems[index] ?: return@items

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = 16.dp,
                                        vertical = 12.dp,
                                    ),
                            ) {
                                TopicActivityItemUserProfileImage(
                                    url = reshareStatus.author.avatar,
                                    onClick = { onUserClick(reshareStatus.author.id) },
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        UserNameText(
                                            name = reshareStatus.author.name,
                                            modifier = Modifier
                                                .weight(1f, fill = false)
                                                .clickable { onUserClick(reshareStatus.author.id) },
                                        )
                                        Text(
                                            text = stringResource(R.string.middle_dot),
                                            modifier = Modifier.padding(horizontal = 4.dp),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        DateTimeText(
                                            text = reshareStatus.createTime.toRelativeString(
                                                style = DateTimeStyle.INTERMEDIATE
                                            ),
                                        )
                                    }
                                    if (reshareStatus.text.isNotBlank()) {
                                        Text(
                                            text = reshareStatus.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                    }
                                }
                            }

                            if (index < reshareStatusLazyPagingItems.itemCount - 1) {
                                DoubeanHorizontalDivider()
                            }
                        }

                        item(key = "append_state") {
                            PagingAppendFooter(
                                loadState = reshareStatusLazyPagingItems.loadState.append,
                                onRetryClick = { reshareStatusLazyPagingItems.retry() },
                            )
                        }
                    }
                }
            }
        }
    }
}