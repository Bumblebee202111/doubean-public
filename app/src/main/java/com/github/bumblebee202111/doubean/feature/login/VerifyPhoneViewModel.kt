package com.github.bumblebee202111.doubean.feature.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.bumblebee202111.doubean.data.auth.AuthRepository
import com.github.bumblebee202111.doubean.model.AppError
import com.github.bumblebee202111.doubean.model.AppResult
import com.github.bumblebee202111.doubean.model.auth.CaptchaSolution
import com.github.bumblebee202111.doubean.model.auth.RequestPhoneCodeResult
import com.github.bumblebee202111.doubean.model.auth.VerifyPhoneCodeResult
import com.github.bumblebee202111.doubean.ui.common.SnackbarManager
import com.github.bumblebee202111.doubean.ui.model.toUiMessage
import com.github.bumblebee202111.doubean.ui.util.asUiMessage
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = VerifyPhoneViewModel.Factory::class)
class VerifyPhoneViewModel @AssistedInject constructor(
    private val authRepository: AuthRepository,
    private val snackbarManager: SnackbarManager,
    @Assisted val userId: String,
) : ViewModel() {

    private val _uiState = MutableStateFlow<VerifyPhoneMainUiState>(
        VerifyPhoneMainUiState.Active()
    )
    val uiState: StateFlow<VerifyPhoneMainUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    private fun activeState(): VerifyPhoneMainUiState.Active? {
        return _uiState.value as? VerifyPhoneMainUiState.Active
    }

    fun requestPhoneCode() {
        val currentState = activeState() ?: return
        if (currentState.isRequestingCode || currentState.countdownSeconds > 0) return

        viewModelScope.launch {
            _uiState.value = currentState.copy(
                isRequestingCode = true,
                isVerifyingCode = false,
                message = null,
                error = null
            )
            when (val result =
                authRepository.requestPhoneCode(
                    userId = userId,
                    captchaSolution = currentState.captchaSolution
                )) {
                is AppResult.Success -> handleRequestResult(result.data)
                is AppResult.Error -> handleRequestError(result.error)
            }
        }
    }

    private fun startCountdown() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            for (i in 60 downTo 0) {
                _uiState.update {
                    (it as? VerifyPhoneMainUiState.Active)?.copy(countdownSeconds = i) ?: it
                }
                if (i > 0) delay(1000)
            }
        }
    }

    fun updatePhoneCode(newCode: String) {
        activeState()?.let { currentState ->
            _uiState.value = currentState.copy(
                phoneCode = newCode,
                isPhoneCodeValid = newCode.length == 4
            )
        }
    }

    fun verifyPhoneCode() {
        val currentState = activeState() ?: return
        if (currentState.isVerifyingCode) return
        val currentCode = currentState.phoneCode.takeIf {
            currentState.isPhoneCodeValid && currentState.isCodeSent
        } ?: return
        val solution = currentState.captchaSolution

        if (currentState.jCaptcha != null && solution == null) {
            return
        }

        viewModelScope.launch {
            _uiState.value = currentState.copy(
                isVerifyingCode = true,
                error = null
            )
            when (val result = authRepository.verifyPhoneCode(
                userId = userId,
                phoneCode = currentCode,
                captchaSolution = solution
            )) {
                is AppResult.Success -> handleVerificationSuccess(result.data)
                is AppResult.Error -> handleVerificationError(result.error)
            }
        }
    }

    fun verifyCaptcha(solution: CaptchaSolution) {
        val currentState = activeState() ?: return
        _uiState.value = currentState.copy(
            jCaptcha = null,
            captchaSolution = solution,
            error = null
        )
        requestPhoneCode()
    }

    private fun handleRequestResult(result: RequestPhoneCodeResult) {
        val currentState = activeState() ?: return
        when (result) {
            is RequestPhoneCodeResult.Success -> {
                _uiState.value = currentState.copy(
                    isCodeSent = true,
                    isRequestingCode = false,
                    message = result.description
                )
                startCountdown()
            }

            is RequestPhoneCodeResult.Failed -> {
                snackbarManager.showMessage(result.description.toUiMessage())
                _uiState.value = currentState.copy(
                    isRequestingCode = false,
                    jCaptcha = result.jCaptcha,
                    captchaSolution = if (result.jCaptcha != null) null else currentState.captchaSolution,
                    message = result.description
                )
            }
        }
    }

    private fun handleRequestError(error: AppError) {
        val currentState = activeState() ?: return
        snackbarManager.showMessage(error.asUiMessage())
        _uiState.value = currentState.copy(
            isRequestingCode = false,
            error = error
        )
    }

    private fun handleVerificationSuccess(result: VerifyPhoneCodeResult) {
        val currentState = activeState() ?: return
        snackbarManager.showMessage(result.description.toUiMessage())
        _uiState.value = when (result) {
            is VerifyPhoneCodeResult.Success -> {
                VerifyPhoneMainUiState.VerificationSuccess(
                    result.description
                )
            }

            is VerifyPhoneCodeResult.Failed -> {
                currentState.copy(
                    isVerifyingCode = false,
                    message = result.description
                )
            }
        }
    }

    private fun handleVerificationError(error: AppError) {
        val currentState = activeState() ?: return
        snackbarManager.showMessage(error.asUiMessage())
        _uiState.value = currentState.copy(
            isVerifyingCode = false,
            error = error
        )
    }

    @AssistedFactory
    interface Factory {
        fun create(userId: String): VerifyPhoneViewModel
    }
}