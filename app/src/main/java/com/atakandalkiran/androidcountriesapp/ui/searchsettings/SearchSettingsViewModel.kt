package com.atakandalkiran.androidcountriesapp.ui.searchsettings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atakandalkiran.androidcountriesapp.domain.usecases.SearchSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchSettingsViewModel @Inject constructor(
    private val searchSettingsUseCase: SearchSettingsUseCase
) : ViewModel() {

    fun clearSearchedHistory() {
        viewModelScope.launch {
            searchSettingsUseCase.clearSearchHistory()
        }
    }
}
