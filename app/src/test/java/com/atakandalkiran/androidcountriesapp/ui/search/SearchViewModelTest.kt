package com.atakandalkiran.androidcountriesapp.ui.search

import com.atakandalkiran.androidcountriesapp.data.remote.CountriesRemoteDataSource
import com.atakandalkiran.androidcountriesapp.data.repository.CountriesRepository
import com.atakandalkiran.androidcountriesapp.domain.usecases.SearchSettingsUseCase
import com.atakandalkiran.androidcountriesapp.domain.usecases.SearchUseCase
import com.atakandalkiran.androidcountriesapp.testing.FakeCountriesDao
import com.atakandalkiran.androidcountriesapp.testing.FakeCountriesService
import com.atakandalkiran.androidcountriesapp.testing.MainDispatcherRule
import com.atakandalkiran.androidcountriesapp.testing.country
import com.atakandalkiran.androidcountriesapp.ui.searchsettings.SearchSettingsViewModel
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
class SearchViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val service = FakeCountriesService()
    private val dao = FakeCountriesDao()
    private val repository =
        CountriesRepository(CountriesRemoteDataSource(service), dao, main.dispatcher)

    @Test
    fun showsLiveResultsAndRemembersTheKeywordOnce() = runTest(main.dispatcher) {
        repository.refreshIfStale()
        val viewModel = viewModel()
        runCurrent()

        viewModel.search(" Country 24 ")
        assertEquals(SearchContent.LOADING, viewModel.uiState.value.content)
        runCurrent()
        viewModel.search("Country 24")
        runCurrent()

        val state = viewModel.uiState.value
        assertEquals(SearchContent.RESULTS, state.content)
        assertEquals(listOf("Country 24") + List(10) { "Country 24$it" }, state.results.map { it.name.common })
        assertEquals(listOf("Country 24"), state.history.map { it.searchedKeyword })

        viewModel.setSaved(state.results.first(), saved = true)
        runCurrent()
        assertTrue(viewModel.uiState.value.results.first().isFavorite)
    }

    @Test
    fun aNewSearchReplacesTheOneStillLoading() = runTest(main.dispatcher) {
        service.gate = CompletableDeferred()
        val viewModel = viewModel()
        viewModel.search("Country 1")
        runCurrent()

        viewModel.search("Country 249")
        service.gate!!.complete(Unit)
        runCurrent()

        assertEquals(listOf("Country 249"), viewModel.uiState.value.results.map { it.name.common })
    }

    @Test
    fun blankSearchIsNotRemembered() = runTest(main.dispatcher) {
        repository.refreshIfStale()
        val viewModel = viewModel()

        viewModel.search("   ")
        runCurrent()

        assertEquals(SearchContent.RESULTS, viewModel.uiState.value.content)
        assertTrue(viewModel.uiState.value.results.isEmpty())
        assertTrue(viewModel.uiState.value.history.isEmpty())
    }

    @Test
    fun isUnavailableWithoutACatalog() = runTest(main.dispatcher) {
        service.failAtOffset = 0
        val viewModel = viewModel()

        viewModel.search("Country")
        runCurrent()

        assertEquals(SearchContent.UNAVAILABLE, viewModel.uiState.value.content)
    }

    @Test
    fun clearingTheFieldLeavesARunningSearch() = runTest(main.dispatcher) {
        val viewModel = viewModel()

        viewModel.search("Country")
        viewModel.showHistory()
        runCurrent()

        assertEquals(SearchContent.HISTORY, viewModel.uiState.value.content)
        assertFalse(viewModel.uiState.value.history.isEmpty())
    }

    @Test
    fun historyCanBeRemovedOneByOneOrCleared() = runTest(main.dispatcher) {
        dao.insertAll(listOf(country("Peru")))
        val viewModel = viewModel()
        listOf("a", "b", "c").forEach {
            viewModel.search(it)
            runCurrent()
        }

        viewModel.removeFromHistory(viewModel.uiState.value.history.first())
        runCurrent()
        assertEquals(listOf("b", "c"), viewModel.uiState.value.history.map { it.searchedKeyword })

        SearchSettingsViewModel(SearchSettingsUseCase(repository)).clearSearchedHistory()
        runCurrent()
        assertTrue(viewModel.uiState.value.history.isEmpty())
    }

    private fun viewModel() = SearchViewModel(SearchUseCase(repository))
}
