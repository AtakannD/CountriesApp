package com.atakandalkiran.androidcountriesapp.ui.saved

import androidx.lifecycle.viewModelScope
import com.atakandalkiran.androidcountriesapp.data.base.BaseViewModel
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.usecases.SavedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SavedViewModel @Inject constructor(
    private val savedUseCase: SavedUseCase
) : BaseViewModel() {

    val countries: StateFlow<List<CountryInfos?>> = savedUseCase
        .getSavedCountries()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun clearSavedCountries(countryInfos: CountryInfos) {
        viewModelScope.launch {
            savedUseCase.removeSavedCountry(countryInfos)
        }
    }
}
