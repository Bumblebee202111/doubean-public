package com.github.bumblebee202111.doubean.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.RewriteQueriesToDropUnusedColumns
import androidx.room.Upsert
import com.github.bumblebee202111.doubean.data.db.model.CachedGroupEntity
import com.github.bumblebee202111.doubean.data.db.model.GroupTopicTagEntity
import com.github.bumblebee202111.doubean.data.db.model.SimpleCachedGroupPartialEntity
import kotlinx.coroutines.flow.Flow

@Dao
@RewriteQueriesToDropUnusedColumns
interface GroupDao {
    @Query("SELECT * FROM cached_groups WHERE id = :id")
    fun getCachedGroup(id: String): Flow<CachedGroupEntity?>

    @Query("SELECT * FROM cached_groups WHERE id = :id")
    suspend fun getCachedGroupOnce(id: String): CachedGroupEntity?

    @Upsert
    suspend fun upsertCachedGroup(cachedGroup: CachedGroupEntity)

    @Upsert
    suspend fun upsertCachedGroups(cachedGroups: List<CachedGroupEntity>)

    @Upsert(entity = CachedGroupEntity::class)
    suspend fun upsertSimpleCachedGroup(simpleCachedGroup: SimpleCachedGroupPartialEntity)

    @Upsert(entity = CachedGroupEntity::class)
    suspend fun upsertSimpleCachedGroups(simpleCachedGroups: List<SimpleCachedGroupPartialEntity>)

    @Upsert
    suspend fun upsertTopicTags(topicTags: List<GroupTopicTagEntity>)
}