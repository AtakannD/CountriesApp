package com.atakandalkiran.androidcountriesapp.ui.search

import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.model.SearchHistoryModel

data class SearchUiState(
    val content: SearchContent = SearchContent.HISTORY,
    val history: List<SearchHistoryModel> = emptyList(),
    val results: List<CountryInfos> = emptyList()
)

/** What the search screen is showing below the search field. */
enum class SearchContent {
    HISTORY,
    LOADING,
    RESULTS,

    /** There is no catalog to search and it could not be downloaded. */
    UNAVAILABLE
}
