package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val OmniDarkColorScheme = darkColorScheme(
    primary = OmnitrixEmerald,
    onPrimary = VoidObsidian,
    primaryContainer = OmnitrixEmeraldDark,
    onPrimaryContainer = IceWhite,
    secondary = CosmicTeal,
    onSecondary = VoidObsidian,
    secondaryContainer = SlateCardElevated,
    onSecondaryContainer = CosmicTeal,
    tertiary = SolarAmber,
    onTertiary = VoidObsidian,
    background = VoidObsidian,
    onBackground = IceWhite,
    surface = CarbonSurface,
    onSurface = IceWhite,
    surfaceVariant = SlateCard,
    onSurfaceVariant = MutedSage,
    outline = SlateBorder,
    error = BossCrimson,
    onError = IceWhite
)

@Composable
fun OmniHeroTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OmniDarkColorScheme,
        typography = OmniTypography,
        content = content
    )
}
