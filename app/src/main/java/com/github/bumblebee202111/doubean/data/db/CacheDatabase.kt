package com.github.bumblebee202111.doubean.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.RewriteQueriesToDropUnusedColumns
import androidx.room.Room.databaseBuilder
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.github.bumblebee202111.doubean.data.db.dao.GroupDao
import com.github.bumblebee202111.doubean.data.db.dao.GroupTopicDao
import com.github.bumblebee202111.doubean.data.db.dao.UserDao
import com.github.bumblebee202111.doubean.data.db.dao.UserGroupDao
import com.github.bumblebee202111.doubean.data.db.model.CachedGroupEntity
import com.github.bumblebee202111.doubean.data.db.model.GroupTopicTagEntity
import com.github.bumblebee202111.doubean.data.db.model.GroupUserTopicFeedItemEntity
import com.github.bumblebee202111.doubean.data.db.model.TopicEntity
import com.github.bumblebee202111.doubean.data.db.model.TopicTagCrossRef
import com.github.bumblebee202111.doubean.data.db.model.UserEntity
import com.github.bumblebee202111.doubean.data.db.model.UserJoinedGroupIdEntity
import com.github.bumblebee202111.doubean.util.CACHE_DATABASE_NAME
import kotlinx.serialization.json.Json

@Database(
    entities = [
        CachedGroupEntity::class,
        TopicEntity::class,
        GroupTopicTagEntity::class,
        GroupUserTopicFeedItemEntity::class,
        TopicTagCrossRef::class,
        UserJoinedGroupIdEntity::class,
        UserEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(
    DateTimeConverters::class,
    CacheConverters::class,
)
@RewriteQueriesToDropUnusedColumns
abstract class CacheDatabase : RoomDatabase() {
    abstract fun groupDao(): GroupDao
    abstract fun userDao(): UserDao
    abstract fun userGroupDao(): UserGroupDao
    abstract fun groupTopicDao(): GroupTopicDao

    companion object {
        fun buildDatabase(context: Context, json: Json): CacheDatabase {
            return databaseBuilder(context, CacheDatabase::class.java, CACHE_DATABASE_NAME)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .addTypeConverter(CacheConverters(json))
                .build()
        }
    }
}