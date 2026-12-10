package com.vani.music.data.db;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomDatabaseKt;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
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
public final class UserCollectionDao_Impl implements UserCollectionDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<UserCollectionEntity> __insertionAdapterOfUserCollectionEntity;

  private final EntityInsertionAdapter<CollectionTrackCrossRef> __insertionAdapterOfCollectionTrackCrossRef;

  private final EntityDeletionOrUpdateAdapter<CollectionTrackCrossRef> __updateAdapterOfCollectionTrackCrossRef;

  private final SharedSQLiteStatement __preparedStmtOfRenameCollection;

  private final SharedSQLiteStatement __preparedStmtOfDeleteCollection;

  private final SharedSQLiteStatement __preparedStmtOfRemoveTrackRef;

  private final SharedSQLiteStatement __preparedStmtOfRemoveTrackFromAllCollections;

  public UserCollectionDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfUserCollectionEntity = new EntityInsertionAdapter<UserCollectionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `user_collections` (`id`,`title`,`createdAtMs`,`updatedAtMs`) VALUES (?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final UserCollectionEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindLong(3, entity.getCreatedAtMs());
        statement.bindLong(4, entity.getUpdatedAtMs());
      }
    };
    this.__insertionAdapterOfCollectionTrackCrossRef = new EntityInsertionAdapter<CollectionTrackCrossRef>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `collection_tracks` (`collectionId`,`trackId`,`position`) VALUES (?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CollectionTrackCrossRef entity) {
        statement.bindString(1, entity.getCollectionId());
        statement.bindString(2, entity.getTrackId());
        statement.bindLong(3, entity.getPosition());
      }
    };
    this.__updateAdapterOfCollectionTrackCrossRef = new EntityDeletionOrUpdateAdapter<CollectionTrackCrossRef>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `collection_tracks` SET `collectionId` = ?,`trackId` = ?,`position` = ? WHERE `collectionId` = ? AND `trackId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CollectionTrackCrossRef entity) {
        statement.bindString(1, entity.getCollectionId());
        statement.bindString(2, entity.getTrackId());
        statement.bindLong(3, entity.getPosition());
        statement.bindString(4, entity.getCollectionId());
        statement.bindString(5, entity.getTrackId());
      }
    };
    this.__preparedStmtOfRenameCollection = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE user_collections SET title = ?, updatedAtMs = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteCollection = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM user_collections WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfRemoveTrackRef = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM collection_tracks WHERE collectionId = ? AND trackId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfRemoveTrackFromAllCollections = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM collection_tracks WHERE trackId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object upsertCollection(final UserCollectionEntity collection,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfUserCollectionEntity.insert(collection);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertTrackRef(final CollectionTrackCrossRef ref,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCollectionTrackCrossRef.insert(ref);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateTrackRefs(final List<CollectionTrackCrossRef> refs,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfCollectionTrackCrossRef.handleMultiple(refs);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object reorderTrack(final String collectionId, final int fromIndex, final int toIndex,
      final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> UserCollectionDao.DefaultImpls.reorderTrack(UserCollectionDao_Impl.this, collectionId, fromIndex, toIndex, __cont), $completion);
  }

  @Override
  public Object renameCollection(final String id, final String newTitle, final long updatedAtMs,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfRenameCollection.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, newTitle);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, updatedAtMs);
        _argIndex = 3;
        _stmt.bindString(_argIndex, id);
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
          __preparedStmtOfRenameCollection.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteCollection(final String id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteCollection.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, id);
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
          __preparedStmtOfDeleteCollection.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object removeTrackRef(final String collectionId, final String trackId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfRemoveTrackRef.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, collectionId);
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
          __preparedStmtOfRemoveTrackRef.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object removeTrackFromAllCollections(final String trackId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfRemoveTrackFromAllCollections.acquire();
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
          __preparedStmtOfRemoveTrackFromAllCollections.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<UserCollectionEntity>> observeAllCollections() {
    final String _sql = "SELECT * FROM user_collections ORDER BY updatedAtMs DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"user_collections"}, new Callable<List<UserCollectionEntity>>() {
      @Override
      @NonNull
      public List<UserCollectionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfCreatedAtMs = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAtMs");
          final int _cursorIndexOfUpdatedAtMs = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAtMs");
          final List<UserCollectionEntity> _result = new ArrayList<UserCollectionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final UserCollectionEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final long _tmpCreatedAtMs;
            _tmpCreatedAtMs = _cursor.getLong(_cursorIndexOfCreatedAtMs);
            final long _tmpUpdatedAtMs;
            _tmpUpdatedAtMs = _cursor.getLong(_cursorIndexOfUpdatedAtMs);
            _item = new UserCollectionEntity(_tmpId,_tmpTitle,_tmpCreatedAtMs,_tmpUpdatedAtMs);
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
  public Flow<UserCollectionEntity> observeCollection(final String id) {
    final String _sql = "SELECT * FROM user_collections WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"user_collections"}, new Callable<UserCollectionEntity>() {
      @Override
      @Nullable
      public UserCollectionEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfCreatedAtMs = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAtMs");
          final int _cursorIndexOfUpdatedAtMs = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAtMs");
          final UserCollectionEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final long _tmpCreatedAtMs;
            _tmpCreatedAtMs = _cursor.getLong(_cursorIndexOfCreatedAtMs);
            final long _tmpUpdatedAtMs;
            _tmpUpdatedAtMs = _cursor.getLong(_cursorIndexOfUpdatedAtMs);
            _result = new UserCollectionEntity(_tmpId,_tmpTitle,_tmpCreatedAtMs,_tmpUpdatedAtMs);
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
  public Object getCollection(final String id,
      final Continuation<? super UserCollectionEntity> $completion) {
    final String _sql = "SELECT * FROM user_collections WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<UserCollectionEntity>() {
      @Override
      @Nullable
      public UserCollectionEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfCreatedAtMs = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAtMs");
          final int _cursorIndexOfUpdatedAtMs = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAtMs");
          final UserCollectionEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final long _tmpCreatedAtMs;
            _tmpCreatedAtMs = _cursor.getLong(_cursorIndexOfCreatedAtMs);
            final long _tmpUpdatedAtMs;
            _tmpUpdatedAtMs = _cursor.getLong(_cursorIndexOfUpdatedAtMs);
            _result = new UserCollectionEntity(_tmpId,_tmpTitle,_tmpCreatedAtMs,_tmpUpdatedAtMs);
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
  public Flow<List<TrackEntity>> observeTracksForCollection(final String collectionId) {
    final String _sql = "SELECT t.* FROM tracks t INNER JOIN collection_tracks ct ON t.id = ct.trackId WHERE ct.collectionId = ? AND t.isExcluded = 0 ORDER BY ct.position ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, collectionId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"tracks",
        "collection_tracks"}, new Callable<List<TrackEntity>>() {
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
  public Object getTracksForCollection(final String collectionId,
      final Continuation<? super List<TrackEntity>> $completion) {
    final String _sql = "SELECT t.* FROM tracks t INNER JOIN collection_tracks ct ON t.id = ct.trackId WHERE ct.collectionId = ? AND t.isExcluded = 0 ORDER BY ct.position ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, collectionId);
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
  public Object getMaxPosition(final String collectionId,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COALESCE(MAX(position), -1) FROM collection_tracks WHERE collectionId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, collectionId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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
  public Object getTrackRefs(final String collectionId,
      final Continuation<? super List<CollectionTrackCrossRef>> $completion) {
    final String _sql = "SELECT * FROM collection_tracks WHERE collectionId = ? ORDER BY position ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, collectionId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<CollectionTrackCrossRef>>() {
      @Override
      @NonNull
      public List<CollectionTrackCrossRef> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfCollectionId = CursorUtil.getColumnIndexOrThrow(_cursor, "collectionId");
          final int _cursorIndexOfTrackId = CursorUtil.getColumnIndexOrThrow(_cursor, "trackId");
          final int _cursorIndexOfPosition = CursorUtil.getColumnIndexOrThrow(_cursor, "position");
          final List<CollectionTrackCrossRef> _result = new ArrayList<CollectionTrackCrossRef>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CollectionTrackCrossRef _item;
            final String _tmpCollectionId;
            _tmpCollectionId = _cursor.getString(_cursorIndexOfCollectionId);
            final String _tmpTrackId;
            _tmpTrackId = _cursor.getString(_cursorIndexOfTrackId);
            final int _tmpPosition;
            _tmpPosition = _cursor.getInt(_cursorIndexOfPosition);
            _item = new CollectionTrackCrossRef(_tmpCollectionId,_tmpTrackId,_tmpPosition);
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
