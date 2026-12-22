package com.atakandalkiran.androidcountriesapp.ui.search

import androidx.lifecycle.viewModelScope
import com.atakandalkiran.androidcountriesapp.data.Result
import com.atakandalkiran.androidcountriesapp.data.base.BaseViewModel
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.model.SearchHistoryModel
import com.atakandalkiran.androidcountriesapp.data.usecases.SearchUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Search is a local Room query: no network round trip per keyword, works offline,
 * and results reflect saved state live.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchUseCase: SearchUseCase
) : BaseViewModel() {

    val searchHistory: StateFlow<List<SearchHistoryModel>> = searchUseCase
        .getSearchedCountries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf())

    /** false: show history, null: show results, true: searching / nothing to show. */
    private val _searchStatus = MutableStateFlow<Boolean?>(false)
    val searchStatus = _searchStatus.asStateFlow()

    private val searchQuery = MutableStateFlow("")

    val countries: StateFlow<List<CountryInfos?>> = searchQuery
        .flatMapLatest { searchUseCase.searchCountries(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _searchProgressStatus = MutableStateFlow<Boolean?>(false)
    val searchProgressStatus = _searchProgressStatus.asStateFlow()

    fun saveSearchedCountry(keyword: String) {
        val trimmed = keyword.trim()
        if (trimmed.isNotEmpty() && searchHistory.value.none { it.searchedKeyword == trimmed }) {
            viewModelScope.launch {
                searchUseCase.saveSearchKeyword(SearchHistoryModel(0, trimmed))
            }
        }
        search(trimmed)
    }

    private fun search(keyword: String) {
        setSearchStatus(true)
        serviceFetchingJob = viewModelScope.launch {
            // Normally a no-op: Home has already filled Room. Only downloads on an empty DB.
            _searchProgressStatus.value = true
            val ready = searchUseCase.ensureCountries()
            _searchProgressStatus.value = false
            searchQuery.value = keyword
            setSearchStatus(if (ready is Result.Success) null else true)
        }
    }

    fun countryInfosButtonActions(countryInfos: CountryInfos, status: Boolean) {
        viewModelScope.launch {
            searchUseCase.setSaved(countryInfos, status)
        }
    }

    fun setSearchStatus(status: Boolean?) {
        _searchStatus.value = status
    }

    fun clearSearchedCountries(searchedKeyword: SearchHistoryModel) {
        viewModelScope.launch {
            searchUseCase.clearSearchHistoryCountries(searchedKeyword)
        }
    }
}
