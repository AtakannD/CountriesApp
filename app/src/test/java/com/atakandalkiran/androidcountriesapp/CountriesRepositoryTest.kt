package com.atakandalkiran.androidcountriesapp

import com.atakandalkiran.androidcountriesapp.data.Result
import com.atakandalkiran.androidcountriesapp.data.api.CountriesService
import com.atakandalkiran.androidcountriesapp.data.api.dto.CountriesResponseDto
import com.atakandalkiran.androidcountriesapp.data.local.CountriesDao
import com.atakandalkiran.androidcountriesapp.data.model.CatalogState
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.model.SavedCountryName
import com.atakandalkiran.androidcountriesapp.data.model.SearchHistoryModel
import com.atakandalkiran.androidcountriesapp.data.remote.CountriesRemoteDataSource
import com.atakandalkiran.androidcountriesapp.data.repository.CountriesRepository
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

/** Paging of the API and the three-day limit on the local copy. */
class CountriesRepositoryTest {

    private val service = FakeService()
    private val dao = FakeDao()
    private var now = 1_000_000_000_000L
    private val repository = CountriesRepository(
        CountriesRemoteDataSource(service), dao, Dispatchers.Unconfined, now = { now }
    )

    @Test
    fun downloadsEveryPageIntoRoom() = runBlocking {
        assertTrue(repository.refreshIfStale() is Result.Success)

        assertEquals(listOf(0, 100, 200), service.offsets)
        assertEquals(250, dao.countries.size)
        assertEquals(now, dao.fetchedAt)
    }

    @Test
    fun failedPageKeepsTheExistingCatalog() = runBlocking {
        repository.refreshIfStale()
        now += 2 * DAY
        service.failAtOffset = 100

        assertTrue(repository.refreshIfStale() is Result.Failure)
        assertEquals(250, dao.countries.size)
    }

    @Test
    fun doesNotDownloadAgainWithinADay() = runBlocking {
        repository.refreshIfStale()
        service.offsets.clear()
        now += DAY - 1
        repository.refreshIfStale()
        assertTrue(service.offsets.isEmpty())

        now += 1
        repository.refreshIfStale()
        assertEquals(3, service.offsets.size)
    }

    @Test
    fun offlineCatalogIsDeletedAfterThreeDaysButSavedNamesReturn() = runBlocking {
        repository.refreshIfStale()
        repository.setSaved(dao.countries.getValue("Country 7"), saved = true)
        service.failAtOffset = 0

        now += 3 * DAY - 1
        repository.refreshIfStale()
        assertEquals(250, dao.countries.size)

        now += 1
        assertTrue(repository.refreshIfStale() is Result.Failure)
        assertTrue(dao.countries.isEmpty())
        assertNull(dao.fetchedAt)

        service.failAtOffset = null
        repository.refreshIfStale()
        assertEquals(listOf("Country 7"), dao.countries.values.filter { it.isFavorite }.map { it.name.common })
    }

    @Test
    fun clockSetBackCountsAsExpired() = runBlocking {
        repository.refreshIfStale()
        service.failAtOffset = 0
        now -= DAY
        repository.refreshIfStale()
        assertTrue(dao.countries.isEmpty())
    }

    @Test
    fun sampleSizedCatalogIsNeverTreatedAsFresh() = runBlocking {
        service.total = 1
        repository.refreshIfStale()
        service.total = 250
        repository.refreshIfStale()
        assertEquals(250, dao.countries.size)
    }

    private companion object {
        const val DAY = 24L * 60 * 60 * 1000
    }
}

internal class FakeService : CountriesService {
    val offsets = mutableListOf<Int>()
    var failAtOffset: Int? = null
    var total = 250

    override suspend fun getCountries(limit: Int, offset: Int, omitFields: String): Response<CountriesResponseDto> {
        offsets += offset
        if (offset == failAtOffset) throw IOException("offline")
        val end = minOf(offset + limit, total)
        val objects = (offset until end).joinToString(",") { """{"names":{"common":"Country $it"}}""" }
        val json = """{"data":{"objects":[$objects],"meta":{"total":$total,"more":${end < total}}}}"""
        return Response.success(Gson().fromJson(json, CountriesResponseDto::class.java))
    }
}

internal class FakeDao : CountriesDao {
    val countries = linkedMapOf<String, CountryInfos>()
    val saved = linkedSetOf<String>()
    var fetchedAt: Long? = null

    /** Room emits again after every write; so does this. */
    private val rows = MutableStateFlow<List<CountryInfos>>(emptyList())
    private val history = MutableStateFlow<List<SearchHistoryModel>>(emptyList())
    private fun changed() { rows.value = countries.values.toList() }

    override fun observeCountries(): Flow<List<CountryInfos>> = rows
    override fun observeCountry(commonName: String): Flow<CountryInfos?> =
        rows.map { list -> list.find { it.name.common == commonName } }
    override fun searchCountries(pattern: String, prefix: String): Flow<List<CountryInfos>> =
        rows.map { list -> list.filter { pattern.trim('%') in it.name.common } }
    override fun observeFavorites(): Flow<List<CountryInfos>> = rows.map { list -> list.filter { it.isFavorite } }
    override suspend fun countCountries() = countries.size
    override suspend fun catalogFetchedAt() = fetchedAt
    override suspend fun setCatalogState(state: CatalogState) { fetchedAt = state.fetchedAt }
    override suspend fun deleteCatalogState() { fetchedAt = null }
    override suspend fun insertAll(countries: List<CountryInfos>) {
        countries.forEach { this.countries[it.name.common] = it }
        changed()
    }
    override suspend fun deleteAllCountries() {
        countries.clear()
        changed()
    }
    override suspend fun savedNames() = saved.toList()
    override suspend fun insertSavedName(name: SavedCountryName) { saved += name.commonName }
    override suspend fun deleteSavedName(name: SavedCountryName) { saved -= name.commonName }
    override suspend fun deleteAllSavedNames() = saved.clear()
    override suspend fun setFavorite(commonName: String, favorite: Boolean) {
        countries.computeIfPresent(commonName) { _, country -> country.copy(isFavorite = favorite) }
        changed()
    }
    override suspend fun clearFavorites() {
        countries.replaceAll { _, country -> country.copy(isFavorite = false) }
        changed()
    }
    override suspend fun insert(historyModel: SearchHistoryModel) {
        history.value += historyModel.copy(id = history.value.size + 1)
    }
    override fun getSearchHistoryCountries(): Flow<List<SearchHistoryModel>> = history
    override suspend fun clearSearchHistory() { history.value = emptyList() }
    override suspend fun clearSearchHistoryCountry(searchedKeyword: SearchHistoryModel) {
        history.value -= searchedKeyword
    }
}
