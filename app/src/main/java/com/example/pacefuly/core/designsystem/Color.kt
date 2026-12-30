package com.example.pacefuly.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

@Immutable
data class PacefulyPalette(
    val purpleBackground: Color,
    val surfaceBackground: Color,
    val surfaceElevated: Color,
    val ink: Color,
    val lavender: Color,
    val lavenderSoft: Color,
    val fieldBackground: Color,
    val cardBlue: Color,
    val cardPeach: Color,
    val accentOrange: Color,
    val coral: Color,
    val muted: Color,
    val track: Color,
    val outline: Color,
    val outlineSoft: Color,
    val shadowTint: Color,
    val companionBubbleUser: Color,
    val companionText: Color,
    val errorBackground: Color,
    val errorText: Color,
    val isDark: Boolean,
)

val LightPacefulyPalette = PacefulyPalette(
    purpleBackground = Color(0xFFF1E3FF),
    surfaceBackground = Color(0xFFF8F2FF),
    surfaceElevated = Color(0xFFFFFFFF),
    ink = Color(0xFF262F6A),
    lavender = Color(0xFF7C73C0),
    lavenderSoft = Color(0xFFAAA0F3),
    fieldBackground = Color(0xFFF6F4FF),
    cardBlue = Color(0xFFF4F7FF),
    cardPeach = Color(0xFFFFEADB),
    accentOrange = Color(0xFFFFAD40),
    coral = Color(0xFFFF8080),
    muted = Color(0xFF8E8F96),
    track = Color(0xFFB8B8C6),
    outline = Color(0xFFA5A5A5),
    outlineSoft = Color(0xFFD4D4D4),
    shadowTint = Color(0xFFDDBCFF),
    companionBubbleUser = Color(0xFF9A89C7),
    companionText = Color(0xFF3F4484),
    errorBackground = Color(0xFFFFE8E8),
    errorText = Color(0xFF9B2C2C),
    isDark = false,
)

val DarkPacefulyPalette = PacefulyPalette(
    purpleBackground = Color(0xFF181426),
    surfaceBackground = Color(0xFF1E1A2E),
    surfaceElevated = Color(0xFF2A2440),
    ink = Color(0xFFEDE9FA),
    lavender = Color(0xFF9C93E8),
    lavenderSoft = Color(0xFF7B72BD),
    fieldBackground = Color(0xFF252038),
    cardBlue = Color(0xFF242B47),
    cardPeach = Color(0xFF3A2A2D),
    accentOrange = Color(0xFFFFB85C),
    coral = Color(0xFFFF8A8A),
    muted = Color(0xFFABA6BE),
    track = Color(0xFF3B3554),
    outline = Color(0xFF5A5470),
    outlineSoft = Color(0xFF3E3856),
    shadowTint = Color(0xFF0E0B18),
    companionBubbleUser = Color(0xFF6B5DA3),
    companionText = Color(0xFFDDD6F7),
    errorBackground = Color(0xFF422126),
    errorText = Color(0xFFFFB3B3),
    isDark = true,
)

val PurpleBackground: Color
    @Composable @ReadOnlyComposable get() = LocalPacefulyColors.current.purpleBackground

val SurfaceBackground: Color
    @Composable @ReadOnlyComposable get() = LocalPacefulyColors.current.surfaceBackground

val SurfaceElevated: Color
    @Composable @ReadOnlyComposable get() = LocalPacefulyColors.current.surfaceElevated

val Ink: Color
    @Composable @ReadOnlyComposable get() = LocalPacefulyColors.current.ink

val Lavender: Color
    @Composable @ReadOnlyComposable get() = LocalPacefulyColors.current.lavender

val LavenderSoft: Color
    @Composable @ReadOnlyComposable get() = LocalPacefulyColors.current.lavenderSoft

val FieldBackground: Color
    @Composable @ReadOnlyComposable get() = LocalPacefulyColors.current.fieldBackground

val CardBlue: Color
    @Composable @ReadOnlyComposable get() = LocalPacefulyColors.current.cardBlue

val CardPeach: Color
    @Composable @ReadOnlyComposable get() = LocalPacefulyColors.current.cardPeach

val AccentOrange: Color
    @Composable @ReadOnlyComposable get() = LocalPacefulyColors.current.accentOrange

val Coral: Color
    @Composable @ReadOnlyComposable get() = LocalPacefulyColors.current.coral

val Muted: Color
    @Composable @ReadOnlyComposable get() = LocalPacefulyColors.current.muted

val Track: Color
    @Composable @ReadOnlyComposable get() = LocalPacefulyColors.current.track

val Outline: Color
    @Composable @ReadOnlyComposable get() = LocalPacefulyColors.current.outline

val OutlineSoft: Color
    @Composable @ReadOnlyComposable get() = LocalPacefulyColors.current.outlineSoft

val ShadowTint: Color
    @Composable @ReadOnlyComposable get() = LocalPacefulyColors.current.shadowTint

val CompanionBubbleUser: Color
    @Composable @ReadOnlyComposable get() = LocalPacefulyColors.current.companionBubbleUser

val CompanionText: Color
    @Composable @ReadOnlyComposable get() = LocalPacefulyColors.current.companionText

val ErrorBackground: Color
    @Composable @ReadOnlyComposable get() = LocalPacefulyColors.current.errorBackground

val ErrorText: Color
    @Composable @ReadOnlyComposable get() = LocalPacefulyColors.current.errorText

val IsDarkTheme: Boolean
    @Composable @ReadOnlyComposable get() = LocalPacefulyColors.current.isDark
