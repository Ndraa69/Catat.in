package com.indra.catatin.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightScheme = lightColorScheme(
    primary = EmeraldPrimary, onPrimary = Color.White,
    primaryContainer = EmeraldLightContainer, onPrimaryContainer = EmeraldDark,
    error = RedExpense, onError = Color.White,
    errorContainer = RedLightContainer, onErrorContainer = RedExpense,
    background = NeutralBackground, onBackground = TextPrimary,
    surface = CardSurface, onSurface = TextPrimary,
    surfaceVariant = Color(0xFFEEF2F0), onSurfaceVariant = TextSecondary,
    outline = BorderSubtle
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF4ADE80), onPrimary = Color(0xFF052E16),
    primaryContainer = Color(0xFF14532D), onPrimaryContainer = Color(0xFFDCFCE7),
    error = Color(0xFFF87171), onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D), onErrorContainer = Color(0xFFFEE2E2),
    background = Color(0xFF101713), onBackground = Color(0xFFE5E7EB),
    surface = Color(0xFF18221C), onSurface = Color(0xFFE5E7EB),
    surfaceVariant = Color(0xFF26332B), onSurfaceVariant = Color(0xFFB7C4BA),
    outline = Color(0xFF3B4A40)
)

@Composable
fun CatatinTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = Typography,
        content = content
    )
}
