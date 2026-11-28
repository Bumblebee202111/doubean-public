package com.github.bumblebee202111.doubean.data.db.model

import com.github.bumblebee202111.doubean.model.group.GroupNotificationPreferences
import com.github.bumblebee202111.doubean.model.group.TopicSortBy

sealed interface GroupNotificationTarget {
    val groupId: String
    val notificationsEnabled: Boolean
    val sortBy: TopicSortBy
    val maxTopicNotificationsPerFetch: Int
    val notifyOnUpdates: Boolean
    val lastFetchedTimeMillis: Long
}

fun GroupNotificationTarget.toGroupNotificationPreferences() = GroupNotificationPreferences(
    notificationsEnabled = notificationsEnabled,
    sortBy = sortBy,
    maxTopicNotificationsPerFetch = maxTopicNotificationsPerFetch,
    notifyOnUpdates = notifyOnUpdates,
)

fun GroupNotificationPreferences.toGroupNotificationTargetPartialEntity(
    groupId: String,
): GroupGroupNotificationTargetPartialEntity {
    return GroupGroupNotificationTargetPartialEntity(
        groupId = groupId,
        notificationsEnabled = notificationsEnabled,
        sortBy = sortBy,
        maxTopicNotificationsPerFetch = maxTopicNotificationsPerFetch,
        notifyOnUpdates = notifyOnUpdates
    )
}

fun GroupNotificationPreferences.toGroupTabNotificationTargetPartialEntity(
    groupId: String,
    tabId: String,
): GroupTabNotificationTargetPartialEntity {
    return GroupTabNotificationTargetPartialEntity(
        groupId = groupId,
        tabId = tabId,
        notificationsEnabled = notificationsEnabled,
        sortBy = sortBy,
        maxTopicNotificationsPerFetch = maxTopicNotificationsPerFetch,
        notifyOnUpdates = notifyOnUpdates
    )
}