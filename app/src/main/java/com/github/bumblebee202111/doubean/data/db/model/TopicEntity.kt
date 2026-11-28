package com.github.bumblebee202111.doubean.data.db.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.github.bumblebee202111.doubean.model.SizedImage
import com.github.bumblebee202111.doubean.model.group.ReactionType
import java.time.LocalDateTime

@Entity(
    tableName = "topics",
    indices = [
        Index(value = ["author_id"]),
        Index(value = ["group_id"]),
        Index(value = ["cached_at"]),
    ],
)
data class TopicEntity(
    @PrimaryKey
    val id: String,

    val title: String,

    @ColumnInfo("author_id")
    val authorId: String,

    @ColumnInfo("create_time")
    val createTime: LocalDateTime,

    @ColumnInfo("update_time")
    val updateTime: LocalDateTime,

    @ColumnInfo("edit_time")
    val editTime: LocalDateTime? = null,

    @ColumnInfo("like_count")
    val likeCount: Int? = null,

    @ColumnInfo("reaction_count")
    val reactionCount: Int? = null,

    @ColumnInfo("is_collected")
    val isCollected: Boolean?,

    @ColumnInfo("reshares_count")
    val resharesCount: Int? = null,

    @ColumnInfo("collections_count")
    val collectionsCount: Int? = null,

    @ColumnInfo("comments_count")
    val commentCount: Int? = null,

    @ColumnInfo("short_content")
    val shortContent: String? = null,

    val content: String?,

    @ColumnInfo("cover_url")
    val coverUrl: String? = null,

    @ColumnInfo("reaction_type")
    val reactionType: ReactionType? = null,

    val url: String,

    val uri: String,

    @ColumnInfo("group_id")
    val groupId: String,

    val images: List<SizedImage>?,

    @ColumnInfo("ip_location")
    val ipLocation: String?,

    @ColumnInfo("cached_at", defaultValue = "0")
    val cachedAt: Long = System.currentTimeMillis(),
)
