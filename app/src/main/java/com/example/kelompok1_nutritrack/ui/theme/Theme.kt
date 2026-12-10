package com.example.kelompok1_nutritrack.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val NutriTrackColorScheme = lightColorScheme(
    primary = BrandGreen,
    onPrimary = SurfaceWhite,
    primaryContainer = HighlightFill,
    onPrimaryContainer = BrandGreenText,
    secondary = PrimaryInk,
    onSecondary = SurfaceWhite,
    secondaryContainer = HighlightFill,
    onSecondaryContainer = BrandGreenText,
    background = CanvasBg,
    onBackground = PrimaryInk,
    surface = SurfaceWhite,
    onSurface = PrimaryInk,
    surfaceVariant = NeutralChip,
    onSurfaceVariant = SecondaryText,
    surfaceContainerLow = SurfaceWhite,
    surfaceContainer = SurfaceWhite,
    surfaceContainerHigh = SurfaceWhite,
    outline = SurfaceMuted,
    outlineVariant = SurfaceMuted,
    error = DestructiveRed,
    onError = SurfaceWhite
)

@Composable
fun NutriTrackTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NutriTrackColorScheme,
        shapes = NutriTrackShapes,
        typography = Typography,
        content = content
    )
}
