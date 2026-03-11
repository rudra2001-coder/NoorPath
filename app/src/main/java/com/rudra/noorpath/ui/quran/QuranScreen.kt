package com.rudra.noorpath.ui.quran

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.rudra.noorpath.di.ServiceLocator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranScreen(navController: NavController) {
    val context = LocalContext.current
    val viewModel: QuranViewModel = viewModel(
        factory = QuranViewModel.Factory(
            ServiceLocator.provideSurahRepository(context),
            ServiceLocator.provideAyahRepository(context)
        )
    )
    val uiState by viewModel.uiState.collectAsState()
    var showAudioPlayer by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quran",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            Row {
                IconButton(onClick = { navController.navigate("quran_search") }) {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                }
                TextButton(onClick = { showAudioPlayer = !showAudioPlayer }) {
                    Text(if (showAudioPlayer) "Hide Audio" else "Show Audio")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (showAudioPlayer) {
            QuranAudioScreen()
        } else if (uiState.selectedSurah == null) {
            SurahList(
                surahs = uiState.surahs,
                onSurahClick = { 
                    viewModel.selectSurah(it)
                    showAudioPlayer = true
                }
            )
        } else {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { 
                        viewModel.clearSelection()
                        showAudioPlayer = false
                    }) {
                        Text("← Back")
                    }
                    Text(
                        text = uiState.selectedSurah?.name ?: "",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                LazyColumn {
                    items(uiState.ayahs) { ayah ->
                        AyahCard(
                            ayah = ayah,
                            onPlayClick = { 
                                // Navigate to audio player with this ayah
                                showAudioPlayer = true
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SurahList(
    surahs: List<SurahItem>,
    onSurahClick: (SurahItem) -> Unit
) {
    LazyColumn {
        items(surahs) { surah ->
            SurahRow(surah = surah, onClick = { onSurahClick(surah) })
        }
    }
}

@Composable
fun SurahRow(surah: SurahItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick)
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
                    text = surah.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${surah.versesCount} verses • ${surah.revelationPlace}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = surah.arabicName,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun AyahCard(
    ayah: AyahItem,
    onPlayClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${ ayah.number }",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = ayah.arabic,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = ayah.translation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                IconButton(
                    onClick = onPlayClick,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play Ayah",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
