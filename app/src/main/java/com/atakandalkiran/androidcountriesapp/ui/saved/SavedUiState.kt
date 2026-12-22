package com.atakandalkiran.androidcountriesapp.ui.saved

import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos

data class SavedUiState(
    val countries: List<CountryInfos> = emptyList()
)
