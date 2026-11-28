package com.github.bumblebee202111.doubean.feature.subjects.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.bumblebee202111.doubean.data.subject.SubjectCommonRepository
import com.github.bumblebee202111.doubean.feature.subjects.SubjectModulesUiState
import com.github.bumblebee202111.doubean.model.AppResult
import com.github.bumblebee202111.doubean.model.subject.SubjectType
import com.github.bumblebee202111.doubean.ui.util.asUiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MoviesViewModel @Inject constructor(
    private val subjectCommonRepository: SubjectCommonRepository,
) : ViewModel() {

    private val _modulesUiState =
        MutableStateFlow<SubjectModulesUiState>(SubjectModulesUiState.Loading)
    val modulesUiState: StateFlow<SubjectModulesUiState> = _modulesUiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadModules()
    }

    private fun loadModules() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _modulesUiState.value = SubjectModulesUiState.Loading
            _modulesUiState.value =
                when (val result = subjectCommonRepository.getSubjectModules(SubjectType.MOVIE)) {
                    is AppResult.Success -> SubjectModulesUiState.Success(modules = result.data)
                    is AppResult.Error -> SubjectModulesUiState.Error(result.error.asUiMessage())
                }
        }
    }

    fun retry() {
        loadModules()
    }
}
