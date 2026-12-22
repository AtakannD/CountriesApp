package com.atakandalkiran.androidcountriesapp.data.api

import com.atakandalkiran.androidcountriesapp.data.api.dto.CountriesResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * REST Countries v5 (https://restcountries.com/docs/countries).
 * Base URL: https://api.restcountries.com/countries/
 */
interface CountriesService {

    /**
     * Paginated list of all countries (v5 has no single "all" endpoint).
     * The path must not end with a slash: real keys get a 404 with one, although the
     * demo key accepts any path.
     */
    @GET("v5")
    suspend fun getCountries(
        @Query("limit") limit: Int = PAGE_LIMIT,
        @Query("offset") offset: Int = 0,
        @Query("response_fields_omit") omitFields: String = OMITTED_FIELDS
    ): Response<CountriesResponseDto>

    companion object {
        /** Maximum page size on the free plan. */
        const val PAGE_LIMIT = 100

        /** Large block the app does not use. Translations are kept for local search. */
        const val OMITTED_FIELDS = "leaders"
    }
}
