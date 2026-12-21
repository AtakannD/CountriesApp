package com.atakandalkiran.androidcountriesapp.data.remote

import com.atakandalkiran.androidcountriesapp.data.Result
import com.atakandalkiran.androidcountriesapp.data.api.CountriesService
import com.atakandalkiran.androidcountriesapp.data.api.dto.CountriesResponseDto
import com.atakandalkiran.androidcountriesapp.data.api.dto.toCountryInfos
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import retrofit2.Response
import java.io.IOException
import javax.inject.Inject

class CountriesRemoteDataSource @Inject constructor(
    private val countriesService: CountriesService
) {
    suspend fun searchCountry(searchKeyword: String): Result<List<CountryInfos>> =
        when (val result = getResult { countriesService.searchData(searchKeyword = searchKeyword) }) {
            is Result.Success -> Result.Success(result.data.toCountryInfosList())
            is Result.Failure -> result
        }

    /**
     * v5 returns at most [CountriesService.PAGE_LIMIT] countries per request,
     * so pages are fetched until the API reports there are no more.
     */
    suspend fun getCountryProperty(): Result<List<CountryInfos>> {
        val countries = mutableListOf<CountryInfos>()
        var offset = 0
        repeat(MAX_PAGES) {
            val result = getResult { countriesService.getProperties(offset = offset) }
            if (result is Result.Failure) return result
            val data = (result as Result.Success).data.data
            val objects = data?.objects.orEmpty()
            countries += objects.mapNotNull { it.toCountryInfos() }
            offset += objects.size

            val meta = data?.meta
            val hasMore = meta?.more
                ?: meta?.total?.let { offset < it }
                ?: (objects.size >= CountriesService.PAGE_LIMIT)
            if (objects.isEmpty() || !hasMore) {
                return Result.Success(countries.distinctBy { it.name.common })
            }
        }
        return Result.Success(countries.distinctBy { it.name.common })
    }

    private fun CountriesResponseDto.toCountryInfosList(): List<CountryInfos> =
        data?.objects.orEmpty().mapNotNull { it.toCountryInfos() }

    private suspend fun <T> getResult(
        serviceCall: suspend () -> Response<T>
    ): Result<T> {
        try {
            val response = serviceCall()
            if (response.isSuccessful) {
                response.body().takeIf { it != null }?.let { responseBody ->
                    return Result.Success(responseBody)
                }
            }
            return Result.Failure(IOException("${response.code()} ${response.message()}"))
        } catch (e: Exception) {
            return Result.Failure(e)
        }
    }

    private companion object {
        /** Safety cap: ~250 countries fit in 3 pages of 100. */
        const val MAX_PAGES = 5
    }
}
