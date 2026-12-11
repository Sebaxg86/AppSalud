package com.sebaxg86.appsalud.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val AppColors = lightColorScheme(
    primary = Blue,
    onPrimary = Paper,
    primaryContainer = PaleBlue,
    onPrimaryContainer = DeepBlue,
    secondary = OxygenInk,
    secondaryContainer = OxygenTint,
    onSecondaryContainer = OxygenInk,
    tertiary = GlucoseInk,
    tertiaryContainer = GlucoseTint,
    onTertiaryContainer = GlucoseInk,
    background = Background,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = PaleBlue,
    onSurfaceVariant = Muted,
    surfaceContainerLow = Background,
    surfaceContainerHigh = PaleBlue,
    outline = Muted,
    outlineVariant = Line,
    error = ArchiveInk,
    errorContainer = ArchiveTint
)

@Composable
fun AppSaludTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AppColors, typography = AppTypography, content = content)
}
