package com.vani.music.data.local

import android.content.ContentResolver
import android.content.ContentUris
import android.net.Uri
import android.provider.MediaStore
import androidx.core.net.toUri
import java.util.Locale

data class ScannedAudioFile(
    val id: String,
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
    val sizeBytes: Long
)

/**
 * Queries Android MediaStore for valid local audio files without loading file bytes into memory.
 */
class MediaStoreAudioSource(private val contentResolver: ContentResolver) {

    fun scanLocalAudio(): List<ScannedAudioFile> {
        val results = mutableListOf<ScannedAudioFile>()
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.DATE_MODIFIED,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.DISPLAY_NAME
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} > 1000"
        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"

        contentResolver.query(collection, projection, selection, null, sortOrder)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
            val addedCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            val modCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_MODIFIED)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
            val displayCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val size = cursor.getLong(sizeCol)
                val duration = cursor.getLong(durationCol)
                if (size <= 0L || duration <= 1000L) continue

                val mime = cursor.getString(mimeCol).orEmpty()
                val displayName = cursor.getString(displayCol).orEmpty()
                val formatBadge = resolveFormatBadge(mime, displayName) ?: continue

                val rawTitle = cursor.getString(titleCol)?.trim().orEmpty()
                val title = if (rawTitle.isNotEmpty() && !rawTitle.equals("<unknown>", ignoreCase = true)) {
                    rawTitle
                } else {
                    displayName.substringBeforeLast('.').ifBlank { "Untitled Track" }
                }

                val rawArtist = cursor.getString(artistCol)?.trim().orEmpty()
                val artist = if (rawArtist.isNotEmpty() && !rawArtist.equals("<unknown>", ignoreCase = true)) {
                    rawArtist
                } else {
                    "Unknown Artist"
                }

                val rawAlbum = cursor.getString(albumCol)?.trim().orEmpty()
                val album = if (rawAlbum.isNotEmpty() && !rawAlbum.equals("<unknown>", ignoreCase = true)) {
                    rawAlbum
                } else {
                    "Unknown Album"
                }

                val albumId = cursor.getLong(albumIdCol)
                val contentUri = ContentUris.withAppendedId(collection, id).toString()
                val artworkUri = if (albumId > 0L) {
                    ContentUris.withAppendedId(
                        "content://media/external/audio/albumart".toUri(),
                        albumId
                    ).toString()
                } else {
                    null
                }

                results.add(
                    ScannedAudioFile(
                        id = id.toString(),
                        title = title,
                        artist = artist,
                        album = album,
                        albumId = albumId,
                        durationMs = duration,
                        contentUri = contentUri,
                        artworkUri = artworkUri,
                        formatBadge = formatBadge,
                        dateAddedSec = cursor.getLong(addedCol),
                        dateModifiedSec = cursor.getLong(modCol),
                        sizeBytes = size
                    )
                )
            }
        }
        return results
    }

    private fun resolveFormatBadge(mime: String, displayName: String): String? {
        val m = mime.lowercase(Locale.ROOT)
        return when {
            m.contains("mpeg") || m.contains("mp3") -> "MP3"
            m.contains("flac") -> "FLAC"
            m.contains("mp4") || m.contains("aac") || m.contains("m4a") -> "M4A"
            m.contains("ogg") || m.contains("vorbis") -> "OGG"
            m.contains("opus") -> "OPUS"
            m.contains("wav") || m.contains("x-wav") -> "WAV"
            displayName.endsWith(".mp3", true) -> "MP3"
            displayName.endsWith(".flac", true) -> "FLAC"
            displayName.endsWith(".m4a", true) -> "M4A"
            displayName.endsWith(".ogg", true) -> "OGG"
            displayName.endsWith(".opus", true) -> "OPUS"
            displayName.endsWith(".wav", true) -> "WAV"
            else -> null
        }
    }
}
