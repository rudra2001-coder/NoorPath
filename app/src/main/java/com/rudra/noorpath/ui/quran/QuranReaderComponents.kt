package com.rudra.noorpath.ui.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rudra.noorpath.domain.models.Ayah
import com.rudra.noorpath.quran.QuranResumeManager
import com.rudra.noorpath.ui.theme.QuranColors

enum class QuranDisplayMode {
    SCROLL,
    PAGE
}

data class QuranReaderState(
    val displayMode: QuranDisplayMode = QuranDisplayMode.SCROLL,
    val currentPage: Int = 0,
    val totalPages: Int = 604,
    val currentSurah: Int = 1,
    val currentAyah: Int = 1,
    val highlightedAyah: Int? = null,
    val isAudioPlaying: Boolean = false
)

@Composable
fun QuranReader(
    surahName: String,
    surahNameArabic: String,
    ayahs: List<Ayah>,
    displayMode: QuranDisplayMode,
    highlightedAyah: Int?,
    isAudioPlaying: Boolean,
    onAyahClick: (Ayah) -> Unit,
    onScrollPositionChange: (Int, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkMode = false
    
    val backgroundColor = if (isDarkMode) QuranColors.DarkBackground else Color.White
    val textColor = if (isDarkMode) QuranColors.DarkArabicText else Color.Black
    val translationColor = if (isDarkMode) QuranColors.DarkTranslationText else Color.Gray
    val highlightColor = if (isDarkMode) QuranColors.DarkHighlight else Color(0xFF1B5E20)

    when (displayMode) {
        QuranDisplayMode.SCROLL -> {
            ScrollModeReader(
                ayahs = ayahs,
                highlightedAyah = highlightedAyah,
                onAyahClick = onAyahClick,
                onScrollPositionChange = onScrollPositionChange,
                backgroundColor = backgroundColor,
                textColor = textColor,
                translationColor = translationColor,
                highlightColor = highlightColor,
                modifier = modifier
            )
        }
        QuranDisplayMode.PAGE -> {
            PageModeReader(
                surahNameArabic = surahNameArabic,
                ayahs = ayahs,
                highlightedAyah = highlightedAyah,
                onAyahClick = onAyahClick,
                backgroundColor = backgroundColor,
                textColor = textColor,
                translationColor = translationColor,
                highlightColor = highlightColor,
                modifier = modifier
            )
        }
    }
}

@Composable
fun ScrollModeReader(
    ayahs: List<Ayah>,
    highlightedAyah: Int?,
    onAyahClick: (Ayah) -> Unit,
    onScrollPositionChange: (Int, Float) -> Unit,
    backgroundColor: Color,
    textColor: Color,
    translationColor: Color,
    highlightColor: Color,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    
    LaunchedEffect(listState) {
        snapshotFlow { 
            val index = listState.firstVisibleItemIndex
            val offset = listState.firstVisibleItemScrollOffset
            index to offset
        }
            .collect { pair ->
                val (index, offset) = pair
                onScrollPositionChange(index, offset.toFloat())
            }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor),
        contentPadding = PaddingValues(16.dp)
    ) {
        itemsIndexed(ayahs) { index, ayah ->
            AyahDisplayItem(
                ayah = ayah,
                isHighlighted = highlightedAyah == ayah.ayahNumber,
                onClick = { onAyahClick(ayah) },
                textColor = textColor,
                translationColor = translationColor,
                highlightColor = highlightColor
            )
        }
    }
}

@Composable
fun PageModeReader(
    surahNameArabic: String,
    ayahs: List<Ayah>,
    highlightedAyah: Int?,
    onAyahClick: (Ayah) -> Unit,
    backgroundColor: Color,
    textColor: Color,
    translationColor: Color,
    highlightColor: Color,
    modifier: Modifier = Modifier
) {
    val pagesPerPage = 15
    val totalPages = (ayahs.size + pagesPerPage - 1) / pagesPerPage
    val pagerState = rememberPagerState(pageCount = { totalPages })

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = pagerState.currentPage,
            modifier = modifier.fillMaxWidth()
        ) {
            Tab(
                selected = true,
                onClick = { },
                text = { Text("$surahNameArabic") }
            )
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) { page ->
            val startIndex = page * pagesPerPage
            val endIndex = minOf(startIndex + pagesPerPage, ayahs.size)
            val pageAyahs = ayahs.subList(startIndex, endIndex)

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(backgroundColor)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                itemsIndexed(pageAyahs) { index, ayah ->
                    AyahDisplayItem(
                        ayah = ayah,
                        isHighlighted = highlightedAyah == ayah.ayahNumber,
                        onClick = { onAyahClick(ayah) },
                        textColor = textColor,
                        translationColor = translationColor,
                        highlightColor = highlightColor
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Page ${pagerState.currentPage + 1} of $totalPages",
                style = MaterialTheme.typography.bodySmall,
                color = translationColor
            )
        }
    }
}

@Composable
fun AyahDisplayItem(
    ayah: Ayah,
    isHighlighted: Boolean,
    onClick: () -> Unit,
    textColor: Color,
    translationColor: Color,
    highlightColor: Color
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isHighlighted) 
                highlightColor.copy(alpha = 0.1f) 
            else 
                Color.Transparent
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "${ayah.ayahNumber}",
                    style = MaterialTheme.typography.labelMedium,
                    color = highlightColor
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Text(
                    text = ayah.arabicText,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 22.sp),
                    color = textColor,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f),
                    lineHeight = 36.sp
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = ayah.translationEn,
                style = MaterialTheme.typography.bodyMedium,
                color = translationColor
            )
        }
    }
}

@Composable
fun DisplayModeToggle(
    currentMode: QuranDisplayMode,
    onModeChange: (QuranDisplayMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = currentMode == QuranDisplayMode.SCROLL,
            onClick = { onModeChange(QuranDisplayMode.SCROLL) },
            label = { Text("Scroll") }
        )
        FilterChip(
            selected = currentMode == QuranDisplayMode.PAGE,
            onClick = { onModeChange(QuranDisplayMode.PAGE) },
            label = { Text("Page Mode") }
        )
    }
}
