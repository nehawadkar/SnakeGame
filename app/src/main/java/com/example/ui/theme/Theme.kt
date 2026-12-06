package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalCartoonColors = staticCompositionLocalOf { CartoonColors() }

private val MeadowLightColorScheme = lightColorScheme(
    primary = MeadowGreenMid,
    onPrimary = Color.White,
    primaryContainer = MeadowGreenBright,
    onPrimaryContainer = ForestDeep,
    secondary = RoyalPurpleBottom,
    onSecondary = Color.White,
    secondaryContainer = RoyalPurpleTop,
    onSecondaryContainer = Color.White,
    tertiary = SunnyAmberBottom,
    onTertiary = Color.White,
    background = ForestDeep,
    onBackground = Color.White,
    surface = ParchmentFill,
    onSurface = WarmInk,
    surfaceVariant = ParchmentEdge,
    onSurfaceVariant = WarmInkSecondary,
    error = CoralRedBottom,
    onError = Color.White
)

private val MeadowDarkColorScheme = darkColorScheme(
    primary = MeadowGreenBright,
    onPrimary = ForestDeep,
    primaryContainer = MeadowGreenDark,
    onPrimaryContainer = Color.White,
    secondary = RoyalPurpleTop,
    onSecondary = Color.White,
    tertiary = SunnyAmberTop,
    onTertiary = WarmInk,
    background = ForestDeep,
    onBackground = Color.White,
    surface = ForestMid,
    onSurface = Color.White,
    error = CoralRedTop,
    onError = Color.White
)

@Composable
fun SnakeGameTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MeadowDarkColorScheme else MeadowLightColorScheme
    val cartoonColors = CartoonColors()

    CompositionLocalProvider(LocalCartoonColors provides cartoonColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
