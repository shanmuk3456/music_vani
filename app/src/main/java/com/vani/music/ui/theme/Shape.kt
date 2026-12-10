package com.vani.music.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.dp

@Immutable
data class VaniShapeTokens(
    val sm: RoundedCornerShape = RoundedCornerShape(4.dp),
    val default: RoundedCornerShape = RoundedCornerShape(8.dp),
    val md: RoundedCornerShape = RoundedCornerShape(12.dp),
    val lg: RoundedCornerShape = RoundedCornerShape(16.dp),
    val xl: RoundedCornerShape = RoundedCornerShape(24.dp),
    val full: RoundedCornerShape = RoundedCornerShape(9999.dp)
)

val VaniDefaultShapes = VaniShapeTokens()

fun VaniShapeTokens.toMaterialShapes(): Shapes = Shapes(
    extraSmall = sm,
    small = default,
    medium = md,
    large = lg,
    extraLarge = xl
)
