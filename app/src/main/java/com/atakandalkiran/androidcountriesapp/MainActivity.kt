package com.atakandalkiran.androidcountriesapp

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.atakandalkiran.androidcountriesapp.data.repository.CountriesRepository
import com.atakandalkiran.androidcountriesapp.ui.CountriesApp
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var countriesRepository: CountriesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        // Status bar sits on the green app bar color -> light icons.
        // Navigation bar sits on the cream bottom bar -> icons follow light/dark mode.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContent { CountriesApp() }
    }

    /** Enforces the age limit of the downloaded data on every screen, not just Home. */
    override fun onStart() {
        super.onStart()
        lifecycleScope.launch { countriesRepository.refreshIfStale() }
    }
}
