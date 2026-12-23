package com.atakandalkiran.androidcountriesapp.ui.saved

import com.atakandalkiran.androidcountriesapp.data.remote.CountriesRemoteDataSource
import com.atakandalkiran.androidcountriesapp.data.repository.CountriesRepository
import com.atakandalkiran.androidcountriesapp.domain.usecases.SavedSettingsUseCase
import com.atakandalkiran.androidcountriesapp.domain.usecases.SavedUseCase
import com.atakandalkiran.androidcountriesapp.testing.FakeCountriesDao
import com.atakandalkiran.androidcountriesapp.testing.FakeCountriesService
import com.atakandalkiran.androidcountriesapp.testing.MainDispatcherRule
import com.atakandalkiran.androidcountriesapp.testing.country
import com.atakandalkiran.androidcountriesapp.testing.record
import com.atakandalkiran.androidcountriesapp.ui.savedsettings.SavedSettingsViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SavedViewModelTest {

    @get:Rule
    val main = MainDispatcherRule()

    private val service = FakeCountriesService()
    private val dao = FakeCountriesDao()
    private val repository =
        CountriesRepository(CountriesRemoteDataSource(service), dao, main.dispatcher)

    @Test
    fun showsOnlySavedCountriesAndRemovesThem() = runTest(main.dispatcher) {
        dao.insertAll(listOf(country("Peru"), country("Chile")))
        repository.setSaved(country("Peru"), saved = true)
        val viewModel = SavedViewModel(SavedUseCase(repository))
        record(viewModel.uiState)
        val saved = viewModel.uiState.value.countries.single()
        assertEquals("Peru", saved.name.common)

        viewModel.removeSavedCountry(saved)
        runCurrent()

        assertTrue(viewModel.uiState.value.countries.isEmpty())
        assertFalse(dao.countries.getValue("Peru").isFavorite)
    }

    @Test
    fun clearingInSettingsEmptiesTheList() = runTest(main.dispatcher) {
        dao.insertAll(listOf(country("Peru"), country("Chile")))
        repository.setSaved(country("Peru"), saved = true)
        repository.setSaved(country("Chile"), saved = true)
        val viewModel = SavedViewModel(SavedUseCase(repository))
        record(viewModel.uiState)
        assertEquals(2, viewModel.uiState.value.countries.size)

        SavedSettingsViewModel(SavedSettingsUseCase(repository)).deleteSavedAllCountries()
        runCurrent()

        assertTrue(viewModel.uiState.value.countries.isEmpty())
    }
}
