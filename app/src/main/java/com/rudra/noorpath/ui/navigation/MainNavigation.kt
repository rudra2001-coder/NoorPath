package com.rudra.noorpath.ui.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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
import com.rudra.noorpath.ui.more.MoreScreen
import com.rudra.noorpath.ui.theme.*

@Composable
fun MainNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .shadow(
                        elevation = 24.dp,
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                    ),
                containerColor = Color.White,
                tonalElevation = 0.dp
            ) {
                bottomNavItems.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    
                    NavigationBarItem(
                        icon = { 
                            Icon(
                                imageVector = if (selected) screen.icon else screen.unselectedIcon,
                                contentDescription = screen.title,
                                modifier = Modifier.size(24.dp)
                            ) 
                        },
                        label = { 
                            Text(
                                text = screen.title,
                                style = MaterialTheme.typography.labelSmall
                            ) 
                        },
                        selected = selected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryGreen,
                            selectedTextColor = PrimaryGreen,
                            unselectedIconColor = SecondaryText,
                            unselectedTextColor = SecondaryText,
                            indicatorColor = Emerald50
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") { HomeScreen(navController = navController) }
            composable("quran") { QuranScreen(navController) }
            composable("prayer") { PrayerScreen() }
            composable("settings") { SettingsScreen() }
            composable("tools") { ToolsScreen(navController) }
            composable("more") { MoreScreen(navController = navController) }
            composable("qibla_compass") { 
                com.rudra.noorpath.ui.tools.QiblaCompass() 
            }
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
