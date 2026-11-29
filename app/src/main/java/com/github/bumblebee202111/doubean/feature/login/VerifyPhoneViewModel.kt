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

    private inline fun updateActiveState(
        transform: (VerifyPhoneMainUiState.Active) -> VerifyPhoneMainUiState.Active,
    ) {
        _uiState.update { state ->
            (state as? VerifyPhoneMainUiState.Active)?.let(transform) ?: state
        }
    }

    fun requestPhoneCode() {
        var started = false
        var captchaSolutionToUse: CaptchaSolution? = null

        _uiState.update { state ->
            started = false
            captchaSolutionToUse = null
            val active = state as? VerifyPhoneMainUiState.Active ?: return@update state
            if (active.isRequestingCode || active.countdownSeconds > 0) return@update state
            started = true
            captchaSolutionToUse = active.captchaSolution
            active.copy(
                isRequestingCode = true,
                isVerifyingCode = false,
            )
        }
        if (!started) return

        viewModelScope.launch {
            when (val result =
                authRepository.requestPhoneCode(
                    userId = userId,
                    captchaSolution = captchaSolutionToUse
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
                updateActiveState { it.copy(countdownSeconds = i) }
                if (i > 0) delay(1000)
            }
        }
    }

    fun updatePhoneCode(newCode: String) {
        updateActiveState {
            it.copy(
                phoneCode = newCode,
                isPhoneCodeValid = newCode.length == 4
            )
        }
    }

    fun verifyPhoneCode() {
        var codeToVerify: String? = null
        var solutionToUse: CaptchaSolution? = null

        _uiState.update { state ->
            codeToVerify = null
            solutionToUse = null
            val active = state as? VerifyPhoneMainUiState.Active ?: return@update state
            if (!active.canVerify) return@update state
            codeToVerify = active.phoneCode
            solutionToUse = active.captchaSolution
            active.copy(isVerifyingCode = true)
        }
        val currentCode = codeToVerify ?: return

        viewModelScope.launch {
            when (val result = authRepository.verifyPhoneCode(
                userId = userId,
                phoneCode = currentCode,
                captchaSolution = solutionToUse
            )) {
                is AppResult.Success -> handleVerificationSuccess(result.data)
                is AppResult.Error -> handleVerificationError(result.error)
            }
        }
    }

    fun verifyCaptcha(solution: CaptchaSolution) {
        updateActiveState {
            it.copy(
                jCaptcha = null,
                captchaSolution = solution,
            )
        }
        requestPhoneCode()
    }

    private fun handleRequestResult(result: RequestPhoneCodeResult) {
        when (result) {
            is RequestPhoneCodeResult.Success -> {
                updateActiveState {
                    it.copy(
                        isCodeSent = true,
                        isRequestingCode = false,
                    )
                }
                startCountdown()
            }

            is RequestPhoneCodeResult.Failed -> {
                snackbarManager.showMessage(result.description.toUiMessage())
                updateActiveState {
                    it.copy(
                        isRequestingCode = false,
                        jCaptcha = result.jCaptcha,
                        captchaSolution = if (result.jCaptcha != null) null else it.captchaSolution,
                    )
                }
            }
        }
    }

    private fun handleRequestError(error: AppError) {
        snackbarManager.showMessage(error.asUiMessage())
        updateActiveState { it.copy(isRequestingCode = false) }
    }

    private fun handleVerificationSuccess(result: VerifyPhoneCodeResult) {
        snackbarManager.showMessage(result.description.toUiMessage())
        when (result) {
            is VerifyPhoneCodeResult.Success -> {
                timerJob?.cancel()
                _uiState.value = VerifyPhoneMainUiState.VerificationSuccess(result.description)
            }

            is VerifyPhoneCodeResult.Failed -> {
                updateActiveState { it.copy(isVerifyingCode = false) }
            }
        }
    }

    private fun handleVerificationError(error: AppError) {
        snackbarManager.showMessage(error.asUiMessage())
        updateActiveState { it.copy(isVerifyingCode = false) }
    }

    @AssistedFactory
    interface Factory {
        fun create(userId: String): VerifyPhoneViewModel
    }
}