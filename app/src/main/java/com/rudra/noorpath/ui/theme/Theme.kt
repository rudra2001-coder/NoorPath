package com.rudra.noorpath.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val EmeraldGreen = Color(0xFF059669)
val EmeraldGreenDark = Color(0xFF10B981)
val GoldAccent = Color(0xFFD4AF37)
val GoldAccentLight = Color(0xFFF5D061)
val White = Color(0xFFFFFFFF)
val OffWhite = Color(0xFFF9FAFB)
val DarkBackground = Color(0xFF121212)
val DarkSurface = Color(0xFF1E1E1E)
val DarkText = Color(0xFFE5E7EB)
val LightText = Color(0xFF1F2937)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldGreen,
    onPrimary = White,
    primaryContainer = EmeraldGreenDark,
    secondary = GoldAccent,
    onSecondary = LightText,
    background = OffWhite,
    onBackground = LightText,
    surface = White,
    onSurface = LightText,
    surfaceVariant = Color(0xFFF3F4F6),
    onSurfaceVariant = Color(0xFF6B7280)
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldGreenDark,
    onPrimary = DarkText,
    primaryContainer = EmeraldGreen,
    secondary = GoldAccentLight,
    onSecondary = LightText,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = Color(0xFF374151),
    onSurfaceVariant = Color(0xFF9CA3AF)
)

@Composable
fun NoorPathTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}