package com.vani.music.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.vani.music.R
import com.vani.music.domain.model.MoodCategory
import com.vani.music.domain.model.Track
import com.vani.music.domain.model.formatDurationSeconds

@Entity(
    tableName = "tracks",
    indices = [
        Index(value = ["contentUri"], unique = true),
        Index(value = ["artist"]),
        Index(value = ["album"]),
        Index(value = ["dateAddedSec"]),
        Index(value = ["isExcluded"]),
        Index(value = ["manualMood"])
    ]
)
data class TrackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val contentUri: String,
    val artworkUri: String?,
    val formatBadge: String,
    val dateAddedSec: Long,
    val dateModifiedSec: Long,
    val sizeBytes: Long,
    val isFavourite: Boolean = false,
    val lastPlayedAtMs: Long = 0L,
    val isExcluded: Boolean = false,
    val manualMood: String? = null
)

@Entity(tableName = "user_collections")
data class UserCollectionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val createdAtMs: Long,
    val updatedAtMs: Long
)

@Entity(
    tableName = "collection_tracks",
    primaryKeys = ["collectionId", "trackId"],
    foreignKeys = [
        ForeignKey(
            entity = UserCollectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["collectionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TrackEntity::class,
            parentColumns = ["id"],
            childColumns = ["trackId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["trackId"])]
)
data class CollectionTrackCrossRef(
    val collectionId: String,
    val trackId: String,
    val position: Int
)

@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
    @PrimaryKey val query: String,
    val searchedAtMs: Long
)

@Entity(
    tableName = "track_analysis",
    foreignKeys = [
        ForeignKey(
            entity = TrackEntity::class,
            parentColumns = ["id"],
            childColumns = ["trackId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["primaryMood"]), Index(value = ["status"])]
)
data class TrackAnalysisEntity(
    @PrimaryKey val trackId: String,
    val status: String, // PENDING, ANALYSED, FAILED
    val primaryMood: String?,
    val confidence: Float?,
    val energy: Float?,
    val spectralCentroidHz: Float?,
    val estimatedBpm: Int?,
    val topStylesEncoded: String?,
    val topMoodTagsEncoded: String?,
    val embeddingBytes: ByteArray?,
    val modelVersion: String,
    val analysedAtMs: Long,
    val errorMessage: String? = null
)

@Entity(
    tableName = "track_preferences",
    foreignKeys = [
        ForeignKey(
            entity = TrackEntity::class,
            parentColumns = ["id"],
            childColumns = ["trackId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TrackPreferenceEntity(
    @PrimaryKey val trackId: String,
    val playCount: Int = 0,
    val completionCount: Int = 0,
    val skipCount: Int = 0,
    val recommendationSelectCount: Int = 0,
    val lastSkippedAtMs: Long = 0L,
    val lastPlayedAtMs: Long = 0L,
    val preferenceScore: Float = 0.5f
)

fun TrackEntity.toDomain(analysis: TrackAnalysisEntity? = null): Track {
    val secs = (durationMs / 1000L).toInt().coerceAtLeast(0)
    val mood = manualMood?.let { runCatching { MoodCategory.valueOf(it) }.getOrNull() }
        ?: analysis?.primaryMood?.let { runCatching { MoodCategory.valueOf(it) }.getOrNull() }
        ?: MoodCategory.MELANCHOLIC
    val bpm = analysis?.estimatedBpm?.let { "$it BPM" } ?: "-- BPM"
    return Track(
        id = id,
        title = title,
        artist = artist,
        album = album,
        durationLabel = formatDurationSeconds(secs),
        durationSeconds = secs,
        formatBadge = formatBadge,
        bpmLabel = bpm,
        mood = mood,
        artworkResId = R.drawable.art_nocturne_in_violet,
        isFavourite = isFavourite,
        contentUri = contentUri,
        artworkUri = artworkUri,
        dateAddedSec = dateAddedSec,
        sizeBytes = sizeBytes
    )
}
