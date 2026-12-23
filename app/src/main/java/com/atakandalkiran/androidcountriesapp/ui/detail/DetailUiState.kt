package com.atakandalkiran.androidcountriesapp.ui.detail

import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos

data class DetailUiState(
    /** Null until Room has delivered the country. */
    val country: CountryInfos? = null,
    val items: List<DetailItem> = emptyList()
)

/** A property of the country, e.g. "Region:" and "Europe". */
data class DetailItem(val title: String, val value: String)
