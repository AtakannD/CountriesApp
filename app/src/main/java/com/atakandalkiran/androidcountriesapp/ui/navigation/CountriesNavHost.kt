package com.atakandalkiran.androidcountriesapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.atakandalkiran.androidcountriesapp.data.model.CountryInfos
import com.atakandalkiran.androidcountriesapp.ui.detail.DetailRoute
import com.atakandalkiran.androidcountriesapp.ui.home.HomeRoute
import com.atakandalkiran.androidcountriesapp.ui.saved.SavedRoute
import com.atakandalkiran.androidcountriesapp.ui.search.SearchRoute

@Composable
fun CountriesNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    val openDetail: (CountryInfos) -> Unit = {
        navController.navigate(DetailDestination(it.name.common)) { launchSingleTop = true }
    }
    NavHost(navController, startDestination = HomeGraph, modifier = modifier) {
        navigation<HomeGraph>(startDestination = HomeDestination) {
            composable<HomeDestination> { HomeRoute(onCountryClick = openDetail) }
            detail()
        }
        navigation<SearchGraph>(startDestination = SearchDestination) {
            composable<SearchDestination> { SearchRoute(onCountryClick = openDetail) }
            detail()
        }
        navigation<SavedGraph>(startDestination = SavedDestination) {
            composable<SavedDestination> { SavedRoute(onCountryClick = openDetail) }
            detail()
        }
    }
}

private fun NavGraphBuilder.detail() {
    composable<DetailDestination> { DetailRoute() }
}
