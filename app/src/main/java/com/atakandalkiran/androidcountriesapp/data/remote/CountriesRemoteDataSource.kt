package com.atakandalkiran.androidcountriesapp.data.remote

import com.atakandalkiran.androidcountriesapp.data.Result
import com.atakandalkiran.androidcountriesapp.data.api.CountriesService
import com.atakandalkiran.androidcountriesapp.data.api.dto.CountriesDocumentDto
import com.atakandalkiran.androidcountriesapp.data.api.dto.toCountryInfos
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import java.io.IOException
import javax.inject.Inject

class CountriesRemoteDataSource @Inject constructor(
    private val countriesService: CountriesService
) {
    /** Downloads the whole catalog. Never returns an empty success, so it can't wipe Room. */
    suspend fun fetchCountries(): Result<List<CountryInfos>> = try {
        val response = countriesService.getCountries()
        val document = response.body()
        when {
            !response.isSuccessful || document == null ->
                Result.Failure(IOException("${response.code()} ${response.message()}"))
            (document.schemaVersion ?: 0) > CountriesDocumentDto.SUPPORTED_SCHEMA_VERSION ->
                Result.Failure(IOException("Unsupported countries.json schema ${document.schemaVersion}"))
            else -> {
                val countries = document.countries.orEmpty()
                    .mapNotNull { it.toCountryInfos() }
                    .distinctBy { it.name.common }
                if (countries.isEmpty()) {
                    Result.Failure(IOException("countries.json has no countries"))
                } else {
                    Result.Success(countries)
                }
            }
        }
    } catch (e: Exception) {
        if (e is kotlinx.coroutines.CancellationException) throw e
        Result.Failure(e)
    }
}
