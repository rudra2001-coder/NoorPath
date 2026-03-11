package com.rudra.noorpath.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rudra.noorpath.ui.home.HomeScreen
import com.rudra.noorpath.ui.prayer.PrayerScreen
import com.rudra.noorpath.ui.quran.QuranScreen
import com.rudra.noorpath.ui.quran.QuranSearchScreen
import com.rudra.noorpath.ui.settings.SettingsScreen
import com.rudra.noorpath.ui.tools.ToolsScreen
import com.rudra.noorpath.ui.tools.TasbihScreen
import com.rudra.noorpath.ui.tools.IslamicCalendarScreen
import com.rudra.noorpath.ui.tools.ZakatCalculatorScreen
import com.rudra.noorpath.ui.tools.DuaLibraryScreen
import com.rudra.noorpath.ui.tools.HajjGuideScreen
import com.rudra.noorpath.ui.tools.MorningAdhkarScreen
import com.rudra.noorpath.ui.tools.EveningAdhkarScreen
import com.rudra.noorpath.ramadan.RamadanScreen
import com.rudra.noorpath.mosque.MosqueFinderScreen
import com.rudra.noorpath.ui.settings.PrivacyPolicyScreen

@Composable
fun MainNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) { HomeScreen() }
            composable(Screen.Quran.route) { QuranScreen(navController) }
            composable(Screen.Prayer.route) { PrayerScreen() }
            composable(Screen.Tools.route) { ToolsScreen(navController) }
            composable("qibla_compass") { 
                com.rudra.noorpath.ui.tools.QiblaCompass() 
            }
            composable(Screen.Settings.route) { SettingsScreen() }
            composable("quran_search") { QuranSearchScreen(navController) }
            composable("ramadan") { RamadanScreen() }
            composable("mosque_finder") { MosqueFinderScreen(onNavigateBack = { navController.popBackStack() }) }
            composable("tasbih_counter") { TasbihScreen(navController) }
            composable("islamic_calendar") { IslamicCalendarScreen(navController) }
            composable("zakat_calculator") { ZakatCalculatorScreen(navController) }
            composable("dua_library") { DuaLibraryScreen(navController) }
            composable("hajj_guide") { HajjGuideScreen(navController) }
            composable("morning_adhkar") { MorningAdhkarScreen(navController) }
            composable("evening_adhkar") { EveningAdhkarScreen(navController) }
            composable("privacy_policy") { PrivacyPolicyScreen(onNavigateBack = { navController.popBackStack() }) }
        }
    }
}
