package com.vani.music.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * VANI — Design System V3 Color Tokens (Obsidian Dark-First).
 * Never pure #000000 behind text so soft-silver typography remains crisp without halation.
 */
@Immutable
data class VaniColorTokens(
    val primary: Color = Color(0xFFD0BCFF),
    val onPrimary: Color = Color(0xFF3C0091),
    val primaryContainer: Color = Color(0xFFA078FF),
    val onPrimaryContainer: Color = Color(0xFF14003B),

    val secondary: Color = Color(0xFF5DE6FF),
    val onSecondary: Color = Color(0xFF00363E),
    val secondaryContainer: Color = Color(0xFF00CBE6),
    val onSecondaryContainer: Color = Color(0xFF00515D),

    val tertiary: Color = Color(0xFFF8ACFF),
    val onTertiary: Color = Color(0xFF570067),
    val tertiaryContainer: Color = Color(0xFFD164E2),
    val onTertiaryContainer: Color = Color(0xFF210028),

    val error: Color = Color(0xFFFFB4AB),
    val onError: Color = Color(0xFF690005),
    val errorContainer: Color = Color(0xFF93000A),
    val onErrorContainer: Color = Color(0xFFFFDAD6),

    val background: Color = Color(0xFF131317),
    val onBackground: Color = Color(0xFFE4E1E7),
    val surface: Color = Color(0xFF131317),
    val surfaceDim: Color = Color(0xFF131317),
    val surfaceBright: Color = Color(0xFF39393D),
    val surfaceContainerLowest: Color = Color(0xFF0E0E12),
    val surfaceContainerLow: Color = Color(0xFF1B1B1F),
    val surfaceContainer: Color = Color(0xFF1F1F23),
    val surfaceContainerHigh: Color = Color(0xFF2A292E),
    val surfaceContainerHighest: Color = Color(0xFF353439),
    val onSurface: Color = Color(0xFFE4E1E7),
    val surfaceVariant: Color = Color(0xFF494454),
    val onSurfaceVariant: Color = Color(0xFFCBC3D7),

    val outline: Color = Color(0xFF958EA0),
    val outlineVariant: Color = Color(0xFF494454),
    val inverseSurface: Color = Color(0xFFE4E1E7),
    val inverseOnSurface: Color = Color(0xFF303034),
    val inversePrimary: Color = Color(0xFF6D3BD7),
    val shadow: Color = Color(0xFF000000),
    val scrim: Color = Color(0xFF000000),

    // Brand & Semantic Accents
    val warmGold: Color = Color(0xFFE5B869),
    val softSilver: Color = Color(0xFFC8C5CB),
    val electricViolet: Color = Color(0xFF8758F2),
    val ultraviolet: Color = Color(0xFF5516BE),
    val cyanPulse: Color = Color(0xFF2FD9F4),
    val magentaGlow: Color = Color(0xFFE879F9)
)

val VaniDarkColors = VaniColorTokens()
