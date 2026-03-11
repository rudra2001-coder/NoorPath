package com.rudra.noorpath.ui.home

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rudra.noorpath.di.ServiceLocator

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val viewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.Factory(ServiceLocator.provideHadithRepository(context))
    )
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "NoorPath",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        NextPrayerCard(uiState)

        Spacer(modifier = Modifier.height(16.dp))

        PrayerTimesList(uiState)

        Spacer(modifier = Modifier.height(16.dp))

        QuickToolsRow()

        Spacer(modifier = Modifier.height(16.dp))

        DailyContentCard(uiState)
    }
}

@Composable
fun NextPrayerCard(uiState: HomeUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Next Prayer",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${uiState.nextPrayer} in ${uiState.countdown}",
                style = MaterialTheme.typography.headlineSmall
            )
        }
    }
}

@Composable
fun PrayerTimesList(uiState: HomeUiState) {
    Column {
        Text(
            text = "Today's Prayer Times",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        uiState.prayerTimes.forEach { prayer ->
            PrayerTimeRow(prayer.name, prayer.time, prayer.isCompleted)
        }
    }
}

@Composable
fun PrayerTimeRow(name: String, time: String, isCompleted: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = name)
        Text(
            text = time,
            color = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun QuickToolsRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        QuickToolButton("Qibla", "🧭")
        QuickToolButton("Tasbih", "📿")
        QuickToolButton("Quran", "📖")
        QuickToolButton("Dua", "🤲")
    }
}

@Composable
fun QuickToolButton(label: String, emoji: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = emoji, style = MaterialTheme.typography.headlineMedium)
        Text(text = label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun DailyContentCard(uiState: HomeUiState) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Daily Hadith",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = uiState.dailyHadith,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
