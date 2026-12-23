package com.atakandalkiran.androidcountriesapp

import com.atakandalkiran.androidcountriesapp.data.remote.CountriesRemoteDataSource
import com.atakandalkiran.androidcountriesapp.data.repository.CountriesRepository
import com.atakandalkiran.androidcountriesapp.domain.usecases.HomeUseCase
import com.atakandalkiran.androidcountriesapp.domain.usecases.SavedUseCase
import com.atakandalkiran.androidcountriesapp.testing.FakeCountriesDao
import com.atakandalkiran.androidcountriesapp.testing.FakeCountriesService
import com.atakandalkiran.androidcountriesapp.ui.detail.DetailViewModel
import com.atakandalkiran.androidcountriesapp.ui.home.HomeViewModel
import com.atakandalkiran.androidcountriesapp.ui.home.RefreshStatus
import com.atakandalkiran.androidcountriesapp.ui.saved.SavedViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val service = FakeCountriesService()
    private val dao = FakeCountriesDao()
    private val repository =
        CountriesRepository(CountriesRemoteDataSource(service), dao, dispatcher)

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun homeShowsLoadingThenTheDownloadedCountries() = runTest(dispatcher) {
        val viewModel = HomeViewModel(HomeUseCase(repository))
        val states = record(viewModel.uiState)

        viewModel.refreshCountries()
        runCurrent()

        assertTrue(states.any { it.refreshStatus == RefreshStatus.LOADING })
        assertEquals(RefreshStatus.IDLE, states.last().refreshStatus)
        assertEquals(250, states.last().countries.size)
    }

    @Test
    fun homeFailsOnlyWithoutLocalDataAndRecoversOnRetry() = runTest(dispatcher) {
        val viewModel = HomeViewModel(HomeUseCase(repository))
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
    fun homeFiltersByContinent() = runTest(dispatcher) {
        repository.refreshIfStale()
        dao.insertAll(listOf(dao.countries.getValue("Country 7").copy(continents = listOf("Asia"))))
        val viewModel = HomeViewModel(HomeUseCase(repository))
        record(viewModel.uiState)

        viewModel.selectContinent("Asia")
        runCurrent()
        assertEquals("Asia", viewModel.uiState.value.selectedContinent)
        assertEquals(listOf("Country 7"), viewModel.uiState.value.countries.map { it.name.common })

        viewModel.selectContinent("All")
        runCurrent()
        assertEquals(250, viewModel.uiState.value.countries.size)
    }

    @Test
    fun savingEmitsANewStateAndLeavesTheOldOneUntouched() = runTest(dispatcher) {
        repository.refreshIfStale()
        val home = HomeViewModel(HomeUseCase(repository))
        val saved = SavedViewModel(SavedUseCase(repository))
        record(home.uiState)
        record(saved.uiState)
        val before = home.uiState.value

        home.setSaved(before.countries.first(), saved = true)
        runCurrent()

        assertFalse(before.countries.first().isFavorite)
        assertTrue(home.uiState.value.countries.first().isFavorite)
        assertEquals(1, saved.uiState.value.countries.size)

        saved.removeSavedCountry(saved.uiState.value.countries.first())
        runCurrent()
        assertTrue(saved.uiState.value.countries.isEmpty())
    }

    @Test
    fun detailListsAHeaderAndAValuePerProperty() = runTest(dispatcher) {
        repository.refreshIfStale()
        val country = dao.countries.getValue("Country 7")
        val viewModel = DetailViewModel()

        viewModel.setCountry(country)

        val state = viewModel.uiState.value
        assertEquals(country, state.country)
        assertEquals(List(32) { it }, state.items.map { it.id })
        assertEquals(List(32) { it % 2 }, state.items.map { it.type })
    }

    /** Subscribes like a visible screen would, and collects every state. */
    private fun <T> TestScope.record(flow: StateFlow<T>): List<T> {
        val states = mutableListOf<T>()
        backgroundScope.launch { flow.collect { states += it } }
        runCurrent()
        return states
    }
}
