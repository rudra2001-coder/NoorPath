package com.rudra.noorpath.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rudra.noorpath.domain.models.Ayah

@Composable
fun AccessibleAyahText(
    arabicText: String,
    translation: String,
    ayahNumber: Int,
    surahName: String,
    modifier: Modifier = Modifier,
    fontSize: Int = 22,
    isHighlighted: Boolean = false
) {
    val backgroundColor = if (isHighlighted) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "Verse $ayahNumber of $surahName. Arabic: $arabicText. Translation: $translation"
            }
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "$surahName - Verse $ayahNumber",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = arabicText,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = fontSize.sp,
                lineHeight = (fontSize * 1.8).sp,
                textAlign = TextAlign.End
            ),
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = "Arabic text: $arabicText"
                }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = translation,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = (fontSize - 4).sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics {
                contentDescription = "Translation: $translation"
            }
        )
    }
}

@Composable
fun AccessiblePrayerTime(
    prayerName: String,
    time: String,
    isCurrentPrayer: Boolean = false,
    modifier: Modifier = Modifier
) {
    val description = if (isCurrentPrayer) {
        "$prayerName at $time. This is the current prayer."
    } else {
        "$prayerName at $time"
    }

    Column(
        modifier = modifier
            .semantics {
                contentDescription = description
            }
            .padding(8.dp)
    ) {
        Text(
            text = prayerName,
            style = MaterialTheme.typography.labelMedium,
            color = if (isCurrentPrayer) 
                MaterialTheme.colorScheme.primary 
            else 
                MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = time,
            style = MaterialTheme.typography.titleMedium,
            color = if (isCurrentPrayer) 
                MaterialTheme.colorScheme.primary 
            else 
                MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun AccessibleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String = text
) {
    androidx.compose.material3.Button(
        onClick = onClick,
        modifier = modifier.semantics {
            contentDescription = description
        }
    ) {
        Text(text)
    }
}

@Composable
fun LargeTextOption(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineMedium,
        modifier = modifier.semantics {
            contentDescription = text
        }
    )
}

object AccessibilityDescriptions {
    const val QURAN_SEARCH = "Search the Quran"
    const val PRAYER_TIMES = "View prayer times"
    const val QIBLA_COMPASS = "Find Qibla direction"
    const val MOSQUE_FINDER = "Find nearby mosques"
    const val RAMADAN_TRACKER = "Track Ramadan progress"
    const val SETTINGS = "Open settings"
    const val DARK_MODE = "Toggle dark mode"
    const val NOTIFICATIONS = "Toggle notifications"
    const val PLAY_AUDIO = "Play recitation"
    const val PAUSE_AUDIO = "Pause recitation"
    const val SHARE_AYAH = "Share this verse"
    const val BOOKMARK_AYAH = "Bookmark this verse"
    const val NEXT_PAGE = "Go to next page"
    const val PREVIOUS_PAGE = "Go to previous page"
    const val BACK_BUTTON = "Go back"
    const val CLOSE_BUTTON = "Close"
}
