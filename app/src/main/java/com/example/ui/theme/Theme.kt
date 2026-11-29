package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = MidnightDark,
    primaryContainer = MidnightCard,
    onPrimaryContainer = CyanAccent,
    secondary = CyanAccent,
    onSecondary = MidnightDark,
    secondaryContainer = MidnightSurface,
    onSecondaryContainer = TextLightGrey,
    tertiary = RoyalPurple,
    onTertiary = TextWhite,
    background = MidnightDark,
    onBackground = TextLightGrey,
    surface = MidnightSurface,
    onSurface = TextLightGrey,
    surfaceVariant = MidnightCard,
    onSurfaceVariant = TextMuted,
    outline = MidnightBorder,
    error = ErrorRed,
    onError = TextWhite
)

private val LightColorScheme = lightColorScheme(
    primary = ElectricBlueVariant,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6F2FE),
    onPrimaryContainer = MidnightDark,
    secondary = RoyalPurple,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEADBFC),
    onSecondaryContainer = MidnightDark,
    tertiary = GoldAccent,
    onTertiary = MidnightDark,
    background = Color(0xFFF8FAFC),
    onBackground = TextDark,
    surface = Color.White,
    onSurface = TextDark,
    surfaceVariant = Color(0xFFEDF2F7),
    onSurfaceVariant = Color(0xFF4A5568),
    outline = Color(0xFFCBD5E1),
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Default to deep midnight physics theme for prestige
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
