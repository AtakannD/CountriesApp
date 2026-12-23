package com.atakandalkiran.androidcountriesapp.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.atakandalkiran.androidcountriesapp.R
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.ui.common.CountriesTopBar
import com.atakandalkiran.androidcountriesapp.ui.common.CountryGrid
import com.atakandalkiran.androidcountriesapp.ui.common.LOADING_TAG

private val continentLabels = listOf(
    R.string.chip_all,
    R.string.chipAfrica,
    R.string.chipAntarctica,
    R.string.chipAsia,
    R.string.chipEurope,
    R.string.chipNAmerica,
    R.string.chipSAmerica,
    R.string.chipOceania
)

@Composable
fun HomeRoute(
    onCountryClick: (CountryInfos) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.refreshCountries() }
    HomeScreen(
        state = state,
        onContinentClick = viewModel::selectContinent,
        onCountryClick = onCountryClick,
        onSavedChange = viewModel::setSaved,
        onRetry = viewModel::refreshCountries
    )
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    onContinentClick: (String) -> Unit,
    onCountryClick: (CountryInfos) -> Unit,
    onSavedChange: (CountryInfos, Boolean) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize()) {
        CountriesTopBar(title = stringResource(R.string.home))
        if (state.refreshStatus == RefreshStatus.FAILED) {
            ConnectionError(onRetry)
        } else {
            ContinentChips(state.selectedContinent, onContinentClick)
            HorizontalDivider()
            Box(Modifier.fillMaxSize()) {
                HomeCountries(state, onCountryClick, onSavedChange)
                if (state.refreshStatus == RefreshStatus.LOADING) {
                    CircularProgressIndicator(
                        Modifier
                            .align(Alignment.Center)
                            .testTag(LOADING_TAG)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeCountries(
    state: HomeUiState,
    onCountryClick: (CountryInfos) -> Unit,
    onSavedChange: (CountryInfos, Boolean) -> Unit
) {
    val gridState = rememberLazyGridState()
    // Another continent starts at the top; coming back to the screen keeps the position.
    var shownContinent by rememberSaveable { mutableStateOf(state.selectedContinent) }
    LaunchedEffect(state.selectedContinent) {
        if (shownContinent != state.selectedContinent) {
            shownContinent = state.selectedContinent
            gridState.scrollToItem(0)
        }
    }
    CountryGrid(state.countries, onCountryClick, onSavedChange, state = gridState)
}

@Composable
private fun ContinentChips(selectedContinent: String, onContinentClick: (String) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp)
    ) {
        continentLabels.forEach { label ->
            val continent = stringResource(label)
            FilterChip(
                selected = continent == selectedContinent,
                onClick = { onContinentClick(continent) },
                label = { Text(continent) },
                shape = CircleShape,
                border = null,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    labelColor = MaterialTheme.colorScheme.onBackground,
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = Color.Black
                )
            )
        }
    }
}

@Composable
private fun ConnectionError(onRetry: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.baseline_signal_wifi_bad_40),
            contentDescription = null,
            modifier = Modifier
                .padding(top = 36.dp)
                .size(80.dp)
        )
        Text(
            text = stringResource(R.string.connection_error),
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        Text(
            text = stringResource(R.string.connection_error_description),
            style = MaterialTheme.typography.bodyMedium
        )
        Button(
            onClick = onRetry,
            modifier = Modifier
                .padding(top = 32.dp)
                .fillMaxWidth()
                .height(64.dp)
        ) {
            Text(stringResource(R.string.retry_to_connect))
        }
    }
}
