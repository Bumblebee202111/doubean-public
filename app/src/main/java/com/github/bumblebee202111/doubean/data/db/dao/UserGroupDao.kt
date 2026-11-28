package com.github.bumblebee202111.doubean.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.github.bumblebee202111.doubean.data.db.model.GroupUserTopicFeedItemEntity
import com.github.bumblebee202111.doubean.data.db.model.PopulatedTopicItemWithGroup
import com.github.bumblebee202111.doubean.data.db.model.SimpleCachedGroupPartialEntity
import com.github.bumblebee202111.doubean.data.db.model.UserJoinedGroupIdEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserGroupDao {

    @Query(
        """
        SELECT cached_groups.id, cached_groups.name, cached_groups.url, cached_groups.uri, cached_groups.avatar
        FROM user_joined_group_ids
        INNER JOIN cached_groups ON user_joined_group_ids.group_id = cached_groups.id
        WHERE user_id = :userId
        ORDER BY `index` ASC
        """
    )
    fun getUserJoinedGroups(userId: String): Flow<List<SimpleCachedGroupPartialEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserJoinedGroupIds(userJoinedGroupIds: List<UserJoinedGroupIdEntity>)

    @Query("DELETE FROM user_joined_group_ids WHERE user_id = :userId")
    suspend fun deleteUserJoinedGroupIds(userId: String)

    @Query("DELETE FROM user_joined_group_ids WHERE group_id = :groupId")
    suspend fun deleteUserJoinedGroupId(groupId: String)

    @Query("DELETE FROM user_joined_group_ids")
    suspend fun deleteAllUserJoinedGroupIds()

    @Transaction
    @Query(
        """
        SELECT topics.*
        FROM group_user_topic_feed_items
        INNER JOIN topics ON group_user_topic_feed_items.id = topics.id
        INNER JOIN users ON topics.author_id = users.id
        INNER JOIN cached_groups ON topics.group_id = cached_groups.id
        ORDER BY topics.create_time DESC
        """
    )
    fun getTopicsFeed(): Flow<List<PopulatedTopicItemWithGroup>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopicsFeed(topicFeedItems: List<GroupUserTopicFeedItemEntity>)

    @Query("DELETE FROM group_user_topic_feed_items")
    suspend fun deleteTopicsFeed()
}