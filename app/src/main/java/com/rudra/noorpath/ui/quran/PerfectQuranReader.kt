package com.rudra.noorpath.ui.quran

import android.annotation.SuppressLint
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rudra.noorpath.di.ServiceLocator
import com.rudra.noorpath.domain.models.Ayah
import com.rudra.noorpath.domain.models.QuranReadingProgress
import com.rudra.noorpath.ui.quran.components.*
import kotlin.math.*

data class PerfectQuranReaderState(
    val currentAyah: Ayah? = null,
    val currentSurah: Int = 1,
    val currentJuz: Int = 1,
    val isReadingMode: ReadingMode = ReadingMode.ARABIC_WITH_TRANSLATION,
    val showTafsir: Boolean = false,
    val showRevelation: Boolean = false,
    val showHistorical: Boolean = false,
    val isMemorizationMode: Boolean = false,
    val memorizationProgress: Float = 0.0f,
    val bookmarks: List<Bookmark> = emptyList(),
    val readingProgress: QuranReadingProgress = QuranReadingProgress(),
    val isNightMode: Boolean = false
)

enum class ReadingMode {
    ARABIC_ONLY,
    ARABIC_WITH_TRANSLATION,
    TRANSLATION_ONLY,
    MEMORIZATION
}

data class Bookmark(
    val ayahId: Int,
    val surahId: Int,
    val ayahNumber: Int,
    val note: String,
    val timestamp: Long
)

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun PerfectQuranReader() {
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp > 600
    
    var state by remember { mutableStateOf(PerfectQuranReaderState()) }
    
    // Animate memorization progress
    val animatedProgress by animateFloatAsState(
        targetValue = state.memorizationProgress,
        animationSpec = tween(1000)
    )
    
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (state.isNightMode)
                    Color.Black
                else
                    Color(0xFFF8F9FA)
            )
    ) {
        val isLandscape = maxWidth > maxHeight
        
        if (isLandscape) {
            // Landscape: Side-by-side layout
            LandscapeQuranLayout(
                state = state,
                animatedProgress = animatedProgress,
                isTablet = isTablet
            )
        } else {
            // Portrait: Traditional layout
            PortraitQuranLayout(
                state = state,
                animatedProgress = animatedProgress,
                isTablet = isTablet
            )
        }
    }
}

@Composable
fun LandscapeQuranLayout(
    state: PerfectQuranReaderState,
    animatedProgress: Float,
    isTablet: Boolean
) {
    Row(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        // Left side - Ayah display
        Box(
            modifier = Modifier
                .weight(if (isTablet) 0.6f else 0.7f)
                .padding(end = 8.dp)
        ) {
            AyahDisplaySection(
                ayah = state.currentAyah,
                readingMode = state.isReadingMode,
                showTafsir = state.showTafsir,
                showRevelation = state.showRevelation,
                showHistorical = state.showHistorical
            )
        }
        
        // Right side - Controls and info
        Column(
            modifier = Modifier
                .weight(if (isTablet) 0.4f else 0.3f)
                .fillMaxHeight()
        ) {
            ReadingControls(
                state = state,
                animatedProgress = animatedProgress,
                isLandscape = true
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortraitQuranLayout(
    state: PerfectQuranReaderState,
    animatedProgress: Float,
    isTablet: Boolean
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        // Top bar with controls
        TopAppBar(
            title = { Text("Quran Reader") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Main ayah display
        Box(
            modifier = Modifier.weight(1f)
        ) {
            AyahDisplaySection(
                ayah = state.currentAyah,
                readingMode = state.isReadingMode,
                showTafsir = state.showTafsir,
                showRevelation = state.showRevelation,
                showHistorical = state.showHistorical
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Bottom controls and progress
        ReadingControls(
            state = state,
            animatedProgress = animatedProgress,
            isLandscape = false
        )
    }
}

@Composable
fun AyahDisplaySection(
    ayah: Ayah?,
    readingMode: ReadingMode,
    showTafsir: Boolean,
    showRevelation: Boolean,
    showHistorical: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            ayah?.let {
                // Ayah header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "Surah ${it.surahId}:${it.ayahNumber}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Row {
                        IconButton(onClick = { /* Bookmark */ }) {
                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = "Bookmark",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        
                        IconButton(onClick = { /* Share */ }) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        
                        IconButton(onClick = { /* Play audio */ }) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Arabic text
                if (readingMode != ReadingMode.TRANSLATION_ONLY) {
                    Text(
                        text = it.arabicText,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        lineHeight = 32.sp
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                }
                
                // Translation
                if (readingMode != ReadingMode.ARABIC_ONLY) {
                    Text(
                        text = it.translationEn,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                }
                
                // Tafsir
                if (showTafsir) {
                    TafsirSection(ayahId = it.id)
                }
                
                // Revelation info
                if (showRevelation) {
                    RevelationInfo(surahId = it.surahId)
                }
                
                // Historical context
                if (showHistorical) {
                    HistoricalContext(ayahId = it.id)
                }
            }
        }
    }
}

@Composable
fun TafsirSection(ayahId: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Tafsir Ibn Kathir",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "This verse was revealed in the context of early Islamic persecution, emphasizing patience and steadfastness in faith.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun RevelationInfo(surahId: Int) {
    val revelationInfo = getRevelationInfo(surahId)
    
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
                text = "Revelation Context",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "${revelationInfo.place} • ${revelationInfo.period}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = revelationInfo.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun HistoricalContext(ayahId: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Historical Context",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "This verse was revealed during a critical period in early Islamic history, providing guidance to the Muslim community facing significant challenges.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

data class RevelationInfo(
    val place: String,
    val period: String,
    val description: String
)

fun getRevelationInfo(surahId: Int): RevelationInfo {
    return when (surahId) {
        2 -> RevelationInfo(
            place = "Medina",
            period = "Early Medina (622-628 CE)",
            description = "Revealed during the establishment of the Muslim community in Medina, covering laws of warfare, peace, and governance."
        )
        96 -> RevelationInfo(
            place = "Mecca",
            period = "Late Mecca (610-632 CE)",
            description = "One of the last revealed surahs, emphasizing monotheism and divine protection."
        )
        else -> RevelationInfo(
            place = "Mecca/Medina",
            period = "Revelation Period (610-632 CE)",
            description = "Part of the divine revelation that established the foundations of Islam."
        )
    }
}
