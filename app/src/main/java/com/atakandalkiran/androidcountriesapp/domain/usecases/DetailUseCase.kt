package com.atakandalkiran.androidcountriesapp.domain.usecases

import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.repository.CountriesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class DetailUseCase @Inject constructor(
    private val countriesRepository: CountriesRepository
) {
    /** Emits null while the country is not in the local catalog. */
    fun observeCountry(commonName: String): Flow<CountryInfos?> =
        countriesRepository.observeCountry(commonName)
}
