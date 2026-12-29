@file:OptIn(ExperimentalCoroutinesApi::class)

package com.github.bumblebee202111.doubean.feature.groups.topic

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.github.bumblebee202111.doubean.data.auth.AuthRepository
import com.github.bumblebee202111.doubean.data.doulist.DouListRepository
import com.github.bumblebee202111.doubean.data.group.GroupTopicRepository
import com.github.bumblebee202111.doubean.data.itemdoulist.ItemDouListRepository
import com.github.bumblebee202111.doubean.model.AppResult
import com.github.bumblebee202111.doubean.model.CachedAppResult
import com.github.bumblebee202111.doubean.model.common.CollectType
import com.github.bumblebee202111.doubean.model.data
import com.github.bumblebee202111.doubean.model.doulist.ItemDouList
import com.github.bumblebee202111.doubean.model.group.ReactionType
import com.github.bumblebee202111.doubean.model.group.TopicComment
import com.github.bumblebee202111.doubean.model.group.TopicCommentSortBy
import com.github.bumblebee202111.doubean.ui.common.SnackbarManager
import com.github.bumblebee202111.doubean.ui.common.collection.CollectionHandler
import com.github.bumblebee202111.doubean.ui.component.RexxarWebViewPool
import com.github.bumblebee202111.doubean.ui.model.toUiMessage
import com.github.bumblebee202111.doubean.ui.stateInUi
import com.github.bumblebee202111.doubean.ui.util.asUiMessage
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal fun topicWebViewPoolKey(topicId: String) = "topic_$topicId"

@HiltViewModel(assistedFactory = TopicViewModel.Factory::class)
class TopicViewModel @AssistedInject constructor(
    private val authRepository: AuthRepository,
    private val topicRepository: GroupTopicRepository,
    itemDouListRepository: ItemDouListRepository,
    douListRepository: DouListRepository,
    private val snackbarManager: SnackbarManager,
    @Assisted("topicId") val topicId: String,
    @Assisted("spmId") val spmId: String?,
) : ViewModel() {

    private val _authorOnlyMode = MutableStateFlow(false)
    val authorOnlyMode = _authorOnlyMode.asStateFlow()

    private val _popularComments = MutableStateFlow<List<TopicComment>>(emptyList())
    val popularComments = _popularComments.asStateFlow()

    private val _commentsSortBy: MutableStateFlow<TopicCommentSortBy> =
        MutableStateFlow(TopicCommentSortBy.ALL)
    val commentsSortBy = _commentsSortBy.asStateFlow()

    val allComments = authorOnlyMode
        .flatMapLatest { onlyOp ->
            topicRepository.getTopicCommentsPagingData(
                topicId = topicId,
                spmId = spmId,
                onlyOp = onlyOp,
                onPopularCommentsFetched = { comments ->
                    _popularComments.value = comments
                    if (comments.isEmpty() && _commentsSortBy.value == TopicCommentSortBy.POPULAR) {
                        _commentsSortBy.value = TopicCommentSortBy.ALL
                    }
                }
            )
        }
        .cachedIn(viewModelScope)

    val shouldShowSpinner = popularComments
        .map { it.isNotEmpty() }
        .stateIn(viewModelScope, SharingStarted.Lazily, false)

    private val retryTrigger = MutableStateFlow(0)
    private var isReacting = false

    val topicResult = combine(
        authRepository.loggedInUserId,
        retryTrigger,
    ) { _, _ -> Unit }.flatMapLatest {
        var errorShown = false
        topicRepository.getTopic(topicId, spmId).onEach { result ->
            if (result is CachedAppResult.Error && result.cache?.content != null && !errorShown) {
                errorShown = true
                snackbarManager.showMessage(result.error.asUiMessage())
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, null)

    val isLoggedIn = authRepository.isLoggedIn().stateInUi(false)

    private val collectionHandler = CollectionHandler(
        scope = viewModelScope,
        itemDouListRepository = itemDouListRepository,
        douListRepository = douListRepository,
        snackbarManager = snackbarManager
    )
    val collectDialogUiState = collectionHandler.collectDialogUiState
    val showCreateDouListDialog = collectionHandler.showCreateDialogEvent

    fun collect() {
        collectionHandler.showCollectDialog(CollectType.GROUP_TOPIC, topicId)
    }

    fun dismissCollectDialog() = collectionHandler.dismissCollectDialog()

    fun showCreateDialog() = collectionHandler.showCreateDialog()

    fun dismissCreateDialog() = collectionHandler.dismissCreateDialog()

    fun createAndCollect(title: String) {
        viewModelScope.launch {
            val createdAndCollected = collectionHandler.createAndCollect(
                title = title,
                type = CollectType.GROUP_TOPIC,
                id = topicId
            )
            if (createdAndCollected) {
                topicRepository.updateTopicIsCollected(topicId, true)
            }
        }
    }

    fun toggleCollection(douList: ItemDouList) {
        viewModelScope.launch {
            val newIsCollected = collectionHandler.toggleCollection(
                type = CollectType.GROUP_TOPIC,
                id = topicId,
                douList = douList
            )
            newIsCollected?.let {
                topicRepository.updateTopicIsCollected(topicId, it)
            }
        }
    }

    fun react(isVote: Boolean) {
        if (isReacting) return
        isReacting = true
        viewModelScope.launch {
            try {
                val result = topicRepository.react(
                    topicId = topicId,
                    reactionType = if (isVote) ReactionType.TYPE_VOTE else ReactionType.TYPE_CANCEL_VOTE
                )
                if (result is AppResult.Error) {
                    snackbarManager.showMessage(result.error.asUiMessage())
                }
            } finally {
                isReacting = false
            }
        }
    }

    val shouldShowPhotoList =
        topicResult.map { it?.data?.content?.contains("image-container") == false }
            .stateIn(viewModelScope, SharingStarted.Lazily, null)

    fun updateCommentsSortBy(commentSortBy: TopicCommentSortBy) {
        _commentsSortBy.value = commentSortBy
    }

    fun updateAuthorOnlyMode(enabled: Boolean) {
        if (_authorOnlyMode.value == enabled) return
        _authorOnlyMode.value = enabled
        _popularComments.value = emptyList()
        _commentsSortBy.value = TopicCommentSortBy.ALL
    }

    fun displayInvalidImageUrl() {
        snackbarManager.showMessage("Invalid image Url".toUiMessage())
    }

    fun refresh() {
        retryTrigger.value++
    }

    override fun onCleared() {
        super.onCleared()
        RexxarWebViewPool.release(topicWebViewPoolKey(topicId))
    }

    @AssistedFactory
    interface Factory {
        fun create(
            @Assisted("topicId") topicId: String,
            @Assisted("spmId") spmId: String?,
        ): TopicViewModel
    }
}
