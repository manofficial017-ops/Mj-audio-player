package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val StageDarkColorScheme = darkColorScheme(
    primary = SpotlightGold,
    onPrimary = StageObsidianText,
    primaryContainer = SpotlightGoldSoft,
    onPrimaryContainer = SpotlightGold,
    secondary = ElectricViolet,
    onSecondary = StageObsidian,
    secondaryContainer = ElectricVioletContainer,
    onSecondaryContainer = IvoryText,
    tertiary = ThrillerCrimson,
    onTertiary = Color.White,
    tertiaryContainer = ThrillerCrimsonContainer,
    onTertiaryContainer = Color(0xFFFFD9DC),
    background = StageObsidian,
    onBackground = IvoryText,
    surface = StageSurface,
    onSurface = IvoryText,
    surfaceVariant = StageSurfaceHigh,
    onSurfaceVariant = MutedSilver,
    surfaceContainerLow = StageSurface,
    surfaceContainer = StageSurfaceHigh,
    surfaceContainerHigh = StageSurfaceHighest,
    outline = SubtleBorder,
    outlineVariant = Color(0xFF28223A)
)

private val StageLightColorScheme = lightColorScheme(
    primary = SpotlightGoldDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5AE),
    onPrimaryContainer = Color(0xFF332200),
    secondary = Color(0xFF5D4EE0),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE7E2FF),
    onSecondaryContainer = Color(0xFF1D1357),
    tertiary = Color(0xFFB72B3B),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDADC),
    onTertiaryContainer = Color(0xFF41000B),
    background = WarmIvoryBackground,
    onBackground = DeepObsidianInk,
    surface = WarmIvorySurface,
    onSurface = DeepObsidianInk,
    surfaceVariant = WarmIvoryCard,
    onSurfaceVariant = MutedSlateInk,
    outline = Color(0xFFD5CCB8)
)

val MoonwalkShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MoonwalkPlayerTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) StageDarkColorScheme else StageLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = MoonwalkShapes,
        content = content
    )
}
