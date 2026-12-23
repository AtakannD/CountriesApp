package com.atakandalkiran.androidcountriesapp.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.model.SearchHistoryModel
import com.atakandalkiran.androidcountriesapp.domain.usecases.SearchUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Search is a local Room query: no network round trip per keyword, works offline,
 * and results reflect saved state live.
 */
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchUseCase: SearchUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    /** The current search; keeps running to deliver live updates of its results. */
    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            searchUseCase.getSearchedCountries().collect { history ->
                _uiState.update { it.copy(history = history) }
            }
        }
    }

    fun search(keyword: String) {
        val trimmed = keyword.trim()
        saveToHistory(trimmed)

        searchJob?.cancel()
        _uiState.update { it.copy(content = SearchContent.LOADING) }
        searchJob = viewModelScope.launch {
            // Normally a no-op: Home has already refreshed Room.
            if (!searchUseCase.ensureCountries()) {
                _uiState.update { it.copy(content = SearchContent.UNAVAILABLE) }
                return@launch
            }
            searchUseCase.searchCountries(trimmed).collect { results ->
                _uiState.update { it.copy(content = SearchContent.RESULTS, results = results) }
            }
        }
    }

    /** Leaves the current search, even if it is still loading. */
    fun showHistory() {
        searchJob?.cancel()
        _uiState.update { it.copy(content = SearchContent.HISTORY) }
    }

    fun setSaved(countryInfos: CountryInfos, saved: Boolean) {
        viewModelScope.launch {
            searchUseCase.setSaved(countryInfos, saved)
        }
    }

    fun removeFromHistory(historyItem: SearchHistoryModel) {
        viewModelScope.launch {
            searchUseCase.clearSearchHistoryCountries(historyItem)
        }
    }

    private fun saveToHistory(keyword: String) {
        if (keyword.isEmpty() || uiState.value.history.any { it.searchedKeyword == keyword }) return
        viewModelScope.launch {
            searchUseCase.saveSearchKeyword(SearchHistoryModel(0, keyword))
        }
    }
}
