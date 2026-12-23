package com.atakandalkiran.androidcountriesapp.ui.savedsettings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atakandalkiran.androidcountriesapp.domain.usecases.SavedSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SavedSettingsViewModel @Inject constructor(
    private val savedSettingsUseCase: SavedSettingsUseCase
) : ViewModel() {

    fun deleteSavedAllCountries() {
        viewModelScope.launch {
            savedSettingsUseCase.deleteAllSavedCountries()
        }
    }
}
