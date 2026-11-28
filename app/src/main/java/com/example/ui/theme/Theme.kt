package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GrowthColorScheme = darkColorScheme(
    primary = ElectricViolet,
    onPrimary = Color.White,
    primaryContainer = ElectricVioletDark,
    onPrimaryContainer = ElectricVioletLight,
    secondary = ElectricCoral,
    onSecondary = Color.White,
    secondaryContainer = ElectricCoralDark,
    onSecondaryContainer = ElectricCoralLight,
    tertiary = SunsetAmber,
    onTertiary = Color.Black,
    tertiaryContainer = SunsetAmber,
    onTertiaryContainer = SunsetAmberLight,
    background = DarkSlateBg,
    onBackground = TextIceWhite,
    surface = DarkSlateSurface,
    onSurface = TextIceWhite,
    surfaceVariant = DarkSlateCard,
    onSurfaceVariant = TextMutedSlate,
    outline = DarkSlateBorder,
    outlineVariant = DarkSlateCardElevated,
    error = ElectricCoral,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Force consistent high-energy growth aesthetic
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GrowthColorScheme,
        typography = Typography,
        content = content
    )
}
