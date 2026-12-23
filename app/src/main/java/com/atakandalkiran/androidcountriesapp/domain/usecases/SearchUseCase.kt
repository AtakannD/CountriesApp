package com.atakandalkiran.androidcountriesapp.domain.usecases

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

    /** Makes sure there is a catalog to search; an old but still usable one is good enough. */
    suspend fun ensureCountries(): Boolean =
        countriesRepository.refreshIfStale() is Result.Success || countriesRepository.hasLocalCountries()

    suspend fun setSaved(countryInfos: CountryInfos, saved: Boolean) =
        countriesRepository.setSaved(countryInfos, saved)

    suspend fun clearSearchHistoryCountries(searchKeyword: SearchHistoryModel) =
        countriesRepository.clearSearchHistoryCountries(searchKeyword)
}
