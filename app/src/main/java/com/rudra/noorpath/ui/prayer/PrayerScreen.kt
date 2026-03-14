package com.rudra.noorpath.ui.prayer

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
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
import com.rudra.noorpath.di.ServiceLocator
import com.rudra.noorpath.ui.components.*
import com.rudra.noorpath.ui.theme.*
import kotlinx.coroutines.delay
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val viewModel: PrayerViewModel = viewModel(
        factory = PrayerViewModel.Factory(
            ServiceLocator.providePreferencesRepository(context),
            ServiceLocator.providePrayerLogRepository(context)
        )
    )
    val uiState by viewModel.uiState.collectAsState()

    var selectedDate by remember { mutableStateOf(LocalDate.now()) }

    var secondsRemaining by remember { mutableStateOf(3600) }
    var totalSeconds by remember { mutableStateOf(3600) }

    LaunchedEffect(Unit) {
        while (secondsRemaining > 0) {
            delay(1000)
            secondsRemaining--
        }
    }

    val minutes = secondsRemaining / 60
    val seconds = secondsRemaining % 60

    val prayerTimesList = listOf(
        PrayerTimeItem("Fajr", "04:06 AM", false, true),
        PrayerTimeItem("Sunrise", "05:26 AM", false, true),
        PrayerTimeItem("Dhuhr", "11:58 AM", true, false),
        PrayerTimeItem("Asr", "03:21 PM", false, false),
        PrayerTimeItem("Maghrib", "06:30 PM", false, false),
        PrayerTimeItem("Isha", "07:50 PM", false, false)
    )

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
                    .padding(top = 48.dp, bottom = 24.dp)
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = "Location",
                            tint = White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = uiState.locationName.ifEmpty { "Sylhet" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = White
                        )
                    }
                    Row {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = White,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "More",
                            tint = White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🕌",
                            fontSize = 48.sp
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Current Prayer",
                                style = MaterialTheme.typography.bodySmall,
                                color = White.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "DHUHR",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = White
                            )
                        }
                        Text(
                            text = "☪",
                            fontSize = 36.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(24.dp),
                    ambientColor = PrimaryGreen.copy(alpha = 0.1f)
                ),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = White)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Today",
                    style = MaterialTheme.typography.titleSmall,
                    color = SecondaryText
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    IconButton(
                        onClick = { selectedDate = selectedDate.minusDays(1) },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Emerald50, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Previous",
                            tint = PrimaryGreen
                        )
                    }
                    Text(
                        text = "${selectedDate.dayOfMonth} ${selectedDate.month.name.take(3)} ${selectedDate.year}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = LightText
                    )
                    IconButton(
                        onClick = { selectedDate = selectedDate.plusDays(1) },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Emerald50, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next",
                            tint = PrimaryGreen
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(prayerTimesList) { index, prayer ->
                PrayerTimeTimelineItem(
                    prayerName = prayer.name,
                    time = prayer.time,
                    isActive = prayer.isActive,
                    isCompleted = prayer.isCompleted
                )
                
                if (index < prayerTimesList.lastIndex) {
                    Box(
                        modifier = Modifier
                            .padding(start = 44.dp)
                            .width(2.dp)
                            .height(8.dp)
                            .background(
                                if (prayer.isActive) PrimaryGreen.copy(alpha = 0.3f)
                                else LightGray
                            )
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

data class PrayerTimeItem(
    val name: String,
    val time: String,
    val isActive: Boolean,
    val isCompleted: Boolean
)

@Preview(showBackground = true)
@Composable
fun PrayerScreenPreview() {
    com.rudra.noorpath.ui.theme.NoorPathTheme {
        PrayerScreen()
    }
}
