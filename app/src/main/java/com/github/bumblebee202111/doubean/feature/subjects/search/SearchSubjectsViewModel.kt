package com.github.bumblebee202111.doubean.feature.subjects.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.bumblebee202111.doubean.data.search.SearchHistoryRepository
import com.github.bumblebee202111.doubean.data.subject.SearchSubjectsRepository
import com.github.bumblebee202111.doubean.model.AppResult
import com.github.bumblebee202111.doubean.model.search.SearchType
import com.github.bumblebee202111.doubean.model.subject.SubjectsSearchType
import com.github.bumblebee202111.doubean.ui.common.SnackbarManager
import com.github.bumblebee202111.doubean.ui.model.toUiMessage
import com.github.bumblebee202111.doubean.ui.stateInUi
import com.github.bumblebee202111.doubean.ui.util.asUiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchSubjectsViewModel @Inject constructor(
    private val repository: SearchSubjectsRepository,
    private val searchHistoryRepository: SearchHistoryRepository,
    private val snackbarManager: SnackbarManager,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SearchResultUiState())
    val uiState = _uiState.asStateFlow()

    private var currentJob: Job? = null
    private var lastSubmittedQuery: String = ""

    val searchHistory =
        searchHistoryRepository.getHistory(SearchType.SUBJECTS).stateInUi(emptyList())

    fun onQueryChanged(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
    }

    fun onSearchTriggered(searchInput: String) {
        val trimmedQuery = searchInput.trim()

        if (trimmedQuery.isBlank()) {
            currentJob?.cancel()
            lastSubmittedQuery = ""
            _uiState.value = SearchResultUiState(query = "")
            return
        }

        lastSubmittedQuery = trimmedQuery
        viewModelScope.launch {
            searchHistoryRepository.addSearchTerm(SearchType.SUBJECTS, trimmedQuery)
        }

        performSearch(
            query = trimmedQuery,
            type = null,
            resetTypes = true,
        )
    }

    fun onDeleteHistoryItem(query: String) {
        viewModelScope.launch {
            searchHistoryRepository.deleteSearchTerm(SearchType.SUBJECTS, query)
        }
    }

    fun onClearHistory() {
        viewModelScope.launch {
            searchHistoryRepository.clearHistory(SearchType.SUBJECTS)
        }
    }

    fun onTypeSelected(type: SubjectsSearchType) {
        val currentState = _uiState.value
        if (type == currentState.selectedType && currentState.errorMessage == null) return
        val queryToSearch = lastSubmittedQuery.ifBlank { currentState.query.trim() }
        if (queryToSearch.isBlank()) return

        performSearch(
            query = queryToSearch,
            type = type,
            resetTypes = false,
        )
    }

    fun retry() {
        val currentState = _uiState.value
        val queryToSearch = lastSubmittedQuery.ifBlank { currentState.query.trim() }
        if (queryToSearch.isBlank()) return

        performSearch(
            query = queryToSearch,
            type = currentState.selectedType,
            resetTypes = currentState.types == null,
        )
    }

    private fun performSearch(
        query: String,
        type: SubjectsSearchType?,
        resetTypes: Boolean,
    ) {
        currentJob?.cancel()
        _uiState.update { current ->
            current.copy(
                query = if (resetTypes) query else current.query,
                types = if (resetTypes) null else current.types,
                selectedType = if (resetTypes) null else type,
                isLoading = true,
                errorMessage = null,
            )
        }

        currentJob = viewModelScope.launch {
            when (val result = repository.searchSubjects(query = query, type = type)) {
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.error.asUiMessage(),
                        )
                    }
                }

                is AppResult.Success -> {
                    val (banned, items, types, initialType) = result.data
                    banned?.let {
                        snackbarManager.showMessage(it.toUiMessage())
                    }
                    _uiState.update { current ->
                        current.copy(
                            items = items,
                            types = if (resetTypes) types else current.types,
                            selectedType = if (resetTypes) initialType else type,
                            isLoading = false,
                            errorMessage = null,
                        )
                    }
                }
            }
        }
    }
}
