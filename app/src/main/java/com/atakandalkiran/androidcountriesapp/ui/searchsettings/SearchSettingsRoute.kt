package com.atakandalkiran.androidcountriesapp.ui.searchsettings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.atakandalkiran.androidcountriesapp.R
import com.atakandalkiran.androidcountriesapp.ui.common.SettingsSheet

@Composable
fun SearchSettingsRoute(
    onDismiss: () -> Unit,
    viewModel: SearchSettingsViewModel = hiltViewModel()
) {
    SettingsSheet(
        actionLabel = stringResource(R.string.clear_search_history),
        onAction = viewModel::clearSearchedHistory,
        onDismiss = onDismiss
    )
}
