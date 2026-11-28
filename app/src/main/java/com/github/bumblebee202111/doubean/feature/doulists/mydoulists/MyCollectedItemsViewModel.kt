package com.github.bumblebee202111.doubean.feature.doulists.mydoulists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.bumblebee202111.doubean.R
import com.github.bumblebee202111.doubean.data.auth.AuthRepository
import com.github.bumblebee202111.doubean.data.userdoulist.UserDouListRepository
import com.github.bumblebee202111.doubean.data.usersubject.UserSubjectRepository
import com.github.bumblebee202111.doubean.feature.doulists.common.DouListStateHelper
import com.github.bumblebee202111.doubean.model.AppResult
import com.github.bumblebee202111.doubean.model.subject.MarkableSubject
import com.github.bumblebee202111.doubean.model.subject.SubjectInterestStatus
import com.github.bumblebee202111.doubean.ui.common.SnackbarManager
import com.github.bumblebee202111.doubean.ui.model.toUiMessage
import com.github.bumblebee202111.doubean.ui.stateInUi
import com.github.bumblebee202111.doubean.ui.util.asUiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyCollectedItemsViewModel @Inject constructor(
    authRepository: AuthRepository,
    private val userDouListRepository: UserDouListRepository,
    private val userSubjectRepository: UserSubjectRepository,
    private val snackbarManager: SnackbarManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyCollectedItemsUiState())
    val uiState = _uiState.asStateFlow()

    val isLoggedIn = authRepository.isLoggedIn().stateInUi(false)

    private val retryTrigger = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            combine(
                authRepository.loggedInUserId,
                retryTrigger,
            ) { userId, _ -> userId }.collectLatest { loggedInUserId ->
                if (loggedInUserId == null) {
                    _uiState.value = MyCollectedItemsUiState(
                        isLoading = false,
                        items = emptyList(),
                        errorMessage = R.string.title_unlogin.toUiMessage(),
                    )
                    return@collectLatest
                }

                _uiState.update { it.copy(isLoading = true, errorMessage = null) }

                when (val result = userDouListRepository.getUserDouListPosts(loggedInUserId)) {
                    is AppResult.Success -> {
                        _uiState.update {
                            it.copy(isLoading = false, items = result.data, errorMessage = null)
                        }
                    }

                    is AppResult.Error -> {
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = result.error.asUiMessage())
                        }
                    }
                }
            }
        }
    }

    fun fetchMyCollectedItems() {
        retryTrigger.value++
    }

    fun markSubject(subject: MarkableSubject) {
        viewModelScope.launch {
            when (val result = userSubjectRepository.addSubjectToInterests(
                type = subject.type,
                id = subject.id,
                newStatus = SubjectInterestStatus.MARK_STATUS_MARK
            )) {
                is AppResult.Success -> {
                    val updatedSubjectWithInterest = result.data
                    _uiState.update { currentUiState ->
                        currentUiState.copy(
                            items = DouListStateHelper.getUpdatedListWithNewInterest(
                                currentItems = currentUiState.items,
                                updatedSubjectWithInterest = updatedSubjectWithInterest
                            )
                        )
                    }
                }

                is AppResult.Error -> {
                    snackbarManager.showMessage(result.error.asUiMessage())
                }
            }
        }
    }
}