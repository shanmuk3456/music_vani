package com.vani.music.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.vani.music.R
import com.vani.music.domain.model.AnalysisStatus
import com.vani.music.domain.model.AnalysisWorkStatus
import com.vani.music.domain.model.RecommendationItem
import com.vani.music.domain.model.Track
import com.vani.music.domain.model.TrackAnalysisSummary
import com.vani.music.ui.components.VaniArtworkImage
import com.vani.music.ui.components.VaniSectionHeader
import com.vani.music.ui.components.VaniTelemetryTag
import com.vani.music.ui.theme.VaniTheme
import kotlin.math.roundToInt

@Composable
fun AiDiscoverScreen(
    currentTrack: Track?,
    allTracks: List<Track>,
    analyses: Map<String, TrackAnalysisSummary>,
    analysisStatus: AnalysisWorkStatus,
    recommendations: List<RecommendationItem>,
    onPlayRecommendation: (RecommendationItem) -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = VaniTheme.colors
    val typo = VaniTheme.typography
    val spacing = VaniTheme.spacing
    val shapes = VaniTheme.shapes

    val inspectedTrack = currentTrack ?: allTracks.firstOrNull { analyses[it.id]?.status == AnalysisStatus.ANALYSED }
    val summary = inspectedTrack?.let { analyses[it.id] }
    val analysedCount = analyses.values.count { it.status == AnalysisStatus.ANALYSED }
    val failedCount = analyses.values.count { it.status == AnalysisStatus.FAILED }
    val pendingCount = (allTracks.size - analysedCount - failedCount).coerceAtLeast(0)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surface),
        contentPadding = PaddingValues(
            start = spacing.pageMargin,
            end = spacing.pageMargin,
            top = spacing.gutterSm,
            bottom = 160.dp
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.gutterLg)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AI Discover",
                    style = typo.displayLgMobile,
                    color = colors.onSurface
                )
                VaniTelemetryTag(text = "On-Device ONNX", color = colors.secondary)
            }
        }

        // System A Library Coverage
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shapes.lg)
                    .background(colors.surfaceContainerLow)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Analysed: $analysedCount · Pending: $pendingCount · Failed: $failedCount",
                    style = typo.labelSm,
                    color = colors.onSurfaceVariant
                )
                if (analysisStatus is AnalysisWorkStatus.Running) {
                    Text(
                        text = "RUNNING ${analysisStatus.completed}/${analysisStatus.total}",
                        style = typo.labelSm,
                        color = colors.secondary
                    )
                }
            }
        }

        // Current Track Analysis Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shapes.xl)
                    .background(colors.surfaceContainer)
                    .border(1.dp, colors.outlineVariant.copy(alpha = 0.6f), shapes.xl)
                    .padding(spacing.gutterMd),
                verticalArrangement = Arrangement.spacedBy(spacing.gutterMd)
            ) {
                Text(
                    text = "CURRENT TRACK ANALYSIS",
                    style = typo.labelSm,
                    color = colors.secondary
                )

                if (inspectedTrack == null) {
                    Text(
                        text = "Play or scan local tracks to inspect real on-device audio analysis.",
                        style = typo.bodyMd,
                        color = colors.onSurfaceVariant
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        VaniArtworkImage(
                            artworkUri = inspectedTrack.artworkUri,
                            fallbackResId = R.drawable.art_nocturne_in_violet,
                            contentDescription = inspectedTrack.title,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(shapes.md)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${inspectedTrack.title} — ${inspectedTrack.artist}",
                                style = typo.titleMd,
                                color = colors.onSurface
                            )
                            val moodLine = when (summary?.status) {
                                AnalysisStatus.ANALYSED -> {
                                    val confPct = ((summary.confidence ?: 0f) * 100f).roundToInt()
                                    "${summary.primaryMood?.displayName ?: "Unknown"} · $confPct% confidence"
                                }
                                AnalysisStatus.FAILED -> "Analysis failed for this audio file"
                                else -> "Pending background ONNX analysis"
                            }
                            Text(
                                text = moodLine,
                                style = typo.labelSm,
                                color = colors.primary
                            )
                        }
                    }

                    if (summary?.status == AnalysisStatus.ANALYSED) {
                        // Real extracted DSP metrics visualization
                        val energyVal = (summary.energy ?: 0f).coerceIn(0f, 1f)
                        val centroidNorm = ((summary.spectralCentroidHz ?: 0f) / 6000f).coerceIn(0f, 1f)
                        val confVal = (summary.confidence ?: 0f).coerceIn(0f, 1f)
                        val pts = listOf(energyVal, centroidNorm, confVal, (energyVal + confVal) / 2f)

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(84.dp)
                                .clip(shapes.lg)
                                .background(colors.surfaceContainerLowest)
                                .padding(12.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stepX = size.width / (pts.size - 1)
                                val path = Path()
                                pts.forEachIndexed { idx, v ->
                                    val x = idx * stepX
                                    val y = size.height * (1f - v)
                                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                    drawCircle(
                                        color = colors.secondary,
                                        radius = 4.dp.toPx(),
                                        center = Offset(x, y)
                                    )
                                }
                                drawPath(
                                    path = path,
                                    color = colors.primary.copy(alpha = 0.8f),
                                    style = Stroke(width = 2.dp.toPx())
                                )
                            }
                        }

                        Text(
                            text = buildString {
                                append("Energy: ${(energyVal * 100).roundToInt()}%")
                                summary.spectralCentroidHz?.let { append(" · Centroid: ${it.roundToInt()} Hz") }
                                summary.estimatedBpm?.let { append(" · Est. Tempo: $it BPM") }
                            },
                            style = typo.labelSm,
                            color = colors.onSurfaceVariant
                        )

                        if (summary.topStyles.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                summary.topStyles.take(2).forEach { pred ->
                                    VaniTelemetryTag(
                                        text = "${pred.label} ${pred.confidencePercent}%",
                                        color = colors.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // System B Real Acoustic Matches
        item {
            VaniSectionHeader(
                title = "Acoustic Matches",
                actionLabel = "Open Queue",
                onActionClick = onOpenQueue
            )
        }

        if (recommendations.isEmpty()) {
            item {
                Text(
                    text = "Play a local track to compute System B acoustic matches from cached 1280-D embeddings.",
                    style = typo.bodyMd,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.xl)
                        .background(colors.surfaceContainerLow)
                        .border(1.dp, colors.outlineVariant.copy(alpha = 0.5f), shapes.xl)
                        .padding(spacing.gutterMd)
                )
            }
        } else {
            items(recommendations, key = { it.track.id }) { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shapes.xl)
                        .background(colors.surfaceContainerLow)
                        .border(1.dp, colors.outlineVariant.copy(alpha = 0.5f), shapes.xl)
                        .clickable { onPlayRecommendation(item) }
                        .padding(spacing.gutterMd),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        VaniArtworkImage(
                            artworkUri = item.track.artworkUri,
                            fallbackResId = R.drawable.art_solar_drift,
                            contentDescription = item.track.title,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(shapes.md)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.track.title,
                                style = typo.titleMd,
                                color = colors.onSurface
                            )
                            Text(
                                text = item.track.artist,
                                style = typo.bodyMd,
                                color = colors.onSurfaceVariant
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(shapes.full)
                                .background(colors.surfaceContainerHigh)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = colors.secondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = item.matchPercent?.let { "$it% MATCH" } ?: "PENDING AI",
                                style = typo.labelSm,
                                color = colors.secondary
                            )
                        }
                    }
                    Text(
                        text = item.reason,
                        style = typo.bodyMd,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}
