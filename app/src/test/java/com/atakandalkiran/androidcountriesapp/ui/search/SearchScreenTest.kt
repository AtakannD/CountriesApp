package com.atakandalkiran.androidcountriesapp.ui.search

import com.atakandalkiran.androidcountriesapp.data.model.SearchHistoryModel
import com.atakandalkiran.androidcountriesapp.testing.country
import com.atakandalkiran.androidcountriesapp.ui.common.LOADING_TAG
import com.atakandalkiran.androidcountriesapp.ui.theme.CountriesTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SearchScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private var state by mutableStateOf(SearchUiState())
    private val events = mutableListOf<String>()

    @Test
    fun keyboardActionSearchesForTheText() {
        show()
        compose.onNodeWithTag(SEARCH_FIELD_TAG).performTextInput("Peru")
        assertEquals(emptyList<String>(), events)

        compose.onNodeWithTag(SEARCH_FIELD_TAG).performImeAction()

        assertEquals(listOf("search Peru"), events)
    }

    @Test
    fun clearButtonEmptiesTheFieldAndReturnsToHistory() {
        show()
        compose.onNodeWithContentDescription("Clear search").assertDoesNotExist()
        compose.onNodeWithTag(SEARCH_FIELD_TAG).performTextInput("Peru")

        compose.onNodeWithContentDescription("Clear search").performClick()

        compose.onNodeWithText("Peru").assertDoesNotExist()
        assertEquals(listOf("history"), events)
    }

    @Test
    fun historyItemFillsTheFieldAndSearches() {
        state = SearchUiState(history = listOf(SearchHistoryModel(1, "Peru")))
        show()

        compose.onNodeWithText("Peru").performClick()

        compose.onNodeWithTag(SEARCH_FIELD_TAG).assertTextContains("Peru")
        assertEquals(listOf("search Peru"), events)
    }

    @Test
    fun historyItemsCanBeRemoved() {
        state = SearchUiState(
            history = listOf(SearchHistoryModel(2, "Chile"), SearchHistoryModel(1, "Peru"))
        )
        show()

        compose.onAllNodesWithContentDescription("Clear").onFirst().performClick()

        assertEquals(listOf("remove Chile"), events)
    }

    @Test
    fun resultsReplaceTheHistory() {
        state = SearchUiState(
            content = SearchContent.RESULTS,
            history = listOf(SearchHistoryModel(1, "old search")),
            results = listOf(country("Peru"))
        )
        show()

        compose.onNodeWithText("old search").assertDoesNotExist()
        compose.onNodeWithText("Peru").performClick()
        compose.onNodeWithContentDescription("Save").performClick()
        assertEquals(listOf("open Peru", "saved Peru true"), events)
    }

    @Test
    fun loadingAndUnavailableHideTheLists() {
        val filled = SearchUiState(
            history = listOf(SearchHistoryModel(1, "old search")), results = listOf(country("Peru"))
        )
        state = filled.copy(content = SearchContent.LOADING)
        show()
        compose.onNodeWithTag(LOADING_TAG).assertIsDisplayed()
        compose.onNodeWithText("Peru").assertDoesNotExist()

        state = filled.copy(content = SearchContent.UNAVAILABLE)
        compose.onNodeWithTag(LOADING_TAG).assertDoesNotExist()
        compose.onNodeWithText("Peru").assertDoesNotExist()
        compose.onNodeWithText("old search").assertDoesNotExist()
    }

    private fun show() = compose.setContent {
        CountriesTheme {
            SearchScreen(
                state = state,
                onSearch = { events += "search $it" },
                onClearSearch = { events += "history" },
                onRemoveFromHistory = { events += "remove ${it.searchedKeyword}" },
                onCountryClick = { events += "open ${it.name.common}" },
                onSavedChange = { country, saved -> events += "saved ${country.name.common} $saved" },
                onSettingsClick = { events += "settings" }
            )
        }
    }
}
