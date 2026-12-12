package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LittleGeniusLightColors = lightColorScheme(
    primary = SunnyCoral,
    onPrimary = SoftPaper,
    primaryContainer = SunnyCoralContainer,
    onPrimaryContainer = SunnyCoralDark,
    secondary = SkyBlue,
    onSecondary = SoftPaper,
    secondaryContainer = SkyBlueContainer,
    onSecondaryContainer = SkyBlueDark,
    tertiary = MeadowGreen,
    onTertiary = SoftPaper,
    tertiaryContainer = MeadowGreenContainer,
    onTertiaryContainer = MeadowGreenDark,
    background = WarmCream,
    onBackground = CocoaInk,
    surface = SoftPaper,
    onSurface = CocoaInk,
    surfaceVariant = ButterYellow,
    onSurfaceVariant = CocoaMuted,
    outline = SoftOutline,
    error = BubblegumPinkDark,
    onError = SoftPaper
)

private val LittleGeniusDarkColors = darkColorScheme(
    primary = SunnyCoral,
    onPrimary = SoftPaper,
    primaryContainer = SunnyCoralDark,
    onPrimaryContainer = SoftPaper,
    secondary = SkyBlue,
    onSecondary = SoftPaper,
    secondaryContainer = SkyBlueDark,
    onSecondaryContainer = SoftPaper,
    tertiary = MeadowGreen,
    onTertiary = SoftPaper,
    tertiaryContainer = MeadowGreenDark,
    onTertiaryContainer = SoftPaper,
    background = NightCanvas,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightSurfaceHigh,
    onSurfaceVariant = NightMuted,
    outline = NightSurfaceHigh,
    error = BubblegumPink,
    onError = NightCanvas
)

val LittleGeniusShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun LittleGeniusTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) LittleGeniusDarkColors else LittleGeniusLightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = LittleGeniusTypography,
        shapes = LittleGeniusShapes,
        content = content
    )
}
