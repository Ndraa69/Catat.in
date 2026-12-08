package com.indra.catatin.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CatatinColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldLightContainer,
    onPrimaryContainer = EmeraldDark,
    error = RedExpense,
    onError = Color.White,
    errorContainer = RedLightContainer,
    onErrorContainer = RedExpense,
    background = NeutralBackground,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFEEF2F0),
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle
)

@Composable
fun CatatinTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CatatinColorScheme,
        typography = Typography,
        content = content
    )
}