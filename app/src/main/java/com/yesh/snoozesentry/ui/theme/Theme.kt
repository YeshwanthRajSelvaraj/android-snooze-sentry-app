package com.yesh.snoozesentry.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = CrimsonAccent,
    onPrimary = TextPrimary,
    secondary = CyberCyan,
    onSecondary = CyberBackground,
    tertiary = GoldAccent,
    background = CyberBackground,
    onBackground = TextPrimary,
    surface = CyberSurface,
    onSurface = TextPrimary,
    error = CyberRed,
    onError = TextPrimary
)

@Composable
fun SnoozeSentryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
