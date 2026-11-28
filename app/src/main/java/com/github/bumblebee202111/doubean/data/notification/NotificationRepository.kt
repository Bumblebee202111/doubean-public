package com.github.bumblebee202111.doubean.data.notification

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.github.bumblebee202111.doubean.data.db.dao.GroupNotificationDao
import com.github.bumblebee202111.doubean.data.db.model.TopicNotificationEntity
import com.github.bumblebee202111.doubean.data.db.model.toTopicItemWithGroup
import com.github.bumblebee202111.doubean.model.group.TopicItemWithGroup
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepository @Inject constructor(
    private val groupNotificationDao: GroupNotificationDao,
) {

    fun getTopicNotifications(): Flow<PagingData<TopicItemWithGroup>> {
        val pagingConfig = PagingConfig(NOTIFICATION_PAGE_SIZE)
        return Pager(pagingConfig) {
            groupNotificationDao.topicNotificationsPagingSource()
        }.flow.map { pagingData ->
            pagingData.map(TopicNotificationEntity::toTopicItemWithGroup)
        }
    }

    companion object {
        const val NOTIFICATION_PAGE_SIZE = 20
    }
}