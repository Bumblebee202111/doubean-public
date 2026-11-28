package com.github.bumblebee202111.doubean

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.bumblebee202111.doubean.data.auth.AuthRepository
import com.github.bumblebee202111.doubean.data.prefs.PreferenceStorage
import com.github.bumblebee202111.doubean.data.user.UserRepository
import com.github.bumblebee202111.doubean.domain.usecase.ObserveCurrentUserUseCase
import com.github.bumblebee202111.doubean.model.AppResult
import com.github.bumblebee202111.doubean.model.theme.ThemeMode
import com.github.bumblebee202111.doubean.ui.common.SnackbarManager
import com.github.bumblebee202111.doubean.ui.stateInUi
import com.github.bumblebee202111.doubean.ui.util.asUiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface MainActivityUiState {
    data object Loading : MainActivityUiState
    data class Ready(
        val startupTabName: String,
        val visibleTabNames: Set<String>,
        val themeMode: ThemeMode,
        val useDynamicColor: Boolean,
    ) : MainActivityUiState
}

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    private val preferenceStorage: PreferenceStorage,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val snackbarManager: SnackbarManager,
    observeCurrentUserUseCase: ObserveCurrentUserUseCase,
) : ViewModel() {
    val enableNotifications: Flow<Boolean> =
        preferenceStorage.preferToReceiveNotifications.distinctUntilChanged()

    val uiState: StateFlow<MainActivityUiState> = combine(
        preferenceStorage.startupTab,
        preferenceStorage.visibleTabs,
        preferenceStorage.themeMode,
        preferenceStorage.useDynamicColor,
    ) { startupTab, visibleTabs, themeMode, useDynamicColor ->
        MainActivityUiState.Ready(
            startupTabName = startupTab,
            visibleTabNames = visibleTabs,
            themeMode = themeMode,
            useDynamicColor = useDynamicColor,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = MainActivityUiState.Loading,
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentUser = observeCurrentUserUseCase().stateInUi()

    private fun autoImportSessionIfEnabled() {
        viewModelScope.launch {
            if (preferenceStorage.preferToAutoImportSessionAtStartup.first()) {
                authRepository.syncSessionFromDoubanPrefs()
            }
        }
    }

    private fun checkAndRefreshToken() {
        viewModelScope.launch {
            val result = authRepository.checkAndRefreshToken()
            if (result is AppResult.Error && authRepository.isLoggedIn().first()) {
                snackbarManager.showMessage(result.error.asUiMessage())
            }
        }
    }

    private fun refreshUser() {
        viewModelScope.launch {
            val currentUserId = authRepository.loggedInUserId.first()
            if (currentUserId != null) {
                val userResult = userRepository.fetchUser(currentUserId)
                if (userResult is AppResult.Error) {
                    snackbarManager.showMessage(userResult.error.asUiMessage())
                }
            }
        }
    }

    init {
        autoImportSessionIfEnabled()
        checkAndRefreshToken()
        refreshUser()
    }
}