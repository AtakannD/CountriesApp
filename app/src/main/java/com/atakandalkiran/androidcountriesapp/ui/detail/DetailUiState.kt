package com.atakandalkiran.androidcountriesapp.ui.detail

import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.model.DetailUiModel

data class DetailUiState(
    val country: CountryInfos? = null,
    val items: List<DetailUiModel> = emptyList()
)
