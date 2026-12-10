package com.vani.music.data

import com.vani.music.domain.model.formatDurationSeconds
import org.junit.Assert.assertEquals
import org.junit.Test

class MediaStoreAndRepositoryTest {

    @Test
    fun `formatDurationSeconds formats minutes and seconds with zero padding`() {
        assertEquals("00:00", formatDurationSeconds(0))
        assertEquals("00:00", formatDurationSeconds(-5))
        assertEquals("01:42", formatDurationSeconds(102))
        assertEquals("04:18", formatDurationSeconds(258))
        assertEquals("12:05", formatDurationSeconds(725))
    }
}
