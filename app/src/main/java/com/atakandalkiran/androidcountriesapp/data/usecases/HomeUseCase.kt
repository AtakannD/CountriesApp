package com.atakandalkiran.androidcountriesapp.data.usecases

import com.atakandalkiran.androidcountriesapp.data.Result
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.repository.CountriesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class HomeUseCase @Inject constructor(
    private val countriesRepository: CountriesRepository
) {
    fun observeCountries(): Flow<List<CountryInfos>> = countriesRepository.observeCountries()

    suspend fun refreshCountries(): Result<Unit> = countriesRepository.refreshCountries()

    suspend fun hasLocalCountries(): Boolean = countriesRepository.hasLocalCountries()

    suspend fun setSaved(countryInfos: CountryInfos, saved: Boolean) =
        countriesRepository.setSaved(countryInfos, saved)
}
