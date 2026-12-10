package com.vani.music

import com.vani.music.data.preview.DesignPreviewData
import com.vani.music.data.preview.PreviewUiStateHolder
import com.vani.music.domain.model.EqualizerPreset
import com.vani.music.domain.model.MoodCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PreviewUiStateHolderTest {

    @Test
    fun `mood collections contain exactly six fixed System A categories`() {
        val categories = DesignPreviewData.moodCollections.map { it.category }.toSet()
        assertEquals(6, categories.size)
        assertEquals(MoodCategory.entries.toSet(), categories)
        assertTrue(DesignPreviewData.moodCollections.all { it.isReadOnly })
    }

    @Test
    fun `live notch and equalizer presets update UI shell state`() {
        val holder = PreviewUiStateHolder()
        assertFalse(holder.isLiveNotchExpanded)
        holder.toggleLiveNotch()
        assertTrue(holder.isLiveNotchExpanded)

        holder.selectEqPreset(EqualizerPreset.BALANCED)
        assertEquals(EqualizerPreset.BALANCED, holder.eqPreset)
        assertTrue(holder.eqBands.all { it.gainDb == 0 })

        holder.skipQueuePreviewItem(holder.queueItems.first())
        assertNotNull(holder.skipFeedbackMessage)
        assertEquals(5, holder.queueItems.size)
    }
}
