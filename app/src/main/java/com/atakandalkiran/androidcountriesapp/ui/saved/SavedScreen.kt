package com.atakandalkiran.androidcountriesapp.ui.saved

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atakandalkiran.androidcountriesapp.R
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.ui.common.CountriesTopBar
import com.atakandalkiran.androidcountriesapp.ui.common.CountryGrid
import com.atakandalkiran.androidcountriesapp.ui.common.SettingsAction
import com.atakandalkiran.androidcountriesapp.ui.savedsettings.SavedSettingsRoute

@Composable
fun SavedRoute(
    onCountryClick: (CountryInfos) -> Unit,
    viewModel: SavedViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showSettings by rememberSaveable { mutableStateOf(false) }
    SavedScreen(
        state = state,
        onCountryClick = onCountryClick,
        onRemoveClick = viewModel::removeSavedCountry,
        onSettingsClick = { showSettings = true }
    )
    if (showSettings) SavedSettingsRoute(onDismiss = { showSettings = false })
}

@Composable
fun SavedScreen(
    state: SavedUiState,
    onCountryClick: (CountryInfos) -> Unit,
    onRemoveClick: (CountryInfos) -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize()) {
        CountriesTopBar(title = stringResource(R.string.saved)) { SettingsAction(onSettingsClick) }
        CountryGrid(
            countries = state.countries,
            onCountryClick = onCountryClick,
            // Every country here is saved, so the button can only remove it.
            onSavedChange = { country, _ -> onRemoveClick(country) }
        )
    }
}
