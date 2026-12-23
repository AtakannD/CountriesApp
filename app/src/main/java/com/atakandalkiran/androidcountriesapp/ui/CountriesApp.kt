package com.atakandalkiran.androidcountriesapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.navigation.compose.rememberNavController
import com.atakandalkiran.androidcountriesapp.R
import com.atakandalkiran.androidcountriesapp.ui.navigation.CountriesBottomBar
import com.atakandalkiran.androidcountriesapp.ui.navigation.CountriesNavHost
import com.atakandalkiran.androidcountriesapp.ui.theme.CountriesTheme

/**
 * Edge-to-edge: the root takes the top and side insets, so its green background fills the
 * status bar area. The bottom bar takes the bottom inset, unless the keyboard is open: then
 * the root is lifted above the keyboard instead.
 */
@Composable
fun CountriesApp() {
    CountriesTheme {
        val navController = rememberNavController()
        Box(
            Modifier
                .fillMaxSize()
                .background(colorResource(R.color.status_bar))
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                )
                .imePadding()
        ) {
            Scaffold(
                bottomBar = { CountriesBottomBar(navController) },
                contentWindowInsets = WindowInsets(0)
            ) { padding ->
                CountriesNavHost(navController, Modifier.padding(padding))
            }
        }
    }
}
