package com.atakandalkiran.androidcountriesapp.domain.usecases

import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.repository.CountriesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SavedUseCase @Inject constructor(
    private val countriesRepository: CountriesRepository
) {
    fun getSavedCountries(): Flow<List<CountryInfos>> = countriesRepository.getSavedCountries()

    suspend fun removeSavedCountry(countryInfos: CountryInfos) =
        countriesRepository.setSaved(countryInfos, saved = false)
}
