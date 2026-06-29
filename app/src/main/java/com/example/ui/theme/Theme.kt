package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val CosmicColorScheme = lightColorScheme(
    primary = ElectricBlue,
    secondary = CosmicAmethyst,
    tertiary = GlowingEmerald,
    background = SpaceBlack,
    surface = DeepNebula,
    surfaceVariant = SlateGrey,
    onPrimary = SpaceBlack, // Contrast text on Primary (ElectricBlue #6750A4 is now dark, so SpaceBlack #FDF8F6 is cream text!)
    onSecondary = StarryWhite,
    onTertiary = SpaceBlack,
    onBackground = StarryWhite,
    onSurface = StarryWhite,
    onSurfaceVariant = MutedGrey
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CosmicColorScheme,
        typography = Typography,
        content = content
    )
}
