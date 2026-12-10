package com.vani.music

import androidx.compose.ui.graphics.Color
import com.vani.music.ui.navigation.VaniDestination
import com.vani.music.ui.theme.VaniDarkColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class DesignSystemTokensTest {

    @Test
    fun `obsidian dark surface is never pure black`() {
        assertNotEquals(Color(0xFF000000), VaniDarkColors.background)
        assertNotEquals(Color(0xFF000000), VaniDarkColors.surface)
        assertEquals(Color(0xFF131317), VaniDarkColors.background)
        assertEquals(Color(0xFFD0BCFF), VaniDarkColors.primary)
        assertEquals(Color(0xFF5DE6FF), VaniDarkColors.secondary)
        assertEquals(Color(0xFFE5B869), VaniDarkColors.warmGold)
    }

    @Test
    fun `navigation destinations cover all 10 Stitch screens`() {
        val routes = listOf(
            VaniDestination.HomeDiscover.route,
            VaniDestination.NowPlaying.route,
            VaniDestination.Library.route,
            VaniDestination.MoodCollectionDetails.route,
            VaniDestination.MyCollectionDetails.route,
            VaniDestination.AiDiscover.route,
            VaniDestination.UpNextQueue.route,
            VaniDestination.Search.route,
            VaniDestination.Equalizer.route,
            VaniDestination.Settings.route
        )
        assertEquals(10, routes.toSet().size)
    }
}
