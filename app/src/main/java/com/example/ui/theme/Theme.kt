package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NovelOsDarkColorScheme = darkColorScheme(
    primary = AntiqueGold,
    onPrimary = ObsidianBg,
    primaryContainer = DeepBronze,
    onPrimaryContainer = AntiqueGoldBright,
    secondary = BoneWhite,
    onSecondary = ObsidianBg,
    secondaryContainer = SurfaceElevated,
    onSecondaryContainer = BoneWhite,
    tertiary = SageEmerald,
    onTertiary = ObsidianBg,
    tertiaryContainer = SageContainer,
    onTertiaryContainer = BoneWhite,
    background = ObsidianBg,
    onBackground = BoneWhite,
    surface = SurfaceDark,
    onSurface = BoneWhite,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = MutedParchment,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceElevated,
    surfaceContainerHigh = SurfaceOverlay,
    outline = HairlineBorder,
    outlineVariant = BronzeBorder,
    error = CrimsonRust,
    onError = BoneWhite,
    errorContainer = CrimsonContainer,
    onErrorContainer = BoneWhite
)

private val NovelOsShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

@Composable
fun NovelOsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NovelOsDarkColorScheme,
        typography = NovelOsTypography,
        shapes = NovelOsShapes,
        content = content
    )
}
