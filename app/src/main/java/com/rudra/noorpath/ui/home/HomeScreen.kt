package com.rudra.noorpath.ui.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.rudra.noorpath.ui.components.CircularCountdownTimer
import com.rudra.noorpath.ui.components.FeatureItem
import com.rudra.noorpath.ui.components.PremiumGradientHeader
import com.rudra.noorpath.ui.theme.*
import com.rudra.noorpath.ui.navigation.Screen
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(navController: NavController) {
    val viewModel: HomeViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = PrimaryGreen
            )
        }
        return
    }

    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAnimation"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundSoft)
    ) {
        // Header with Countdown Card
        item {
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
                        Column {
                            Text(
                                text = "Assalamu Alaikum",
                                style = MaterialTheme.typography.bodyMedium,
                                color = White.copy(alpha = 0.8f)
                            )
                            Text(
                                text = uiState.hijriDate,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = White
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = White.copy(alpha = 0.2f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Place,
                                    contentDescription = "Location",
                                    tint = White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = uiState.locationName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Countdown Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 20.dp,
                                shape = RoundedCornerShape(24.dp),
                                ambientColor = Color.White.copy(alpha = 0.3f),
                                spotColor = Color.White.copy(alpha = 0.3f)
                            ),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.35f),
                                            Color.White.copy(alpha = 0.15f)
                                        )
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Current Prayer",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = White.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = uiState.currentPrayer.uppercase(),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = White
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Next prayer in",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = White.copy(alpha = 0.7f)
                                    )
                                    Text(
                                        text = uiState.countdown,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent.copy(alpha = glowAlpha)
                                    )
                                }

                                CircularCountdownTimer(
                                    timeRemaining = uiState.countdown,
                                    totalSeconds = uiState.totalSeconds,
                                    label = "remaining"
                                )
                            }
                        }
                    }
                }
            }
        }

        // Prayer Times List
        item {
            Spacer(modifier = Modifier.height(16.dp))
            PrayerTimesCard(prayerTimes = uiState.prayerTimes)
        }

        // Quick Actions Section
        item {
            Spacer(modifier = Modifier.height(20.dp))
            PremiumFeatureGrid(navController = navController)
        }

        // Quran Progress Card
        item {
            Spacer(modifier = Modifier.height(20.dp))
            QuranProgressCard(navController = navController)
        }

        // Daily Hadith Card
        item {
            Spacer(modifier = Modifier.height(20.dp))
            DailyHadithCard(hadithText = uiState.dailyHadith)
        }

        item {
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun PrayerTimesCard(prayerTimes: List<PrayerTimeDisplay>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color.Black.copy(alpha = 0.08f)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Prayer Times",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = LightText
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            prayerTimes.forEach { prayer ->
                PrayerTimeRow(prayer = prayer)
                if (prayer != prayerTimes.last()) {
                    Divider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = LightGray.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

@Composable
fun PrayerTimeRow(prayer: PrayerTimeDisplay) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            prayer.isCurrent -> PrimaryGreen
                            prayer.isNext -> GoldAccent
                            else -> LightGray
                        }
                    )
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = prayer.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (prayer.isCurrent || prayer.isNext) FontWeight.Bold else FontWeight.Normal,
                color = if (prayer.isCurrent) PrimaryGreen else LightText
            )
        }
        Text(
            text = prayer.time,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (prayer.isCurrent || prayer.isNext) FontWeight.Bold else FontWeight.Normal,
            color = if (prayer.isCurrent) PrimaryGreen else SecondaryText
        )
    }
}

@Composable
fun PremiumFeatureGrid(navController: NavController) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color.Black.copy(alpha = 0.08f)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            // Quick Actions with Icon
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Bolt,
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Quick Actions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = LightText
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            val features = listOf(
                FeatureItem("Qibla", Icons.Outlined.Explore, "qibla_compass"),
                FeatureItem("Tasbih", Icons.Outlined.Brightness7, "tasbih_counter"),
                FeatureItem("Quran", Icons.Outlined.MenuBook, "quran"),
                FeatureItem("Dua", Icons.Outlined.AlignVerticalBottom, "dua_library"),
                FeatureItem("Hadith", Icons.Outlined.AutoStories, "hadith"),
                FeatureItem("Zakat", Icons.Outlined.AccountBalance, "zakat_calculator"),
                FeatureItem("Hajj", Icons.Outlined.Mosque, "hajj_guide"),
                FeatureItem("Calendar", Icons.Outlined.CalendarMonth, "islamic_calendar"),
                FeatureItem("Dhikr", Icons.Outlined.Favorite, "morning_adhkar"),
                FeatureItem("Ramadan", Icons.Outlined.NightsStay, "ramadan"),
                FeatureItem("Mosque", Icons.Outlined.Place, "mosque_finder"),
                FeatureItem("More", Icons.Outlined.MoreHoriz, "more")
            )

            val rows = features.chunked(3)
            rows.forEachIndexed { rowIndex, rowFeatures ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    rowFeatures.forEach { feature ->
                        PremiumFeatureButton(
                            feature = feature,
                            onClick = {
                                navController.navigate(feature.route)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowFeatures.size < 3) {
                        repeat(3 - rowFeatures.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
                if (rowIndex < rows.lastIndex) {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun PremiumFeatureButton(
    feature: FeatureItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scaleAnimation"
    )

    Column(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Lighter icon container with glass effect
        Card(
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFDFF4EE) // Light mint
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Icon(
                    imageVector = feature.icon,
                    contentDescription = feature.name,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = feature.name,
            style = MaterialTheme.typography.labelSmall,
            color = SecondaryText,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun QuranProgressCard(navController: NavController) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color.Black.copy(alpha = 0.08f)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quran Progress",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = LightText
                )
                Text(
                    text = "45%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = { 0.45f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = PrimaryGreen,
                trackColor = Emerald50,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column {
                Text(
                    text = "Surah Al-Ma'idah",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LightText,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Juzz 15 • Ayah 42",
                    style = MaterialTheme.typography.bodySmall,
                    color = PrimaryGreen
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { navController.navigate("quran") },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryGreen
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 4.dp,
                    pressedElevation = 2.dp
                ),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Continue Reading",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun DailyHadithCard(hadithText: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color.Black.copy(alpha = 0.08f)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = White)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "📖",
                        fontSize = 24.sp
                    )
                    Text(
                        text = "Daily Hadith",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = LightText
                    )
                }

                Row {
                    IconButton(onClick = { }) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = SecondaryText
                        )
                    }
                    IconButton(onClick = { }) {
                        Icon(
                            imageVector = Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = SecondaryText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "\"$hadithText\"",
                style = MaterialTheme.typography.bodyMedium,
                color = SecondaryText,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "— Sahih al-Bukhari",
                style = MaterialTheme.typography.labelMedium,
                color = PrimaryGreen,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    com.rudra.noorpath.ui.theme.NoorPathTheme {
        val navController = androidx.navigation.compose.rememberNavController()
        HomeScreen(navController = navController)
    }
}
