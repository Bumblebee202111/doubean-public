package com.github.bumblebee202111.doubean.data.usersubject

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.github.bumblebee202111.doubean.core.network.api.UserApiService
import com.github.bumblebee202111.doubean.core.network.model.NetworkSubjectType
import com.github.bumblebee202111.doubean.core.network.model.subject.NetworkSubjectInterestWithSubject
import com.github.bumblebee202111.doubean.core.network.model.subject.toSubjectWithInterest
import com.github.bumblebee202111.doubean.core.network.model.toNetworkSubjectType
import com.github.bumblebee202111.doubean.data.paging.safePagingLoad
import com.github.bumblebee202111.doubean.data.subject.toNetworkStatus
import com.github.bumblebee202111.doubean.model.subject.Subject
import com.github.bumblebee202111.doubean.model.subject.SubjectInterestStatus
import com.github.bumblebee202111.doubean.model.subject.SubjectType
import com.github.bumblebee202111.doubean.model.subject.SubjectWithInterest
import java.util.concurrent.ConcurrentHashMap

class UserSubjectInterestItemPagingSource(
    private val apiService: UserApiService,
    private val userId: String,
    private val subjectType: SubjectType,
    private val status: SubjectInterestStatus? = null,
    private val onTotalFetched: (Int) -> Unit = {},
) : PagingSource<Int, SubjectWithInterest<Subject>>() {

    private val seenKeys = ConcurrentHashMap.newKeySet<String>()

    override fun getRefreshKey(state: PagingState<Int, SubjectWithInterest<Subject>>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(state.config.pageSize)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(state.config.pageSize)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, SubjectWithInterest<Subject>> {
        return safePagingLoad {
            val start = params.key ?: 0
            val count = params.loadSize

            val response = apiService.getUserSubjectInterests(
                userId = userId,
                type = subjectType.toNetworkSubjectType().value,
                status = status?.toNetworkStatus()?.value,
                start = start,
                count = count
            )

            if (start == 0) {
                onTotalFetched(response.total)
            }

            val nextKey = when {
                response.interests.isEmpty() -> null
                response.total > 0 -> {
                    val next = start + response.interests.size
                    if (next < response.total) next else null
                }

                response.interests.size < count -> null
                else -> start + response.interests.size
            }

            val supportedInterests = response.interests
                .filter {
                    NetworkSubjectType.of(it.subject.type) != NetworkSubjectType.OTHERS &&
                            seenKeys.add("${it.subject.type}_${it.subject.id}")
                }
                .map(NetworkSubjectInterestWithSubject::toSubjectWithInterest)

            LoadResult.Page(
                data = supportedInterests,
                prevKey = if (start == 0) null else (start - count).coerceAtLeast(0),
                nextKey = nextKey
            )
        }
    }
}