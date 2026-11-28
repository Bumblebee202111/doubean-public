package com.github.bumblebee202111.doubean.data.db.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_joined_group_ids",
    indices = [
        Index(value = ["user_id", "index"]),
        Index(value = ["user_id", "group_id"], unique = true),
    ],
)
data class UserJoinedGroupIdEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo("user_id")
    val userId: String,
    @ColumnInfo("group_id")
    val groupId: String,
    val index: Int,
)