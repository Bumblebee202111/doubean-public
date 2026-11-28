package com.github.bumblebee202111.doubean.feature.doulists.mydoulists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.data.auth.AuthRepository
import com.github.bumblebee202111.doubean.data.userdoulist.UserDouListRepository
import com.github.bumblebee202111.doubean.feature.doulists.userdoulists.UserDouListsUiState
import com.github.bumblebee202111.doubean.model.AppResult
import com.github.bumblebee202111.doubean.ui.model.toUiMessage
import com.github.bumblebee202111.doubean.ui.util.asUiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserDouListsViewModel @Inject constructor(
    private val userDouListRepository: UserDouListRepository,
    authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UserDouListsUiState>(UserDouListsUiState.Loading)
    val uiState: StateFlow<UserDouListsUiState> = _uiState.asStateFlow()

    private val retryTrigger = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            combine(
                authRepository.loggedInUserId,
                retryTrigger,
            ) { userId, _ ->
                userId
            }.collectLatest { userId ->
                if (userId == null) {
                    _uiState.value = UserDouListsUiState.Error(R.string.title_unlogin.toUiMessage())
                    return@collectLatest
                }
                _uiState.value = UserDouListsUiState.Loading
                when (val result = userDouListRepository.getUserOwnedDouLists(
                    userId = userId,
                    publicOnly = false
                )) {
                    is AppResult.Success -> {
                        _uiState.value = UserDouListsUiState.Success(result.data)
                    }

                    is AppResult.Error -> {
                        _uiState.value = UserDouListsUiState.Error(result.error.asUiMessage())
                    }
                }
            }
        }
    }

    fun onRetry() {
        retryTrigger.value++
    }
}