package com.github.bumblebee202111.doubean.feature.doulists.doulist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.feature.doulists.common.douListPostItems
import com.github.bumblebee202111.doubean.feature.doulists.common.getDouListLabel
import com.github.bumblebee202111.doubean.feature.doulists.common.getDouListSubtitle
import com.github.bumblebee202111.doubean.feature.doulists.common.rememberFeedItemClickHandler
import com.github.bumblebee202111.doubean.model.doulist.DouList
import com.github.bumblebee202111.doubean.model.doulist.DouListPostItem
import com.github.bumblebee202111.doubean.model.subject.MarkableSubject
import com.github.bumblebee202111.doubean.model.subject.SubjectType
import com.github.bumblebee202111.doubean.ui.component.BackButton
import com.github.bumblebee202111.doubean.ui.component.DoubeanTextButton
import com.github.bumblebee202111.doubean.ui.component.DoubeanTopAppBar
import com.github.bumblebee202111.doubean.ui.component.FullScreenErrorWithRetry
import com.github.bumblebee202111.doubean.ui.component.FullScreenLoadingIndicator
import com.github.bumblebee202111.doubean.ui.component.MoreButton

@Composable
fun DouListScreen(
    onBackClick: () -> Unit,
    onTopicClick: (String) -> Boolean,
    onSubjectClick: (id: String, type: SubjectType) -> Unit,
    onUserClick: (String) -> Unit,
    onImageClick: (String) -> Unit,
    viewModel: DouListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val showEditDialog by viewModel.showEditDialog.collectAsStateWithLifecycle()
    DouListScreen(
        uiState = uiState,
        isLoggedIn = isLoggedIn,
        showEditDialog = showEditDialog,
        onBackClick = onBackClick,
        onShowEditDialog = viewModel::onShowEditDialog,
        onDismissEditDialog = viewModel::onDismissEditDialog,
        onUpdateTitle = viewModel::updateTitle,
        onTopicClick = onTopicClick,
        onSubjectClick = onSubjectClick,
        onUserClick = onUserClick,
        onImageClick = onImageClick,
        onMarkSubject = viewModel::markSubject,
        onRetryClick = viewModel::fetchDouListDetails
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DouListScreen(
    uiState: DouListUiState,
    isLoggedIn: Boolean,
    showEditDialog: Boolean,
    onBackClick: () -> Unit,
    onShowEditDialog: () -> Unit,
    onDismissEditDialog: () -> Unit,
    onUpdateTitle: (String) -> Unit,
    onTopicClick: (String) -> Boolean,
    onSubjectClick: (id: String, type: SubjectType) -> Unit,
    onUserClick: (String) -> Unit,
    onImageClick: (String) -> Unit,
    onMarkSubject: (MarkableSubject) -> Unit,
    onRetryClick: () -> Unit,
) {

    if (showEditDialog && uiState.douList != null) {
        val douListLabel = getDouListLabel(category = uiState.douList.category)

        EditDouListDialog(
            initialTitle = uiState.douList.title,
            douListLabel = douListLabel,
            onDismiss = onDismissEditDialog,
            onConfirm = onUpdateTitle
        )
    }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val listState = rememberLazyListState()
    val showTopBarTitle by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            DouListTopAppBar(
                douList = uiState.douList,
                showTitle = showTopBarTitle,
                isOwner = uiState.isOwner,
                onBackClick = onBackClick,
                onShowEditDialog = onShowEditDialog,
                scrollBehavior = scrollBehavior,
            )
        }
    ) { innerPadding ->

        when {
            uiState.douList != null -> {
                DouListContent(
                    douList = uiState.douList,
                    items = uiState.items,
                    listState = listState,
                    isLoadingMore = uiState.isLoading,
                    isLoggedIn = isLoggedIn,
                    scaffoldPadding = innerPadding,
                    onTopicClick = onTopicClick,
                    onSubjectClick = onSubjectClick,
                    onUserClick = onUserClick,
                    onImageClick = onImageClick,
                    onMarkSubject = onMarkSubject
                )
            }

            uiState.isLoading -> {
                FullScreenLoadingIndicator(contentPadding = innerPadding)
            }

            uiState.errorMessage != null -> {
                FullScreenErrorWithRetry(
                    message = uiState.errorMessage.getString(),
                    contentPadding = innerPadding,
                    onRetryClick = onRetryClick
                )
            }

            else -> {
                FullScreenErrorWithRetry(
                    message = stringResource(R.string.empty_content_title),
                    contentPadding = innerPadding,
                    onRetryClick = onRetryClick
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DouListTopAppBar(
    douList: DouList?,
    showTitle: Boolean,
    isOwner: Boolean,
    onBackClick: () -> Unit,
    onShowEditDialog: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    DoubeanTopAppBar(
        title = {
            AnimatedVisibility(
                visible = showTitle && douList != null,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                douList?.let {
                    Column {
                        Text(
                            text = it.title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = getDouListSubtitle(
                                itemCount = it.itemCount,
                                category = it.category,
                                followersCount = it.followersCount
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        },
        navigationIcon = {
            BackButton(onClick = onBackClick)
        },
        actions = {
            
            
            
            if (isOwner) {
                MoreButton(onClick = { menuExpanded = true })
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.edit)) },
                        onClick = {
                            menuExpanded = false
                            onShowEditDialog()
                        }
                    )
                }
            }
        },
        scrollBehavior = scrollBehavior,
    )
}

@Composable
fun DouListContent(
    douList: DouList?,
    items: List<DouListPostItem>,
    listState: LazyListState,
    isLoadingMore: Boolean,
    scaffoldPadding: PaddingValues,
    isLoggedIn: Boolean,
    onTopicClick: (String) -> Boolean,
    onSubjectClick: (id: String, type: SubjectType) -> Unit,
    onUserClick: (String) -> Unit,
    onImageClick: (String) -> Unit,
    onMarkSubject: (MarkableSubject) -> Unit,
) {
    val onItemClick = rememberFeedItemClickHandler(
        onOpenDeepLinkUrl = onTopicClick,
        onSubjectClick = onSubjectClick
    )

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = scaffoldPadding,
    ) {
        douList?.let {
            item {
                DouListHeader(douList = it, onUserClick = onUserClick)
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        douListPostItems(
            items = items,
            isLoggedIn = isLoggedIn,
            isLoadingMore = isLoadingMore,
            onItemClick = onItemClick,
            onUserClick = onUserClick,
            onImageClick = onImageClick,
            onMarkSubject = onMarkSubject
        )
    }
}

@Composable
private fun EditDouListDialog(
    initialTitle: String,
    douListLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (newTitle: String) -> Unit,
) {
    var title by remember { mutableStateOf(initialTitle) }

    val titleError = remember(title) {
        when {
            title.isBlank() -> R.string.doulist_name_cannot_empty
            title.length > 60 -> R.string.doulist_name_cannot_more
            else -> null 
        }
    }
    val isError = titleError != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.activity_edit_doulist_title, douListLabel)) },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text(stringResource(R.string.doulist_name_hint)) },
                singleLine = true,
                isError = isError,
                supportingText = {
                    if (isError) {
                        val errorMessage = if (titleError == R.string.doulist_name_cannot_more) {
                            stringResource(titleError, douListLabel, 60)
                        } else {
                            stringResource(titleError, douListLabel)
                        }
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )
        },
        confirmButton = {
            DoubeanTextButton(
                onClick = { onConfirm(title) },
                enabled = !isError && title != initialTitle
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            DoubeanTextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}
