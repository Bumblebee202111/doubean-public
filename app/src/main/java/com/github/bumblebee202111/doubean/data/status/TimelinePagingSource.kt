package com.github.bumblebee202111.doubean.data.status

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.github.bumblebee202111.doubean.core.network.api.FeedApiService
import com.github.bumblebee202111.doubean.data.paging.safePagingLoad
import com.github.bumblebee202111.doubean.data.prefs.PreferenceStorage
import com.github.bumblebee202111.doubean.model.common.FeedContent
import com.github.bumblebee202111.doubean.model.common.FeedItem
import kotlinx.coroutines.flow.firstOrNull
import java.util.concurrent.ConcurrentHashMap

class TimelinePagingSource(
    private val apiService: FeedApiService,
    private val preferenceStorage: PreferenceStorage,
) : PagingSource<String, FeedItem<FeedContent>>() {

    private val seenUids = ConcurrentHashMap.newKeySet<String>()

    override suspend fun load(params: LoadParams<String>): LoadResult<String, FeedItem<FeedContent>> {
        return safePagingLoad {
            val maxId = params.key
            val lastVisitId =
                if (maxId == null) preferenceStorage.timelineLastVisitId.firstOrNull() else null

            val response = apiService.getTimeline(
                maxId = maxId,
                lastVisitId = lastVisitId,
                count = params.loadSize.coerceAtMost(20)
            )

            val feedItems = response.toFeedItems()

            if (maxId == null) {
                feedItems.firstOrNull()?.let { firstItem ->
                    preferenceStorage.setTimelineLastVisitId(firstItem.uid)
                }
            }

            val nextKey = feedItems.lastOrNull()?.uid?.takeIf { it != maxId }
            val deduplicatedItems = feedItems.filter { seenUids.add(it.uid) }

            LoadResult.Page(
                data = deduplicatedItems,
                prevKey = null,
                nextKey = nextKey
            )
        }
    }

    override fun getRefreshKey(state: PagingState<String, FeedItem<FeedContent>>): String? = null
}