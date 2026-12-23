package com.atakandalkiran.androidcountriesapp.ui.detail

import com.atakandalkiran.androidcountriesapp.data.remote.CountriesRemoteDataSource
import com.atakandalkiran.androidcountriesapp.data.repository.CountriesRepository
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.domain.usecases.DetailUseCase
import com.atakandalkiran.androidcountriesapp.testing.FakeCountriesDao
import com.atakandalkiran.androidcountriesapp.testing.FakeCountriesService
import com.atakandalkiran.androidcountriesapp.testing.MainDispatcherRule
import com.atakandalkiran.androidcountriesapp.testing.bareCountry
import com.atakandalkiran.androidcountriesapp.testing.country
import com.atakandalkiran.androidcountriesapp.testing.record
import androidx.lifecycle.SavedStateHandle
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Needs Robolectric because reading the typed navigation argument uses a Bundle. */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class DetailViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val service = FakeCountriesService()
    private val dao = FakeCountriesDao()
    private val repository =
        CountriesRepository(CountriesRemoteDataSource(service), dao, main.dispatcher)

    @Test
    fun showsTheCountryFromTheNavigationArgument() = runTest(main.dispatcher) {
        dao.insertAll(listOf(country("Peru"), country("Chile")))
        val viewModel = viewModel("Chile")
        assertNull(viewModel.uiState.value.country)

        record(viewModel.uiState)

        val state = viewModel.uiState.value
        assertEquals("Chile", state.country?.name?.common)
        assertEquals(16, state.items.size)
        assertEquals("AAA, BBB", state.valueOf(Titles.TXT_BORDERS))
        assertEquals("Chile City", state.valueOf(Titles.TXT_CAPITAL_CITY))
        assertEquals("UTC, UTC+01:00", state.valueOf(Titles.TXT_TIMEZONES))
        assertEquals("XX", state.valueOf(Titles.TXT_ISO_3166_CODE))
    }

    @Test
    fun explainsMissingLists() = runTest(main.dispatcher) {
        dao.insertAll(listOf(bareCountry("Bare")))
        val viewModel = viewModel("Bare")
        record(viewModel.uiState)

        val state = viewModel.uiState.value
        assertEquals(CountryInfos.NO_BORDER_COUNTRY_MSG, state.valueOf(Titles.TXT_BORDERS))
        assertEquals(CountryInfos.NO_CAPITAL_CITY_MSG, state.valueOf(Titles.TXT_CAPITAL_CITY))
    }

    @Test
    fun keepsTheCountryWhileTheCatalogIsReplaced() = runTest(main.dispatcher) {
        dao.insertAll(listOf(country("Peru")))
        val viewModel = viewModel("Peru")
        record(viewModel.uiState)

        dao.clearCatalog()
        runCurrent()
        assertEquals("Peru", viewModel.uiState.value.country?.name?.common)

        dao.insertAll(listOf(country("Peru").copy(population = 99)))
        runCurrent()
        assertEquals("99", viewModel.uiState.value.valueOf(Titles.TXT_POPULATION))
    }

    private fun viewModel(countryName: String) = DetailViewModel(
        SavedStateHandle(mapOf("countryName" to countryName)), DetailUseCase(repository)
    )

    private fun DetailUiState.valueOf(title: String) = items.single { it.title == title }.value
}
