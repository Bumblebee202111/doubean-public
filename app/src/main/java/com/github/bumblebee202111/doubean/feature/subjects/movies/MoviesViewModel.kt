package com.github.bumblebee202111.doubean.feature.subjects.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.bumblebee202111.doubean.data.auth.AuthRepository
import com.github.bumblebee202111.doubean.data.subject.SubjectCommonRepository
import com.github.bumblebee202111.doubean.feature.subjects.SubjectModulesUiState
import com.github.bumblebee202111.doubean.model.AppResult
import com.github.bumblebee202111.doubean.model.subject.SubjectModule
import com.github.bumblebee202111.doubean.model.subject.SubjectType
import com.github.bumblebee202111.doubean.ui.stateInUi
import com.github.bumblebee202111.doubean.ui.util.asUiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MoviesViewModel @Inject constructor(
    private val subjectCommonRepository: SubjectCommonRepository,
    authRepository: AuthRepository,
) : ViewModel() {

    private val modulesResult = MutableStateFlow<AppResult<List<SubjectModule>>?>(null)
    private var loadJob: Job? = null

    val modulesUiState: StateFlow<SubjectModulesUiState> = combine(
        authRepository.isLoggedIn(),
        modulesResult,
    ) { isLoggedIn, result ->
        when (result) {
            null -> SubjectModulesUiState.Loading
            is AppResult.Success -> {
                SubjectModulesUiState.Success(modules = result.data, isLoggedIn = isLoggedIn)
            }

            is AppResult.Error -> {
                SubjectModulesUiState.Error(result.error.asUiMessage())
            }
        }
    }.stateInUi(SubjectModulesUiState.Loading)

    init {
        loadModules()
    }

    private fun loadModules() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            modulesResult.value = null
            modulesResult.value = subjectCommonRepository.getSubjectModules(SubjectType.MOVIE)
        }
    }

    fun retry() {
        loadModules()
    }
}
