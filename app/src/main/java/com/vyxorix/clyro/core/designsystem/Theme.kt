package com.vyxorix.clyro.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.vyxorix.clyro.domain.model.ThemeMode

private val ClyroDarkColorScheme = darkColorScheme(
    primary = ClyroAmber,
    onPrimary = Color(0xFF1F1400),
    primaryContainer = ClyroAmberContainerDark,
    onPrimaryContainer = Color(0xFFFFDDA0),
    secondary = Color(0xFFE0B86A),
    onSecondary = Color(0xFF231800),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutline,
    error = DarkError,
    onError = Color(0xFF2B0000)
)

private val ClyroLightColorScheme = lightColorScheme(
    primary = ClyroAmberDark,
    onPrimary = Color.White,
    primaryContainer = ClyroAmberContainerLight,
    onPrimaryContainer = Color(0xFF2E1B00),
    secondary = Color(0xFF725B2E),
    onSecondary = Color.White,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutline,
    error = LightError,
    onError = Color.White
)

/**
 * Root Material 3 theme for CLYRO supporting System, Light, and Dark modes.
 */
@Composable
fun ClyroTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    MaterialTheme(
        colorScheme = if (useDarkTheme) ClyroDarkColorScheme else ClyroLightColorScheme,
        typography = ClyroTypography,
        shapes = ClyroShapes,
        content = content
    )
}
