package com.rudra.noorpath.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Build
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Home : Screen("home", "Home", Icons.Default.Home)
    data object Quran : Screen("quran", "Quran", Icons.Default.Book)
    data object Prayer : Screen("prayer", "Prayer", Icons.Default.Schedule)
    data object Tools : Screen("tools", "Tools", Icons.Default.Build)
    data object Settings : Screen("settings", "More", Icons.Default.MoreHoriz)
}

val bottomNavItems = listOf(
    Screen.Home,
    Screen.Quran,
    Screen.Prayer,
    Screen.Tools,
    Screen.Settings
)
