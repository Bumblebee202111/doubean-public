package com.github.bumblebee202111.doubean.feature.userprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.bumblebee202111.doubean.data.auth.AuthRepository
import com.github.bumblebee202111.doubean.data.user.UserRepository
import com.github.bumblebee202111.doubean.data.usersubject.UserSubjectRepository
import com.github.bumblebee202111.doubean.model.AppResult
import com.github.bumblebee202111.doubean.model.user.HiddenTypeInProfile
import com.github.bumblebee202111.doubean.ui.common.SnackbarManager
import com.github.bumblebee202111.doubean.ui.model.toUiMessage
import com.github.bumblebee202111.doubean.ui.util.asUiMessage
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = UserProfileViewModel.Factory::class)
class UserProfileViewModel @AssistedInject constructor(
    authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val userSubjectRepository: UserSubjectRepository,
    private val snackbarManager: SnackbarManager,
    @Assisted private val navigatedUserId: String?,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserProfileUiState(isLoading = true))
    val uiState: StateFlow<UserProfileUiState> = _uiState.asStateFlow()

    private val retryTrigger = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            combine(
                authRepository.loggedInUserId,
                retryTrigger,
            ) { loggedInUserId, _ ->
                loggedInUserId
            }.collectLatest { loggedInUserId ->
                val isTargetingCurrentUser = navigatedUserId == null
                val targetUserId = if (isTargetingCurrentUser) loggedInUserId else navigatedUserId

                _uiState.update {
                    it.copy(
                        isTargetingCurrentUser = isTargetingCurrentUser,
                        isLoggedIn = loggedInUserId != null,
                    )
                }

                if (targetUserId != null) {
                    loadUserProfile(targetUserId)
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            user = null,
                            communityContribution = null,
                            profileSubjects = null,
                            errorMessage = null,
                        )
                    }
                }
            }
        }
    }

    private suspend fun loadUserProfile(userIdToFetch: String) {
        val isSameUser = _uiState.value.user?.id == userIdToFetch
        _uiState.update {
            if (isSameUser) {
                it.copy(isLoading = true, errorMessage = null)
            } else {
                it.copy(
                    isLoading = true,
                    user = null,
                    communityContribution = null,
                    profileSubjects = null,
                    errorMessage = null,
                )
            }
        }

            when (val userResult = userRepository.getUserDetail(userIdToFetch)) {
                is AppResult.Success -> {
                    val fetchedUser = userResult.data
                    
                    val isInterestHidden =
                        fetchedUser.hiddenTypesInProfile.contains(HiddenTypeInProfile.INTEREST)

                    _uiState.update {
                        it.copy(
                            user = fetchedUser,
                            communityContribution = if (fetchedUser.hasCommunityContribution) it.communityContribution else null,
                            profileSubjects = if (isInterestHidden) null else it.profileSubjects,
                            errorMessage = null,
                        )
                    }

                    coroutineScope {
                        val contributionsDeferred = if (fetchedUser.hasCommunityContribution) {
                            async { userRepository.getUserCommunityContributions(userIdToFetch) }
                        } else null

                        val subjectsDeferred = if (!isInterestHidden) {
                            async { userSubjectRepository.getUserSubjects(userIdToFetch) }
                        } else null

                        val contributionsResult = contributionsDeferred?.await()
                        val subjectsResult = subjectsDeferred?.await()

                        val contribution = when (contributionsResult) {
                            is AppResult.Success -> contributionsResult.data
                            is AppResult.Error -> {
                                snackbarManager.showMessage(contributionsResult.error.asUiMessage())
                                null
                            }

                            null -> null
                        }

                        val profileSubjects = when (subjectsResult) {
                            is AppResult.Success -> {
                                val subjects = subjectsResult.data
                                val isCurrentUser = _uiState.value.isTargetingCurrentUser
                                
                                if (subjects.isEmpty() && !isCurrentUser) null else subjects
                            }

                            is AppResult.Error, null -> null
                        }

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                communityContribution = contribution,
                                profileSubjects = profileSubjects,
                            )
                        }
                    }
                }

                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            user = if (it.user?.id == userIdToFetch) it.user else null,
                            communityContribution = null,
                            profileSubjects = null,
                            errorMessage = userResult.error.asUiMessage(),
                        )
                }
            }
        }
    }

    fun retry() {
        retryTrigger.value++
    }

    fun showInfoMessage(message: String) {
        snackbarManager.showMessage(message.toUiMessage())
    }

    @AssistedFactory
    interface Factory {
        fun create(navigatedUserId: String?): UserProfileViewModel
    }
}