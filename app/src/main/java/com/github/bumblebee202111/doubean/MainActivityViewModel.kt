package com.github.bumblebee202111.doubean

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.bumblebee202111.doubean.data.auth.AuthRepository
import com.github.bumblebee202111.doubean.data.prefs.PreferenceStorage
import com.github.bumblebee202111.doubean.data.user.UserRepository
import com.github.bumblebee202111.doubean.domain.usecase.ObserveCurrentUserUseCase
import com.github.bumblebee202111.doubean.model.AppResult
import com.github.bumblebee202111.doubean.model.AppTab
import com.github.bumblebee202111.doubean.model.auth.AuthSession
import com.github.bumblebee202111.doubean.model.auth.AuthSessionEvent
import com.github.bumblebee202111.doubean.model.theme.ThemeMode
import com.github.bumblebee202111.doubean.ui.common.SnackbarManager
import com.github.bumblebee202111.doubean.ui.component.RexxarWebViewPool
import com.github.bumblebee202111.doubean.ui.stateInUi
import com.github.bumblebee202111.doubean.ui.util.asUiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface MainActivityUiState {
    data object Loading : MainActivityUiState
    data class Ready(
        val startupTab: AppTab,
        val visibleTabs: Set<AppTab>,
        val themeMode: ThemeMode,
        val useDynamicColor: Boolean,
    ) : MainActivityUiState
}

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    preferenceStorage: PreferenceStorage,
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
            startupTab = startupTab,
            visibleTabs = visibleTabs,
            themeMode = themeMode,
            useDynamicColor = useDynamicColor,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = MainActivityUiState.Loading,
    )

    val authSession: StateFlow<AuthSession?> = authRepository.authSession

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentUser = observeCurrentUserUseCase().stateInUi()

    init {
        viewModelScope.launch {
            authRepository.sessionEvents.collect { event ->
                when (event) {
                    is AuthSessionEvent.SessionExpired -> {
                        RexxarWebViewPool.destroyAll()
                        snackbarManager.showMessage(event.error.asUiMessage())
                    }

                    AuthSessionEvent.SessionCleared,
                    is AuthSessionEvent.AccountChanged,
                        -> {
                        RexxarWebViewPool.destroyAll()
                    }
                }
            }
        }

        viewModelScope.launch {
            authRepository.initializeSessionOnStartup()
            authRepository.loggedInUserId
                .filterNotNull()
                .collectLatest { userId ->
                    val hasCachedUser = userRepository.getCachedUser(userId).first() != null
                    val userResult = userRepository.fetchUser(userId)
                    if (userResult is AppResult.Error &&
                        !hasCachedUser &&
                        authRepository.authSession.value?.userId == userId
                    ) {
                        snackbarManager.showMessage(userResult.error.asUiMessage())
                    }
                }
        }
    }
}