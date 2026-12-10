package com.vani.music.ui.navigation

import com.vani.music.domain.model.MoodCategory

sealed class VaniDestination(val route: String) {
    data object HomeDiscover : VaniDestination("home_discover")
    data object NowPlaying : VaniDestination("now_playing")
    data object Library : VaniDestination("library")
    data object MoodCollectionDetails : VaniDestination("mood_collection/{category}") {
        fun createRoute(category: MoodCategory) = "mood_collection/${category.name}"
    }
    data object MyCollectionDetails : VaniDestination("my_collection/{collectionId}") {
        fun createRoute(collectionId: String) = "my_collection/$collectionId"
    }
    data object AiDiscover : VaniDestination("ai_discover")
    data object UpNextQueue : VaniDestination("up_next_queue")
    data object Search : VaniDestination("search")
    data object Equalizer : VaniDestination("equalizer")
    data object Settings : VaniDestination("settings")
}
