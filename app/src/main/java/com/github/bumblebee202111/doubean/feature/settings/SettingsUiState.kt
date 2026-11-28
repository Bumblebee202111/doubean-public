package com.github.bumblebee202111.doubean.feature.settings

import com.github.bumblebee202111.doubean.model.theme.ThemeMode

data class SettingsUiState(
    val enableNotifications: Boolean,
    val themeMode: ThemeMode,
    val useDynamicColor: Boolean,
    val startupTab: String,
    val visibleTabs: Set<String>,
    val autoImportSessionAtStartup: Boolean,
    val isLoggedIn: Boolean,
)