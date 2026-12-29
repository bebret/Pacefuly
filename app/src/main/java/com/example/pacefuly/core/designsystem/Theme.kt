package com.example.pacefuly.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PacefulyColors = lightColorScheme(
    primary = Lavender,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = LavenderSoft,
    onSecondary = Ink,
    background = PurpleBackground,
    onBackground = Ink,
    surface = SurfaceBackground,
    onSurface = Ink,
    surfaceVariant = FieldBackground,
    onSurfaceVariant = Muted,
    outline = OutlineSoft,
    error = Coral,
)

private val PacefulyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun PacefulyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PacefulyColors,
        typography = PacefulyTypography,
        shapes = PacefulyShapes,
        content = content,
    )
}
