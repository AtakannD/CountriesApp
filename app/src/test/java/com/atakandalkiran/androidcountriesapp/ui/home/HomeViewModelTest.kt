package com.atakandalkiran.androidcountriesapp.ui.home

import com.atakandalkiran.androidcountriesapp.data.remote.CountriesRemoteDataSource
import com.atakandalkiran.androidcountriesapp.data.repository.CountriesRepository
import com.atakandalkiran.androidcountriesapp.domain.usecases.HomeUseCase
import com.atakandalkiran.androidcountriesapp.testing.FakeCountriesDao
import com.atakandalkiran.androidcountriesapp.testing.FakeCountriesService
import com.atakandalkiran.androidcountriesapp.testing.MainDispatcherRule
import com.atakandalkiran.androidcountriesapp.testing.country
import com.atakandalkiran.androidcountriesapp.testing.record
import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val service = FakeCountriesService()
    private val dao = FakeCountriesDao()
    private val repository =
        CountriesRepository(CountriesRemoteDataSource(service), dao, main.dispatcher)

    @Test
    fun showsLoadingThenTheDownloadedCountries() = runTest(main.dispatcher) {
        val viewModel = viewModel()
        val states = record(viewModel.uiState)

        viewModel.refreshCountries()
        runCurrent()

        assertTrue(states.any { it.refreshStatus == RefreshStatus.LOADING })
        assertEquals(RefreshStatus.IDLE, states.last().refreshStatus)
        assertEquals(250, states.last().countries.size)
    }

    @Test
    fun refreshingAFilledCatalogShowsNoLoading() = runTest(main.dispatcher) {
        dao.insertAll(listOf(country("Peru")))
        dao.fetchedAt = System.currentTimeMillis()
        val viewModel = viewModel()
        val states = record(viewModel.uiState)

        viewModel.refreshCountries()
        runCurrent()

        assertTrue(states.none { it.refreshStatus == RefreshStatus.LOADING })
        assertEquals(250, states.last().countries.size)
    }

    @Test
    fun failsOnlyWithoutLocalDataAndRecoversOnRetry() = runTest(main.dispatcher) {
        val viewModel = viewModel()
        record(viewModel.uiState)
        service.failAtOffset = 0

        viewModel.refreshCountries()
        runCurrent()
        assertEquals(RefreshStatus.FAILED, viewModel.uiState.value.refreshStatus)

        service.failAtOffset = null
        viewModel.refreshCountries()
        runCurrent()
        assertEquals(RefreshStatus.IDLE, viewModel.uiState.value.refreshStatus)
        assertEquals(250, viewModel.uiState.value.countries.size)
    }

    @Test
    fun offlineWithLocalDataIsNotAnError() = runTest(main.dispatcher) {
        dao.insertAll(listOf(country("Peru")))
        dao.fetchedAt = System.currentTimeMillis()
        service.failAtOffset = 0
        val viewModel = viewModel()
        record(viewModel.uiState)

        viewModel.refreshCountries()
        runCurrent()

        assertEquals(RefreshStatus.IDLE, viewModel.uiState.value.refreshStatus)
        assertEquals(1, viewModel.uiState.value.countries.size)
    }

    @Test
    fun refreshIsIgnoredWhileOneIsRunning() = runTest(main.dispatcher) {
        service.gate = CompletableDeferred()
        service.failAtOffset = 0
        val viewModel = viewModel()
        viewModel.refreshCountries()
        runCurrent()

        viewModel.refreshCountries()
        service.gate!!.complete(Unit)
        runCurrent()

        // A second refresh would have retried the failed download.
        assertEquals(listOf(0), service.offsets)
    }

    @Test
    fun filtersByContinent() = runTest(main.dispatcher) {
        dao.insertAll(
            listOf(
                country("Peru", continents = listOf("South America")),
                country("Turkey", continents = listOf("Europe", "Asia"))
            )
        )
        val viewModel = viewModel()
        record(viewModel.uiState)

        viewModel.selectContinent("Asia")
        runCurrent()
        assertEquals("Asia", viewModel.uiState.value.selectedContinent)
        assertEquals(listOf("Turkey"), viewModel.uiState.value.countries.map { it.name.common })

        viewModel.selectContinent(HomeUiState.ALL_CONTINENTS)
        runCurrent()
        assertEquals(2, viewModel.uiState.value.countries.size)
    }

    @Test
    fun continentSurvivesProcessDeath() = runTest(main.dispatcher) {
        val savedState = SavedStateHandle()
        viewModel(savedState).selectContinent("Asia")

        val recreated = viewModel(savedState)

        assertEquals("Asia", recreated.uiState.value.selectedContinent)
    }

    @Test
    fun savingEmitsANewStateAndLeavesTheOldOneUntouched() = runTest(main.dispatcher) {
        dao.insertAll(listOf(country("Peru")))
        val viewModel = viewModel()
        record(viewModel.uiState)
        val before = viewModel.uiState.value

        viewModel.setSaved(before.countries.first(), saved = true)
        runCurrent()

        assertFalse(before.countries.first().isFavorite)
        assertTrue(viewModel.uiState.value.countries.first().isFavorite)
    }

    private fun viewModel(savedState: SavedStateHandle = SavedStateHandle()) =
        HomeViewModel(HomeUseCase(repository), savedState)
}
