package com.atakandalkiran.androidcountriesapp.ui.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.atakandalkiran.androidcountriesapp.data.Result
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.domain.usecases.HomeUseCase
import com.atakandalkiran.androidcountriesapp.ui.home.HomeUiState.Companion.ALL_CONTINENTS
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Shows the catalog straight from Room. Refreshing downloads the countries into Room;
 * the list updates through the database, never from the network response.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeUseCase: HomeUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private var refreshJob: Job? = null

    /** Kept in the saved state, so the filter survives process death. */
    private val selectedContinent = savedStateHandle.getStateFlow(KEY_CONTINENT, ALL_CONTINENTS)
    private val refreshStatus = MutableStateFlow(RefreshStatus.IDLE)

    val uiState: StateFlow<HomeUiState> = combine(
        homeUseCase.observeCountries(), selectedContinent, refreshStatus
    ) { countries, continent, status ->
        HomeUiState(
            countries = if (continent == ALL_CONTINENTS) countries
            else countries.filter { continent in it.continents },
            selectedContinent = continent,
            refreshStatus = status
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        HomeUiState(selectedContinent = selectedContinent.value)
    )

    fun selectContinent(continent: String) {
        savedStateHandle[KEY_CONTINENT] = continent
    }

    fun setSaved(countryInfos: CountryInfos, saved: Boolean) {
        viewModelScope.launch {
            homeUseCase.setSaved(countryInfos, saved)
        }
    }

    /**
     * Called whenever Home becomes visible and by the retry button; only hits the network
     * when the data is stale.
     */
    fun refreshCountries() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            refreshStatus.value =
                if (homeUseCase.hasLocalCountries()) RefreshStatus.IDLE else RefreshStatus.LOADING
            val result = homeUseCase.refreshIfStale()
            // Offline with a filled database is fine: Room already has what we show.
            // Checked after refreshing, because that may have deleted an expired catalog.
            val hasContent = result is Result.Success || homeUseCase.hasLocalCountries()
            refreshStatus.value = if (hasContent) RefreshStatus.IDLE else RefreshStatus.FAILED
        }
    }

    private companion object {
        const val KEY_CONTINENT = "continent"
    }
}
