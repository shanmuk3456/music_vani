package com.vani.music.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalVaniColors = staticCompositionLocalOf { VaniDarkColors }
private val LocalVaniTypography = staticCompositionLocalOf { VaniDefaultTypography }
private val LocalVaniShapes = staticCompositionLocalOf { VaniDefaultShapes }
private val LocalVaniSpacing = staticCompositionLocalOf { VaniDefaultSpacing }

private fun VaniColorTokens.toMaterialColorScheme() = darkColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    onSecondary = onSecondary,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = onSecondaryContainer,
    tertiary = tertiary,
    onTertiary = onTertiary,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = onTertiaryContainer,
    error = error,
    onError = onError,
    errorContainer = errorContainer,
    onErrorContainer = onErrorContainer,
    background = background,
    onBackground = onBackground,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = surfaceVariant,
    onSurfaceVariant = onSurfaceVariant,
    outline = outline,
    outlineVariant = outlineVariant,
    inverseSurface = inverseSurface,
    inverseOnSurface = inverseOnSurface,
    inversePrimary = inversePrimary,
    scrim = scrim,
    surfaceContainerLowest = surfaceContainerLowest,
    surfaceContainerLow = surfaceContainerLow,
    surfaceContainer = surfaceContainer,
    surfaceContainerHigh = surfaceContainerHigh,
    surfaceContainerHighest = surfaceContainerHighest
)

object VaniTheme {
    val colors: VaniColorTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalVaniColors.current

    val typography: VaniTypographyTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalVaniTypography.current

    val shapes: VaniShapeTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalVaniShapes.current

    val spacing: VaniSpacingTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalVaniSpacing.current
}

@Composable
fun VaniTheme(
    colors: VaniColorTokens = VaniDarkColors,
    typography: VaniTypographyTokens = VaniDefaultTypography,
    shapes: VaniShapeTokens = VaniDefaultShapes,
    spacing: VaniSpacingTokens = VaniDefaultSpacing,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalVaniColors provides colors,
        LocalVaniTypography provides typography,
        LocalVaniShapes provides shapes,
        LocalVaniSpacing provides spacing
    ) {
        MaterialTheme(
            colorScheme = colors.toMaterialColorScheme(),
            typography = typography.toMaterialTypography(),
            shapes = shapes.toMaterialShapes(),
            content = content
        )
    }
}
