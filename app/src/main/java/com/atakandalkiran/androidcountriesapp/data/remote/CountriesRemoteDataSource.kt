package com.atakandalkiran.androidcountriesapp.data.remote

import com.atakandalkiran.androidcountriesapp.data.Result
import com.atakandalkiran.androidcountriesapp.data.api.CountriesService
import com.atakandalkiran.androidcountriesapp.data.api.dto.toCountryInfos
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import kotlinx.coroutines.CancellationException
import java.io.IOException
import javax.inject.Inject

class CountriesRemoteDataSource @Inject constructor(
    private val countriesService: CountriesService
) {
    /**
     * Downloads every page of the catalog. Fails as a whole if any page fails or nothing
     * comes back, so an incomplete list never replaces the one in Room.
     */
    suspend fun fetchCountries(): Result<List<CountryInfos>> = try {
        Result.Success(fetchAllPages())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.Failure(e)
    }

    private suspend fun fetchAllPages(): List<CountryInfos> {
        val countries = mutableListOf<CountryInfos>()
        var offset = 0
        repeat(MAX_PAGES) {
            val response = countriesService.getCountries(offset = offset)
            if (!response.isSuccessful) {
                throw IOException("${response.code()} ${response.message()}")
            }
            val data = response.body()?.data ?: throw IOException("Response has no data")
            val objects = data.objects.orEmpty()
            countries += objects.mapNotNull { it.toCountryInfos() }
            offset += objects.size

            val hasMore = data.meta?.more
                ?: data.meta?.total?.let { offset < it }
                ?: (objects.size >= CountriesService.PAGE_LIMIT)
            if (!hasMore) {
                if (countries.isEmpty()) throw IOException("Response has no countries")
                return countries.distinctBy { it.name.common }
            }
            if (objects.isEmpty()) throw IOException("Empty page at offset $offset")
        }
        throw IOException("More than $MAX_PAGES pages")
    }

    private companion object {
        /** Safety cap: ~250 countries fit in 3 pages of 100. */
        const val MAX_PAGES = 10
    }
}
