package com.github.bumblebee202111.doubean.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.bumblebee202111.doubean.data.auth.AuthRepository
import com.github.bumblebee202111.doubean.data.prefs.PreferenceStorage
import com.github.bumblebee202111.doubean.model.AppTab
import com.github.bumblebee202111.doubean.model.theme.ThemeMode
import com.github.bumblebee202111.doubean.ui.stateInUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferenceStorage: PreferenceStorage,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private data class CoreSettings(
        val enableNotifications: Boolean,
        val themeMode: ThemeMode,
        val useDynamicColor: Boolean,
        val startupTab: AppTab,
    )

    val uiState: StateFlow<SettingsUiState?> = combine(
        combine(
            preferenceStorage.preferToReceiveNotifications,
            preferenceStorage.themeMode,
            preferenceStorage.useDynamicColor,
            preferenceStorage.startupTab,
            ::CoreSettings,
        ),
        preferenceStorage.visibleTabs,
        preferenceStorage.preferToAutoImportSessionAtStartup,
        authRepository.isLoggedIn(),
    ) { core, visibleTabs, autoImportSessionAtStartup, isLoggedIn ->
        SettingsUiState(
            enableNotifications = core.enableNotifications,
            themeMode = core.themeMode,
            useDynamicColor = core.useDynamicColor,
            startupTab = core.startupTab,
            visibleTabs = visibleTabs,
            autoImportSessionAtStartup = autoImportSessionAtStartup,
            isLoggedIn = isLoggedIn,
        )
    }.stateInUi()

    fun toggleEnableNotifications() {
        val current = uiState.value?.enableNotifications ?: return
        viewModelScope.launch {
            preferenceStorage.preferToReceiveNotifications(!current)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferenceStorage.setThemeMode(mode) }
    }

    fun toggleUseDynamicColor() {
        val current = uiState.value?.useDynamicColor ?: return
        viewModelScope.launch { preferenceStorage.setUseDynamicColor(!current) }
    }

    fun setStartupTab(tab: AppTab) {
        viewModelScope.launch { preferenceStorage.setStartupTab(tab) }
    }

    fun setVisibleTabs(tabs: Set<AppTab>) {
        viewModelScope.launch { preferenceStorage.setVisibleTabs(tabs) }
    }

    fun toggleAutoImportSessionAtStartup() {
        val current = uiState.value?.autoImportSessionAtStartup ?: return
        viewModelScope.launch {
            preferenceStorage.preferToAutoImportSessionAtStartup(!current)
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}