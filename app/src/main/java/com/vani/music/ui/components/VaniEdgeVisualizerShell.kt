package com.vani.music.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.vani.music.domain.model.VisualizerFrame
import com.vani.music.ui.theme.VaniTheme

/**
 * Four-sided audio-reactive visualizer rendered within display-cutout safe bounds.
 * - Left: Vertical frequency spectrum
 * - Right: Waveform response
 * - Top: Beat-reactive lighting
 * - Bottom: Bass response
 *
 * Renders zero fabricated animation when paused, disabled, or reduced-motion is active.
 */
@Composable
fun VaniEdgeVisualizerShell(
    enabled: Boolean,
    frame: VisualizerFrame,
    modifier: Modifier = Modifier
) {
    if (!enabled) return
    val colors = VaniTheme.colors

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        if (!frame.isActive) {
            // Subtle static idle hairline only; no fake audio motion
            drawRect(
                color = colors.outlineVariant.copy(alpha = 0.18f),
                size = size,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
            )
            return@Canvas
        }

        val edgeThickness = 3.dp.toPx()

        // Top: Beat-reactive lighting
        val topAlpha = (0.25f + frame.topBeatLevel * 0.75f).coerceIn(0f, 1f)
        drawRect(
            brush = Brush.horizontalGradient(
                listOf(
                    Color.Transparent,
                    colors.secondary.copy(alpha = topAlpha),
                    colors.magentaGlow.copy(alpha = topAlpha * 0.7f),
                    Color.Transparent
                )
            ),
            topLeft = Offset.Zero,
            size = Size(size.width, edgeThickness * (0.7f + frame.topBeatLevel))
        )

        // Bottom: Bass response
        val bassAlpha = (0.25f + frame.bottomBassLevel * 0.75f).coerceIn(0f, 1f)
        val bassHeight = edgeThickness * (0.8f + frame.bottomBassLevel * 1.4f)
        drawRect(
            brush = Brush.horizontalGradient(
                listOf(
                    Color.Transparent,
                    colors.electricViolet.copy(alpha = bassAlpha),
                    colors.primary.copy(alpha = bassAlpha),
                    Color.Transparent
                )
            ),
            topLeft = Offset(0f, size.height - bassHeight),
            size = Size(size.width, bassHeight)
        )

        // Left: Vertical frequency spectrum
        val spectrum = frame.leftSpectrum
        if (spectrum.isNotEmpty()) {
            val usableH = size.height * 0.72f
            val startY = size.height * 0.14f
            val barStep = usableH / spectrum.size
            val barH = (barStep * 0.65f).coerceAtLeast(2.dp.toPx())
            spectrum.forEachIndexed { idx, level ->
                val w = (2.dp.toPx() + level * 10.dp.toPx())
                val y = startY + (spectrum.lastIndex - idx) * barStep
                drawRect(
                    color = colors.primary.copy(alpha = (0.3f + level * 0.7f).coerceIn(0f, 1f)),
                    topLeft = Offset(0f, y),
                    size = Size(w, barH)
                )
            }
        }

        // Right: Waveform response
        val wave = frame.rightWaveform
        if (wave.isNotEmpty()) {
            val usableH = size.height * 0.72f
            val startY = size.height * 0.14f
            val barStep = usableH / wave.size
            val barH = (barStep * 0.65f).coerceAtLeast(2.dp.toPx())
            wave.forEachIndexed { idx, level ->
                val w = (2.dp.toPx() + level * 10.dp.toPx())
                val y = startY + idx * barStep
                drawRect(
                    color = colors.secondary.copy(alpha = (0.3f + level * 0.7f).coerceIn(0f, 1f)),
                    topLeft = Offset(size.width - w, y),
                    size = Size(w, barH)
                )
            }
        }
    }
}
