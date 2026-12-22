package com.atakandalkiran.androidcountriesapp.data.usecases

import com.atakandalkiran.androidcountriesapp.data.Result
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.model.SearchHistoryModel
import com.atakandalkiran.androidcountriesapp.data.repository.CountriesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchUseCase @Inject constructor(
    private val countriesRepository: CountriesRepository
) {
    fun getSearchedCountries(): Flow<List<SearchHistoryModel>> =
        countriesRepository.getSearchedCountries()

    suspend fun saveSearchKeyword(searchModel: SearchHistoryModel) =
        countriesRepository.saveSearchKeyword(searchModel)

    /** Local Room query; updates live when the catalog or saved state changes. */
    fun searchCountries(searchKeyword: String): Flow<List<CountryInfos>> =
        countriesRepository.searchCountries(searchKeyword)

    /** Makes sure there is a catalog to search, downloading it only if Room is empty. */
    suspend fun ensureCountries(): Result<Unit> = countriesRepository.refreshCountriesIfEmpty()

    suspend fun setSaved(countryInfos: CountryInfos, saved: Boolean) =
        countriesRepository.setSaved(countryInfos, saved)

    suspend fun clearSearchHistoryCountries(searchKeyword: SearchHistoryModel) =
        countriesRepository.clearSearchHistoryCountries(searchKeyword)
}
