package com.github.bumblebee202111.doubean.data.db.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.github.bumblebee202111.doubean.model.group.GroupTopicTag
import com.github.bumblebee202111.doubean.model.group.SimpleGroup
import com.github.bumblebee202111.doubean.model.group.TopicItemWithGroup
import com.github.bumblebee202111.doubean.model.user.User
import java.time.LocalDateTime

@Entity(
    tableName = "topic_notifications",
    indices = [Index(value = ["time"], name = "index_topic_notifications_time")],
)
data class TopicNotificationEntity(
    @PrimaryKey
    @ColumnInfo("topic_id")
    val topicId: String,
    val time: Long,
    val isNotificationUpdated: Boolean = false,
    val title: String,
    @ColumnInfo("author_id")
    val authorId: String,
    @ColumnInfo("author_uid")
    val authorUid: String,
    @ColumnInfo("author_name")
    val authorName: String,
    @ColumnInfo("author_avatar")
    val authorAvatar: String,
    @ColumnInfo("author_uri")
    val authorUri: String,
    @ColumnInfo("author_url")
    val authorUrl: String,
    @ColumnInfo("create_time")
    val createTime: LocalDateTime,
    @ColumnInfo("update_time")
    val updateTime: LocalDateTime,
    @ColumnInfo("comments_count")
    val commentsCount: Int,
    @ColumnInfo("tag_id")
    val tagId: String? = null,
    @ColumnInfo("tag_name")
    val tagName: String? = null,
    @ColumnInfo("cover_url")
    val coverUrl: String? = null,
    val url: String,
    val uri: String,
    @ColumnInfo("group_id")
    val groupId: String,
    @ColumnInfo("group_name")
    val groupName: String,
    @ColumnInfo("group_url")
    val groupUrl: String,
    @ColumnInfo("group_uri")
    val groupUri: String,
    @ColumnInfo("group_avatar")
    val groupAvatar: String,
)

fun TopicNotificationEntity.toTopicItemWithGroup() = TopicItemWithGroup(
    id = topicId,
    title = title,
    author = User(
        id = authorId,
        uid = authorUid,
        name = authorName,
        avatar = authorAvatar,
        uri = authorUri,
        alt = authorUrl,
    ),
    createTime = createTime,
    updateTime = updateTime,
    commentsCount = commentsCount,
    tags = if (tagId != null && tagName != null) {
        listOf(GroupTopicTag(id = tagId, name = tagName))
    } else {
        emptyList()
    },
    coverUrl = coverUrl,
    url = url,
    uri = uri,
    group = SimpleGroup(
        id = groupId,
        name = groupName,
        url = groupUrl,
        uri = groupUri,
        avatar = groupAvatar,
    ),
)