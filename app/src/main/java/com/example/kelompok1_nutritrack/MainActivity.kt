package com.example.kelompok1_nutritrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme

private val NutriTrackColorScheme = lightColorScheme(
    primary = StitchColors.Primary,
    onPrimary = StitchColors.OnPrimary,
    primaryContainer = StitchColors.PrimarySoft,
    onPrimaryContainer = StitchColors.PrimaryDark,
    secondary = StitchColors.TextTertiary,
    tertiary = StitchColors.Warning,
    background = StitchColors.Background,
    onBackground = StitchColors.TextPrimary,
    surface = StitchColors.Surface,
    onSurface = StitchColors.TextPrimary,
    onSurfaceVariant = StitchColors.TextSecondary,
    outline = StitchColors.BorderStrong,
    outlineVariant = StitchColors.Border,
    error = StitchColors.Error,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = NutriTrackColorScheme) {
                NutriTrackScreen()
            }
        }
    }
}
