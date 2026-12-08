package com.example.gymquest.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val GymQuestColors = darkColorScheme(
    primary = Gold,
    onPrimary = NightSurface,
    secondary = Violet,
    background = Night,
    surface = NightSurface,
    surfaceVariant = NightSurfaceVariant,
    surfaceContainer = NightSurface,
)

@Composable
fun GymQuestTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GymQuestColors,
        typography = Typography,
        content = content,
    )
}
