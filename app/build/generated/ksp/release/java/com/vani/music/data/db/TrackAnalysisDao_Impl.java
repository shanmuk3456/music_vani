package com.vani.music.data.db;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Float;
import java.lang.Integer;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class TrackAnalysisDao_Impl implements TrackAnalysisDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<TrackAnalysisEntity> __insertionAdapterOfTrackAnalysisEntity;

  private final SharedSQLiteStatement __preparedStmtOfClearAll;

  public TrackAnalysisDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTrackAnalysisEntity = new EntityInsertionAdapter<TrackAnalysisEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `track_analysis` (`trackId`,`status`,`primaryMood`,`confidence`,`energy`,`spectralCentroidHz`,`estimatedBpm`,`topStylesEncoded`,`topMoodTagsEncoded`,`embeddingBytes`,`modelVersion`,`analysedAtMs`,`errorMessage`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TrackAnalysisEntity entity) {
        statement.bindString(1, entity.getTrackId());
        statement.bindString(2, entity.getStatus());
        if (entity.getPrimaryMood() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getPrimaryMood());
        }
        if (entity.getConfidence() == null) {
          statement.bindNull(4);
        } else {
          statement.bindDouble(4, entity.getConfidence());
        }
        if (entity.getEnergy() == null) {
          statement.bindNull(5);
        } else {
          statement.bindDouble(5, entity.getEnergy());
        }
        if (entity.getSpectralCentroidHz() == null) {
          statement.bindNull(6);
        } else {
          statement.bindDouble(6, entity.getSpectralCentroidHz());
        }
        if (entity.getEstimatedBpm() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getEstimatedBpm());
        }
        if (entity.getTopStylesEncoded() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getTopStylesEncoded());
        }
        if (entity.getTopMoodTagsEncoded() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getTopMoodTagsEncoded());
        }
        if (entity.getEmbeddingBytes() == null) {
          statement.bindNull(10);
        } else {
          statement.bindBlob(10, entity.getEmbeddingBytes());
        }
        statement.bindString(11, entity.getModelVersion());
        statement.bindLong(12, entity.getAnalysedAtMs());
        if (entity.getErrorMessage() == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.getErrorMessage());
        }
      }
    };
    this.__preparedStmtOfClearAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM track_analysis";
        return _query;
      }
    };
  }

  @Override
  public Object upsert(final TrackAnalysisEntity entity,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfTrackAnalysisEntity.insert(entity);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object clearAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearAll.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<TrackAnalysisEntity>> observeAll() {
    final String _sql = "SELECT * FROM track_analysis";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"track_analysis"}, new Callable<List<TrackAnalysisEntity>>() {
      @Override
      @NonNull
      public List<TrackAnalysisEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTrackId = CursorUtil.getColumnIndexOrThrow(_cursor, "trackId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfPrimaryMood = CursorUtil.getColumnIndexOrThrow(_cursor, "primaryMood");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfEnergy = CursorUtil.getColumnIndexOrThrow(_cursor, "energy");
          final int _cursorIndexOfSpectralCentroidHz = CursorUtil.getColumnIndexOrThrow(_cursor, "spectralCentroidHz");
          final int _cursorIndexOfEstimatedBpm = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedBpm");
          final int _cursorIndexOfTopStylesEncoded = CursorUtil.getColumnIndexOrThrow(_cursor, "topStylesEncoded");
          final int _cursorIndexOfTopMoodTagsEncoded = CursorUtil.getColumnIndexOrThrow(_cursor, "topMoodTagsEncoded");
          final int _cursorIndexOfEmbeddingBytes = CursorUtil.getColumnIndexOrThrow(_cursor, "embeddingBytes");
          final int _cursorIndexOfModelVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "modelVersion");
          final int _cursorIndexOfAnalysedAtMs = CursorUtil.getColumnIndexOrThrow(_cursor, "analysedAtMs");
          final int _cursorIndexOfErrorMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "errorMessage");
          final List<TrackAnalysisEntity> _result = new ArrayList<TrackAnalysisEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TrackAnalysisEntity _item;
            final String _tmpTrackId;
            _tmpTrackId = _cursor.getString(_cursorIndexOfTrackId);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpPrimaryMood;
            if (_cursor.isNull(_cursorIndexOfPrimaryMood)) {
              _tmpPrimaryMood = null;
            } else {
              _tmpPrimaryMood = _cursor.getString(_cursorIndexOfPrimaryMood);
            }
            final Float _tmpConfidence;
            if (_cursor.isNull(_cursorIndexOfConfidence)) {
              _tmpConfidence = null;
            } else {
              _tmpConfidence = _cursor.getFloat(_cursorIndexOfConfidence);
            }
            final Float _tmpEnergy;
            if (_cursor.isNull(_cursorIndexOfEnergy)) {
              _tmpEnergy = null;
            } else {
              _tmpEnergy = _cursor.getFloat(_cursorIndexOfEnergy);
            }
            final Float _tmpSpectralCentroidHz;
            if (_cursor.isNull(_cursorIndexOfSpectralCentroidHz)) {
              _tmpSpectralCentroidHz = null;
            } else {
              _tmpSpectralCentroidHz = _cursor.getFloat(_cursorIndexOfSpectralCentroidHz);
            }
            final Integer _tmpEstimatedBpm;
            if (_cursor.isNull(_cursorIndexOfEstimatedBpm)) {
              _tmpEstimatedBpm = null;
            } else {
              _tmpEstimatedBpm = _cursor.getInt(_cursorIndexOfEstimatedBpm);
            }
            final String _tmpTopStylesEncoded;
            if (_cursor.isNull(_cursorIndexOfTopStylesEncoded)) {
              _tmpTopStylesEncoded = null;
            } else {
              _tmpTopStylesEncoded = _cursor.getString(_cursorIndexOfTopStylesEncoded);
            }
            final String _tmpTopMoodTagsEncoded;
            if (_cursor.isNull(_cursorIndexOfTopMoodTagsEncoded)) {
              _tmpTopMoodTagsEncoded = null;
            } else {
              _tmpTopMoodTagsEncoded = _cursor.getString(_cursorIndexOfTopMoodTagsEncoded);
            }
            final byte[] _tmpEmbeddingBytes;
            if (_cursor.isNull(_cursorIndexOfEmbeddingBytes)) {
              _tmpEmbeddingBytes = null;
            } else {
              _tmpEmbeddingBytes = _cursor.getBlob(_cursorIndexOfEmbeddingBytes);
            }
            final String _tmpModelVersion;
            _tmpModelVersion = _cursor.getString(_cursorIndexOfModelVersion);
            final long _tmpAnalysedAtMs;
            _tmpAnalysedAtMs = _cursor.getLong(_cursorIndexOfAnalysedAtMs);
            final String _tmpErrorMessage;
            if (_cursor.isNull(_cursorIndexOfErrorMessage)) {
              _tmpErrorMessage = null;
            } else {
              _tmpErrorMessage = _cursor.getString(_cursorIndexOfErrorMessage);
            }
            _item = new TrackAnalysisEntity(_tmpTrackId,_tmpStatus,_tmpPrimaryMood,_tmpConfidence,_tmpEnergy,_tmpSpectralCentroidHz,_tmpEstimatedBpm,_tmpTopStylesEncoded,_tmpTopMoodTagsEncoded,_tmpEmbeddingBytes,_tmpModelVersion,_tmpAnalysedAtMs,_tmpErrorMessage);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<TrackAnalysisEntity> observeForTrack(final String trackId) {
    final String _sql = "SELECT * FROM track_analysis WHERE trackId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, trackId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"track_analysis"}, new Callable<TrackAnalysisEntity>() {
      @Override
      @Nullable
      public TrackAnalysisEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTrackId = CursorUtil.getColumnIndexOrThrow(_cursor, "trackId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfPrimaryMood = CursorUtil.getColumnIndexOrThrow(_cursor, "primaryMood");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfEnergy = CursorUtil.getColumnIndexOrThrow(_cursor, "energy");
          final int _cursorIndexOfSpectralCentroidHz = CursorUtil.getColumnIndexOrThrow(_cursor, "spectralCentroidHz");
          final int _cursorIndexOfEstimatedBpm = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedBpm");
          final int _cursorIndexOfTopStylesEncoded = CursorUtil.getColumnIndexOrThrow(_cursor, "topStylesEncoded");
          final int _cursorIndexOfTopMoodTagsEncoded = CursorUtil.getColumnIndexOrThrow(_cursor, "topMoodTagsEncoded");
          final int _cursorIndexOfEmbeddingBytes = CursorUtil.getColumnIndexOrThrow(_cursor, "embeddingBytes");
          final int _cursorIndexOfModelVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "modelVersion");
          final int _cursorIndexOfAnalysedAtMs = CursorUtil.getColumnIndexOrThrow(_cursor, "analysedAtMs");
          final int _cursorIndexOfErrorMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "errorMessage");
          final TrackAnalysisEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpTrackId;
            _tmpTrackId = _cursor.getString(_cursorIndexOfTrackId);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpPrimaryMood;
            if (_cursor.isNull(_cursorIndexOfPrimaryMood)) {
              _tmpPrimaryMood = null;
            } else {
              _tmpPrimaryMood = _cursor.getString(_cursorIndexOfPrimaryMood);
            }
            final Float _tmpConfidence;
            if (_cursor.isNull(_cursorIndexOfConfidence)) {
              _tmpConfidence = null;
            } else {
              _tmpConfidence = _cursor.getFloat(_cursorIndexOfConfidence);
            }
            final Float _tmpEnergy;
            if (_cursor.isNull(_cursorIndexOfEnergy)) {
              _tmpEnergy = null;
            } else {
              _tmpEnergy = _cursor.getFloat(_cursorIndexOfEnergy);
            }
            final Float _tmpSpectralCentroidHz;
            if (_cursor.isNull(_cursorIndexOfSpectralCentroidHz)) {
              _tmpSpectralCentroidHz = null;
            } else {
              _tmpSpectralCentroidHz = _cursor.getFloat(_cursorIndexOfSpectralCentroidHz);
            }
            final Integer _tmpEstimatedBpm;
            if (_cursor.isNull(_cursorIndexOfEstimatedBpm)) {
              _tmpEstimatedBpm = null;
            } else {
              _tmpEstimatedBpm = _cursor.getInt(_cursorIndexOfEstimatedBpm);
            }
            final String _tmpTopStylesEncoded;
            if (_cursor.isNull(_cursorIndexOfTopStylesEncoded)) {
              _tmpTopStylesEncoded = null;
            } else {
              _tmpTopStylesEncoded = _cursor.getString(_cursorIndexOfTopStylesEncoded);
            }
            final String _tmpTopMoodTagsEncoded;
            if (_cursor.isNull(_cursorIndexOfTopMoodTagsEncoded)) {
              _tmpTopMoodTagsEncoded = null;
            } else {
              _tmpTopMoodTagsEncoded = _cursor.getString(_cursorIndexOfTopMoodTagsEncoded);
            }
            final byte[] _tmpEmbeddingBytes;
            if (_cursor.isNull(_cursorIndexOfEmbeddingBytes)) {
              _tmpEmbeddingBytes = null;
            } else {
              _tmpEmbeddingBytes = _cursor.getBlob(_cursorIndexOfEmbeddingBytes);
            }
            final String _tmpModelVersion;
            _tmpModelVersion = _cursor.getString(_cursorIndexOfModelVersion);
            final long _tmpAnalysedAtMs;
            _tmpAnalysedAtMs = _cursor.getLong(_cursorIndexOfAnalysedAtMs);
            final String _tmpErrorMessage;
            if (_cursor.isNull(_cursorIndexOfErrorMessage)) {
              _tmpErrorMessage = null;
            } else {
              _tmpErrorMessage = _cursor.getString(_cursorIndexOfErrorMessage);
            }
            _result = new TrackAnalysisEntity(_tmpTrackId,_tmpStatus,_tmpPrimaryMood,_tmpConfidence,_tmpEnergy,_tmpSpectralCentroidHz,_tmpEstimatedBpm,_tmpTopStylesEncoded,_tmpTopMoodTagsEncoded,_tmpEmbeddingBytes,_tmpModelVersion,_tmpAnalysedAtMs,_tmpErrorMessage);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<TrackEntity>> observeTracksByMood(final String mood) {
    final String _sql = "SELECT t.* FROM tracks t LEFT JOIN track_analysis a ON t.id = a.trackId WHERE t.isExcluded = 0 AND (t.manualMood = ? OR (t.manualMood IS NULL AND a.status = 'ANALYSED' AND a.primaryMood = ?)) ORDER BY CASE WHEN t.manualMood = ? THEN 1.0 ELSE COALESCE(a.confidence, 0.5) END DESC, t.title COLLATE NOCASE ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    _statement.bindString(_argIndex, mood);
    _argIndex = 2;
    _statement.bindString(_argIndex, mood);
    _argIndex = 3;
    _statement.bindString(_argIndex, mood);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tracks",
        "track_analysis"}, new Callable<List<TrackEntity>>() {
      @Override
      @NonNull
      public List<TrackEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "artist");
          final int _cursorIndexOfAlbum = CursorUtil.getColumnIndexOrThrow(_cursor, "album");
          final int _cursorIndexOfAlbumId = CursorUtil.getColumnIndexOrThrow(_cursor, "albumId");
          final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMs");
          final int _cursorIndexOfContentUri = CursorUtil.getColumnIndexOrThrow(_cursor, "contentUri");
          final int _cursorIndexOfArtworkUri = CursorUtil.getColumnIndexOrThrow(_cursor, "artworkUri");
          final int _cursorIndexOfFormatBadge = CursorUtil.getColumnIndexOrThrow(_cursor, "formatBadge");
          final int _cursorIndexOfDateAddedSec = CursorUtil.getColumnIndexOrThrow(_cursor, "dateAddedSec");
          final int _cursorIndexOfDateModifiedSec = CursorUtil.getColumnIndexOrThrow(_cursor, "dateModifiedSec");
          final int _cursorIndexOfSizeBytes = CursorUtil.getColumnIndexOrThrow(_cursor, "sizeBytes");
          final int _cursorIndexOfIsFavourite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavourite");
          final int _cursorIndexOfLastPlayedAtMs = CursorUtil.getColumnIndexOrThrow(_cursor, "lastPlayedAtMs");
          final int _cursorIndexOfIsExcluded = CursorUtil.getColumnIndexOrThrow(_cursor, "isExcluded");
          final int _cursorIndexOfManualMood = CursorUtil.getColumnIndexOrThrow(_cursor, "manualMood");
          final List<TrackEntity> _result = new ArrayList<TrackEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TrackEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpArtist;
            _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
            final String _tmpAlbum;
            _tmpAlbum = _cursor.getString(_cursorIndexOfAlbum);
            final long _tmpAlbumId;
            _tmpAlbumId = _cursor.getLong(_cursorIndexOfAlbumId);
            final long _tmpDurationMs;
            _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
            final String _tmpContentUri;
            _tmpContentUri = _cursor.getString(_cursorIndexOfContentUri);
            final String _tmpArtworkUri;
            if (_cursor.isNull(_cursorIndexOfArtworkUri)) {
              _tmpArtworkUri = null;
            } else {
              _tmpArtworkUri = _cursor.getString(_cursorIndexOfArtworkUri);
            }
            final String _tmpFormatBadge;
            _tmpFormatBadge = _cursor.getString(_cursorIndexOfFormatBadge);
            final long _tmpDateAddedSec;
            _tmpDateAddedSec = _cursor.getLong(_cursorIndexOfDateAddedSec);
            final long _tmpDateModifiedSec;
            _tmpDateModifiedSec = _cursor.getLong(_cursorIndexOfDateModifiedSec);
            final long _tmpSizeBytes;
            _tmpSizeBytes = _cursor.getLong(_cursorIndexOfSizeBytes);
            final boolean _tmpIsFavourite;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFavourite);
            _tmpIsFavourite = _tmp != 0;
            final long _tmpLastPlayedAtMs;
            _tmpLastPlayedAtMs = _cursor.getLong(_cursorIndexOfLastPlayedAtMs);
            final boolean _tmpIsExcluded;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsExcluded);
            _tmpIsExcluded = _tmp_1 != 0;
            final String _tmpManualMood;
            if (_cursor.isNull(_cursorIndexOfManualMood)) {
              _tmpManualMood = null;
            } else {
              _tmpManualMood = _cursor.getString(_cursorIndexOfManualMood);
            }
            _item = new TrackEntity(_tmpId,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpAlbumId,_tmpDurationMs,_tmpContentUri,_tmpArtworkUri,_tmpFormatBadge,_tmpDateAddedSec,_tmpDateModifiedSec,_tmpSizeBytes,_tmpIsFavourite,_tmpLastPlayedAtMs,_tmpIsExcluded,_tmpManualMood);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getTracksPendingAnalysis(final String modelVersion,
      final Continuation<? super List<TrackEntity>> $completion) {
    final String _sql = "SELECT t.* FROM tracks t LEFT JOIN track_analysis a ON t.id = a.trackId WHERE t.isExcluded = 0 AND (a.trackId IS NULL OR (a.status = 'PENDING') OR (a.status = 'ANALYSED' AND (a.modelVersion != ? OR (t.dateModifiedSec * 1000) > a.analysedAtMs)))";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, modelVersion);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<TrackEntity>>() {
      @Override
      @NonNull
      public List<TrackEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "artist");
          final int _cursorIndexOfAlbum = CursorUtil.getColumnIndexOrThrow(_cursor, "album");
          final int _cursorIndexOfAlbumId = CursorUtil.getColumnIndexOrThrow(_cursor, "albumId");
          final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMs");
          final int _cursorIndexOfContentUri = CursorUtil.getColumnIndexOrThrow(_cursor, "contentUri");
          final int _cursorIndexOfArtworkUri = CursorUtil.getColumnIndexOrThrow(_cursor, "artworkUri");
          final int _cursorIndexOfFormatBadge = CursorUtil.getColumnIndexOrThrow(_cursor, "formatBadge");
          final int _cursorIndexOfDateAddedSec = CursorUtil.getColumnIndexOrThrow(_cursor, "dateAddedSec");
          final int _cursorIndexOfDateModifiedSec = CursorUtil.getColumnIndexOrThrow(_cursor, "dateModifiedSec");
          final int _cursorIndexOfSizeBytes = CursorUtil.getColumnIndexOrThrow(_cursor, "sizeBytes");
          final int _cursorIndexOfIsFavourite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavourite");
          final int _cursorIndexOfLastPlayedAtMs = CursorUtil.getColumnIndexOrThrow(_cursor, "lastPlayedAtMs");
          final int _cursorIndexOfIsExcluded = CursorUtil.getColumnIndexOrThrow(_cursor, "isExcluded");
          final int _cursorIndexOfManualMood = CursorUtil.getColumnIndexOrThrow(_cursor, "manualMood");
          final List<TrackEntity> _result = new ArrayList<TrackEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TrackEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpArtist;
            _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
            final String _tmpAlbum;
            _tmpAlbum = _cursor.getString(_cursorIndexOfAlbum);
            final long _tmpAlbumId;
            _tmpAlbumId = _cursor.getLong(_cursorIndexOfAlbumId);
            final long _tmpDurationMs;
            _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
            final String _tmpContentUri;
            _tmpContentUri = _cursor.getString(_cursorIndexOfContentUri);
            final String _tmpArtworkUri;
            if (_cursor.isNull(_cursorIndexOfArtworkUri)) {
              _tmpArtworkUri = null;
            } else {
              _tmpArtworkUri = _cursor.getString(_cursorIndexOfArtworkUri);
            }
            final String _tmpFormatBadge;
            _tmpFormatBadge = _cursor.getString(_cursorIndexOfFormatBadge);
            final long _tmpDateAddedSec;
            _tmpDateAddedSec = _cursor.getLong(_cursorIndexOfDateAddedSec);
            final long _tmpDateModifiedSec;
            _tmpDateModifiedSec = _cursor.getLong(_cursorIndexOfDateModifiedSec);
            final long _tmpSizeBytes;
            _tmpSizeBytes = _cursor.getLong(_cursorIndexOfSizeBytes);
            final boolean _tmpIsFavourite;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFavourite);
            _tmpIsFavourite = _tmp != 0;
            final long _tmpLastPlayedAtMs;
            _tmpLastPlayedAtMs = _cursor.getLong(_cursorIndexOfLastPlayedAtMs);
            final boolean _tmpIsExcluded;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsExcluded);
            _tmpIsExcluded = _tmp_1 != 0;
            final String _tmpManualMood;
            if (_cursor.isNull(_cursorIndexOfManualMood)) {
              _tmpManualMood = null;
            } else {
              _tmpManualMood = _cursor.getString(_cursorIndexOfManualMood);
            }
            _item = new TrackEntity(_tmpId,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpAlbumId,_tmpDurationMs,_tmpContentUri,_tmpArtworkUri,_tmpFormatBadge,_tmpDateAddedSec,_tmpDateModifiedSec,_tmpSizeBytes,_tmpIsFavourite,_tmpLastPlayedAtMs,_tmpIsExcluded,_tmpManualMood);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getAllSnapshot(final Continuation<? super List<TrackAnalysisEntity>> $completion) {
    final String _sql = "SELECT * FROM track_analysis";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<TrackAnalysisEntity>>() {
      @Override
      @NonNull
      public List<TrackAnalysisEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTrackId = CursorUtil.getColumnIndexOrThrow(_cursor, "trackId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfPrimaryMood = CursorUtil.getColumnIndexOrThrow(_cursor, "primaryMood");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfEnergy = CursorUtil.getColumnIndexOrThrow(_cursor, "energy");
          final int _cursorIndexOfSpectralCentroidHz = CursorUtil.getColumnIndexOrThrow(_cursor, "spectralCentroidHz");
          final int _cursorIndexOfEstimatedBpm = CursorUtil.getColumnIndexOrThrow(_cursor, "estimatedBpm");
          final int _cursorIndexOfTopStylesEncoded = CursorUtil.getColumnIndexOrThrow(_cursor, "topStylesEncoded");
          final int _cursorIndexOfTopMoodTagsEncoded = CursorUtil.getColumnIndexOrThrow(_cursor, "topMoodTagsEncoded");
          final int _cursorIndexOfEmbeddingBytes = CursorUtil.getColumnIndexOrThrow(_cursor, "embeddingBytes");
          final int _cursorIndexOfModelVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "modelVersion");
          final int _cursorIndexOfAnalysedAtMs = CursorUtil.getColumnIndexOrThrow(_cursor, "analysedAtMs");
          final int _cursorIndexOfErrorMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "errorMessage");
          final List<TrackAnalysisEntity> _result = new ArrayList<TrackAnalysisEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TrackAnalysisEntity _item;
            final String _tmpTrackId;
            _tmpTrackId = _cursor.getString(_cursorIndexOfTrackId);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpPrimaryMood;
            if (_cursor.isNull(_cursorIndexOfPrimaryMood)) {
              _tmpPrimaryMood = null;
            } else {
              _tmpPrimaryMood = _cursor.getString(_cursorIndexOfPrimaryMood);
            }
            final Float _tmpConfidence;
            if (_cursor.isNull(_cursorIndexOfConfidence)) {
              _tmpConfidence = null;
            } else {
              _tmpConfidence = _cursor.getFloat(_cursorIndexOfConfidence);
            }
            final Float _tmpEnergy;
            if (_cursor.isNull(_cursorIndexOfEnergy)) {
              _tmpEnergy = null;
            } else {
              _tmpEnergy = _cursor.getFloat(_cursorIndexOfEnergy);
            }
            final Float _tmpSpectralCentroidHz;
            if (_cursor.isNull(_cursorIndexOfSpectralCentroidHz)) {
              _tmpSpectralCentroidHz = null;
            } else {
              _tmpSpectralCentroidHz = _cursor.getFloat(_cursorIndexOfSpectralCentroidHz);
            }
            final Integer _tmpEstimatedBpm;
            if (_cursor.isNull(_cursorIndexOfEstimatedBpm)) {
              _tmpEstimatedBpm = null;
            } else {
              _tmpEstimatedBpm = _cursor.getInt(_cursorIndexOfEstimatedBpm);
            }
            final String _tmpTopStylesEncoded;
            if (_cursor.isNull(_cursorIndexOfTopStylesEncoded)) {
              _tmpTopStylesEncoded = null;
            } else {
              _tmpTopStylesEncoded = _cursor.getString(_cursorIndexOfTopStylesEncoded);
            }
            final String _tmpTopMoodTagsEncoded;
            if (_cursor.isNull(_cursorIndexOfTopMoodTagsEncoded)) {
              _tmpTopMoodTagsEncoded = null;
            } else {
              _tmpTopMoodTagsEncoded = _cursor.getString(_cursorIndexOfTopMoodTagsEncoded);
            }
            final byte[] _tmpEmbeddingBytes;
            if (_cursor.isNull(_cursorIndexOfEmbeddingBytes)) {
              _tmpEmbeddingBytes = null;
            } else {
              _tmpEmbeddingBytes = _cursor.getBlob(_cursorIndexOfEmbeddingBytes);
            }
            final String _tmpModelVersion;
            _tmpModelVersion = _cursor.getString(_cursorIndexOfModelVersion);
            final long _tmpAnalysedAtMs;
            _tmpAnalysedAtMs = _cursor.getLong(_cursorIndexOfAnalysedAtMs);
            final String _tmpErrorMessage;
            if (_cursor.isNull(_cursorIndexOfErrorMessage)) {
              _tmpErrorMessage = null;
            } else {
              _tmpErrorMessage = _cursor.getString(_cursorIndexOfErrorMessage);
            }
            _item = new TrackAnalysisEntity(_tmpTrackId,_tmpStatus,_tmpPrimaryMood,_tmpConfidence,_tmpEnergy,_tmpSpectralCentroidHz,_tmpEstimatedBpm,_tmpTopStylesEncoded,_tmpTopMoodTagsEncoded,_tmpEmbeddingBytes,_tmpModelVersion,_tmpAnalysedAtMs,_tmpErrorMessage);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
