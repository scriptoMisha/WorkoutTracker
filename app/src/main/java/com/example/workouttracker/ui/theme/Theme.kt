package com.example.workouttracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val colors = lightColorScheme(
    primary = Color(0xFF006B60),
    primaryContainer = Color(0xFFC5F5E7),
    onPrimaryContainer = Color(0xFF073F39),
    secondaryContainer = Color(0xFFC5F5E7),
    onSecondaryContainer = Color(0xFF073F39),
    background = Color(0xFFF3F7F6),
    onBackground = Color(0xFF162E33),
    surface = Color.White,
    onSurface = Color(0xFF162E33),
    surfaceContainer = Color.White,
    surfaceContainerHighest = Color.White,
    onSurfaceVariant = Color(0xFF485F60)
)

@Composable
fun WorkoutTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, typography = Typography, content = content)
}
