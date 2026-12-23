package com.atakandalkiran.androidcountriesapp.ui.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.domain.usecases.SavedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SavedViewModel @Inject constructor(
    private val savedUseCase: SavedUseCase
) : ViewModel() {

    val uiState: StateFlow<SavedUiState> = savedUseCase
        .getSavedCountries()
        .map { SavedUiState(countries = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SavedUiState())

    fun removeSavedCountry(countryInfos: CountryInfos) {
        viewModelScope.launch {
            savedUseCase.removeSavedCountry(countryInfos)
        }
    }
}
