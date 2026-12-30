package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorAlphaOutline = AntiqueGold.copy(alpha = 0.24f)

private val ThienCoColorScheme = darkColorScheme(
    primary = AntiqueGold,
    onPrimary = ObsidianVoid,
    primaryContainer = DeepBronze,
    onPrimaryContainer = ChampagneGold,
    secondary = NebulaViolet,
    onSecondary = ObsidianVoid,
    secondaryContainer = NebulaVioletContainer,
    onSecondaryContainer = IvoryText,
    tertiary = JadeEmerald,
    onTertiary = ObsidianVoid,
    tertiaryContainer = JadeContainer,
    onTertiaryContainer = IvoryText,
    background = ObsidianNight,
    onBackground = IvoryText,
    surface = MidnightSurface,
    onSurface = IvoryText,
    surfaceVariant = IndigoCard,
    onSurfaceVariant = MistText,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = IndigoCard,
    surfaceContainerHigh = IndigoCardElevated,
    surfaceContainerHighest = IndigoOutline,
    outline = IndigoOutline,
    outlineVariant = ColorAlphaOutline,
    error = RoseCarnelian,
    onError = ObsidianVoid,
    errorContainer = RoseContainer,
    onErrorContainer = IvoryText
)

private val ThienCoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun ThienCoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ThienCoColorScheme,
        typography = ThienCoTypography,
        shapes = ThienCoShapes,
        content = content
    )
}
