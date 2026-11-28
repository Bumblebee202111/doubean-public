package com.github.bumblebee202111.doubean.data.db.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.github.bumblebee202111.doubean.model.group.PinnedTabItem
import java.util.Calendar

@Entity(
    tableName = "pinned_group_tabs",
    indices = [
        Index(value = ["group_id"], name = "index_pinned_group_tabs_group_id"),
        Index(value = ["pinned_date"], name = "index_pinned_group_tabs_pinned_date"),
    ],
)
data class PinnedGroupTabEntity(
    @PrimaryKey
    @ColumnInfo("tab_id")
    val tabId: String,
    @ColumnInfo("group_id")
    val groupId: String,
    @ColumnInfo("group_name")
    val groupName: String? = null,
    @ColumnInfo("group_avatar")
    val groupAvatar: String? = null,
    @ColumnInfo("tab_name")
    val tabName: String = "",
    @ColumnInfo("pinned_date")
    val pinnedDate: Calendar = Calendar.getInstance(),
)

fun PinnedGroupTabEntity.toPinnedTabItem() = PinnedTabItem(
    pinnedDate = pinnedDate,
    groupId = groupId,
    groupName = groupName,
    groupAvatar = groupAvatar,
    tabId = tabId,
    tabName = tabName,
)
