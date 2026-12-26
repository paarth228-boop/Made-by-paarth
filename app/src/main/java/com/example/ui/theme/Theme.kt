package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CineRoamDarkColorScheme = darkColorScheme(
    primary = CinemaCrimson,
    onPrimary = PureWhite,
    primaryContainer = CinemaCrimsonSoft,
    onPrimaryContainer = CrispWhite,
    secondary = CastCyan,
    onSecondary = ObsidianAbyss,
    secondaryContainer = CastCyanDark,
    onSecondaryContainer = CrispWhite,
    tertiary = TravelEmerald,
    onTertiary = ObsidianAbyss,
    tertiaryContainer = TravelEmeraldDark,
    onTertiaryContainer = CrispWhite,
    background = ObsidianAbyss,
    onBackground = CrispWhite,
    surface = CharcoalStage,
    onSurface = CrispWhite,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = MutedSilver,
    surfaceContainerLowest = ObsidianAbyss,
    surfaceContainerLow = CharcoalStage,
    surfaceContainer = ElevatedSlate,
    surfaceContainerHigh = HighestSurface,
    surfaceContainerHighest = HighestSurface,
    outline = SubtleOutline,
    outlineVariant = SubtleOutline,
    scrim = ScrimBlack,
    error = CinemaCrimson,
    onError = PureWhite
)

private val CineRoamShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CineRoamTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CineRoamDarkColorScheme,
        typography = CineRoamTypography,
        shapes = CineRoamShapes,
        content = content
    )
}
