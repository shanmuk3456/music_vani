package com.vani.music.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class VaniSpacingTokens(
    val gutterXs: Dp = 4.dp,
    val gutterSm: Dp = 8.dp,
    val gutterMd: Dp = 16.dp,
    val gutterLg: Dp = 24.dp,
    val gutterXl: Dp = 32.dp,
    val section: Dp = 40.dp,
    val pageMargin: Dp = 20.dp
)

val VaniDefaultSpacing = VaniSpacingTokens()
