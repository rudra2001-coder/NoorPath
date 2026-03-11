package com.rudra.noorpath.ui.tools

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun ToolsScreen(navController: NavController) {
    var selectedTool by remember { mutableStateOf<String?>(null) }
    
    val tools = listOf(
        ToolItem("Qibla Compass", "🧭", "Find Qibla direction", "qibla"),
        ToolItem("Tasbih", "📿", "Digital dhikr counter", "tasbih"),
        ToolItem("Islamic Calendar", "📅", "Hijri dates", "calendar"),
        ToolItem("Zakat Calculator", "💰", "Calculate Zakat", "zakat"),
        ToolItem("Ramadan Tracker", "🌙", "Track fasting", "ramadan"),
        ToolItem("Dua Library", "🤲", "Collection of duas", "dua"),
        ToolItem("Hajj Guide", "🕋", "Hajj information", "hajj"),
        ToolItem("Morning Adhkar", "🌅", "Morning remembrance", "morning_adhkar"),
        ToolItem("Evening Adhkar", "🌆", "Evening remembrance", "evening_adhkar"),
        ToolItem("Mosque Finder", "🏛️", "Find nearby mosques", "mosque_finder"),
        ToolItem("Quran Search", "🔍", "Search the Quran", "quran_search")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Islamic Tools",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(tools) { tool ->
                ToolCard(
                    tool = tool,
                    onClick = { 
                        selectedTool = tool.route
                        when (tool.route) {
                            "qibla" -> navController.navigate("qibla_compass")
                            "tasbih" -> navController.navigate("tasbih_counter")
                            "calendar" -> navController.navigate("islamic_calendar")
                            "zakat" -> navController.navigate("zakat_calculator")
                            "ramadan" -> navController.navigate("ramadan")
                            "dua" -> navController.navigate("dua_library")
                            "hajj" -> navController.navigate("hajj_guide")
                            "morning_adhkar" -> navController.navigate("morning_adhkar")
                            "evening_adhkar" -> navController.navigate("evening_adhkar")
                            "mosque_finder" -> navController.navigate("mosque_finder")
                            "quran_search" -> navController.navigate("quran_search")
                        }
                    }
                )
            }
        }
    }
}

data class ToolItem(
    val name: String,
    val emoji: String,
    val description: String,
    val route: String
)

@Composable
fun ToolCard(
    tool: ToolItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = tool.emoji,
                fontSize = 32.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tool.name,
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = tool.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
