package com.atakandalkiran.androidcountriesapp.ui.detail

import androidx.lifecycle.ViewModel
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos.NullValueMessages.NO_BORDER_COUNTRY_MSG
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos.NullValueMessages.NO_CAPITAL_CITY_MSG
import com.atakandalkiran.androidcountriesapp.data.model.DetailHeaderModel
import com.atakandalkiran.androidcountriesapp.data.model.DetailItemModel
import com.atakandalkiran.androidcountriesapp.data.model.DetailUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    fun setCountry(country: CountryInfos) {
        _uiState.value = DetailUiState(country = country, items = country.toDetailItems())
    }

    /** A header row followed by a value row for every property. */
    private fun CountryInfos.toDetailItems(): List<DetailUiModel> = listOf(
        Titles.TXT_CONTINENT to continents.joinToString(),
        Titles.TXT_REGION to countryRegion,
        Titles.TXT_SUBREGION to countrySubregion,
        Titles.TXT_BORDERS to (borders?.joinToString() ?: NO_BORDER_COUNTRY_MSG),
        Titles.TXT_IS_LANDLOCKED to isLandlocked,
        Titles.TXT_CAPITAL_CITY to (capital?.joinToString() ?: NO_CAPITAL_CITY_MSG),
        Titles.TXT_DEMONYMS to countryDemonyms,
        Titles.TXT_IS_INDEPENDENT to isIndependent,
        Titles.TXT_IS_UN_MEMBER to isUnMember,
        Titles.TXT_AREA to countryArea,
        Titles.TXT_POPULATION to countryPopulation,
        Titles.TXT_TIMEZONES to timezones.joinToString(),
        Titles.TXT_DRIVING_SIDE to trafficSide,
        Titles.TXT_CALLING_CODE to telefonDomain,
        Titles.TXT_ISO_3166_CODE to cca2.toString(),
        Titles.TXT_INTERNET_DOMAINS to tld.joinToString()
    ).flatMapIndexed { index, (title, value) ->
        listOf(
            DetailHeaderModel(id = 2 * index, title = title),
            DetailItemModel(id = 2 * index + 1, item = value)
        )
    }
}
