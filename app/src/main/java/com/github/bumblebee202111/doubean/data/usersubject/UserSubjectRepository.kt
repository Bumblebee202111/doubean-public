package com.github.bumblebee202111.doubean.data.usersubject

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.map
import com.github.bumblebee202111.doubean.core.network.api.SubjectApiService
import com.github.bumblebee202111.doubean.core.network.api.UserApiService
import com.github.bumblebee202111.doubean.core.network.model.NetworkUserProfileSubjects
import com.github.bumblebee202111.doubean.core.network.model.subject.NetworkSubjectInterest
import com.github.bumblebee202111.doubean.core.network.model.subject.NetworkSubjectInterestWithSubject
import com.github.bumblebee202111.doubean.core.network.model.subject.toSubjectInterest
import com.github.bumblebee202111.doubean.core.network.model.subject.toSubjectInterestWithUserList
import com.github.bumblebee202111.doubean.core.network.model.subject.toSubjectWithInterest
import com.github.bumblebee202111.doubean.core.network.model.toMySubjects
import com.github.bumblebee202111.doubean.core.network.model.toNetworkSubjectType
import com.github.bumblebee202111.doubean.core.network.util.makeApiCall
import com.github.bumblebee202111.doubean.data.paging.UserSubjectInterestItemPagingSource
import com.github.bumblebee202111.doubean.data.subject.toNetworkStatus
import com.github.bumblebee202111.doubean.model.AppResult
import com.github.bumblebee202111.doubean.model.subject.MySubject
import com.github.bumblebee202111.doubean.model.subject.Subject
import com.github.bumblebee202111.doubean.model.subject.SubjectInterest
import com.github.bumblebee202111.doubean.model.subject.SubjectInterestStatus
import com.github.bumblebee202111.doubean.model.subject.SubjectInterestWithUserList
import com.github.bumblebee202111.doubean.model.subject.SubjectType
import com.github.bumblebee202111.doubean.model.subject.SubjectWithInterest
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserSubjectRepository @Inject constructor(
    private val subjectApiService: SubjectApiService,
    private val userApiService: UserApiService,
) {

    suspend fun getUserSubjects(userId: String): AppResult<List<MySubject>> = makeApiCall(
        apiCall = { userApiService.getUserProfileSubjects(userId) },
        mapSuccess = NetworkUserProfileSubjects::toMySubjects
    )

    fun getUserInterestsPagingData(
        userId: String,
        subjectType: SubjectType,
        status: SubjectInterestStatus? = null,
        onTotalFetched: (Int) -> Unit = {},
    ) =
        Pager(
            config = PagingConfig(
                pageSize = USER_SUBJECT_COUNT,
                initialLoadSize = USER_SUBJECT_COUNT,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                UserSubjectInterestItemPagingSource(
                    apiService = userApiService,
                    userId = userId,
                    subjectType = subjectType,
                    status = status,
                    onTotalFetched = onTotalFetched,
                )
            }
        ).flow.map { pagingData -> pagingData.map(NetworkSubjectInterestWithSubject::toSubjectWithInterest) }


    suspend fun addSubjectToInterests(
        type: SubjectType,
        id: String,
        newStatus: SubjectInterestStatus,
        rating: Int? = null,
    ): AppResult<SubjectWithInterest<Subject>> = makeApiCall(
        apiCall = {
            subjectApiService.addSubjectToInterests(
                type = type.toNetworkSubjectType().value,
                id = id,
                newStatus = newStatus.toNetworkStatus().value,
                rating = rating
            )
        },
        mapSuccess = NetworkSubjectInterestWithSubject::toSubjectWithInterest
    )

    suspend fun unmarkSubject(type: SubjectType, id: String): AppResult<SubjectInterest> =
        makeApiCall(
            apiCall = {
                subjectApiService.unmarkSubject(
                    type = type.toNetworkSubjectType().value,
                    id = id
                )
            },
            mapSuccess = NetworkSubjectInterest::toSubjectInterest
        )

    suspend fun getSubjectFollowingHotInterests(
        type: SubjectType,
        id: String,
        status: SubjectInterestStatus,
    ): AppResult<SubjectInterestWithUserList> {
        return makeApiCall(
            apiCall = {
                subjectApiService.getSubjectFollowingHotInterests(
                    type = type.toNetworkSubjectType().value,
                    id = id,
                    status = status.toNetworkStatus().value
                )
            },
            mapSuccess = {
                it.toSubjectInterestWithUserList()
            }
        )
    }

    suspend fun getSubjectHotInterests(
        type: SubjectType,
        id: String,
        status: SubjectInterestStatus,
    ): AppResult<SubjectInterestWithUserList> {
        return makeApiCall(
            apiCall = {
                subjectApiService.getSubjectHotInterests(
                    type = type.toNetworkSubjectType().value,
                    id = id,
                    status = status.toNetworkStatus().value
                )
            },
            mapSuccess = {
                it.toSubjectInterestWithUserList()
            }
        )
    }

    private companion object {
        const val USER_SUBJECT_COUNT = 20
    }
}