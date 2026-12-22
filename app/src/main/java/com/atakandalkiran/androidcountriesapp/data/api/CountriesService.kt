package com.atakandalkiran.androidcountriesapp.data.api

import com.atakandalkiran.androidcountriesapp.data.api.dto.CountriesDocumentDto
import retrofit2.Response
import retrofit2.http.GET

/**
 * The app's own country data, one static JSON file on GitHub Pages
 * (built by tools/countries-data). Base URL: BuildConfig.COUNTRIES_DATA_BASE_URL.
 */
interface CountriesService {

    @GET("countries.json")
    suspend fun getCountries(): Response<CountriesDocumentDto>
}
