package com.atakandalkiran.androidcountriesapp.ui.saved

import com.atakandalkiran.androidcountriesapp.testing.country
import com.atakandalkiran.androidcountriesapp.ui.theme.CountriesTheme
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SavedScreenTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun reportsOpenRemoveAndSettings() {
        val events = mutableListOf<String>()
        compose.setContent {
            CountriesTheme {
                SavedScreen(
                    state = SavedUiState(listOf(country("Peru", isFavorite = true))),
                    onCountryClick = { events += "open ${it.name.common}" },
                    onRemoveClick = { events += "remove ${it.name.common}" },
                    onSettingsClick = { events += "settings" }
                )
            }
        }

        compose.onNodeWithText("Peru").performClick()
        compose.onNodeWithContentDescription("Clear").performClick()
        compose.onNodeWithContentDescription("Settings").performClick()

        assertEquals(listOf("open Peru", "remove Peru", "settings"), events)
    }
}
