package com.joco.monetra.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

// Custom dark color scheme used across the Monetra app.
private val MonetraColorScheme = darkColorScheme(

    // Main primary color used for buttons and highlights.
    primary = AccentBlue,

    // Secondary accent color.
    secondary = AccentCyan,

    // Tertiary accent color used for positive actions.
    tertiary = AccentGreen,

    // Main app background color.
    background = Midnight,

    // Default surface color for cards and containers.
    surface = SurfaceDark,

    // Text color shown on primary elements.
    onPrimary = TextPrimary,

    // Text color shown on secondary elements.
    onSecondary = TextPrimary,

    // Text color shown on tertiary elements.
    onTertiary = TextPrimary,

    // Default text color on background.
    onBackground = TextPrimary,

    // Default text color on surfaces.
    onSurface = TextPrimary
)

// Main app theme wrapper used for applying colors and typography.
@Composable
fun MonetraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MonetraColorScheme,
        typography = Typography,
        content = content
    )
}