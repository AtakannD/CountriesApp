package com.atakandalkiran.androidcountriesapp.ui.savedsettings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.atakandalkiran.androidcountriesapp.R
import com.atakandalkiran.androidcountriesapp.ui.common.SettingsSheet

@Composable
fun SavedSettingsRoute(onDismiss: () -> Unit, viewModel: SavedSettingsViewModel = hiltViewModel()) {
    SettingsSheet(
        actionLabel = stringResource(R.string.clear_saved_countries),
        onAction = viewModel::deleteSavedAllCountries,
        onDismiss = onDismiss
    )
}
