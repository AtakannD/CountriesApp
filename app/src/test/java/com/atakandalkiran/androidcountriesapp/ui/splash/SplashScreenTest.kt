package com.atakandalkiran.androidcountriesapp.ui.splash

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SplashScreenTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun finishesOnceTheAnimationHasPlayed() {
        var finished = 0
        compose.setContent { SplashScreen(onFinished = { finished++ }) }

        compose.waitUntil(timeoutMillis = 15_000) {
            // Lottie delivers the loaded animation through the main looper.
            compose.waitForIdle()
            finished > 0
        }

        assertEquals(1, finished)
    }
}
