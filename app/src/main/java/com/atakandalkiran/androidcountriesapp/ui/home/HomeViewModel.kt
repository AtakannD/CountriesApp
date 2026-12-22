package com.atakandalkiran.androidcountriesapp.ui.home

import androidx.lifecycle.viewModelScope
import com.atakandalkiran.androidcountriesapp.data.Result
import com.atakandalkiran.androidcountriesapp.data.base.BaseViewModel
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.usecases.HomeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Shows the catalog straight from Room. Refreshing downloads the countries into Room;
 * the list updates through the database, never from the network response.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeUseCase: HomeUseCase
) : BaseViewModel() {

    private var refreshJob: Job? = null

    var isChipSelected: Boolean = false

    private val selectedContinent = MutableStateFlow(ALL_CONTINENTS)

    val countryProperties: StateFlow<List<CountryInfos?>?> =
        combine(homeUseCase.observeCountries(), selectedContinent) { countries, continent ->
            if (continent == ALL_CONTINENTS) countries
            else countries.filter { it.continents.contains(continent) }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _navigateToDetail = MutableSharedFlow<CountryInfos?>()
    val navigateToDetail = _navigateToDetail.asSharedFlow()

    /** false only when the download failed and there is nothing in Room to show. */
    private val _connectionSuccess = MutableStateFlow<Boolean?>(true)
    val connectionSuccess = _connectionSuccess.asStateFlow()

    /** Full-screen progress only for the very first download, when Room is empty. */
    private val _loadingStatus = MutableStateFlow<Boolean?>(false)
    val loadingStatus = _loadingStatus.asStateFlow()

    fun filteringViaContinents(selectedContinent: String) {
        isChipSelected = true
        this.selectedContinent.value = selectedContinent.ifEmpty { ALL_CONTINENTS }
    }

    fun doneNavigating() {
        viewModelScope.launch {
            _navigateToDetail.emit(null)
        }
    }

    fun retryConnect() {
        _connectionSuccess.value = true
        refreshCountries()
    }

    fun countryInfosButtonActions(countryInfos: CountryInfos, isFavorite: Boolean) {
        viewModelScope.launch {
            homeUseCase.setSaved(countryInfos, isFavorite)
        }
    }

    /** Called whenever Home becomes visible; only hits the network when the data is stale. */
    fun refreshCountries() {
        if (refreshJob?.isActive == true) return
        serviceFetchingJob = viewModelScope.launch {
            _loadingStatus.value = !homeUseCase.hasLocalCountries()
            val result = homeUseCase.refreshIfStale()
            _loadingStatus.value = false
            // Offline with a filled database is fine: Room already has what we show.
            // Checked after refreshing, because that may have deleted an expired catalog.
            _connectionSuccess.value = result is Result.Success || homeUseCase.hasLocalCountries()
        }.also { refreshJob = it }
    }

    private companion object {
        const val ALL_CONTINENTS = "All"
    }
}
