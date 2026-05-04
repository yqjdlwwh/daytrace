package com.schedule.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF8FA3B0),
    onPrimary = Color(0xFFF8F9F7),
    primaryContainer = Color(0xFFD8E0E4),
    onPrimaryContainer = Color(0xFF2A3A43),
    secondary = Color(0xFF9CAF9C),
    onSecondary = Color(0xFFF5F7F5),
    tertiary = Color(0xFFC9ADA7),
    background = Color(0xFFF2F0ED),
    surface = Color(0xFFFAF8F6),
    surfaceVariant = Color(0xFFE9E6E2),
    onSurface = Color(0xFF3D4549),
    onSurfaceVariant = Color(0xFF7A8387),
    outline = Color(0xFFC9C5C0)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA8BBC6),
    onPrimary = Color(0xFF1C272D),
    primaryContainer = Color(0xFF3A4E58),
    onPrimaryContainer = Color(0xFFD8E6EC),
    secondary = Color(0xFFB2C4B2),
    onSecondary = Color(0xFF222D22),
    tertiary = Color(0xFFD9BDB7),
    background = Color(0xFF1C1F21),
    surface = Color(0xFF232628),
    surfaceVariant = Color(0xFF2D3235),
    onSurface = Color(0xFFE9E7E4),
    onSurfaceVariant = Color(0xFF9BA3A6),
    outline = Color(0xFF525A5E)
)

@Composable
fun ScheduleTheme(
    themeMode: ThemeMode = ThemeMode.System,
    content: @Composable () -> Unit
) {
    val useDarkColors = themeMode.resolveIsDark(systemIsDark = isSystemInDarkTheme())
    MaterialTheme(
        colorScheme = if (useDarkColors) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
