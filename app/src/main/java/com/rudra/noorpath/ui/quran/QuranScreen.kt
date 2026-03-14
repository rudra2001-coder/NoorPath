package com.rudra.noorpath.ui.quran

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.rudra.noorpath.di.ServiceLocator
import com.rudra.noorpath.ui.components.*
import com.rudra.noorpath.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranScreen(navController: NavController) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val viewModel: QuranViewModel = viewModel(
        factory = QuranViewModel.Factory(
            ServiceLocator.provideSurahRepository(context),
            ServiceLocator.provideAyahRepository(context)
        )
    )
    val uiState by viewModel.uiState.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Surah", "Page", "Juz")

    if (uiState.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = PrimaryGreen)
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundSoft)
    ) {
        PremiumGradientHeader(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(top = 48.dp, bottom = 20.dp)
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = White,
                            modifier = Modifier.clickable { navController.popBackStack() }
                        )
                        Text(
                            text = "Al Qur'an",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = White
                        )
                    }
                    IconButton(onClick = { navController.navigate("quran_search") }) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Continue Reading Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 12.dp,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .clickable { /* Navigate to last read position */ },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        White.copy(alpha = 0.25f),
                                        White.copy(alpha = 0.15f)
                                    )
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "📖",
                                    fontSize = 32.sp
                                )
                                Column {
                                    Text(
                                        text = "Continue Reading",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = White.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = "Surah Al-Ma'idah",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = White
                                    )
                                }
                            }
                            Column(
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "Ayah 42",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = White.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "Juzz 6",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldAccent
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tab Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { index, tab ->
                TabButton(
                    text = tab,
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Surah List from Database
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // If we have data from ViewModel, use it
            if (uiState.surahs.isNotEmpty()) {
                items(uiState.surahs) { surah ->
                    SurahCardModern(
                        surahNumber = surah.id,
                        surahName = surah.arabicName,
                        englishName = surah.name,
                        revelationType = surah.revelationPlace,
                        versesCount = surah.versesCount,
                        onClick = {
                            viewModel.selectSurah(surah)
                            navController.navigate("quran_reader")
                        }
                    )
                }
            } else {
                // Fallback sample data if database is empty
                val sampleSurahs = listOf(
                    SurahData(1, "Al-Fatihah", "The Opening", "Meccan", 7),
                    SurahData(2, "Al-Baqarah", "The Cow", "Medinan", 286),
                    SurahData(3, "Al-Imran", "The Family of Imran", "Medinan", 200),
                    SurahData(4, "An-Nisa", "The Women", "Medinan", 176),
                    SurahData(5, "Al-Ma'idah", "The Table Spread", "Medinan", 120),
                    SurahData(6, "Al-An'am", "The Cattle", "Meccan", 165),
                    SurahData(7, "Al-A'raf", "The Heights", "Meccan", 206),
                    SurahData(8, "Al-Anfal", "The Spoils of War", "Medinan", 75),
                    SurahData(9, "At-Tawbah", "The Repentance", "Medinan", 129),
                    SurahData(10, "Yunus", "Jonah", "Meccan", 109),
                    SurahData(11, "Hud", "Prophet Hud", "Meccan", 123),
                    SurahData(12, "Yusuf", "Joseph", "Meccan", 111)
                )

                items(sampleSurahs) { surah ->
                    SurahCardModern(
                        surahNumber = surah.number,
                        surahName = surah.name,
                        englishName = surah.meaning,
                        revelationType = surah.revelationType,
                        versesCount = surah.versesCount,
                        onClick = { navController.navigate("quran_reader") }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

data class SurahData(
    val number: Int,
    val name: String,
    val meaning: String,
    val revelationType: String,
    val versesCount: Int
)

@Composable
fun TabButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animateProgress by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(300),
        label = "tabAnimation"
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = Color.Transparent,
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            modifier = Modifier
                .background(
                    if (selected) {
                        Brush.horizontalGradient(
                            colors = listOf(PrimaryGradientStart, PrimaryGradientEnd)
                        )
                    } else {
                        Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, Color.Transparent)
                        )
                    }
                )
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) White else SecondaryText
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun QuranScreenPreview() {
    com.rudra.noorpath.ui.theme.NoorPathTheme {
        QuranScreen(navController = androidx.navigation.compose.rememberNavController())
    }
}
