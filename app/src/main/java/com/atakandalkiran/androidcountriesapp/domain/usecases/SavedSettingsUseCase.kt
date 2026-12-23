package com.atakandalkiran.androidcountriesapp.domain.usecases

import com.atakandalkiran.androidcountriesapp.data.repository.CountriesRepository
import javax.inject.Inject

class SavedSettingsUseCase @Inject constructor(
    private val countriesRepository: CountriesRepository
) {
    suspend fun deleteAllSavedCountries() = countriesRepository.clearSavedCountries()
}
