package com.atakandalkiran.androidcountriesapp.data.repository

import com.atakandalkiran.androidcountriesapp.data.Result
import com.atakandalkiran.androidcountriesapp.data.model.SearchHistoryModel
import com.atakandalkiran.androidcountriesapp.data.remote.CountriesRemoteDataSource
import com.atakandalkiran.androidcountriesapp.testing.FakeCountriesDao
import com.atakandalkiran.androidcountriesapp.testing.FakeCountriesService
import com.atakandalkiran.androidcountriesapp.testing.country
import com.atakandalkiran.androidcountriesapp.testing.record
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Refresh rules (one-day freshness, three-day limit), queries, saved countries and history. */
@OptIn(ExperimentalCoroutinesApi::class)
class CountriesRepositoryTest {

    private val service = FakeCountriesService()
    private val dao = FakeCountriesDao()
    private var now = 1_000_000_000_000L
    private val repository = CountriesRepository(
        CountriesRemoteDataSource(service), dao, Dispatchers.Unconfined, now = { now }
    )

    @Test
    fun downloadsEveryPageIntoRoom() = runBlocking<Unit> {
        assertTrue(repository.refreshIfStale() is Result.Success)

        assertEquals(listOf(0, 100, 200), service.offsets)
        assertEquals(250, dao.countries.size)
        assertEquals(now, dao.fetchedAt)
    }

    @Test
    fun failedPageKeepsTheExistingCatalog() = runBlocking<Unit> {
        repository.refreshIfStale()
        now += 2 * DAY
        service.failAtOffset = 100

        assertTrue(repository.refreshIfStale() is Result.Failure)
        assertEquals(250, dao.countries.size)
    }

    @Test
    fun doesNotDownloadAgainWithinADay() = runBlocking<Unit> {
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
    fun offlineCatalogIsDeletedAfterThreeDaysButSavedNamesReturn() = runBlocking<Unit> {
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
    fun clockSetBackCountsAsExpired() = runBlocking<Unit> {
        repository.refreshIfStale()
        service.failAtOffset = 0
        now -= DAY
        repository.refreshIfStale()
        assertTrue(dao.countries.isEmpty())
    }

    @Test
    fun sampleSizedCatalogIsNeverTreatedAsFresh() = runBlocking<Unit> {
        service.total = 1
        repository.refreshIfStale()
        service.total = 250
        repository.refreshIfStale()
        assertEquals(250, dao.countries.size)
    }

    @Test
    fun simultaneousRefreshesDownloadOnce() = runTest {
        val repository = repositoryOn(StandardTestDispatcher(testScheduler))
        service.gate = CompletableDeferred()
        val first = async { repository.refreshIfStale() }
        val second = async { repository.refreshIfStale() }
        runCurrent()
        assertEquals(listOf(0), service.offsets)

        service.gate!!.complete(Unit)

        assertTrue(first.await() is Result.Success)
        assertTrue(second.await() is Result.Success)
        assertEquals(listOf(0, 100, 200), service.offsets)
    }

    @Test
    fun cancelledRefreshReleasesTheLockAndKeepsTheCatalog() = runTest {
        val repository = repositoryOn(StandardTestDispatcher(testScheduler))
        repository.refreshIfStale()
        now += DAY
        service.gate = CompletableDeferred()
        val refresh = launch { repository.refreshIfStale() }
        runCurrent()

        refresh.cancel()
        runCurrent()

        assertEquals(250, dao.countries.size)
        service.gate = null
        assertTrue(repository.refreshIfStale() is Result.Success)
        assertEquals(now, dao.fetchedAt)
    }

    @Test
    fun downloadTimeIsTakenBeforeTheRequest() = runTest {
        val repository = repositoryOn(StandardTestDispatcher(testScheduler))
        val requestedAt = now
        service.gate = CompletableDeferred()
        val refresh = launch { repository.refreshIfStale() }
        runCurrent()
        now += 5_000

        service.gate!!.complete(Unit)
        refresh.join()

        assertEquals(requestedAt, dao.fetchedAt)
    }

    @Test
    fun workRunsOnTheInjectedDispatcher() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val repository = repositoryOn(dispatcher)
        val refresh = launch(Dispatchers.Unconfined) { repository.refreshIfStale() }

        // Unconfined would have finished by now if the repository had not switched.
        assertTrue(service.offsets.isEmpty())
        refresh.join()
        assertEquals(3, service.offsets.size)
    }

    @Test
    fun hasLocalCountriesFollowsTheCatalog() = runTest {
        assertFalse(repository.hasLocalCountries())
        dao.insertAll(listOf(country("Peru")))
        assertTrue(repository.hasLocalCountries())
    }

    @Test
    fun observedCountryUpdatesWhenItIsSaved() = runTest {
        val states = record(repository.observeCountry("Peru"))
        assertEquals(listOf(null), states)

        dao.insertAll(listOf(country("Peru")))
        runCurrent()
        repository.setSaved(country("Peru"), saved = true)
        runCurrent()

        assertEquals(listOf(null, false, true), states.map { it?.isFavorite })
    }

    @Test
    fun savedCountriesCanBeAddedRemovedAndCleared() = runTest {
        dao.insertAll(listOf(country("Peru"), country("Chile")))
        val saved = record(repository.getSavedCountries())

        repository.setSaved(country("Peru"), saved = true)
        repository.setSaved(country("Chile"), saved = true)
        runCurrent()
        assertEquals(2, saved.last().size)

        repository.setSaved(country("Peru"), saved = false)
        runCurrent()
        assertEquals(listOf("Chile"), saved.last().map { it.name.common })

        repository.clearSavedCountries()
        runCurrent()
        assertTrue(saved.last().isEmpty())
        assertTrue(dao.saved.isEmpty())
    }

    @Test
    fun blankSearchReturnsNothingWithoutAQuery() = runTest {
        dao.insertAll(listOf(country("Peru")))
        assertTrue(repository.searchCountries("   ").first().isEmpty())
        assertNull(dao.lastSearch)
    }

    @Test
    fun searchTrimsAndEscapesLikeWildcards() = runTest {
        repository.searchCountries(" 50%_a\\b ").first()
        assertEquals("""%50\%\_a\\b%""" to """50\%\_a\\b%""", dao.lastSearch)
    }

    @Test
    fun historyCanBeAddedRemovedAndCleared() = runTest {
        val history = record(repository.getSearchedCountries())
        listOf("Peru", "Chile", "Cuba").forEach { repository.saveSearchKeyword(SearchHistoryModel(0, it)) }
        runCurrent()
        assertEquals(listOf("Peru", "Chile", "Cuba"), history.last().map { it.searchedKeyword })

        repository.clearSearchHistoryCountries(history.last()[1])
        runCurrent()
        assertEquals(listOf("Peru", "Cuba"), history.last().map { it.searchedKeyword })

        repository.clearSearchHistory()
        runCurrent()
        assertTrue(history.last().isEmpty())
    }

    private fun repositoryOn(dispatcher: CoroutineDispatcher) =
        CountriesRepository(CountriesRemoteDataSource(service), dao, dispatcher, now = { now })

    private companion object {
        const val DAY = 24L * 60 * 60 * 1000
    }
}
