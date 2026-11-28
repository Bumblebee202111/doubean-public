package com.github.bumblebee202111.doubean.data.db

import android.content.Context
import com.github.bumblebee202111.doubean.data.db.dao.GroupDao
import com.github.bumblebee202111.doubean.data.db.dao.GroupNotificationDao
import com.github.bumblebee202111.doubean.data.db.dao.GroupTopicDao
import com.github.bumblebee202111.doubean.data.db.dao.PinnedGroupTabDao
import com.github.bumblebee202111.doubean.data.db.dao.SearchHistoryDao
import com.github.bumblebee202111.doubean.data.db.dao.UserDao
import com.github.bumblebee202111.doubean.data.db.dao.UserGroupDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {
    @Provides
    @Singleton
    fun providesAppDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase = AppDatabase.buildDatabase(context)

    @Provides
    @Singleton
    fun providesCacheDatabase(
        @ApplicationContext context: Context,
        json: Json,
    ): CacheDatabase = CacheDatabase.buildDatabase(context, json)

    @Provides
    fun providesPinnedGroupTabDao(appDatabase: AppDatabase): PinnedGroupTabDao =
        appDatabase.pinnedGroupTabDao()

    @Provides
    fun providesGroupNotificationDao(appDatabase: AppDatabase): GroupNotificationDao =
        appDatabase.groupNotificationDao()

    @Provides
    fun providesSearchHistoryDao(appDatabase: AppDatabase): SearchHistoryDao =
        appDatabase.searchHistoryDao()

    @Provides
    fun providesGroupDao(cacheDatabase: CacheDatabase): GroupDao =
        cacheDatabase.groupDao()

    @Provides
    fun providesGroupTopicDao(cacheDatabase: CacheDatabase): GroupTopicDao =
        cacheDatabase.groupTopicDao()

    @Provides
    fun providesUserGroupDao(cacheDatabase: CacheDatabase): UserGroupDao =
        cacheDatabase.userGroupDao()

    @Provides
    fun providesUserDao(cacheDatabase: CacheDatabase): UserDao =
        cacheDatabase.userDao()
}