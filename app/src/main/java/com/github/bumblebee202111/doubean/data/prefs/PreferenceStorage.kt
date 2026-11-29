package com.github.bumblebee202111.doubean.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.github.bumblebee202111.doubean.data.prefs.PreferenceStorage.PreferencesKeys.PREF_ACCESS_TOKEN
import com.github.bumblebee202111.doubean.data.prefs.PreferenceStorage.PreferencesKeys.PREF_AUTO_IMPORT_SESSION_AT_STARTUP
import com.github.bumblebee202111.doubean.data.prefs.PreferenceStorage.PreferencesKeys.PREF_DOUBAN_USER_ID
import com.github.bumblebee202111.doubean.data.prefs.PreferenceStorage.PreferencesKeys.PREF_DOUBAN_USER_NAME
import com.github.bumblebee202111.doubean.data.prefs.PreferenceStorage.PreferencesKeys.PREF_EXPIRES_AT
import com.github.bumblebee202111.doubean.data.prefs.PreferenceStorage.PreferencesKeys.PREF_GROUP_NOTIFICATIONS_DEFAULT_SORT_BY
import com.github.bumblebee202111.doubean.data.prefs.PreferenceStorage.PreferencesKeys.PREF_GROUP_NOTIFICATIONS_MAX_TOPIC_NOTIFICATIONS_PER_FETCH
import com.github.bumblebee202111.doubean.data.prefs.PreferenceStorage.PreferencesKeys.PREF_GROUP_NOTIFICATIONS_NOTIFY_ON_UPDATES
import com.github.bumblebee202111.doubean.data.prefs.PreferenceStorage.PreferencesKeys.PREF_LAST_REFRESH_TIME
import com.github.bumblebee202111.doubean.data.prefs.PreferenceStorage.PreferencesKeys.PREF_RECEIVE_NOTIFICATIONS
import com.github.bumblebee202111.doubean.data.prefs.PreferenceStorage.PreferencesKeys.PREF_REFRESH_TOKEN
import com.github.bumblebee202111.doubean.data.prefs.PreferenceStorage.PreferencesKeys.PREF_THEME_MODE
import com.github.bumblebee202111.doubean.data.prefs.PreferenceStorage.PreferencesKeys.PREF_TIMELINE_LAST_VISIT_ID
import com.github.bumblebee202111.doubean.data.prefs.PreferenceStorage.PreferencesKeys.PREF_UDID
import com.github.bumblebee202111.doubean.data.prefs.PreferenceStorage.PreferencesKeys.PREF_USE_DYNAMIC_COLOR
import com.github.bumblebee202111.doubean.model.AppTab
import com.github.bumblebee202111.doubean.model.auth.AuthSession
import com.github.bumblebee202111.doubean.model.group.GroupNotificationPreferences
import com.github.bumblebee202111.doubean.model.group.TopicSortBy
import com.github.bumblebee202111.doubean.model.theme.ThemeMode
import com.github.bumblebee202111.doubean.util.UdidStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import javax.inject.Singleton


@Singleton
class PreferenceStorage(
    private val dataStore: DataStore<Preferences>, private val json: Json,
) : UdidStorage {
    companion object {
        private const val PREFS_NAME = "doubean"
        private const val LEGACY_DURATION_THRESHOLD_SECONDS = 1_000_000_000L
        val Context.dataStore by preferencesDataStore(
            name = PREFS_NAME
        )
    }

    object PreferencesKeys {
        val PREF_RECEIVE_NOTIFICATIONS = booleanPreferencesKey("pref_receive_notifications")
        val PREF_THEME_MODE = stringPreferencesKey("pref_theme_mode")
        val PREF_USE_DYNAMIC_COLOR = booleanPreferencesKey("pref_use_dynamic_color")
        val PREF_STARTUP_TAB = stringPreferencesKey("pref_startup_tab")
        val PREF_VISIBLE_TABS = stringSetPreferencesKey("pref_visible_tabs")
        val PREF_AUTO_IMPORT_SESSION_AT_STARTUP =
            booleanPreferencesKey("pref_auto_import_session_at_startup")
        val PREF_GROUP_NOTIFICATIONS_NOTIFY_ON_UPDATES =
            booleanPreferencesKey("group_notifications_default_notify_on_updates")
        val PREF_GROUP_NOTIFICATIONS_DEFAULT_SORT_BY =
            stringPreferencesKey("group_notifications_default_sort_by")
        val PREF_GROUP_NOTIFICATIONS_MAX_TOPIC_NOTIFICATIONS_PER_FETCH =
            intPreferencesKey("group_notifications_default_max_topic_notifications_per_fetch")
        val PREF_UDID = stringPreferencesKey("udid")
        val PREF_ACCESS_TOKEN = stringPreferencesKey("auth_token")
        val PREF_DOUBAN_USER_NAME = stringPreferencesKey("douban_user_name")
        val PREF_EXPIRES_AT = longPreferencesKey("expires_at")
        val PREF_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val PREF_DOUBAN_USER_ID = stringPreferencesKey("douban_user_id")
        val PREF_LAST_REFRESH_TIME = longPreferencesKey("last_refresh_time")
        val PREF_TIMELINE_LAST_VISIT_ID = stringPreferencesKey("timeline_last_visit_id")
    }

    suspend fun preferToReceiveNotifications(prefer: Boolean) {
        dataStore.edit {
            it[PREF_RECEIVE_NOTIFICATIONS] = prefer
        }
    }

    val preferToAutoImportSessionAtStartup = dataStore.data.map {
        it[PREF_AUTO_IMPORT_SESSION_AT_STARTUP] ?: false
    }

    suspend fun preferToAutoImportSessionAtStartup(prefer: Boolean) {
        dataStore.edit {
            it[PREF_AUTO_IMPORT_SESSION_AT_STARTUP] = prefer
        }
    }

    val preferToReceiveNotifications = dataStore.data.map {
        it[PREF_RECEIVE_NOTIFICATIONS] ?: false
    }

    val themeMode: Flow<ThemeMode> = dataStore.data.map { preferences ->
        preferences[PREF_THEME_MODE]?.let { stored ->
            runCatching { ThemeMode.valueOf(stored) }.getOrNull()
        } ?: ThemeMode.SYSTEM
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[PREF_THEME_MODE] = mode.name }
    }

    val useDynamicColor: Flow<Boolean> = dataStore.data.map {
        it[PREF_USE_DYNAMIC_COLOR] ?: false
    }

    suspend fun setUseDynamicColor(useDynamicColor: Boolean) {
        dataStore.edit { it[PREF_USE_DYNAMIC_COLOR] = useDynamicColor }
    }

    val startupTab: Flow<AppTab> = dataStore.data.map { preferences ->
        preferences[PreferencesKeys.PREF_STARTUP_TAB]?.let { stored ->
            runCatching { AppTab.valueOf(stored) }.getOrNull()
        } ?: AppTab.Subjects
    }

    suspend fun setStartupTab(tab: AppTab) {
        dataStore.edit { it[PreferencesKeys.PREF_STARTUP_TAB] = tab.name }
    }

    val visibleTabs: Flow<Set<AppTab>> = dataStore.data.map { preferences ->
        val stored = preferences[PreferencesKeys.PREF_VISIBLE_TABS]
        if (stored == null) {
            AppTab.entries.toSet()
        } else {
            stored.mapNotNull { name -> runCatching { AppTab.valueOf(name) }.getOrNull() }
                .toSet() + AppTab.Me
        }
    }

    suspend fun setVisibleTabs(tabs: Set<AppTab>) {
        val normalizedTabs = tabs + AppTab.Me
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.PREF_VISIBLE_TABS] =
                normalizedTabs.mapTo(mutableSetOf()) { it.name }
            val currentStartup = preferences[PreferencesKeys.PREF_STARTUP_TAB]?.let { stored ->
                runCatching { AppTab.valueOf(stored) }.getOrNull()
            } ?: AppTab.Subjects
            if (currentStartup !in normalizedTabs) {
                preferences[PreferencesKeys.PREF_STARTUP_TAB] = AppTab.Me.name
            }
        }
    }

    val defaultGroupNotificationPreferences = dataStore.data.map { p ->
        GroupNotificationPreferences(
            
            notificationsEnabled = false,
            sortBy = p[PREF_GROUP_NOTIFICATIONS_DEFAULT_SORT_BY]?.let { TopicSortBy.valueOf(it) }
                ?: TopicSortBy.HOT_LAST_CREATED,
            maxTopicNotificationsPerFetch = p[PREF_GROUP_NOTIFICATIONS_MAX_TOPIC_NOTIFICATIONS_PER_FETCH]
                ?: 3,
            notifyOnUpdates = p[PREF_GROUP_NOTIFICATIONS_NOTIFY_ON_UPDATES] ?: false,
        )
    }

    suspend fun setDefaultGroupNotificationPreferences(preferences: GroupNotificationPreferences) {
        dataStore.edit {
            it[PREF_GROUP_NOTIFICATIONS_DEFAULT_SORT_BY] = preferences.sortBy.toString()
            it[PREF_GROUP_NOTIFICATIONS_MAX_TOPIC_NOTIFICATIONS_PER_FETCH] =
                preferences.maxTopicNotificationsPerFetch
            it[PREF_GROUP_NOTIFICATIONS_NOTIFY_ON_UPDATES] = preferences.notifyOnUpdates
        }
    }


    suspend fun setUDID(udid: String) {
        dataStore.edit {
            it[PREF_UDID] = udid
        }
    }

    val udid = dataStore.data.map { p ->
        p[PREF_UDID]
    }

    override suspend fun getUdid(): String? = udid.first()

    override suspend fun setUdid(udid: String) = setUDID(udid)

    val authSession: Flow<AuthSession?> = dataStore.data.map { p ->
        val userId = p[PREF_DOUBAN_USER_ID]
        val accessToken = p[PREF_ACCESS_TOKEN]
        val refreshToken = p[PREF_REFRESH_TOKEN]
        if (userId.isNullOrBlank() || accessToken.isNullOrBlank() || refreshToken.isNullOrBlank()) {
            null
        } else {
            val lastRefreshTime = p[PREF_LAST_REFRESH_TIME] ?: 0L
            val rawExpiresAt = p[PREF_EXPIRES_AT]
            val expiresAtEpochSeconds = when {
                rawExpiresAt == null || rawExpiresAt <= 0L -> null
                rawExpiresAt < LEGACY_DURATION_THRESHOLD_SECONDS && lastRefreshTime > 0L ->
                    lastRefreshTime + rawExpiresAt

                rawExpiresAt < LEGACY_DURATION_THRESHOLD_SECONDS -> null
                else -> rawExpiresAt
            }
            AuthSession(
                userId = userId,
                accessToken = accessToken,
                refreshToken = refreshToken,
                userName = p[PREF_DOUBAN_USER_NAME],
                expiresAtEpochSeconds = expiresAtEpochSeconds,
                lastRefreshTimeSeconds = lastRefreshTime,
            )
        }
    }.distinctUntilChanged()

    suspend fun setTimelineLastVisitId(id: String) {
        dataStore.edit {
            it[PREF_TIMELINE_LAST_VISIT_ID] = id
        }
    }

    val timelineLastVisitId = dataStore.data.map { p ->
        p[PREF_TIMELINE_LAST_VISIT_ID]
    }

    suspend fun saveSession(session: AuthSession) {
        dataStore.edit { preferences ->
            val previousUserId = preferences[PREF_DOUBAN_USER_ID]
            if (previousUserId != null && previousUserId != session.userId) {
                preferences.remove(PREF_TIMELINE_LAST_VISIT_ID)
            }
            preferences[PREF_ACCESS_TOKEN] = session.accessToken
            session.userName?.let {
                preferences[PREF_DOUBAN_USER_NAME] = it
            } ?: preferences.remove(PREF_DOUBAN_USER_NAME)
            session.expiresAtEpochSeconds?.let {
                preferences[PREF_EXPIRES_AT] = it
            } ?: preferences.remove(PREF_EXPIRES_AT)
            preferences[PREF_REFRESH_TOKEN] = session.refreshToken
            preferences[PREF_DOUBAN_USER_ID] = session.userId
            preferences[PREF_LAST_REFRESH_TIME] = session.lastRefreshTimeSeconds
        }
    }

    suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(PREF_ACCESS_TOKEN)
            preferences.remove(PREF_DOUBAN_USER_NAME)
            preferences.remove(PREF_EXPIRES_AT)
            preferences.remove(PREF_REFRESH_TOKEN)
            preferences.remove(PREF_DOUBAN_USER_ID)
            preferences.remove(PREF_LAST_REFRESH_TIME)
            preferences.remove(PREF_TIMELINE_LAST_VISIT_ID)
        }
    }
}