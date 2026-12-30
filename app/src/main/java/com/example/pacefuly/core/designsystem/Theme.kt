package com.example.pacefuly.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalPacefulyColors = staticCompositionLocalOf { LightPacefulyPalette }

private val LightColorScheme = lightColorScheme(
    primary = LightPacefulyPalette.lavender,
    onPrimary = Color.White,
    secondary = LightPacefulyPalette.lavenderSoft,
    onSecondary = LightPacefulyPalette.ink,
    background = LightPacefulyPalette.purpleBackground,
    onBackground = LightPacefulyPalette.ink,
    surface = LightPacefulyPalette.surfaceBackground,
    onSurface = LightPacefulyPalette.ink,
    surfaceVariant = LightPacefulyPalette.fieldBackground,
    onSurfaceVariant = LightPacefulyPalette.muted,
    outline = LightPacefulyPalette.outlineSoft,
    error = LightPacefulyPalette.coral,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPacefulyPalette.lavender,
    onPrimary = Color.White,
    secondary = DarkPacefulyPalette.lavenderSoft,
    onSecondary = DarkPacefulyPalette.ink,
    background = DarkPacefulyPalette.purpleBackground,
    onBackground = DarkPacefulyPalette.ink,
    surface = DarkPacefulyPalette.surfaceBackground,
    onSurface = DarkPacefulyPalette.ink,
    surfaceVariant = DarkPacefulyPalette.fieldBackground,
    onSurfaceVariant = DarkPacefulyPalette.muted,
    outline = DarkPacefulyPalette.outlineSoft,
    error = DarkPacefulyPalette.coral,
)

private val PacefulyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun PacefulyTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkPacefulyPalette else LightPacefulyPalette
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalPacefulyColors provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PacefulyTypography,
            shapes = PacefulyShapes,
            content = content,
        )
    }
}
