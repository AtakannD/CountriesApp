package com.atakandalkiran.androidcountriesapp.ui.detail

import com.atakandalkiran.androidcountriesapp.testing.country
import com.atakandalkiran.androidcountriesapp.ui.theme.CountriesTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DetailScreenTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun showsNamesAndEveryProperty() {
        val items = List(16) { DetailItem("Title $it", "Value $it") }
        compose.setContent {
            CountriesTheme { DetailScreen(DetailUiState(country("Peru"), items)) }
        }

        compose.onNodeWithText("Peru").assertIsDisplayed()
        compose.onNodeWithText("Republic of Peru").assertIsDisplayed()
        items.forEach {
            compose.onNodeWithText(it.title).performScrollTo().assertIsDisplayed()
            compose.onNodeWithText(it.value).performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun showsOnlyTheTitleUntilTheCountryArrives() {
        compose.setContent { CountriesTheme { DetailScreen(DetailUiState()) } }
        compose.onNodeWithText("Detail").assertIsDisplayed()
    }
}
