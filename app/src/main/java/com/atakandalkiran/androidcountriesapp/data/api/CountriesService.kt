package com.atakandalkiran.androidcountriesapp.data.api

import com.atakandalkiran.androidcountriesapp.data.api.dto.CountriesResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * REST Countries v5 (https://restcountries.com/docs/countries).
 * Base URL: https://api.restcountries.com/countries/v5/
 */
interface CountriesService {

    /** Paginated list of all countries (v5 has no single "all" endpoint). */
    @GET(".")
    suspend fun getProperties(
        @Query("limit") limit: Int = PAGE_LIMIT,
        @Query("offset") offset: Int = 0,
        @Query("response_fields_omit") omitFields: String = OMITTED_FIELDS
    ): Response<CountriesResponseDto>

    /** Substring search across common, official, alternate and native names. */
    @GET("name")
    suspend fun searchData(
        @Query("q") searchKeyword: String?,
        @Query("limit") limit: Int = PAGE_LIMIT,
        @Query("response_fields_omit") omitFields: String = OMITTED_FIELDS
    ): Response<CountriesResponseDto>

    companion object {
        /** Maximum page size on the free plan. */
        const val PAGE_LIMIT = 100

        /** Large blocks the app does not use; trimmed to keep responses small. */
        const val OMITTED_FIELDS = "names.translations,leaders"
    }
}
