package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LastChanceDarkColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = TextPrimary,
    primaryContainer = CrimsonContainer,
    onPrimaryContainer = CrimsonBright,
    secondary = GoldAccent,
    onSecondary = PitchBlack,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = GoldBright,
    tertiary = EmeraldLive,
    onTertiary = PitchBlack,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldBright,
    background = PitchBlack,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = CharcoalCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = PitchBlack,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = CharcoalCard,
    surfaceContainerHigh = CharcoalElevated,
    surfaceContainerHighest = CharcoalElevated,
    outline = CharcoalBorder,
    outlineVariant = CharcoalBorder,
    error = ErrorRed,
    onError = TextPrimary
)

val LastChanceShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun LastChanceTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LastChanceDarkColorScheme,
        typography = Typography,
        shapes = LastChanceShapes,
        content = content
    )
}
