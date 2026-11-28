package com.github.bumblebee202111.doubean.data.db.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.github.bumblebee202111.doubean.model.group.GroupTopicTag

@Entity(
    tableName = "group_topic_tags",
    indices = [Index(value = ["group_id"])],
)
data class GroupTopicTagEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    @ColumnInfo("group_id")
    val groupId: String,
)

fun GroupTopicTagEntity.asExternalModel() = GroupTopicTag(
    id = id,
    name = name
)