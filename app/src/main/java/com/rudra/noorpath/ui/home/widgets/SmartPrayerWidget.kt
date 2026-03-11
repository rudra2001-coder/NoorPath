package com.rudra.noorpath.ui.home.widgets

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rudra.noorpath.domain.models.PrayerTimes
import kotlin.math.*

data class SmartPrayerWidgetState(
    val nextPrayer: String = "Maghrib",
    val timeRemaining: String = "1h 22m",
    val progress: Float = 0.75f,
    val isFocusMode: Boolean = false,
    val prayerTimes: PrayerTimes = PrayerTimes("05:15", "06:30", "12:30", "15:45", "18:15", "19:45", "")
)

@Composable
fun SmartNextPrayerWidget() {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    
    var state by remember { mutableStateOf(SmartPrayerWidgetState()) }
    
    // Animate progress ring
    val animatedProgress by animateFloatAsState(
        targetValue = state.progress,
        animationSpec = tween(1000)
    )
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (state.isFocusMode) 
                MaterialTheme.colorScheme.errorContainer 
            else 
                MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Header with focus mode indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Next Prayer",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = state.nextPrayer,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (state.isFocusMode)
                            MaterialTheme.colorScheme.onErrorContainer
                        else
                            MaterialTheme.colorScheme.primary
                    )
                }
                
                // Focus Mode Toggle
                IconButton(
                    onClick = { 
                        state = state.copy(isFocusMode = !state.isFocusMode)
                    }
                ) {
                    Icon(
                        imageVector = if (state.isFocusMode) 
                            Icons.Default.Notifications 
                        else 
                            Icons.Default.NotificationsOff,
                        contentDescription = "Focus Mode",
                        tint = if (state.isFocusMode)
                            MaterialTheme.colorScheme.error
                        else
                            MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Progress Ring with Time
            val surfaceColor = MaterialTheme.colorScheme.surface
            val errorColor = MaterialTheme.colorScheme.error
            val primaryColor = MaterialTheme.colorScheme.primary
            
            Box(
                modifier = Modifier.size(120.dp),
                contentAlignment = Alignment.Center
            ) {
                // Progress Ring
                Canvas(modifier = Modifier.size(120.dp)) {
                    val canvasWidth = size.width
                    val canvasHeight = size.height
                    val strokeWidth = 8.dp.toPx()
                    val center = Offset(canvasWidth / 2, canvasHeight / 2)
                    val radius = (min(canvasWidth, canvasHeight) / 2) - strokeWidth / 2
                    
                    // Background ring
                    drawCircle(
                        color = surfaceColor,
                        radius = radius,
                        style = Stroke(width = strokeWidth)
                    )
                    
                    // Progress arc
                    drawArc(
                        color = if (state.isFocusMode) errorColor else primaryColor,
                        startAngle = -90f,
                        sweepAngle = animatedProgress * 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth),
                        size = Size(radius * 2, radius * 2),
                        topLeft = Offset(center.x - radius, center.y - radius)
                    )
                }
                
                // Time in center
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = state.timeRemaining,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (state.isFocusMode)
                            MaterialTheme.colorScheme.onErrorContainer
                        else
                            MaterialTheme.colorScheme.primary
                    )
                    
                    if (state.isFocusMode) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Focus Mode",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Prayer Times List
            PrayerTimesList(prayerTimes = state.prayerTimes)
        }
    }
}

@Composable
fun PrayerTimesList(prayerTimes: PrayerTimes) {
    val prayers = listOf(
        "Fajr" to prayerTimes.fajr,
        "Sunrise" to "05:42",
        "Dhuhr" to prayerTimes.dhuhr,
        "Asr" to prayerTimes.asr,
        "Maghrib" to prayerTimes.maghrib,
        "Isha" to prayerTimes.isha
    )
    
    Column {
        prayers.forEach { (name, time) ->
            PrayerTimeRow(
                name = name,
                time = time,
                isNext = name == "Maghrib"
            )
        }
    }
}

@Composable
fun PrayerTimeRow(
    name: String,
    time: String,
    isNext: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal,
            color = if (isNext) 
                MaterialTheme.colorScheme.primary 
            else 
                MaterialTheme.colorScheme.onSurface
        )
        
        Text(
            text = time,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isNext)
                MaterialTheme.colorScheme.primary
            else
                MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        if (isNext) {
            Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = "Next Prayer",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
