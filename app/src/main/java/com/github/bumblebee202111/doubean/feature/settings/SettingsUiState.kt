package com.github.bumblebee202111.doubean.feature.settings

import com.github.bumblebee202111.doubean.model.AppTab
import com.github.bumblebee202111.doubean.model.theme.ThemeMode

data class SettingsUiState(
    val enableNotifications: Boolean,
    val themeMode: ThemeMode,
    val useDynamicColor: Boolean,
    val startupTab: AppTab,
    val visibleTabs: Set<AppTab>,
    val autoImportSessionAtStartup: Boolean,
    val isLoggedIn: Boolean,
)