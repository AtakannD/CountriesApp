package com.atakandalkiran.androidcountriesapp.ui.navigation

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.atakandalkiran.androidcountriesapp.MainActivity
import com.atakandalkiran.androidcountriesapp.ui.search.SEARCH_FIELD_TAG
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The whole app from MainActivity down to Room; only the network is fake. */
@OptIn(ExperimentalTestApi::class)
@HiltAndroidTest
@Config(application = HiltTestApplication::class)
@RunWith(AndroidJUnit4::class)
class AppNavigationTest {

    @get:Rule(order = 0)
    val hilt = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun opensACountryAndComesBack() {
        waitFor(hasText("Country 0"))
        compose.onNodeWithText("Country 0").performClick()

        waitFor(hasText("Continent:"))
        compose.onNodeWithText("Detail").assertIsDisplayed()
        tab("Home").assertIsSelected()

        compose.runOnUiThread { compose.activity.onBackPressedDispatcher.onBackPressed() }
        waitFor(hasText("Asia"))
    }

    @Test
    fun everyTabKeepsItsOwnBackStack() {
        waitFor(hasText("Country 0"))
        compose.onNodeWithText("Country 0").performClick()
        waitFor(hasText("Continent:"))

        tab("Saved").performClick()
        waitFor(hasContentDescription("Settings"))
        tab("Saved").assertIsSelected()
        compose.onNodeWithText("Continent:").assertDoesNotExist()

        tab("Home").performClick()
        waitFor(hasText("Continent:"))
    }

    @Test
    fun savedCountryAppearsInSavedUntilCleared() {
        waitFor(hasText("Country 0"))
        compose.onAllNodesWithContentDescription("Save").onFirst().performClick()
        waitFor(hasContentDescription("Clear"))

        tab("Saved").performClick()
        waitFor(hasContentDescription("Settings"))
        waitFor(hasText("Country 0"))
        compose.onNodeWithContentDescription("Settings").performClick()
        waitFor(hasText("Clear Saved Countries"))
        compose.onNodeWithText("Clear Saved Countries").performClick()

        compose.waitUntilDoesNotExist(hasText("Country 0"), TIMEOUT)
    }

    @Test
    fun searchFindsACountryAndOpensItInItsOwnTab() {
        waitFor(hasText("Country 0"))
        tab("Search").performClick()
        waitFor(hasContentDescription("Settings"))
        compose.onNodeWithTag(SEARCH_FIELD_TAG).performTextInput("country 249")
        compose.onNodeWithTag(SEARCH_FIELD_TAG).performImeAction()

        waitFor(hasText("Country 249"))
        compose.onNodeWithText("Country 249").performClick()

        waitFor(hasText("Continent:"))
        tab("Search").assertIsSelected()
    }

    /** Room and the repository work on background threads. */
    private fun waitFor(matcher: SemanticsMatcher) =
        compose.waitUntilAtLeastOneExists(matcher, TIMEOUT)

    private fun tab(label: String) = compose.onNode(hasText(label) and isSelectable())

    private companion object {
        const val TIMEOUT = 10_000L
    }
}
