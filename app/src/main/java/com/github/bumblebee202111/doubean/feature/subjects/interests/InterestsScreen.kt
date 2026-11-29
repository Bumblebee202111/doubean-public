package com.github.bumblebee202111.doubean.feature.subjects.interests

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import coil3.compose.AsyncImage
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.feature.subjects.common.MySubjectActionsBottomSheet
import com.github.bumblebee202111.doubean.feature.subjects.common.MySubjectGridRatingMode
import com.github.bumblebee202111.doubean.feature.subjects.common.MySubjectItem
import com.github.bumblebee202111.doubean.model.subject.Rating
import com.github.bumblebee202111.doubean.model.subject.Subject
import com.github.bumblebee202111.doubean.model.subject.SubjectInterestStatus
import com.github.bumblebee202111.doubean.model.subject.SubjectType
import com.github.bumblebee202111.doubean.model.subject.SubjectWithInterest
import com.github.bumblebee202111.doubean.ui.common.subject.SubjectRatingBar
import com.github.bumblebee202111.doubean.ui.common.subject.SubjectRatingBarSize
import com.github.bumblebee202111.doubean.ui.component.BackButton
import com.github.bumblebee202111.doubean.ui.component.DateTimeText
import com.github.bumblebee202111.doubean.ui.component.DoubeanHorizontalDivider
import com.github.bumblebee202111.doubean.ui.component.DoubeanRatingBar
import com.github.bumblebee202111.doubean.ui.component.DoubeanRatingBarSize
import com.github.bumblebee202111.doubean.ui.component.DoubeanTopAppBar
import com.github.bumblebee202111.doubean.ui.component.ExpandCollapseText
import com.github.bumblebee202111.doubean.ui.component.FullScreenEmpty
import com.github.bumblebee202111.doubean.ui.component.FullScreenErrorWithRetry
import com.github.bumblebee202111.doubean.ui.component.FullScreenLoadingIndicator
import com.github.bumblebee202111.doubean.ui.component.PagingAppendFooter
import com.github.bumblebee202111.doubean.ui.util.toUiMessage
import com.github.bumblebee202111.doubean.util.OpenInUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter

private val ARCHIVE_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd")

@Composable
fun InterestsScreen(
    onBackClick: () -> Unit,
    onSubjectClick: (id: String, type: SubjectType) -> Unit,
    viewModel: InterestsViewModel = hiltViewModel(),
) {
    val isOwnProfile by viewModel.isOwnProfile.collectAsStateWithLifecycle()
    val statusCounts by viewModel.statusCounts.collectAsStateWithLifecycle()

    InterestsScreen(
        subjectType = viewModel.subjectType,
        statuses = viewModel.statuses,
        isOwnProfile = isOwnProfile,
        statusCounts = statusCounts,
        pagingFlows = viewModel.pagingFlows,
        onBackClick = onBackClick,
        onSubjectClick = onSubjectClick,
        onUpdateInterestStatus = viewModel::onUpdateInterestStatus,
        onRefreshCounts = viewModel::refreshStatusCounts,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterestsScreen(
    subjectType: SubjectType,
    statuses: List<SubjectInterestStatus>,
    isOwnProfile: Boolean,
    statusCounts: Map<SubjectInterestStatus, Int>,
    pagingFlows: Map<SubjectInterestStatus, Flow<PagingData<SubjectWithInterest<Subject>>>>,
    onBackClick: () -> Unit,
    onSubjectClick: (id: String, type: SubjectType) -> Unit,
    onUpdateInterestStatus: (subject: SubjectWithInterest<*>, newStatus: SubjectInterestStatus, rating: Int?) -> Unit,
    onRefreshCounts: () -> Unit,
) {
    val context = LocalContext.current
    val layoutDirection = LocalLayoutDirection.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState { statuses.size }

    var isGridView by rememberSaveable { mutableStateOf(false) }
    var editingSubject by remember { mutableStateOf<SubjectWithInterest<Subject>?>(null) }

    editingSubject?.let { target ->
        if (isOwnProfile) {
            MySubjectActionsBottomSheet(
                subject = target,
                onUpdateStatus = { newStatus, rating ->
                    onUpdateInterestStatus(target, newStatus, rating)
                },
                onDismissRequest = { editingSubject = null }
            )
        }
    }

    val categoryTitle = stringResource(id = subjectType.archiveCategoryTitleResId())
    val topBarTitle = if (isOwnProfile) {
        stringResource(id = R.string.title_my_subject, categoryTitle)
    } else {
        categoryTitle
    }

    val openSubject: (SubjectWithInterest<Subject>) -> Unit = remember(context, onSubjectClick) {
        { item: SubjectWithInterest<Subject> ->
            if (item.subject.type == SubjectType.UNSUPPORTED) {
                OpenInUtils.openInDouban(context, item.subject.uri)
            } else {
                onSubjectClick(item.subject.id, item.subject.type)
            }
        }
    }

    Scaffold(
        topBar = {
            DoubeanTopAppBar(
                titleText = topBarTitle,
                navigationIcon = {
                    BackButton(onClick = onBackClick)
                },
                actions = {
                    IconButton(onClick = { isGridView = !isGridView }) {
                        Icon(
                            imageVector = if (isGridView) Icons.Outlined.ViewAgenda else Icons.Outlined.GridView,
                            contentDescription = stringResource(
                                if (isGridView) R.string.view_as_list else R.string.view_as_grid
                            )
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = innerPadding.calculateStartPadding(layoutDirection),
                    top = innerPadding.calculateTopPadding(),
                    end = innerPadding.calculateEndPadding(layoutDirection),
                )
        ) {
            PrimaryTabRow(selectedTabIndex = pagerState.currentPage) {
                statuses.forEachIndexed { index, status ->
                    val statusLabel =
                        stringResource(id = subjectType.archiveStatusLabelResId(status))
                    val count = statusCounts[status]
                    val title = if (count != null) "$statusLabel $count" else statusLabel
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        text = {
                            Text(
                                text = title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    )
                }
            }

            val bottomInsetPadding = innerPadding.calculateBottomPadding()
            HorizontalPager(
                state = pagerState,
                key = { statuses[it].name },
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                val status = statuses[page]
                val pagingItems = pagingFlows.getValue(status).collectAsLazyPagingItems()
                val gridRatingMode = if (status == SubjectInterestStatus.MARK_STATUS_MARK) {
                    MySubjectGridRatingMode.PUBLIC
                } else {
                    MySubjectGridRatingMode.PERSONAL
                }
                InterestsTabPage(
                    pagingItems = pagingItems,
                    isGridView = isGridView,
                    gridRatingMode = gridRatingMode,
                    canEdit = isOwnProfile,
                    bottomInsetPadding = bottomInsetPadding,
                    onRefresh = {
                        pagingItems.refresh()
                        onRefreshCounts()
                    },
                    onSubjectClick = openSubject,
                    onEditClick = { editingSubject = it },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InterestsTabPage(
    pagingItems: LazyPagingItems<SubjectWithInterest<Subject>>,
    isGridView: Boolean,
    gridRatingMode: MySubjectGridRatingMode,
    canEdit: Boolean,
    bottomInsetPadding: androidx.compose.ui.unit.Dp,
    onRefresh: () -> Unit,
    onSubjectClick: (SubjectWithInterest<Subject>) -> Unit,
    onEditClick: (SubjectWithInterest<Subject>) -> Unit,
) {
    val refreshState = pagingItems.loadState.refresh
    val isRefreshing = refreshState is LoadState.Loading && pagingItems.itemCount > 0
    val statePadding = PaddingValues(bottom = bottomInsetPadding)

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        when {
            refreshState is LoadState.Loading && pagingItems.itemCount == 0 -> {
                FullScreenLoadingIndicator(contentPadding = statePadding)
            }

            refreshState is LoadState.Error && pagingItems.itemCount == 0 -> {
                FullScreenErrorWithRetry(
                    message = refreshState.toUiMessage().getString(),
                    onRetryClick = { pagingItems.retry() },
                    contentPadding = statePadding,
                )
            }

            refreshState is LoadState.NotLoading && pagingItems.itemCount == 0 -> {
                FullScreenEmpty(
                    message = stringResource(R.string.empty_content_title),
                    contentPadding = statePadding,
                )
            }

            isGridView -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 104.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = bottomInsetPadding + 16.dp,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    items(
                        count = pagingItems.itemCount,
                        key = pagingItems.itemKey { "${it.type.name}_${it.id}" },
                    ) { index ->
                        val item = pagingItems[index] ?: return@items
                        MySubjectItem(
                            subject = item,
                            ratingMode = gridRatingMode,
                            onClick = { onSubjectClick(item) },
                            onLongClick = if (canEdit) {
                                { onEditClick(item) }
                            } else {
                                null
                            }
                        )
                    }

                    item(
                        key = "append_state",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        PagingAppendFooter(
                            loadState = pagingItems.loadState.append,
                            onRetryClick = { pagingItems.retry() },
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = bottomInsetPadding + 8.dp),
                ) {
                    items(
                        count = pagingItems.itemCount,
                        key = pagingItems.itemKey { "${it.type.name}_${it.id}" },
                    ) { index ->
                        val item = pagingItems[index] ?: return@items
                        InterestListItem(
                            item = item,
                            canEdit = canEdit,
                            onClick = { onSubjectClick(item) },
                            onEditClick = { onEditClick(item) },
                        )
                        if (index < pagingItems.itemCount - 1) {
                            DoubeanHorizontalDivider()
                        }
                    }

                    item(key = "append_state") {
                        PagingAppendFooter(
                            loadState = pagingItems.loadState.append,
                            onRetryClick = { pagingItems.retry() },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InterestListItem(
    item: SubjectWithInterest<Subject>,
    canEdit: Boolean,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
) {
    val isSquare = item.subject.type == SubjectType.MUSIC
    val personalRating = item.interest.rating as? Rating.NonNull
    val hasPersonalRating =
        personalRating != null && personalRating.value > 0f && personalRating.max > 0
    val comment = item.interest.comment?.takeIf { it.isNotBlank() }
    val createDateText = remember(item.interest.createTime) {
        item.interest.createTime?.format(ARCHIVE_DATE_FORMATTER)
    }
    val showPersonalBlock = hasPersonalRating || comment != null

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                start = 16.dp,
                end = if (canEdit) 4.dp else 16.dp,
                top = 12.dp,
                bottom = 12.dp,
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            val coverModifier = if (isSquare) {
                Modifier.size(56.dp)
            } else {
                Modifier.size(width = 56.dp, height = 78.dp)
            }
            AsyncImage(
                model = item.subject.imageUrl,
                contentDescription = item.subject.title,
                modifier = coverModifier
                    .clip(MaterialTheme.shapes.extraSmall)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentScale = ContentScale.Crop,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = item.subject.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                SubjectRatingBar(
                    rating = item.subject.rating,
                    size = SubjectRatingBarSize.Compact,
                )
                if (item.subject.cardSubtitle.isNotBlank()) {
                    Text(
                        text = item.subject.cardSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (!showPersonalBlock && createDateText != null) {
                    DateTimeText(text = createDateText)
                }
            }
            if (canEdit) {
                IconButton(onClick = onEditClick) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = stringResource(R.string.more),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (showPersonalBlock) {
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = if (canEdit) 12.dp else 0.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (hasPersonalRating || createDateText != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (hasPersonalRating) {
                            DoubeanRatingBar(
                                rating = (personalRating.value / personalRating.max * 5f).coerceIn(
                                    0f,
                                    5f
                                ),
                                size = DoubeanRatingBarSize.Small,
                            )
                        }
                        if (createDateText != null) {
                            DateTimeText(text = createDateText)
                        }
                    }
                }
                if (comment != null) {
                    ExpandCollapseText(
                        text = comment,
                        maxLines = 3,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                    )
                }
            }
        }
    }
}

@StringRes
private fun SubjectType.archiveCategoryTitleResId(): Int = when (this) {
    SubjectType.MOVIE, SubjectType.TV -> R.string.title_movies_and_tvs
    SubjectType.BOOK -> R.string.title_books
    SubjectType.MUSIC -> R.string.title_music
    SubjectType.UNSUPPORTED -> R.string.title_subjects
}

@StringRes
private fun SubjectType.archiveStatusLabelResId(status: SubjectInterestStatus): Int = when (this) {
    SubjectType.MOVIE, SubjectType.TV -> when (status) {
        SubjectInterestStatus.MARK_STATUS_DONE -> R.string.status_action_done_movie
        SubjectInterestStatus.MARK_STATUS_DOING -> R.string.status_action_doing_tv
        SubjectInterestStatus.MARK_STATUS_MARK -> R.string.action_mark_movie
        SubjectInterestStatus.MARK_STATUS_UNMARK -> R.string.status_action_unmark
    }

    SubjectType.BOOK -> when (status) {
        SubjectInterestStatus.MARK_STATUS_DONE -> R.string.status_action_done_book
        SubjectInterestStatus.MARK_STATUS_DOING -> R.string.status_action_doing_book
        SubjectInterestStatus.MARK_STATUS_MARK -> R.string.action_mark_book
        SubjectInterestStatus.MARK_STATUS_UNMARK -> R.string.status_action_unmark
    }

    SubjectType.MUSIC -> when (status) {
        SubjectInterestStatus.MARK_STATUS_DONE -> R.string.status_action_done_music
        SubjectInterestStatus.MARK_STATUS_DOING -> R.string.status_action_doing_music
        SubjectInterestStatus.MARK_STATUS_MARK -> R.string.action_mark_music
        SubjectInterestStatus.MARK_STATUS_UNMARK -> R.string.status_action_unmark
    }

    SubjectType.UNSUPPORTED -> R.string.all
}