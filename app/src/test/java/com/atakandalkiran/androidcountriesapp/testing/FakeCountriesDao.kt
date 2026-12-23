package com.atakandalkiran.androidcountriesapp.testing

import com.atakandalkiran.androidcountriesapp.data.local.CountriesDao
import com.atakandalkiran.androidcountriesapp.data.model.CatalogState
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.model.SavedCountryName
import com.atakandalkiran.androidcountriesapp.data.model.SearchHistoryModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory [CountriesDao] that, like Room, emits again after every write. */
class FakeCountriesDao : CountriesDao {
    val countries = linkedMapOf<String, CountryInfos>()
    val saved = linkedSetOf<String>()
    var fetchedAt: Long? = null

    /** Pattern and prefix of the latest search. */
    var lastSearch: Pair<String, String>? = null

    private val rows = MutableStateFlow<List<CountryInfos>>(emptyList())
    private val history = MutableStateFlow<List<SearchHistoryModel>>(emptyList())
    private fun changed() { rows.value = countries.values.toList() }

    override fun observeCountries(): Flow<List<CountryInfos>> = rows
    override fun observeCountry(commonName: String): Flow<CountryInfos?> =
        rows.map { list -> list.find { it.name.common == commonName } }
    override fun searchCountries(pattern: String, prefix: String): Flow<List<CountryInfos>> {
        lastSearch = pattern to prefix
        return rows.map { list -> list.filter { pattern.trim('%') in it.name.common } }
    }
    override fun observeFavorites(): Flow<List<CountryInfos>> = rows.map { list -> list.filter { it.isFavorite } }
    override suspend fun countCountries() = countries.size
    override suspend fun catalogFetchedAt() = fetchedAt
    override suspend fun setCatalogState(state: CatalogState) { fetchedAt = state.fetchedAt }
    override suspend fun deleteCatalogState() { fetchedAt = null }
    override suspend fun insertAll(countries: List<CountryInfos>) {
        countries.forEach { this.countries[it.name.common] = it }
        changed()
    }
    override suspend fun deleteAllCountries() {
        countries.clear()
        changed()
    }
    override suspend fun savedNames() = saved.toList()
    override suspend fun insertSavedName(name: SavedCountryName) { saved += name.commonName }
    override suspend fun deleteSavedName(name: SavedCountryName) { saved -= name.commonName }
    override suspend fun deleteAllSavedNames() = saved.clear()
    override suspend fun setFavorite(commonName: String, favorite: Boolean) {
        countries.computeIfPresent(commonName) { _, country -> country.copy(isFavorite = favorite) }
        changed()
    }
    override suspend fun clearFavorites() {
        countries.replaceAll { _, country -> country.copy(isFavorite = false) }
        changed()
    }
    override suspend fun insert(historyModel: SearchHistoryModel) {
        history.value += historyModel.copy(id = history.value.size + 1)
    }
    override fun getSearchHistoryCountries(): Flow<List<SearchHistoryModel>> = history
    override suspend fun clearSearchHistory() { history.value = emptyList() }
    override suspend fun clearSearchHistoryCountry(searchedKeyword: SearchHistoryModel) {
        history.value -= searchedKeyword
    }
}
