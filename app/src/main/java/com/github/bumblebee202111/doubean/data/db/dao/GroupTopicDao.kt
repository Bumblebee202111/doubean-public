package com.github.bumblebee202111.doubean.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.github.bumblebee202111.doubean.data.db.model.PopulatedTopicDetail
import com.github.bumblebee202111.doubean.data.db.model.TopicDetailPartialEntity
import com.github.bumblebee202111.doubean.data.db.model.TopicEntity
import com.github.bumblebee202111.doubean.data.db.model.TopicItemPartialEntity
import com.github.bumblebee202111.doubean.data.db.model.TopicTagCrossRef
import com.github.bumblebee202111.doubean.model.group.ReactionType
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupTopicDao {
    @Upsert(entity = TopicEntity::class)
    suspend fun upsertTopicDetail(topic: TopicDetailPartialEntity)

    @Upsert(entity = TopicEntity::class)
    suspend fun upsertTopicItems(topics: List<TopicItemPartialEntity>)

    @Query(
        """
        UPDATE topics
        SET like_count = MAX(
                0,
                COALESCE(like_count, 0) + CASE
                    WHEN :reactionType = :voteType AND (reaction_type IS NULL OR reaction_type != :voteType) THEN 1
                    WHEN :reactionType != :voteType AND reaction_type = :voteType THEN -1
                    ELSE 0
                END
            ),
            reaction_type = :reactionType
        WHERE id = :topicId
        """
    )
    suspend fun updateTopicReaction(
        topicId: String,
        reactionType: ReactionType,
        voteType: ReactionType = ReactionType.TYPE_VOTE,
    )

    @Transaction
    @Query(
        """
        SELECT topics.* FROM topics
        INNER JOIN users ON topics.author_id = users.id
        WHERE topics.id = :topicId
        """
    )
    fun loadTopic(topicId: String): Flow<PopulatedTopicDetail?>

    @Upsert
    suspend fun upsertTopicTagCrossRefs(topicTagCrossRefs: List<TopicTagCrossRef>)

    @Query("DELETE FROM topics_tags WHERE topic_id = :topicId")
    suspend fun deleteTopicTagCrossRefsByTopicId(topicId: String)

    @Query("DELETE FROM topics_tags WHERE topic_id IN (:topicIds)")
    suspend fun deleteTopicTagCrossRefsByTopicIds(topicIds: List<String>)

    @Query(
        """
        UPDATE topics
        SET collections_count = MAX(
                0,
                COALESCE(collections_count, 0) + CASE
                    WHEN :isCollected = 1 AND COALESCE(is_collected, 0) = 0 THEN 1
                    WHEN :isCollected = 0 AND is_collected = 1 THEN -1
                    ELSE 0
                END
            ),
            is_collected = :isCollected
        WHERE id = :topicId
        """
    )
    suspend fun updateIsCollected(topicId: String, isCollected: Boolean)

    @Query("UPDATE topics SET is_collected = NULL, reaction_type = NULL")
    suspend fun clearUserTopicStates()

    @Query(
        """
        DELETE FROM topics
        WHERE id NOT IN (SELECT id FROM group_user_topic_feed_items)
          AND id NOT IN (SELECT id FROM topics ORDER BY cached_at DESC LIMIT :maxCount)
        """
    )
    suspend fun pruneOldTopics(maxCount: Int)

    @Query("DELETE FROM topics_tags WHERE topic_id NOT IN (SELECT id FROM topics)")
    suspend fun deleteOrphanedTopicTagCrossRefs()
}