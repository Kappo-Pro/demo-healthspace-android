package com.vitalflow.app

import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.google.android.material.tabs.TabLayout
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.vitalflow.app.data.api.ApiService
import com.vitalflow.app.data.api.SessionExpiredHandler
import com.vitalflow.app.data.api.SessionManager
import com.vitalflow.app.data.datastore.UserPreferencesManager
import com.vitalflow.app.databinding.ActivityMainBinding
import com.vitalflow.app.di.ApiService1
import com.vitalflow.app.utils.setStatusBarColor
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject


@AndroidEntryPoint
class MainActivity : AppCompatActivity(), SessionExpiredHandler {

    private lateinit var navController: NavController
    private lateinit var binding: ActivityMainBinding
    private lateinit var firebaseAnalytics: FirebaseAnalytics

    private var currentMenuId: Int? = null

    // Store arguments received when navigating to a chart screen
    private var chartNavArguments: Bundle? = null
    private var isTabNavigationInProgress = false

    @Inject
    @ApiService1
    lateinit var apiService: ApiService
    @Inject
    lateinit var userPreferencesManager: UserPreferencesManager


    override fun onCreate(savedInstanceState: Bundle?) {
        SessionManager.register(this)

        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val themeId = prefs.getInt("selected_theme", R.style.Theme_VitalFlow_Default)
        val color = prefs.getInt("selected_theme_status_bar", R.color.color_13071B)
        val isLightTheme = prefs.getBoolean("is_light_theme", false)
        setTheme(themeId)
        setStatusBarColor(
            window, this, color, isLightTheme
        )

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        setupBottomNav(navController)

        firebaseAnalytics = FirebaseAnalytics.getInstance(this)
        FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled = true
    }

    private fun setupBottomNav(navController: NavController) {

        navController.addOnDestinationChangedListener { _, destination, arguments ->

            val isBottomNavVisible = when (destination.id) {
                R.id.omniROMFragment, R.id.excerciseListFragment, R.id.tutorialFragment -> {
                    inflateMenuIfNeeded(R.menu.omnirom_exercise_menu)
                    true
                }

                else -> false
            }

            val isChartSection = destination.id in listOf(
                R.id.chartFragment,
                R.id.scoreFragment,
                R.id.mobilityFragment
            )

            binding.bottomNavView.visibility = if (isBottomNavVisible) View.VISIBLE else View.GONE
            if (isChartSection) {
                setupChartTabs(navController, arguments)
                binding.chartTabLayout.visibility = View.VISIBLE
            } else binding.chartTabLayout.visibility = View.GONE

            val itemIdToSelect = when (destination.id) {
                R.id.omniROMFragment, R.id.excerciseListFragment, R.id.tutorialFragment -> destination.id

                else -> null
            }

            itemIdToSelect?.let {
                binding.bottomNavView.menu.findItem(it)?.isChecked = true
            }
        }

        binding.bottomNavView.setOnItemSelectedListener { item ->
            if (navController.currentDestination?.id != item.itemId) {
                navController.navigate(item.itemId)
            }

            true
        }
    }

    private fun setupChartTabs(navController: NavController, arguments: Bundle?) {

        if (binding.chartTabLayout.tabCount == 0) {
            binding.chartTabLayout.addTab(binding.chartTabLayout.newTab().setText("Chart"))
            binding.chartTabLayout.addTab(binding.chartTabLayout.newTab().setText("Scores"))
            binding.chartTabLayout.addTab(binding.chartTabLayout.newTab().setText("Mobility"))
        }

        val currentDest = navController.currentDestination?.id
        val tabIndex = when (currentDest) {
            R.id.chartFragment -> 0
            R.id.scoreFragment -> 1
            R.id.mobilityFragment -> 2
            else -> 0
        }
        binding.chartTabLayout.getTabAt(tabIndex)?.select()

        // Important: remove old listeners to avoid stacking
        binding.chartTabLayout.clearOnTabSelectedListeners()

        binding.chartTabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                val targetDestination = when (tab.position) {
                    0 -> R.id.chartFragment
                    1 -> R.id.scoreFragment
                    2 -> R.id.mobilityFragment
                    else -> return
                }

                if (navController.currentDestination?.id == targetDestination) return
                if (isTabNavigationInProgress) return

                isTabNavigationInProgress = true

                val navOptions = NavOptions.Builder()
                    .setLaunchSingleTop(true) // don’t create another instance if already on top
                    .setPopUpTo(
                        R.id.chartFragment,    // If you have a graph root, use that ID instead
                        inclusive = false
                    )
                    .build()

                try {
                    navController.navigate(targetDestination, arguments, navOptions)
                } catch (_: Exception) {
                    // Ignore rapid-click navigation errors
                } finally {
                    isTabNavigationInProgress = false
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {
                // Optional: refresh or scroll to top instead of navigating
            }
        })
    }


    // Helper function to inflate menu only if needed
    private fun inflateMenuIfNeeded(menuId: Int) {
        if (currentMenuId != menuId) {
            binding.bottomNavView.menu.clear()
            binding.bottomNavView.inflateMenu(menuId)
            currentMenuId = menuId
        }
    }

    private fun navigateToChartFragment() {
        if (navController.currentDestination?.id != R.id.chartFragment) {
            navController.navigate(R.id.chartFragment, chartNavArguments)
        }
    }

    private fun navigateToScoreFragment() {
        if (navController.currentDestination?.id != R.id.scoreFragment) {
            navController.navigate(R.id.scoreFragment, chartNavArguments)
        }
    }

    private fun navigateToMobilityFragment() {
        if (navController.currentDestination?.id != R.id.mobilityFragment) {
            navController.navigate(R.id.mobilityFragment, chartNavArguments)
        }
    }

    override fun onResume() {
        super.onResume()
        if (resources.configuration.screenLayout and Configuration.SCREENLAYOUT_SIZE_MASK >= Configuration.SCREENLAYOUT_SIZE_LARGE) {
            requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        } else {
            requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }

        val currentDestinationId = navController.currentDestination?.id

        val shouldShowBottomNav = when (currentDestinationId) {
            R.id.omniROMFragment, R.id.excerciseListFragment, R.id.tutorialFragment -> true

            else -> false
        }

        if (shouldShowBottomNav) {
            binding.bottomNavView.visibility = View.VISIBLE
        }

    }

    fun navigateToBottomNavItem(itemId: Int) {
        binding.bottomNavView.selectedItemId = itemId
    }

    override fun onSessionExpired() {
        runOnUiThread {
            lifecycleScope.launch {

                try {
                    apiService.logout()
                } catch (_: Exception) {
                    // ignore
                }

                userPreferencesManager.clearLoginAndUserDetails()

                val navOptions = NavOptions.Builder()
                    .setPopUpTo(navController.graph.id, true) // 💥 clears ENTIRE backstack
                    .setLaunchSingleTop(true)
                    .build()

                navController.navigate(R.id.loginFragment, null, navOptions)
            }
        }
    }


    companion object {
        const val SHOW_CHART_BOTTOM_NAV = "show_chart_bottom_nav"
    }

    override fun onDestroy() {
        super.onDestroy()
        SessionManager.unregister()
    }
}

