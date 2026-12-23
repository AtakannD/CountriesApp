package com.atakandalkiran.androidcountriesapp.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.atakandalkiran.androidcountriesapp.R
import kotlinx.serialization.Serializable

// One nested graph per tab, so every tab keeps its own back stack.
@Serializable
data object HomeGraph

@Serializable
data object SearchGraph

@Serializable
data object SavedGraph

@Serializable
data object HomeDestination

@Serializable
data object SearchDestination

@Serializable
data object SavedDestination

/** Carries only the Room primary key; the screen loads the country itself. */
@Serializable
data class DetailDestination(val countryName: String)

enum class TopLevelTab(
    val graph: Any,
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int
) {
    HOME(HomeGraph, R.string.home, R.drawable.baseline_home_24),
    SEARCH(SearchGraph, R.string.search, R.drawable.baseline_search_24),
    SAVED(SavedGraph, R.string.saved, R.drawable.baseline_save_alt_24)
}
