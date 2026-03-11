package com.rudra.noorpath.ui.quran.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.rudra.noorpath.domain.models.Ayah
import com.rudra.noorpath.ui.quran.PerfectQuranReaderState
import com.rudra.noorpath.ui.quran.ReadingMode
import kotlin.math.*

@Composable
fun ReadingControls(
    state: PerfectQuranReaderState,
    animatedProgress: Float,
    isLandscape: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        if (isLandscape) {
            LandscapeControls(state = state, animatedProgress = animatedProgress)
        } else {
            PortraitControls(state = state, animatedProgress = animatedProgress)
        }
    }
}

@Composable
fun LandscapeControls(
    state: PerfectQuranReaderState,
    animatedProgress: Float
) {
    Column(
        modifier = Modifier.padding(16.dp)
    ) {
        ReadingModeSelector(
            currentMode = state.isReadingMode,
            isMemorizationMode = state.isMemorizationMode,
            onModeChange = { }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        if (state.isMemorizationMode) {
            MemorizationProgress(
                progress = animatedProgress,
                currentAyah = state.currentAyah
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        NavigationControls(
            isLandscape = true,
            currentAyah = state.currentAyah,
            onPrevious = { },
            onNext = { }
        )
    }
}

@Composable
fun PortraitControls(
    state: PerfectQuranReaderState,
    animatedProgress: Float
) {
    Column(
        modifier = Modifier.padding(16.dp)
    ) {
        ReadingModeSelector(
            currentMode = state.isReadingMode,
            isMemorizationMode = state.isMemorizationMode,
            onModeChange = { }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        NavigationControls(
            isLandscape = false,
            currentAyah = state.currentAyah,
            onPrevious = { },
            onNext = { }
        )
    }
}

@Composable
fun ReadingModeSelector(
    currentMode: ReadingMode,
    isMemorizationMode: Boolean,
    onModeChange: (ReadingMode) -> Unit
) {
    val modes = listOf(
        ReadingMode.ARABIC_ONLY to "Arabic",
        ReadingMode.ARABIC_WITH_TRANSLATION to "Translation",
        ReadingMode.TRANSLATION_ONLY to "English",
        ReadingMode.MEMORIZATION to "Memorize"
    )
    
    Column {
        Text(
            text = "Reading Mode",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            modes.forEach { (mode, label) ->
                FilterChip(
                    selected = currentMode == mode,
                    onClick = { onModeChange(mode) },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }
    }
}

@Composable
fun MemorizationProgress(
    progress: Float,
    currentAyah: Ayah?
) {
    Column {
        Text(
            text = "Memorization Progress",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth(),
        )
        
        currentAyah?.let { ayah ->
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Current: Ayah ${ayah.ayahNumber}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun NavigationControls(
    isLandscape: Boolean,
    currentAyah: Ayah?,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPrevious) {
            Icon(
                imageVector = Icons.Default.SkipPrevious,
                contentDescription = "Previous"
            )
        }
        
        currentAyah?.let { ayah ->
            Text(
                text = "Ayah ${ayah.ayahNumber}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
        }
        
        IconButton(onClick = onNext) {
            Icon(
                imageVector = Icons.Default.SkipNext,
                contentDescription = "Next"
            )
        }
    }
}
