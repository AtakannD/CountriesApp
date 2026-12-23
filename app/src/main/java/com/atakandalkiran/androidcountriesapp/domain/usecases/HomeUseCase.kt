package com.atakandalkiran.androidcountriesapp.domain.usecases

import com.atakandalkiran.androidcountriesapp.data.Result
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.repository.CountriesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class HomeUseCase @Inject constructor(
    private val countriesRepository: CountriesRepository
) {
    fun observeCountries(): Flow<List<CountryInfos>> = countriesRepository.observeCountries()

    suspend fun refreshIfStale(): Result<Unit> = countriesRepository.refreshIfStale()

    suspend fun hasLocalCountries(): Boolean = countriesRepository.hasLocalCountries()

    suspend fun setSaved(countryInfos: CountryInfos, saved: Boolean) =
        countriesRepository.setSaved(countryInfos, saved)
}
