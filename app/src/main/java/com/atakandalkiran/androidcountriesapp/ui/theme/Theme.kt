package com.atakandalkiran.androidcountriesapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.atakandalkiran.androidcountriesapp.R

/**
 * Brand colors live in colors.xml (with values-night variants) because the launcher icon and
 * the window background use them too; this maps them onto Material 3 roles.
 */
@Composable
fun CountriesTheme(content: @Composable () -> Unit) {
    val primary = colorResource(R.color.holo_green)
    val cream = colorResource(R.color.cream)
    val classicCream = colorResource(R.color.classic_cream)

    val colorScheme = if (isSystemInDarkTheme()) {
        darkColorScheme(
            primary = primary,
            onPrimary = Color.White,
            background = cream,
            onBackground = Color.White,
            surface = classicCream,
            onSurface = Color.White,
            surfaceVariant = classicCream,
            onSurfaceVariant = Color.White.copy(alpha = 0.7f),
            surfaceContainerLow = classicCream,
            surfaceContainer = classicCream,
            surfaceContainerHighest = classicCream
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            background = cream,
            onBackground = Color.Black.copy(alpha = 0.87f),
            surface = classicCream,
            onSurface = Color.Black.copy(alpha = 0.87f),
            surfaceVariant = classicCream,
            onSurfaceVariant = Color.Black.copy(alpha = 0.6f),
            surfaceContainerLow = classicCream,
            surfaceContainer = classicCream,
            surfaceContainerHighest = classicCream
        )
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}
