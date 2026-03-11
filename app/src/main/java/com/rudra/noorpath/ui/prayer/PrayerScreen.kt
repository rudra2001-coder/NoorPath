package com.rudra.noorpath.ui.prayer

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
fun PrayerScreen() {
    val context = LocalContext.current
    val viewModel: PrayerViewModel = viewModel(
        factory = PrayerViewModel.Factory(
            ServiceLocator.providePreferencesRepository(context),
            ServiceLocator.providePrayerLogRepository(context)
        )
    )
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Prayer Times",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Location Card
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
                    text = uiState.locationName.ifEmpty { "Set Location" },
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = uiState.date,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Prayer Times
        uiState.prayerTimes.forEach { prayer ->
            PrayerTimeCard(
                prayer = prayer,
                onToggle = { viewModel.togglePrayer(prayer.name) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Streak Card
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Prayer Streak",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${uiState.streak} days",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun PrayerTimeCard(
    prayer: PrayerTimeDisplay,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = prayer.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = prayer.time,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Checkbox(
                checked = prayer.isCompleted,
                onCheckedChange = { onToggle() }
            )
        }
    }
}
