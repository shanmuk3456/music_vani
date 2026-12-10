package com.vani.music

import com.vani.music.data.db.TrackEntity
import com.vani.music.domain.model.AnalysisStatus
import com.vani.music.domain.model.MoodCategory
import com.vani.music.domain.model.TrackAnalysisSummary
import com.vani.music.playback.LiveNotchOverlayBridge
import com.vani.music.playback.LiveNotchOverlayVisibility
import com.vani.music.playback.LiveNotchPositionCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CriticalImprovementsTest {

    @Test
    fun `global live notch stays visible in background regardless of pause state`() {
        // App in background, permission granted, enabled, not dismissed -> visible
        assertTrue(
            LiveNotchOverlayVisibility.shouldShowGlobalOverlay(
                hasOverlayPermission = true,
                liveNotchEnabled = true,
                isAppInForeground = false,
                isDismissedByUser = false
            )
        )
        // App in foreground -> hidden (in-app Live Notch takes over)
        assertFalse(
            LiveNotchOverlayVisibility.shouldShowGlobalOverlay(
                hasOverlayPermission = true,
                liveNotchEnabled = true,
                isAppInForeground = true,
                isDismissedByUser = false
            )
        )
        // Dismissed by user -> hidden
        assertFalse(
            LiveNotchOverlayVisibility.shouldShowGlobalOverlay(
                hasOverlayPermission = true,
                liveNotchEnabled = true,
                isAppInForeground = false,
                isDismissedByUser = true
            )
        )
        // Missing overlay permission -> hidden
        assertFalse(
            LiveNotchOverlayVisibility.shouldShowGlobalOverlay(
                hasOverlayPermission = false,
                liveNotchEnabled = true,
                isAppInForeground = false,
                isDismissedByUser = false
            )
        )
    }

    @Test
    fun `track entity defaults to not excluded`() {
        val entity = TrackEntity(
            id = "1",
            title = "Test",
            artist = "Artist",
            album = "Album",
            albumId = 1L,
            durationMs = 120_000L,
            contentUri = "content://media/external/audio/media/1",
            artworkUri = null,
            formatBadge = "MP3",
            dateAddedSec = 100L,
            dateModifiedSec = 100L,
            sizeBytes = 1024L
        )
        assertFalse(entity.isExcluded)
    }

    @Test
    fun `live notch position uses cutout geometry without double-adding status bar`() {
        // Redmi 13C-like waterdrop cutout: safeInsetTop=72, boundingRect.bottom=76, statusBar=72, gap=8
        val yWithCutout = LiveNotchPositionCalculator.computeSafeTopY(
            cutoutTopInsetPx = 72,
            cutoutBoundingBottomPx = 76,
            statusBarHeightPx = 72,
            gapPx = 8
        )
        assertEquals(84, yWithCutout)

        // Fallback when no cutout info is available
        val yNoCutout = LiveNotchPositionCalculator.computeSafeTopY(
            cutoutTopInsetPx = 0,
            cutoutBoundingBottomPx = 0,
            statusBarHeightPx = 64,
            gapPx = 8
        )
        assertEquals(72, yNoCutout)
    }

    @Test
    fun `manual mood override preserves original ai mood and reset restores it`() {
        val aiSummary = TrackAnalysisSummary(
            trackId = "t1",
            status = AnalysisStatus.ANALYSED,
            primaryMood = MoodCategory.INTENSE,
            manualMood = null
        )
        assertEquals(MoodCategory.INTENSE, aiSummary.effectiveMood)

        val overridden = aiSummary.copy(manualMood = MoodCategory.ROMANTIC)
        assertEquals(MoodCategory.INTENSE, overridden.primaryMood)
        assertEquals(MoodCategory.ROMANTIC, overridden.effectiveMood)

        val reset = overridden.copy(manualMood = null)
        assertEquals(MoodCategory.INTENSE, reset.effectiveMood)
    }

    @Test
    fun `global live notch hides when no active track and refreshes permission bridge`() {
        assertFalse(
            LiveNotchOverlayVisibility.shouldShowGlobalOverlay(
                hasOverlayPermission = true,
                liveNotchEnabled = true,
                isAppInForeground = false,
                isDismissedByUser = false,
                hasActiveTrack = false
            )
        )
        LiveNotchOverlayBridge.refreshOverlayPermission(true)
        assertTrue(LiveNotchOverlayBridge.hasOverlayPermission.value)
        LiveNotchOverlayBridge.onAppBackground()
        assertFalse(LiveNotchOverlayBridge.isAppInForeground.value)
        LiveNotchOverlayBridge.onAppForeground()
        assertTrue(LiveNotchOverlayBridge.isAppInForeground.value)
        assertFalse(LiveNotchOverlayBridge.isDismissedByUser.value)
    }
}
