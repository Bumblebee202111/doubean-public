package com.github.bumblebee202111.doubean.feature.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.data.auth.AuthRepository
import com.github.bumblebee202111.doubean.model.ApiError
import com.github.bumblebee202111.doubean.model.AppResult
import com.github.bumblebee202111.doubean.ui.common.SnackbarManager
import com.github.bumblebee202111.doubean.ui.model.toUiMessage
import com.github.bumblebee202111.doubean.ui.util.asUiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface LoginNavigationEvent {
    data object NavigateBack : LoginNavigationEvent
    data class OpenSolutionUri(val uri: String) : LoginNavigationEvent
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val snackbarManager: SnackbarManager,
) : ViewModel() {

    var phoneNumber by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    private val _isFormValid = MutableStateFlow(false)
    val isFormValid: StateFlow<Boolean> = _isFormValid.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _navigationEvents = Channel<LoginNavigationEvent>(Channel.BUFFERED)
    val navigationEvents = _navigationEvents.receiveAsFlow()

    fun triggerAutoImport() {
        if (_isLoading.value) return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val success = authRepository.syncSessionFromDoubanPrefs()
                if (success) {
                    _navigationEvents.send(LoginNavigationEvent.NavigateBack)
                } else {
                    snackbarManager.showMessage(R.string.error_import_failed.toUiMessage())
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loginWithDoubanSession(sessionPref: String) {
        if (_isLoading.value) return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val success = authRepository.loginWithDoubanSessionPref(sessionPref)
                if (success) {
                    _navigationEvents.send(LoginNavigationEvent.NavigateBack)
                } else {
                    snackbarManager.showMessage(R.string.error_import_failed.toUiMessage())
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun login() {
        if (_isLoading.value || !_isFormValid.value) return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                when (val sessionResult = authRepository.login(phoneNumber, password)) {
                    is AppResult.Success -> {
                        _navigationEvents.send(LoginNavigationEvent.NavigateBack)
                    }

                    is AppResult.Error -> {
                        val error = sessionResult.error
                        val solutionUri = (error as? ApiError)?.solutionUri
                        snackbarManager.showMessage(error.asUiMessage())
                        if (!solutionUri.isNullOrBlank()) {
                            _navigationEvents.send(LoginNavigationEvent.OpenSolutionUri(solutionUri))
                        }
                    }
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updatePhoneNumber(phoneNumberInput: String) {
        this.phoneNumber = phoneNumberInput
        updateFormValid()
    }

    fun updatePassword(passwordInput: String) {
        this.password = passwordInput
        updateFormValid()
    }

    private fun updateFormValid() {
        _isFormValid.value = phoneNumber.length == 11 && password.length >= 6
    }
}
