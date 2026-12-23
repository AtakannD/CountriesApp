package com.atakandalkiran.androidcountriesapp

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The installed app on a device: the splash animation plays and leads to Home. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class AppLaunchTest {

    @get:Rule
    val compose = createAndroidComposeRule<SplashActivity>()

    @Test
    fun splashLeadsToHome() {
        val homeTab = hasText("Home") and isSelectable()
        compose.waitUntilAtLeastOneExists(homeTab, timeoutMillis = 30_000)
        compose.onNode(homeTab).assertIsSelected()
    }
}
