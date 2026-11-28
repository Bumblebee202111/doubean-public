package com.github.bumblebee202111.doubean.data.subject

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.github.bumblebee202111.doubean.core.network.api.SubjectApiService
import com.github.bumblebee202111.doubean.core.network.model.toSubjectWithRankAndInterest
import com.github.bumblebee202111.doubean.data.paging.safePagingLoad
import com.github.bumblebee202111.doubean.model.subject.SubjectWithRankAndInterest

class SubjectCollectionItemPagingSource(
    private val apiService: SubjectApiService,
    val collectionId: String,
    private val onFirstPageLoaded: () -> Unit = {},
) : PagingSource<Int, SubjectWithRankAndInterest<*>>() {

    private val seenIdsByStart = mutableMapOf<Int, Set<String>>()

    override fun getRefreshKey(state: PagingState<Int, SubjectWithRankAndInterest<*>>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(state.config.pageSize)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(state.config.pageSize)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, SubjectWithRankAndInterest<*>> {
        return safePagingLoad {
            val start = params.key ?: 0
            val count = params.loadSize

            val response = apiService.getSubjectCollectionItems(
                collectionId = collectionId,
                start = start,
                count = count
            )

            val nextKey = when {
                response.total > 0 -> if (start + count < response.total) start + count else null
                response.items.size < count -> null
                else -> start + count
            }

            if (start == 0) {
                onFirstPageLoaded()
            }

            val previouslySeenIds = seenIdsByStart
                .filterKeys { it != start }
                .values
                .flatten()
                .toHashSet()

            val deduplicatedItems = response.items
                .mapIndexed { index, item -> item.toSubjectWithRankAndInterest(start + index + 1) }
                .distinctBy { it.subject.id }
                .filter { it.subject.id !in previouslySeenIds }

            seenIdsByStart[start] = deduplicatedItems.mapTo(mutableSetOf()) { it.subject.id }

            LoadResult.Page(
                data = deduplicatedItems,
                prevKey = if (start == 0) null else (start - count).coerceAtLeast(0),
                nextKey = nextKey
            )
        }
    }

}