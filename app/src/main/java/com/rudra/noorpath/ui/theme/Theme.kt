package com.rudra.noorpath.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = Color.White,
    primaryContainer = Emerald100,
    onPrimaryContainer = Emerald900,
    secondary = GoldAccent,
    onSecondary = LightText,
    secondaryContainer = Emerald50,
    onSecondaryContainer = Emerald800,
    tertiary = PrimaryGradientEnd,
    onTertiary = Color.White,
    background = BackgroundSoft,
    onBackground = LightText,
    surface = Color.White,
    onSurface = LightText,
    surfaceVariant = LightGray,
    onSurfaceVariant = SecondaryText,
    outline = MediumGray,
    outlineVariant = SoftGray
)

private val DarkColorScheme = darkColorScheme(
    primary = Emerald400,
    onPrimary = Color(0xFF003731),
    primaryContainer = Emerald800,
    onPrimaryContainer = Emerald100,
    secondary = GoldAccentLight,
    onSecondary = Color(0xFF3D2E00),
    secondaryContainer = Color(0xFF584400),
    onSecondaryContainer = GoldAccentLight,
    tertiary = Emerald300,
    onTertiary = Color(0xFF003731),
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = Color(0xFF374151),
    onSurfaceVariant = Color(0xFF9CA3AF),
    outline = Color(0xFF4B5563),
    outlineVariant = Color(0xFF374151)
)

@Composable
fun NoorPathTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
