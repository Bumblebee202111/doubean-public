package com.github.bumblebee202111.doubean.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.github.bumblebee202111.doubean.data.db.model.PinnedGroupTabEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PinnedGroupTabDao {
    @Upsert
    suspend fun pinTab(pinnedTab: PinnedGroupTabEntity)

    @Query("DELETE FROM pinned_group_tabs WHERE tab_id = :tabId")
    suspend fun unpinTab(tabId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM pinned_group_tabs WHERE tab_id = :tabId)")
    fun isTabPinned(tabId: String): Flow<Boolean>

    @Query("SELECT * FROM pinned_group_tabs ORDER BY pinned_date ASC")
    fun getPinnedTabs(): Flow<List<PinnedGroupTabEntity>>

    @Query("UPDATE pinned_group_tabs SET group_name = :groupName, group_avatar = :groupAvatar WHERE group_id = :groupId")
    suspend fun updatePinnedGroupInfo(groupId: String, groupName: String, groupAvatar: String)

    @Query("UPDATE pinned_group_tabs SET tab_name = :tabName WHERE tab_id = :tabId")
    suspend fun updatePinnedTabName(tabId: String, tabName: String)
}