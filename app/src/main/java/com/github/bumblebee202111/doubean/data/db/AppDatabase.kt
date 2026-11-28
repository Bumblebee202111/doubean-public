package com.github.bumblebee202111.doubean.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room.databaseBuilder
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.github.bumblebee202111.doubean.data.db.dao.GroupNotificationDao
import com.github.bumblebee202111.doubean.data.db.dao.PinnedGroupTabDao
import com.github.bumblebee202111.doubean.data.db.dao.SearchHistoryDao
import com.github.bumblebee202111.doubean.data.db.model.GroupGroupNotificationTargetEntity
import com.github.bumblebee202111.doubean.data.db.model.GroupTabNotificationTargetEntity
import com.github.bumblebee202111.doubean.data.db.model.PinnedGroupTabEntity
import com.github.bumblebee202111.doubean.data.db.model.SearchHistoryEntity
import com.github.bumblebee202111.doubean.data.db.model.TopicNotificationEntity
import com.github.bumblebee202111.doubean.util.DATABASE_NAME

@Database(
    entities = [
        PinnedGroupTabEntity::class,
        GroupGroupNotificationTargetEntity::class,
        GroupTabNotificationTargetEntity::class,
        TopicNotificationEntity::class,
        SearchHistoryEntity::class,
    ],
    version = 19,
    exportSchema = true,
)
@TypeConverters(DateTimeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun pinnedGroupTabDao(): PinnedGroupTabDao
    abstract fun groupNotificationDao(): GroupNotificationDao
    abstract fun searchHistoryDao(): SearchHistoryDao

    companion object {
        val MIGRATION_18_19 = object : Migration(18, 19) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `pinned_group_tabs_new` (
                        `tab_id` TEXT NOT NULL,
                        `group_id` TEXT NOT NULL,
                        `group_name` TEXT,
                        `group_avatar` TEXT,
                        `tab_name` TEXT NOT NULL,
                        `pinned_date` INTEGER NOT NULL,
                        PRIMARY KEY(`tab_id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT OR REPLACE INTO `pinned_group_tabs_new` (
                        `tab_id`, `group_id`, `group_name`, `group_avatar`, `tab_name`, `pinned_date`
                    )
                    SELECT
                        p.`tab_id`,
                        p.`group_id`,
                        g.`name`,
                        g.`avatar`,
                        COALESCE(t.`name`, ''),
                        p.`pinned_date`
                    FROM `pinned_group_tabs` AS p
                    LEFT OUTER JOIN `group_tabs` AS t ON p.`tab_id` = t.`id`
                    LEFT OUTER JOIN `cached_groups` AS g ON g.`id` = COALESCE(t.`group_id`, p.`group_id`)
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `pinned_group_tabs`")
                db.execSQL("ALTER TABLE `pinned_group_tabs_new` RENAME TO `pinned_group_tabs`")
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_pinned_group_tabs_group_id` ON `pinned_group_tabs` (`group_id`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_pinned_group_tabs_pinned_date` ON `pinned_group_tabs` (`pinned_date`)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `topic_notifications_new` (
                        `topic_id` TEXT NOT NULL,
                        `time` INTEGER NOT NULL,
                        `isNotificationUpdated` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `author_id` TEXT NOT NULL,
                        `author_uid` TEXT NOT NULL,
                        `author_name` TEXT NOT NULL,
                        `author_avatar` TEXT NOT NULL,
                        `author_uri` TEXT NOT NULL,
                        `author_url` TEXT NOT NULL,
                        `create_time` TEXT NOT NULL,
                        `update_time` TEXT NOT NULL,
                        `comments_count` INTEGER NOT NULL,
                        `tag_id` TEXT,
                        `tag_name` TEXT,
                        `cover_url` TEXT,
                        `url` TEXT NOT NULL,
                        `uri` TEXT NOT NULL,
                        `group_id` TEXT NOT NULL,
                        `group_name` TEXT NOT NULL,
                        `group_url` TEXT NOT NULL,
                        `group_uri` TEXT NOT NULL,
                        `group_avatar` TEXT NOT NULL,
                        PRIMARY KEY(`topic_id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT OR REPLACE INTO `topic_notifications_new` (
                        `topic_id`, `time`, `isNotificationUpdated`, `title`,
                        `author_id`, `author_uid`, `author_name`, `author_avatar`, `author_uri`, `author_url`,
                        `create_time`, `update_time`, `comments_count`, `tag_id`, `tag_name`, `cover_url`,
                        `url`, `uri`, `group_id`, `group_name`, `group_url`, `group_uri`, `group_avatar`
                    )
                    SELECT
                        n.`topic_id`,
                        n.`time`,
                        n.`isNotificationUpdated`,
                        t.`title`,
                        u.`id`,
                        u.`uid`,
                        u.`name`,
                        u.`avatar`,
                        u.`uri`,
                        u.`url`,
                        t.`create_time`,
                        t.`update_time`,
                        COALESCE(t.`comments_count`, 0),
                        (SELECT gtt.`id` FROM `topics_tags` AS tt INNER JOIN `group_topic_tags` AS gtt ON tt.`tag_id` = gtt.`id` WHERE tt.`topic_id` = t.`id` LIMIT 1),
                        (SELECT gtt.`name` FROM `topics_tags` AS tt INNER JOIN `group_topic_tags` AS gtt ON tt.`tag_id` = gtt.`id` WHERE tt.`topic_id` = t.`id` LIMIT 1),
                        t.`cover_url`,
                        t.`url`,
                        t.`uri`,
                        g.`id`,
                        g.`name`,
                        g.`url`,
                        g.`uri`,
                        g.`avatar`
                    FROM `topic_notifications` AS n
                    INNER JOIN `topics` AS t ON n.`topic_id` = t.`id`
                    INNER JOIN `users` AS u ON t.`author_id` = u.`id`
                    INNER JOIN `cached_groups` AS g ON t.`group_id` = g.`id`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `topic_notifications`")
                db.execSQL("ALTER TABLE `topic_notifications_new` RENAME TO `topic_notifications`")
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_topic_notifications_time` ON `topic_notifications` (`time`)"
                )

                db.execSQL(
                    """
                    DELETE FROM `search_history`
                    WHERE EXISTS (
                        SELECT 1 FROM `search_history` AS newer
                        WHERE newer.`type` = `search_history`.`type`
                          AND newer.`query` = `search_history`.`query`
                          AND (
                              newer.`timestamp` > `search_history`.`timestamp`
                              OR (newer.`timestamp` = `search_history`.`timestamp` AND newer.`id` > `search_history`.`id`)
                          )
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_search_history_type_query` ON `search_history` (`type`, `query`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_search_history_type_timestamp` ON `search_history` (`type`, `timestamp`)"
                )

                db.execSQL("DROP TABLE IF EXISTS `group_tag_topics`")
                db.execSQL("DROP TABLE IF EXISTS `group_tab_topic_remote_keys`")
                db.execSQL("DROP TABLE IF EXISTS `group_tabs`")
                db.execSQL("DROP TABLE IF EXISTS `group_user_topic_feed_items`")
                db.execSQL("DROP TABLE IF EXISTS `topics_tags`")
                db.execSQL("DROP TABLE IF EXISTS `group_topic_tags`")
                db.execSQL("DROP TABLE IF EXISTS `user_joined_group_ids`")
                db.execSQL("DROP TABLE IF EXISTS `topics`")
                db.execSQL("DROP TABLE IF EXISTS `cached_groups`")
                db.execSQL("DROP TABLE IF EXISTS `users`")
            }
        }

        private val LEGACY_DESTRUCTIVE_VERSIONS = (1..17).toList().toIntArray()

        fun buildDatabase(context: Context): AppDatabase {
            return databaseBuilder(context, AppDatabase::class.java, DATABASE_NAME)
                .addMigrations(MIGRATION_18_19)
                .fallbackToDestructiveMigrationFrom(
                    dropAllTables = true,
                    *LEGACY_DESTRUCTIVE_VERSIONS,
                )
                .build()
        }
    }
}