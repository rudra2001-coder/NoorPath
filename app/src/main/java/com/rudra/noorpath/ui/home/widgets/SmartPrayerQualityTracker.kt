package com.rudra.noorpath.ui.home.widgets

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rudra.noorpath.domain.models.DhikrReminder
import com.rudra.noorpath.domain.models.PrayerQuality
import com.rudra.noorpath.domain.models.PrayerTimes
import kotlin.math.*

data class SmartPrayerTrackerState(
    val prayerTimes: PrayerTimes = PrayerTimes("05:15", "06:30", "12:30", "15:45", "18:15", "19:45", ""),
    val prayerQuality: PrayerQuality = PrayerQuality(),
    val dhikrReminder: DhikrReminder = DhikrReminder(),
    val isExpanded: Boolean = false,
    val currentWeek: String = "",
    val weeklyProgress: Float = 0.75f
)

@Composable
fun SmartPrayerQualityTracker() {
    var state by remember { mutableStateOf(SmartPrayerTrackerState()) }
    
    // Animate weekly progress
    val animatedProgress by animateFloatAsState(
        targetValue = state.weeklyProgress,
        animationSpec = tween(1000)
    )
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Header with expand/collapse
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Prayer Quality Tracker",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                
                IconButton(
                    onClick = { state = state.copy(isExpanded = !state.isExpanded) }
                ) {
                    Icon(
                        imageVector = if (state.isExpanded) 
                            Icons.Default.ExpandLess 
                        else 
                            Icons.Default.ExpandMore,
                        contentDescription = "Expand",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Weekly Progress Ring
            WeeklyProgressRing(
                progress = animatedProgress,
                weekText = state.currentWeek
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (state.isExpanded) {
                // Prayer Quality Checklist
                PrayerQualityChecklist(prayerQuality = state.prayerQuality)
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Dhikr Reminders
                DhikrRemindersSection(reminder = state.dhikrReminder)
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Weekly Stats
                WeeklyStats()
            }
        }
    }
}

@Composable
fun WeeklyProgressRing(
    progress: Float,
    weekText: String
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val primaryColor = MaterialTheme.colorScheme.primary
    
    Box(
        modifier = Modifier.size(100.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(100.dp)) {
            val strokeWidth = 8.dp.toPx()
            val radius = (min(size.width, size.height) / 2) - strokeWidth / 2
            
            // Background ring
            drawCircle(
                color = surfaceColor,
                radius = radius,
                style = Stroke(width = strokeWidth)
            )
            
            // Progress arc
            drawArc(
                color = primaryColor,
                startAngle = -90f,
                sweepAngle = progress * 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth),
                size = Size(radius * 2, radius * 2),
                topLeft = Offset(center.x - radius, center.y - radius)
            )
        }
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            Text(
                text = weekText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun PrayerQualityChecklist(prayerQuality: PrayerQuality) {
    val qualities = listOf(
        QualityItem("On Time", Icons.Default.Schedule, prayerQuality.prayedOnTime),
        QualityItem("In Mosque", Icons.Default.Mosque, prayerQuality.prayedInMosque),
        QualityItem("With Jamaah", Icons.Default.Groups, prayerQuality.prayedWithJamaah),
        QualityItem("Not Late", Icons.Default.AccessTime, !prayerQuality.prayedLate)
    )
    
    Column {
        Text(
            text = "Today's Prayers",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        qualities.forEach { quality ->
            QualityRow(quality = quality)
        }
    }
}

@Composable
fun QualityRow(quality: QualityItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = quality.icon,
                contentDescription = quality.label,
                tint = if (quality.achieved) 
                    MaterialTheme.colorScheme.primary 
                else 
                    MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Text(
                text = quality.label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (quality.achieved)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.onSurface
            )
        }
        
        if (quality.achieved) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Achieved",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun DhikrRemindersSection(reminder: DhikrReminder) {
    val reminders = listOf(
        ReminderItem("Morning Dhikr", Icons.Default.WbSunny, reminder.morningDhikr),
        ReminderItem("Evening Dhikr", Icons.Default.Nightlight, reminder.eveningDhikr),
        ReminderItem("After Prayer", Icons.Default.AcUnit, reminder.afterPrayerDhikr),
        ReminderItem("Friday Special", Icons.Default.Event, reminder.fridayDhikr)
    )
    
    Column {
        Text(
            text = "Smart Dhikr Reminders",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        reminders.forEach { reminder ->
            ReminderRow(reminder = reminder)
        }
    }
}

@Composable
fun ReminderRow(reminder: ReminderItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { /* Toggle reminder */ },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = reminder.icon,
                contentDescription = reminder.label,
                tint = if (reminder.enabled)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Text(
                text = reminder.label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (reminder.enabled)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.onSurface
            )
        }
        
        Switch(
            checked = reminder.enabled,
            onCheckedChange = { /* Update reminder */ },
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.primary,
                checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
            )
        )
    }
}

@Composable
fun WeeklyStats() {
    val stats = listOf(
        StatItem("Prayer Streak", "🔥", "12 days", MaterialTheme.colorScheme.primary),
        StatItem("Quran Pages", "📖", "42 pages", MaterialTheme.colorScheme.secondary),
        StatItem("Dhikr Count", "📿", "847", MaterialTheme.colorScheme.tertiary),
        StatItem("Charity Given", "💝", "$250", MaterialTheme.colorScheme.error)
    )
    
    Column {
        Text(
            text = "This Week's Progress",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        LazyColumn {
            items(stats) { stat ->
                StatRow(stat = stat)
            }
        }
    }
}

@Composable
fun StatRow(stat: StatItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stat.emoji,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.size(32.dp)
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column {
                    Text(
                        text = stat.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Text(
                        text = stat.value,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = stat.color
                    )
                }
            }
            
            Icon(
                imageVector = Icons.Default.TrendingUp,
                contentDescription = "Progress",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

data class QualityItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val achieved: Boolean
)

data class ReminderItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val enabled: Boolean
)

data class StatItem(
    val label: String,
    val emoji: String,
    val value: String,
    val color: Color
)
