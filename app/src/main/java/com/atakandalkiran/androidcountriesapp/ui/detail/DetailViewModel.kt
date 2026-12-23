package com.atakandalkiran.androidcountriesapp.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos.NullValueMessages.NO_BORDER_COUNTRY_MSG
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos.NullValueMessages.NO_CAPITAL_CITY_MSG
import com.atakandalkiran.androidcountriesapp.domain.usecases.DetailUseCase
import com.atakandalkiran.androidcountriesapp.ui.navigation.DetailDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    detailUseCase: DetailUseCase
) : ViewModel() {

    /** Keeps showing the country while an expired catalog is being replaced. */
    val uiState: StateFlow<DetailUiState> = detailUseCase
        .observeCountry(savedStateHandle.toRoute<DetailDestination>().countryName)
        .filterNotNull()
        .map { DetailUiState(country = it, items = it.toDetailItems()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState())

    private fun CountryInfos.toDetailItems(): List<DetailItem> = listOf(
        DetailItem(Titles.TXT_CONTINENT, continents.joinToString()),
        DetailItem(Titles.TXT_REGION, countryRegion),
        DetailItem(Titles.TXT_SUBREGION, countrySubregion),
        DetailItem(Titles.TXT_BORDERS, borders?.joinToString() ?: NO_BORDER_COUNTRY_MSG),
        DetailItem(Titles.TXT_IS_LANDLOCKED, isLandlocked),
        DetailItem(Titles.TXT_CAPITAL_CITY, capital?.joinToString() ?: NO_CAPITAL_CITY_MSG),
        DetailItem(Titles.TXT_DEMONYMS, countryDemonyms),
        DetailItem(Titles.TXT_IS_INDEPENDENT, isIndependent),
        DetailItem(Titles.TXT_IS_UN_MEMBER, isUnMember),
        DetailItem(Titles.TXT_AREA, countryArea),
        DetailItem(Titles.TXT_POPULATION, countryPopulation),
        DetailItem(Titles.TXT_TIMEZONES, timezones.joinToString()),
        DetailItem(Titles.TXT_DRIVING_SIDE, trafficSide),
        DetailItem(Titles.TXT_CALLING_CODE, telefonDomain),
        DetailItem(Titles.TXT_ISO_3166_CODE, cca2.toString()),
        DetailItem(Titles.TXT_INTERNET_DOMAINS, tld.joinToString())
    )
}
