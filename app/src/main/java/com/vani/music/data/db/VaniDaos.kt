package com.vani.music.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class TrackSyncMeta(
    val id: String,
    val dateModifiedSec: Long,
    val isFavourite: Boolean,
    val lastPlayedAtMs: Long,
    val isExcluded: Boolean,
    val manualMood: String?
)

data class ArtistRow(
    val name: String,
    val trackCount: Int,
    val albumCount: Int
)

data class AlbumRow(
    val title: String,
    val artist: String,
    val trackCount: Int,
    val artworkUri: String?
)

@Dao
interface TrackDao {
    @Query("SELECT * FROM tracks WHERE isExcluded = 0 ORDER BY title COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks WHERE isExcluded = 1 ORDER BY title COLLATE NOCASE ASC")
    fun observeExcluded(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks WHERE isExcluded = 0 ORDER BY dateAddedSec DESC LIMIT :limit")
    fun observeRecentlyAdded(limit: Int): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks WHERE isExcluded = 0 AND lastPlayedAtMs > 0 ORDER BY lastPlayedAtMs DESC LIMIT :limit")
    fun observeRecentlyPlayed(limit: Int): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks WHERE isExcluded = 0 AND isFavourite = 1 ORDER BY title COLLATE NOCASE ASC")
    fun observeFavourites(): Flow<List<TrackEntity>>

    @Query(
        "SELECT artist AS name, COUNT(*) AS trackCount, COUNT(DISTINCT album) AS albumCount " +
            "FROM tracks WHERE isExcluded = 0 GROUP BY artist ORDER BY artist COLLATE NOCASE ASC"
    )
    fun observeArtists(): Flow<List<ArtistRow>>

    @Query(
        "SELECT album AS title, artist, COUNT(*) AS trackCount, MAX(artworkUri) AS artworkUri " +
            "FROM tracks WHERE isExcluded = 0 GROUP BY album, artist ORDER BY album COLLATE NOCASE ASC"
    )
    fun observeAlbums(): Flow<List<AlbumRow>>

    @Query(
        "SELECT * FROM tracks WHERE isExcluded = 0 AND (" +
            "title LIKE '%' || :query || '%' " +
            "OR artist LIKE '%' || :query || '%' " +
            "OR album LIKE '%' || :query || '%') " +
            "ORDER BY title COLLATE NOCASE ASC"
    )
    suspend fun search(query: String): List<TrackEntity>

    @Query("SELECT id, dateModifiedSec, isFavourite, lastPlayedAtMs, isExcluded, manualMood FROM tracks")
    suspend fun getAllSyncMeta(): List<TrackSyncMeta>

    @Query("UPDATE tracks SET isExcluded = :excluded WHERE id = :trackId")
    suspend fun setExcluded(trackId: String, excluded: Boolean)

    @Query("UPDATE tracks SET manualMood = :mood WHERE id = :trackId")
    suspend fun setManualMood(trackId: String, mood: String?)

    @Query("SELECT isExcluded FROM tracks WHERE id = :trackId")
    suspend fun isTrackExcluded(trackId: String): Boolean?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(tracks: List<TrackEntity>)

    @Query("DELETE FROM tracks WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)

    @Query("UPDATE tracks SET isFavourite = NOT isFavourite WHERE id = :trackId")
    suspend fun toggleFavourite(trackId: String)

    @Query("UPDATE tracks SET lastPlayedAtMs = :timestampMs WHERE id = :trackId")
    suspend fun markPlayed(trackId: String, timestampMs: Long)

    @Transaction
    suspend fun syncScannedTracks(scanned: List<TrackEntity>) {
        val existingById = getAllSyncMeta().associateBy { it.id }
        val scannedIds = scanned.mapTo(HashSet(scanned.size)) { it.id }

        val deletedIds = existingById.keys.filter { it !in scannedIds }
        deletedIds.chunked(500).forEach { chunk ->
            deleteByIds(chunk)
        }

        val toUpsert = scanned.mapNotNull { incoming ->
            val old = existingById[incoming.id]
            when {
                old == null -> incoming
                old.dateModifiedSec != incoming.dateModifiedSec -> incoming.copy(
                    isFavourite = old.isFavourite,
                    lastPlayedAtMs = old.lastPlayedAtMs,
                    isExcluded = old.isExcluded,
                    manualMood = old.manualMood
                )
                else -> null
            }
        }
        if (toUpsert.isNotEmpty()) {
            toUpsert.chunked(500).forEach { chunk ->
                upsertAll(chunk)
            }
        }
    }
}

@Dao
interface UserCollectionDao {
    @Query("SELECT * FROM user_collections ORDER BY updatedAtMs DESC")
    fun observeAllCollections(): Flow<List<UserCollectionEntity>>

    @Query("SELECT * FROM user_collections WHERE id = :id")
    fun observeCollection(id: String): Flow<UserCollectionEntity?>

    @Query("SELECT * FROM user_collections WHERE id = :id")
    suspend fun getCollection(id: String): UserCollectionEntity?

    @Query(
        "SELECT t.* FROM tracks t " +
            "INNER JOIN collection_tracks ct ON t.id = ct.trackId " +
            "WHERE ct.collectionId = :collectionId AND t.isExcluded = 0 " +
            "ORDER BY ct.position ASC"
    )
    fun observeTracksForCollection(collectionId: String): Flow<List<TrackEntity>>

    @Query(
        "SELECT t.* FROM tracks t " +
            "INNER JOIN collection_tracks ct ON t.id = ct.trackId " +
            "WHERE ct.collectionId = :collectionId AND t.isExcluded = 0 " +
            "ORDER BY ct.position ASC"
    )
    suspend fun getTracksForCollection(collectionId: String): List<TrackEntity>

    @Query("SELECT COALESCE(MAX(position), -1) FROM collection_tracks WHERE collectionId = :collectionId")
    suspend fun getMaxPosition(collectionId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCollection(collection: UserCollectionEntity)

    @Query("UPDATE user_collections SET title = :newTitle, updatedAtMs = :updatedAtMs WHERE id = :id")
    suspend fun renameCollection(id: String, newTitle: String, updatedAtMs: Long)

    @Query("DELETE FROM user_collections WHERE id = :id")
    suspend fun deleteCollection(id: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTrackRef(ref: CollectionTrackCrossRef)

    @Query("DELETE FROM collection_tracks WHERE collectionId = :collectionId AND trackId = :trackId")
    suspend fun removeTrackRef(collectionId: String, trackId: String)

    @Query("DELETE FROM collection_tracks WHERE trackId = :trackId")
    suspend fun removeTrackFromAllCollections(trackId: String)

    @Query("SELECT * FROM collection_tracks WHERE collectionId = :collectionId ORDER BY position ASC")
    suspend fun getTrackRefs(collectionId: String): List<CollectionTrackCrossRef>

    @Update
    suspend fun updateTrackRefs(refs: List<CollectionTrackCrossRef>)

    @Transaction
    suspend fun reorderTrack(collectionId: String, fromIndex: Int, toIndex: Int) {
        val refs = getTrackRefs(collectionId).toMutableList()
        if (fromIndex !in refs.indices || toIndex !in refs.indices || fromIndex == toIndex) return
        val item = refs.removeAt(fromIndex)
        refs.add(toIndex, item)
        val reindexed = refs.mapIndexed { idx, ref -> ref.copy(position = idx) }
        updateTrackRefs(reindexed)
    }
}

@Dao
interface RecentSearchDao {
    @Query("SELECT query FROM recent_searches ORDER BY searchedAtMs DESC LIMIT 12")
    fun observeRecent(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: RecentSearchEntity)

    @Query("DELETE FROM recent_searches WHERE query = :query")
    suspend fun delete(query: String)
}

@Dao
interface TrackAnalysisDao {
    @Query("SELECT * FROM track_analysis")
    fun observeAll(): Flow<List<TrackAnalysisEntity>>

    @Query("SELECT * FROM track_analysis WHERE trackId = :trackId")
    fun observeForTrack(trackId: String): Flow<TrackAnalysisEntity?>

    @Query(
        "SELECT t.* FROM tracks t " +
            "LEFT JOIN track_analysis a ON t.id = a.trackId " +
            "WHERE t.isExcluded = 0 AND (t.manualMood = :mood OR (t.manualMood IS NULL AND a.status = 'ANALYSED' AND a.primaryMood = :mood)) " +
            "ORDER BY CASE WHEN t.manualMood = :mood THEN 1.0 ELSE COALESCE(a.confidence, 0.5) END DESC, t.title COLLATE NOCASE ASC"
    )
    fun observeTracksByMood(mood: String): Flow<List<TrackEntity>>

    @Query(
        "SELECT t.* FROM tracks t " +
            "LEFT JOIN track_analysis a ON t.id = a.trackId " +
            "WHERE t.isExcluded = 0 AND (a.trackId IS NULL OR (a.status = 'PENDING') OR (a.status = 'ANALYSED' AND (a.modelVersion != :modelVersion OR (t.dateModifiedSec * 1000) > a.analysedAtMs)))"
    )
    suspend fun getTracksPendingAnalysis(modelVersion: String): List<TrackEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: TrackAnalysisEntity)

    @Query("DELETE FROM track_analysis")
    suspend fun clearAll()

    @Query("SELECT * FROM track_analysis")
    suspend fun getAllSnapshot(): List<TrackAnalysisEntity>
}

@Dao
interface PreferenceDao {
    @Query("SELECT * FROM track_preferences")
    fun observeAll(): Flow<List<TrackPreferenceEntity>>

    @Query("SELECT * FROM track_preferences")
    suspend fun getAllSnapshot(): List<TrackPreferenceEntity>

    @Query("SELECT * FROM track_preferences WHERE trackId = :trackId")
    suspend fun getByTrackId(trackId: String): TrackPreferenceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(pref: TrackPreferenceEntity)
}
