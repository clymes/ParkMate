package com.example.parkmate.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = White,
    onPrimary = Black,
    primaryContainer = LightGray,
    onPrimaryContainer = Black,
    secondary = LightGray,
    onSecondary = Black,
    secondaryContainer = MediumGray,
    onSecondaryContainer = Black,
    tertiary = White,
    onTertiary = Black,
    tertiaryContainer = LightGray,
    onTertiaryContainer = Black,
    error = White,
    onError = Black,
    errorContainer = LightGray,
    onErrorContainer = Black,
    background = Black,
    onBackground = White,
    surface = Black,
    onSurface = White,
    surfaceVariant = DarkGray,
    onSurfaceVariant = LightGray,
    outline = MediumGray,
    surfaceTint = Black
)

private val LightColorScheme = lightColorScheme(
    primary = Black,
    onPrimary = White,
    primaryContainer = DarkGray,
    onPrimaryContainer = White,
    secondary = DarkGray,
    onSecondary = White,
    secondaryContainer = MediumGray,
    onSecondaryContainer = White,
    tertiary = Black,
    onTertiary = White,
    tertiaryContainer = DarkGray,
    onTertiaryContainer = White,
    error = Black,
    onError = White,
    errorContainer = DarkGray,
    onErrorContainer = White,
    background = White,
    onBackground = Black,
    surface = White,
    onSurface = Black,
    surfaceVariant = LightGray,
    onSurfaceVariant = DarkGray,
    outline = MediumGray,
    surfaceTint = White
)

@Composable
fun ParkMateTheme(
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