package com.github.bumblebee202111.doubean.feature.doulists.createddoulists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.bumblebee202111.doubean.data.auth.AuthRepository
import com.github.bumblebee202111.doubean.data.userdoulist.UserDouListRepository
import com.github.bumblebee202111.doubean.feature.doulists.userdoulists.UserDouListsUiState
import com.github.bumblebee202111.doubean.model.AppResult
import com.github.bumblebee202111.doubean.ui.util.asUiMessage
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = CreatedDouListsViewModel.Factory::class)
class CreatedDouListsViewModel @AssistedInject constructor(
    private val userDouListRepository: UserDouListRepository,
    authRepository: AuthRepository,
    @Assisted val userId: String,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UserDouListsUiState>(UserDouListsUiState.Loading)
    val uiState: StateFlow<UserDouListsUiState> = _uiState.asStateFlow()

    private val retryTrigger = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            combine(
                authRepository.loggedInUserId,
                retryTrigger,
            ) { loggedInUserId, _ -> loggedInUserId }.collectLatest { loggedInUserId ->
                _uiState.value = UserDouListsUiState.Loading
                val isViewingOwnLists = (loggedInUserId != null && loggedInUserId == userId)
                when (val result =
                    userDouListRepository.getUserOwnedDouLists(
                        userId = userId,
                        publicOnly = !isViewingOwnLists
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

    @AssistedFactory
    interface Factory {
        fun create(userId: String): CreatedDouListsViewModel
    }
}