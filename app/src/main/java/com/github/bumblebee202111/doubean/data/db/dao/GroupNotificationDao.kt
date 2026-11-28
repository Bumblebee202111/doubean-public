package com.github.bumblebee202111.doubean.data.db.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.github.bumblebee202111.doubean.data.db.model.GroupGroupNotificationTargetEntity
import com.github.bumblebee202111.doubean.data.db.model.GroupGroupNotificationTargetPartialEntity
import com.github.bumblebee202111.doubean.data.db.model.GroupTabNotificationTargetEntity
import com.github.bumblebee202111.doubean.data.db.model.GroupTabNotificationTargetPartialEntity
import com.github.bumblebee202111.doubean.data.db.model.TopicNotificationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupNotificationDao {
    @Query("SELECT * FROM group_notification_group_targets WHERE group_id = :groupId")
    fun loadGroupNotificationTarget(groupId: String): Flow<GroupGroupNotificationTargetEntity?>

    @Query("SELECT * FROM group_notification_tab_targets WHERE tab_id = :tabId")
    fun loadTabNotificationTarget(tabId: String): Flow<GroupTabNotificationTargetEntity?>

    @Upsert(entity = GroupGroupNotificationTargetEntity::class)
    suspend fun upsertGroupNotificationTargetPreferences(
        preferences: GroupGroupNotificationTargetPartialEntity,
    )

    @Upsert(entity = GroupTabNotificationTargetEntity::class)
    suspend fun upsertTabNotificationTargetPreferences(
        preferences: GroupTabNotificationTargetPartialEntity,
    )

    @Query(
        """
        UPDATE group_notification_group_targets SET
        last_fetched_time_millis = :lastFetchedTimeMillis
        WHERE group_id = :groupId
        """
    )
    suspend fun updateGroupNotificationGroupTargetLastFetchedTimeMillis(
        groupId: String,
        lastFetchedTimeMillis: Long,
    )

    @Query(
        """
        UPDATE group_notification_tab_targets SET
        last_fetched_time_millis = :lastFetchedTimeMillis
        WHERE group_id = :groupId AND tab_id = :tabId
        """
    )
    suspend fun updateGroupNotificationTabTargetLastFetchedTimeMillis(
        groupId: String,
        tabId: String,
        lastFetchedTimeMillis: Long,
    )

    @Query("SELECT * FROM group_notification_group_targets WHERE notifications_enabled = 1 ORDER BY last_fetched_time_millis ASC LIMIT 1")
    suspend fun getLeastRecentlyFetchedGroupNotificationTarget(): GroupGroupNotificationTargetEntity?

    @Query("SELECT * FROM group_notification_tab_targets WHERE notifications_enabled = 1 ORDER BY last_fetched_time_millis ASC LIMIT 1")
    suspend fun getLeastRecentlyFetchedTabNotificationTarget(): GroupTabNotificationTargetEntity?

    @Upsert
    suspend fun upsertTopicNotifications(topicNotifications: List<TopicNotificationEntity>)

    @Query("SELECT * FROM topic_notifications ORDER BY time DESC")
    fun topicNotificationsPagingSource(): PagingSource<Int, TopicNotificationEntity>

    @Query("SELECT * FROM topic_notifications WHERE topic_id IN (:ids)")
    suspend fun getTopicNotificationsByIds(ids: List<String>): List<TopicNotificationEntity>

    @Query(
        """
        DELETE FROM topic_notifications
        WHERE topic_id NOT IN (
            SELECT topic_id FROM topic_notifications ORDER BY time DESC LIMIT :maxCount
        )
        """
    )
    suspend fun pruneOldNotifications(maxCount: Int)
}