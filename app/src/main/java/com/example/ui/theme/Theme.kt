package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = AndalusianSage,
    onPrimary = Color.White,
    primaryContainer = MistSage,
    onPrimaryContainer = DeepSage,
    secondary = TerracottaRose,
    onSecondary = Color.White,
    secondaryContainer = BlushClay,
    onSecondaryContainer = DeepRose,
    tertiary = AntiqueGold,
    onTertiary = Color.White,
    tertiaryContainer = HoneyMist,
    onTertiaryContainer = DeepGold,
    background = ParchmentBackground,
    onBackground = EspressoInk,
    surface = ParchmentBackground,
    onSurface = EspressoInk,
    surfaceVariant = SoftSand,
    onSurfaceVariant = MutedOliveSlate,
    surfaceContainerLowest = IvorySurface,
    surfaceContainerLow = IvorySurface,
    surfaceContainer = SoftSand,
    surfaceContainerHigh = DeeperSand,
    surfaceContainerHighest = SubtleHairline,
    outline = StrongOutline,
    outlineVariant = SubtleHairline
)

private val DarkColorScheme = darkColorScheme(
    primary = LuminousSage,
    onPrimary = Color(0xFF0E2B23),
    primaryContainer = DarkForestContainer,
    onPrimaryContainer = OnDarkForest,
    secondary = DustyRose,
    onSecondary = Color(0xFF3E1815),
    secondaryContainer = DeepClayContainer,
    onSecondaryContainer = OnDeepClay,
    tertiary = SoftLanternGold,
    onTertiary = Color(0xFF36280C),
    tertiaryContainer = WarmUmberContainer,
    onTertiaryContainer = OnWarmUmber,
    background = PineObsidian,
    onBackground = WarmPearl,
    surface = PineObsidian,
    onSurface = WarmPearl,
    surfaceVariant = SlatePine,
    onSurfaceVariant = SoftMistText,
    surfaceContainerLowest = Color(0xFF0E1311),
    surfaceContainerLow = CharcoalMoss,
    surfaceContainer = SlatePine,
    surfaceContainerHigh = ElevatedPine,
    surfaceContainerHighest = Color(0xFF33403A),
    outline = Color(0xFF56635D),
    outlineVariant = DarkOutline
)

val SakinaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SakinaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = SakinaTypography,
        shapes = SakinaShapes,
        content = content
    )
}
