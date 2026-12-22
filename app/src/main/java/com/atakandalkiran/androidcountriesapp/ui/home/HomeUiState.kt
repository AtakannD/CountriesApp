package com.atakandalkiran.androidcountriesapp.ui.home

import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos

data class HomeUiState(
    /** Already filtered by [selectedContinent]. */
    val countries: List<CountryInfos> = emptyList(),
    val selectedContinent: String = ALL_CONTINENTS,
    val refreshStatus: RefreshStatus = RefreshStatus.IDLE
) {
    companion object {
        const val ALL_CONTINENTS = "All"
    }
}

enum class RefreshStatus {
    /** Room has something to show, whether or not a refresh is running. */
    IDLE,

    /** The very first download, when Room is empty. */
    LOADING,

    /** The download failed and there is nothing in Room to show. */
    FAILED
}
