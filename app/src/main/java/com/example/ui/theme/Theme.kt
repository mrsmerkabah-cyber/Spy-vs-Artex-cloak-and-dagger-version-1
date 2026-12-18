package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val TacticalDarkColorScheme = darkColorScheme(
    primary = TacticalCyan,
    onPrimary = VoidBlack,
    primaryContainer = SlateSurfaceVariant,
    onPrimaryContainer = TextPrimary,
    secondary = PhosphorGreen,
    onSecondary = VoidBlack,
    secondaryContainer = PhosphorGreenDim,
    onSecondaryContainer = PhosphorMint,
    tertiary = NesteggGold,
    onTertiary = VoidBlack,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = TacticalBorder,
    error = CrimsonAlert,
    onError = VoidBlack
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp)
)

@Composable
fun NesteggDualTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TacticalDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
