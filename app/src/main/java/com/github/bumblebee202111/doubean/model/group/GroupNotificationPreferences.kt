package com.github.bumblebee202111.doubean.model.group

data class GroupNotificationPreferences(
    val notificationsEnabled: Boolean,
    val sortBy: TopicSortBy,
    val maxTopicNotificationsPerFetch: Int,
    val notifyOnUpdates: Boolean,
)