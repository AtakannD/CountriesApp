package com.atakandalkiran.androidcountriesapp

import android.content.Context
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.ui.setupWithNavController
import androidx.navigation.fragment.NavHostFragment
import com.atakandalkiran.androidcountriesapp.databinding.ActivityMainBinding
import com.atakandalkiran.androidcountriesapp.data.repository.CountriesRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var countriesRepository: CountriesRepository

    lateinit var binding: ActivityMainBinding

    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        // Status bar sits on the green app bar color -> light icons.
        // Navigation bar sits on the cream bottom bar -> icons follow light/dark mode.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)
        applyWindowInsets()

        val navHostFragment = supportFragmentManager.findFragmentById(
            R.id.navHostFragment
        ) as NavHostFragment
        navController = navHostFragment.navController

        binding.bottomNavigationBar.setupWithNavController(navController)
    }

    /**
     * Edge-to-edge is enforced from targetSdk 35. The root takes the top/side insets
     * (its green background fills the status bar area); the bottom navigation bar
     * takes the bottom inset itself, unless the keyboard is open, in which case the
     * root is lifted above the keyboard instead.
     */
    private fun applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { root, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            val keyboardOpen = ime.bottom > 0

            root.updatePadding(
                left = bars.left,
                top = bars.top,
                right = bars.right,
                bottom = if (keyboardOpen) ime.bottom else 0
            )

            // Children only see what the root has not handled.
            val remainingBottom = if (keyboardOpen) 0 else bars.bottom
            WindowInsetsCompat.Builder(insets)
                .setInsets(
                    WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
                    Insets.of(0, 0, 0, remainingBottom)
                )
                .setInsets(WindowInsetsCompat.Type.ime(), Insets.NONE)
                .build()
        }
    }

    /** Enforces the age limit of the downloaded data on every screen, not just Home. */
    override fun onStart() {
        super.onStart()
        lifecycleScope.launch { countriesRepository.refreshIfStale() }
    }

    override fun onSupportNavigateUp(): Boolean = navController.navigateUp()

    fun hideKeyboard(view: View) {
        val imm: InputMethodManager =
            getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }
}