package com.vani.music.data.db;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomDatabaseKt;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Boolean;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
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
public final class TrackDao_Impl implements TrackDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<TrackEntity> __insertionAdapterOfTrackEntity;

  private final SharedSQLiteStatement __preparedStmtOfSetExcluded;

  private final SharedSQLiteStatement __preparedStmtOfSetManualMood;

  private final SharedSQLiteStatement __preparedStmtOfToggleFavourite;

  private final SharedSQLiteStatement __preparedStmtOfMarkPlayed;

  public TrackDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTrackEntity = new EntityInsertionAdapter<TrackEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `tracks` (`id`,`title`,`artist`,`album`,`albumId`,`durationMs`,`contentUri`,`artworkUri`,`formatBadge`,`dateAddedSec`,`dateModifiedSec`,`sizeBytes`,`isFavourite`,`lastPlayedAtMs`,`isExcluded`,`manualMood`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TrackEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getArtist());
        statement.bindString(4, entity.getAlbum());
        statement.bindLong(5, entity.getAlbumId());
        statement.bindLong(6, entity.getDurationMs());
        statement.bindString(7, entity.getContentUri());
        if (entity.getArtworkUri() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getArtworkUri());
        }
        statement.bindString(9, entity.getFormatBadge());
        statement.bindLong(10, entity.getDateAddedSec());
        statement.bindLong(11, entity.getDateModifiedSec());
        statement.bindLong(12, entity.getSizeBytes());
        final int _tmp = entity.isFavourite() ? 1 : 0;
        statement.bindLong(13, _tmp);
        statement.bindLong(14, entity.getLastPlayedAtMs());
        final int _tmp_1 = entity.isExcluded() ? 1 : 0;
        statement.bindLong(15, _tmp_1);
        if (entity.getManualMood() == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, entity.getManualMood());
        }
      }
    };
    this.__preparedStmtOfSetExcluded = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE tracks SET isExcluded = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfSetManualMood = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE tracks SET manualMood = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfToggleFavourite = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE tracks SET isFavourite = NOT isFavourite WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfMarkPlayed = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE tracks SET lastPlayedAtMs = ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object upsertAll(final List<TrackEntity> tracks,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfTrackEntity.insert(tracks);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object syncScannedTracks(final List<TrackEntity> scanned,
      final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> TrackDao.DefaultImpls.syncScannedTracks(TrackDao_Impl.this, scanned, __cont), $completion);
  }

  @Override
  public Object setExcluded(final String trackId, final boolean excluded,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetExcluded.acquire();
        int _argIndex = 1;
        final int _tmp = excluded ? 1 : 0;
        _stmt.bindLong(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindString(_argIndex, trackId);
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
          __preparedStmtOfSetExcluded.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object setManualMood(final String trackId, final String mood,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetManualMood.acquire();
        int _argIndex = 1;
        if (mood == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, mood);
        }
        _argIndex = 2;
        _stmt.bindString(_argIndex, trackId);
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
          __preparedStmtOfSetManualMood.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object toggleFavourite(final String trackId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfToggleFavourite.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, trackId);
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
          __preparedStmtOfToggleFavourite.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object markPlayed(final String trackId, final long timestampMs,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfMarkPlayed.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, timestampMs);
        _argIndex = 2;
        _stmt.bindString(_argIndex, trackId);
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
          __preparedStmtOfMarkPlayed.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<TrackEntity>> observeAll() {
    final String _sql = "SELECT * FROM tracks WHERE isExcluded = 0 ORDER BY title COLLATE NOCASE ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tracks"}, new Callable<List<TrackEntity>>() {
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
  public Flow<List<TrackEntity>> observeExcluded() {
    final String _sql = "SELECT * FROM tracks WHERE isExcluded = 1 ORDER BY title COLLATE NOCASE ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tracks"}, new Callable<List<TrackEntity>>() {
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
  public Flow<List<TrackEntity>> observeRecentlyAdded(final int limit) {
    final String _sql = "SELECT * FROM tracks WHERE isExcluded = 0 ORDER BY dateAddedSec DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tracks"}, new Callable<List<TrackEntity>>() {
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
  public Flow<List<TrackEntity>> observeRecentlyPlayed(final int limit) {
    final String _sql = "SELECT * FROM tracks WHERE isExcluded = 0 AND lastPlayedAtMs > 0 ORDER BY lastPlayedAtMs DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tracks"}, new Callable<List<TrackEntity>>() {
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
  public Flow<List<TrackEntity>> observeFavourites() {
    final String _sql = "SELECT * FROM tracks WHERE isExcluded = 0 AND isFavourite = 1 ORDER BY title COLLATE NOCASE ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tracks"}, new Callable<List<TrackEntity>>() {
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
  public Flow<List<ArtistRow>> observeArtists() {
    final String _sql = "SELECT artist AS name, COUNT(*) AS trackCount, COUNT(DISTINCT album) AS albumCount FROM tracks WHERE isExcluded = 0 GROUP BY artist ORDER BY artist COLLATE NOCASE ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tracks"}, new Callable<List<ArtistRow>>() {
      @Override
      @NonNull
      public List<ArtistRow> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfName = 0;
          final int _cursorIndexOfTrackCount = 1;
          final int _cursorIndexOfAlbumCount = 2;
          final List<ArtistRow> _result = new ArrayList<ArtistRow>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ArtistRow _item;
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final int _tmpTrackCount;
            _tmpTrackCount = _cursor.getInt(_cursorIndexOfTrackCount);
            final int _tmpAlbumCount;
            _tmpAlbumCount = _cursor.getInt(_cursorIndexOfAlbumCount);
            _item = new ArtistRow(_tmpName,_tmpTrackCount,_tmpAlbumCount);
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
  public Flow<List<AlbumRow>> observeAlbums() {
    final String _sql = "SELECT album AS title, artist, COUNT(*) AS trackCount, MAX(artworkUri) AS artworkUri FROM tracks WHERE isExcluded = 0 GROUP BY album, artist ORDER BY album COLLATE NOCASE ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tracks"}, new Callable<List<AlbumRow>>() {
      @Override
      @NonNull
      public List<AlbumRow> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTitle = 0;
          final int _cursorIndexOfArtist = 1;
          final int _cursorIndexOfTrackCount = 2;
          final int _cursorIndexOfArtworkUri = 3;
          final List<AlbumRow> _result = new ArrayList<AlbumRow>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AlbumRow _item;
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpArtist;
            _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
            final int _tmpTrackCount;
            _tmpTrackCount = _cursor.getInt(_cursorIndexOfTrackCount);
            final String _tmpArtworkUri;
            if (_cursor.isNull(_cursorIndexOfArtworkUri)) {
              _tmpArtworkUri = null;
            } else {
              _tmpArtworkUri = _cursor.getString(_cursorIndexOfArtworkUri);
            }
            _item = new AlbumRow(_tmpTitle,_tmpArtist,_tmpTrackCount,_tmpArtworkUri);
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
  public Object search(final String query,
      final Continuation<? super List<TrackEntity>> $completion) {
    final String _sql = "SELECT * FROM tracks WHERE isExcluded = 0 AND (title LIKE '%' || ? || '%' OR artist LIKE '%' || ? || '%' OR album LIKE '%' || ? || '%') ORDER BY title COLLATE NOCASE ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    _statement.bindString(_argIndex, query);
    _argIndex = 2;
    _statement.bindString(_argIndex, query);
    _argIndex = 3;
    _statement.bindString(_argIndex, query);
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
  public Object getAllSyncMeta(final Continuation<? super List<TrackSyncMeta>> $completion) {
    final String _sql = "SELECT id, dateModifiedSec, isFavourite, lastPlayedAtMs, isExcluded, manualMood FROM tracks";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<TrackSyncMeta>>() {
      @Override
      @NonNull
      public List<TrackSyncMeta> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = 0;
          final int _cursorIndexOfDateModifiedSec = 1;
          final int _cursorIndexOfIsFavourite = 2;
          final int _cursorIndexOfLastPlayedAtMs = 3;
          final int _cursorIndexOfIsExcluded = 4;
          final int _cursorIndexOfManualMood = 5;
          final List<TrackSyncMeta> _result = new ArrayList<TrackSyncMeta>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TrackSyncMeta _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final long _tmpDateModifiedSec;
            _tmpDateModifiedSec = _cursor.getLong(_cursorIndexOfDateModifiedSec);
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
            _item = new TrackSyncMeta(_tmpId,_tmpDateModifiedSec,_tmpIsFavourite,_tmpLastPlayedAtMs,_tmpIsExcluded,_tmpManualMood);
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
  public Object isTrackExcluded(final String trackId,
      final Continuation<? super Boolean> $completion) {
    final String _sql = "SELECT isExcluded FROM tracks WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, trackId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Boolean>() {
      @Override
      @Nullable
      public Boolean call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Boolean _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp == null ? null : _tmp != 0;
          } else {
            _result = null;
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
  public Object deleteByIds(final List<String> ids, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
        _stringBuilder.append("DELETE FROM tracks WHERE id IN (");
        final int _inputSize = ids.size();
        StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
        _stringBuilder.append(")");
        final String _sql = _stringBuilder.toString();
        final SupportSQLiteStatement _stmt = __db.compileStatement(_sql);
        int _argIndex = 1;
        for (String _item : ids) {
          _stmt.bindString(_argIndex, _item);
          _argIndex++;
        }
        __db.beginTransaction();
        try {
          _stmt.executeUpdateDelete();
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
