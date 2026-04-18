package com.joco.monetra.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MonetraColorScheme = darkColorScheme(
    primary = AccentBlue,
    secondary = AccentCyan,
    tertiary = AccentGreen,
    background = Midnight,
    surface = SurfaceDark,
    onPrimary = TextPrimary,
    onSecondary = TextPrimary,
    onTertiary = TextPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun MonetraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MonetraColorScheme,
        typography = Typography,
        content = content
    )
}