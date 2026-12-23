package com.atakandalkiran.androidcountriesapp.ui.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atakandalkiran.androidcountriesapp.R
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.data.model.SearchHistoryModel
import com.atakandalkiran.androidcountriesapp.ui.common.CountriesTopBar
import com.atakandalkiran.androidcountriesapp.ui.common.CountryGrid
import com.atakandalkiran.androidcountriesapp.ui.common.LOADING_TAG
import com.atakandalkiran.androidcountriesapp.ui.common.SettingsAction
import com.atakandalkiran.androidcountriesapp.ui.searchsettings.SearchSettingsRoute

const val SEARCH_FIELD_TAG = "searchField"

@Composable
fun SearchRoute(
    onCountryClick: (CountryInfos) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showSettings by rememberSaveable { mutableStateOf(false) }
    SearchScreen(
        state = state,
        onSearch = viewModel::search,
        onClearSearch = viewModel::showHistory,
        onRemoveFromHistory = viewModel::removeFromHistory,
        onCountryClick = onCountryClick,
        onSavedChange = viewModel::setSaved,
        onSettingsClick = { showSettings = true }
    )
    if (showSettings) SearchSettingsRoute(onDismiss = { showSettings = false })
}

@Composable
fun SearchScreen(
    state: SearchUiState,
    onSearch: (String) -> Unit,
    onClearSearch: () -> Unit,
    onRemoveFromHistory: (SearchHistoryModel) -> Unit,
    onCountryClick: (CountryInfos) -> Unit,
    onSavedChange: (CountryInfos, Boolean) -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by rememberSaveable { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val submit = {
        // Also closes the keyboard.
        focusManager.clearFocus()
        onSearch(query)
    }

    Column(modifier.fillMaxSize()) {
        CountriesTopBar(title = stringResource(R.string.search)) { SettingsAction(onSettingsClick) }
        SearchField(
            query = query,
            onQueryChange = { query = it },
            onSubmit = submit,
            onClear = {
                query = ""
                onClearSearch()
            }
        )
        when (state.content) {
            SearchContent.HISTORY -> SearchHistory(
                history = state.history,
                onItemClick = {
                    query = it.searchedKeyword
                    submit()
                },
                onRemoveClick = onRemoveFromHistory
            )
            SearchContent.LOADING -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator(Modifier.testTag(LOADING_TAG))
            }
            SearchContent.RESULTS -> CountryGrid(state.results, onCountryClick, onSavedChange)
            SearchContent.UNAVAILABLE -> Unit
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onClear: () -> Unit
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        label = { Text(stringResource(R.string.search)) },
        singleLine = true,
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(
                        painter = painterResource(R.drawable.baseline_clear_24),
                        contentDescription = stringResource(R.string.clear_search_field)
                    )
                }
            }
        },
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            autoCorrectEnabled = false,
            imeAction = ImeAction.Search
        ),
        keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(SEARCH_FIELD_TAG)
    )
}

@Composable
private fun SearchHistory(
    history: List<SearchHistoryModel>,
    onItemClick: (SearchHistoryModel) -> Unit,
    onRemoveClick: (SearchHistoryModel) -> Unit
) {
    LazyColumn(Modifier.fillMaxSize()) {
        items(history, key = { it.id }) { item ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onItemClick(item) }
                    .padding(start = 16.dp)
            ) {
                Text(
                    text = item.searchedKeyword,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { onRemoveClick(item) }) {
                    Icon(
                        painter = painterResource(R.drawable.search_history_clean),
                        contentDescription = stringResource(R.string.clear_from_search_history)
                    )
                }
            }
            HorizontalDivider()
        }
    }
}
