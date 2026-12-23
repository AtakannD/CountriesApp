package com.atakandalkiran.androidcountriesapp.ui.home

import com.atakandalkiran.androidcountriesapp.testing.country
import com.atakandalkiran.androidcountriesapp.ui.common.LOADING_TAG
import com.atakandalkiran.androidcountriesapp.ui.theme.CountriesTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import org.robolectric.annotation.Config
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private var state by mutableStateOf(HomeUiState())
    private val events = mutableListOf<String>()

    @Test
    fun showsCountriesAndReportsClicks() {
        state = HomeUiState(countries = listOf(country("Peru")))
        show()

        compose.onNodeWithText("Peru").assertIsDisplayed()
        compose.onNodeWithText("Republic of Peru").assertIsDisplayed()
        compose.onNodeWithText("Population: 1234").assertIsDisplayed()
        compose.onNodeWithText("XX").assertIsDisplayed()

        compose.onNodeWithText("Peru").performClick()
        compose.onNodeWithContentDescription("Save").performClick()
        assertEquals(listOf("open Peru", "saved Peru true"), events)
    }

    @Test
    fun savedCountryOffersToClearIt() {
        state = HomeUiState(countries = listOf(country("Peru", isFavorite = true)))
        show()

        compose.onNodeWithContentDescription("Save").assertDoesNotExist()
        compose.onNodeWithContentDescription("Clear").performClick()

        assertEquals(listOf("saved Peru false"), events)
    }

    @Test
    fun continentChipsShowTheSelection() {
        state = HomeUiState(selectedContinent = "Asia")
        show()

        compose.onNodeWithText("Asia").assertIsSelected()
        compose.onNodeWithText("All").assertIsNotSelected()
        compose.onNodeWithText("Oceania").performScrollTo().performClick()
        assertEquals(listOf("continent Oceania"), events)
    }

    @Test
    fun anotherContinentStartsAtTheTop() {
        state = HomeUiState(countries = List(50) { country("Country $it") })
        show()
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(40)
        compose.onNodeWithText("Country 0").assertDoesNotExist()

        state = state.copy(selectedContinent = "Europe")

        compose.onNodeWithText("Country 0").assertIsDisplayed()
    }

    @Test
    fun loadingShowsProgress() {
        state = HomeUiState(refreshStatus = RefreshStatus.LOADING)
        show()
        compose.onNodeWithTag(LOADING_TAG).assertIsDisplayed()

        state = HomeUiState()
        compose.onNodeWithTag(LOADING_TAG).assertDoesNotExist()
    }

    @Test
    fun failureReplacesTheListWithARetryButton() {
        state = HomeUiState(refreshStatus = RefreshStatus.FAILED)
        show()

        compose.onNodeWithText("Asia").assertDoesNotExist()
        compose.onNodeWithText("Try to Connect Again").performScrollTo().performClick()

        assertEquals(listOf("retry"), events)
    }

    @Test
    fun portraitStacksTheCards() {
        state = HomeUiState(countries = listOf(country("Peru"), country("Chile")))
        show()
        assertEquals(bounds("Peru").left, bounds("Chile").left, 0f)
    }

    @Test
    @Config(qualifiers = "w800dp-h400dp-land")
    fun landscapePutsTwoCardsSideBySide() {
        state = HomeUiState(countries = listOf(country("Peru"), country("Chile")))
        show()
        assertEquals(bounds("Peru").top, bounds("Chile").top, 0f)
    }

    private fun bounds(text: String) =
        compose.onNodeWithText(text).fetchSemanticsNode().boundsInRoot

    private fun show() = compose.setContent {
        CountriesTheme {
            HomeScreen(
                state = state,
                onContinentClick = { events += "continent $it" },
                onCountryClick = { events += "open ${it.name.common}" },
                onSavedChange = { country, saved -> events += "saved ${country.name.common} $saved" },
                onRetry = { events += "retry" }
            )
        }
    }
}
