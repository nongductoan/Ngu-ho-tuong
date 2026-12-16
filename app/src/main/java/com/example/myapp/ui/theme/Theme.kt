package com.example.myapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private fun AppColors.toScheme(): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary, onPrimary = onPrimary,
        primaryContainer = primaryDeep, onPrimaryContainer = onDeep,
        secondary = secondary, secondaryContainer = primaryTint, onSecondaryContainer = onTint,
        tertiary = tertiary, tertiaryContainer = tertiaryContainer, onTertiaryContainer = onTertiaryContainer,
        error = expense, errorContainer = errorContainer, onErrorContainer = onErrorContainer,
        background = bg, onBackground = text,
        surface = surface, onSurface = text, surfaceVariant = containerHighest, onSurfaceVariant = textMuted,
        surfaceContainerLowest = containerLowest, surfaceContainerLow = card, surfaceContainer = container,
        surfaceContainerHigh = containerHigh, surfaceContainerHighest = containerHighest,
        outline = outlineStrong, outlineVariant = outline,
        inverseSurface = inverseSurface, inverseOnSurface = inverseOnSurface,
    )
}

@Composable
fun MyAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val c = if (darkTheme) DarkAppColors else LightAppColors
    CompositionLocalProvider(LocalAppColors provides c) {
        MaterialTheme(colorScheme = c.toScheme(), typography = Typography, shapes = AppShapes, content = content)
    }
}
