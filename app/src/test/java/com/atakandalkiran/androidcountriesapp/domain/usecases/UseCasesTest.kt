package com.atakandalkiran.androidcountriesapp.domain.usecases

import com.atakandalkiran.androidcountriesapp.data.Result
import com.atakandalkiran.androidcountriesapp.data.model.SearchHistoryModel
import com.atakandalkiran.androidcountriesapp.data.remote.CountriesRemoteDataSource
import com.atakandalkiran.androidcountriesapp.data.repository.CountriesRepository
import com.atakandalkiran.androidcountriesapp.testing.FakeCountriesDao
import com.atakandalkiran.androidcountriesapp.testing.FakeCountriesService
import com.atakandalkiran.androidcountriesapp.testing.country
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** What each use case offers its screen, on the real repository with fake data sources. */
class UseCasesTest {

    private val service = FakeCountriesService()
    private val dao = FakeCountriesDao()
    private val repository =
        CountriesRepository(CountriesRemoteDataSource(service), dao, Dispatchers.Unconfined)

    @Test
    fun homeRefreshesObservesAndSaves() = runTest {
        val useCase = HomeUseCase(repository)
        assertFalse(useCase.hasLocalCountries())

        assertTrue(useCase.refreshIfStale() is Result.Success)
        assertTrue(useCase.hasLocalCountries())
        assertEquals(250, useCase.observeCountries().first().size)

        val country = useCase.observeCountries().first().first()
        useCase.setSaved(country, saved = true)
        assertTrue(useCase.observeCountries().first().first().isFavorite)
        useCase.setSaved(country, saved = false)
        assertFalse(useCase.observeCountries().first().first().isFavorite)
    }

    @Test
    fun detailObservesOneCountryOrNull() = runTest {
        dao.insertAll(listOf(country("Peru"), country("Chile")))
        val useCase = DetailUseCase(repository)

        assertEquals("Peru", useCase.observeCountry("Peru").first()?.name?.common)
        assertNull(useCase.observeCountry("Atlantis").first())
    }

    @Test
    fun savedListsAndRemoves() = runTest {
        dao.insertAll(listOf(country("Peru", isFavorite = true), country("Chile")))
        val useCase = SavedUseCase(repository)
        assertEquals(listOf("Peru"), useCase.getSavedCountries().first().map { it.name.common })

        useCase.removeSavedCountry(country("Peru"))

        assertTrue(useCase.getSavedCountries().first().isEmpty())
    }

    @Test
    fun savedSettingsClearsEverySavedCountry() = runTest {
        dao.insertAll(listOf(country("Peru"), country("Chile")))
        dao.setSaved("Peru", saved = true)
        dao.setSaved("Chile", saved = true)

        SavedSettingsUseCase(repository).deleteAllSavedCountries()

        assertTrue(dao.saved.isEmpty())
        assertTrue(dao.observeFavorites().first().isEmpty())
    }

    @Test
    fun searchFindsCountriesAndManagesHistory() = runTest {
        dao.insertAll(listOf(country("Peru"), country("Chile")))
        val useCase = SearchUseCase(repository)
        assertEquals(listOf("Peru"), useCase.searchCountries("Per").first().map { it.name.common })

        useCase.saveSearchKeyword(SearchHistoryModel(0, "Per"))
        val entry = useCase.getSearchedCountries().first().single()
        assertEquals("Per", entry.searchedKeyword)

        useCase.clearSearchHistoryCountries(entry)
        assertTrue(useCase.getSearchedCountries().first().isEmpty())
    }

    @Test
    fun searchNeedsAFreshOrAtLeastALocalCatalog() = runTest {
        val useCase = SearchUseCase(repository)
        service.failAtOffset = 0
        assertFalse(useCase.ensureCountries())

        // Too small to count as complete, so it is refreshed; that fails, but it can be searched.
        dao.replaceCatalog(listOf(country("Peru")), fetchedAt = System.currentTimeMillis())
        assertTrue(useCase.ensureCountries())

        service.failAtOffset = null
        assertTrue(useCase.ensureCountries())
        assertEquals(250, dao.countries.size)
    }

    @Test
    fun searchSettingsClearsTheHistory() = runTest {
        repository.saveSearchKeyword(SearchHistoryModel(0, "Per"))
        repository.saveSearchKeyword(SearchHistoryModel(0, "Chi"))

        SearchSettingsUseCase(repository).clearSearchHistory()

        assertTrue(dao.getSearchHistoryCountries().first().isEmpty())
    }
}
