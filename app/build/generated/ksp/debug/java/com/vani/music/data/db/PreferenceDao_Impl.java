package com.vani.music.data.db;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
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
public final class PreferenceDao_Impl implements PreferenceDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<TrackPreferenceEntity> __insertionAdapterOfTrackPreferenceEntity;

  public PreferenceDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTrackPreferenceEntity = new EntityInsertionAdapter<TrackPreferenceEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `track_preferences` (`trackId`,`playCount`,`completionCount`,`skipCount`,`recommendationSelectCount`,`lastSkippedAtMs`,`lastPlayedAtMs`,`preferenceScore`) VALUES (?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TrackPreferenceEntity entity) {
        statement.bindString(1, entity.getTrackId());
        statement.bindLong(2, entity.getPlayCount());
        statement.bindLong(3, entity.getCompletionCount());
        statement.bindLong(4, entity.getSkipCount());
        statement.bindLong(5, entity.getRecommendationSelectCount());
        statement.bindLong(6, entity.getLastSkippedAtMs());
        statement.bindLong(7, entity.getLastPlayedAtMs());
        statement.bindDouble(8, entity.getPreferenceScore());
      }
    };
  }

  @Override
  public Object upsert(final TrackPreferenceEntity pref,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfTrackPreferenceEntity.insert(pref);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<TrackPreferenceEntity>> observeAll() {
    final String _sql = "SELECT * FROM track_preferences";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"track_preferences"}, new Callable<List<TrackPreferenceEntity>>() {
      @Override
      @NonNull
      public List<TrackPreferenceEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTrackId = CursorUtil.getColumnIndexOrThrow(_cursor, "trackId");
          final int _cursorIndexOfPlayCount = CursorUtil.getColumnIndexOrThrow(_cursor, "playCount");
          final int _cursorIndexOfCompletionCount = CursorUtil.getColumnIndexOrThrow(_cursor, "completionCount");
          final int _cursorIndexOfSkipCount = CursorUtil.getColumnIndexOrThrow(_cursor, "skipCount");
          final int _cursorIndexOfRecommendationSelectCount = CursorUtil.getColumnIndexOrThrow(_cursor, "recommendationSelectCount");
          final int _cursorIndexOfLastSkippedAtMs = CursorUtil.getColumnIndexOrThrow(_cursor, "lastSkippedAtMs");
          final int _cursorIndexOfLastPlayedAtMs = CursorUtil.getColumnIndexOrThrow(_cursor, "lastPlayedAtMs");
          final int _cursorIndexOfPreferenceScore = CursorUtil.getColumnIndexOrThrow(_cursor, "preferenceScore");
          final List<TrackPreferenceEntity> _result = new ArrayList<TrackPreferenceEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TrackPreferenceEntity _item;
            final String _tmpTrackId;
            _tmpTrackId = _cursor.getString(_cursorIndexOfTrackId);
            final int _tmpPlayCount;
            _tmpPlayCount = _cursor.getInt(_cursorIndexOfPlayCount);
            final int _tmpCompletionCount;
            _tmpCompletionCount = _cursor.getInt(_cursorIndexOfCompletionCount);
            final int _tmpSkipCount;
            _tmpSkipCount = _cursor.getInt(_cursorIndexOfSkipCount);
            final int _tmpRecommendationSelectCount;
            _tmpRecommendationSelectCount = _cursor.getInt(_cursorIndexOfRecommendationSelectCount);
            final long _tmpLastSkippedAtMs;
            _tmpLastSkippedAtMs = _cursor.getLong(_cursorIndexOfLastSkippedAtMs);
            final long _tmpLastPlayedAtMs;
            _tmpLastPlayedAtMs = _cursor.getLong(_cursorIndexOfLastPlayedAtMs);
            final float _tmpPreferenceScore;
            _tmpPreferenceScore = _cursor.getFloat(_cursorIndexOfPreferenceScore);
            _item = new TrackPreferenceEntity(_tmpTrackId,_tmpPlayCount,_tmpCompletionCount,_tmpSkipCount,_tmpRecommendationSelectCount,_tmpLastSkippedAtMs,_tmpLastPlayedAtMs,_tmpPreferenceScore);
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
  public Object getAllSnapshot(
      final Continuation<? super List<TrackPreferenceEntity>> $completion) {
    final String _sql = "SELECT * FROM track_preferences";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<TrackPreferenceEntity>>() {
      @Override
      @NonNull
      public List<TrackPreferenceEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTrackId = CursorUtil.getColumnIndexOrThrow(_cursor, "trackId");
          final int _cursorIndexOfPlayCount = CursorUtil.getColumnIndexOrThrow(_cursor, "playCount");
          final int _cursorIndexOfCompletionCount = CursorUtil.getColumnIndexOrThrow(_cursor, "completionCount");
          final int _cursorIndexOfSkipCount = CursorUtil.getColumnIndexOrThrow(_cursor, "skipCount");
          final int _cursorIndexOfRecommendationSelectCount = CursorUtil.getColumnIndexOrThrow(_cursor, "recommendationSelectCount");
          final int _cursorIndexOfLastSkippedAtMs = CursorUtil.getColumnIndexOrThrow(_cursor, "lastSkippedAtMs");
          final int _cursorIndexOfLastPlayedAtMs = CursorUtil.getColumnIndexOrThrow(_cursor, "lastPlayedAtMs");
          final int _cursorIndexOfPreferenceScore = CursorUtil.getColumnIndexOrThrow(_cursor, "preferenceScore");
          final List<TrackPreferenceEntity> _result = new ArrayList<TrackPreferenceEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TrackPreferenceEntity _item;
            final String _tmpTrackId;
            _tmpTrackId = _cursor.getString(_cursorIndexOfTrackId);
            final int _tmpPlayCount;
            _tmpPlayCount = _cursor.getInt(_cursorIndexOfPlayCount);
            final int _tmpCompletionCount;
            _tmpCompletionCount = _cursor.getInt(_cursorIndexOfCompletionCount);
            final int _tmpSkipCount;
            _tmpSkipCount = _cursor.getInt(_cursorIndexOfSkipCount);
            final int _tmpRecommendationSelectCount;
            _tmpRecommendationSelectCount = _cursor.getInt(_cursorIndexOfRecommendationSelectCount);
            final long _tmpLastSkippedAtMs;
            _tmpLastSkippedAtMs = _cursor.getLong(_cursorIndexOfLastSkippedAtMs);
            final long _tmpLastPlayedAtMs;
            _tmpLastPlayedAtMs = _cursor.getLong(_cursorIndexOfLastPlayedAtMs);
            final float _tmpPreferenceScore;
            _tmpPreferenceScore = _cursor.getFloat(_cursorIndexOfPreferenceScore);
            _item = new TrackPreferenceEntity(_tmpTrackId,_tmpPlayCount,_tmpCompletionCount,_tmpSkipCount,_tmpRecommendationSelectCount,_tmpLastSkippedAtMs,_tmpLastPlayedAtMs,_tmpPreferenceScore);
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
  public Object getByTrackId(final String trackId,
      final Continuation<? super TrackPreferenceEntity> $completion) {
    final String _sql = "SELECT * FROM track_preferences WHERE trackId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, trackId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<TrackPreferenceEntity>() {
      @Override
      @Nullable
      public TrackPreferenceEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTrackId = CursorUtil.getColumnIndexOrThrow(_cursor, "trackId");
          final int _cursorIndexOfPlayCount = CursorUtil.getColumnIndexOrThrow(_cursor, "playCount");
          final int _cursorIndexOfCompletionCount = CursorUtil.getColumnIndexOrThrow(_cursor, "completionCount");
          final int _cursorIndexOfSkipCount = CursorUtil.getColumnIndexOrThrow(_cursor, "skipCount");
          final int _cursorIndexOfRecommendationSelectCount = CursorUtil.getColumnIndexOrThrow(_cursor, "recommendationSelectCount");
          final int _cursorIndexOfLastSkippedAtMs = CursorUtil.getColumnIndexOrThrow(_cursor, "lastSkippedAtMs");
          final int _cursorIndexOfLastPlayedAtMs = CursorUtil.getColumnIndexOrThrow(_cursor, "lastPlayedAtMs");
          final int _cursorIndexOfPreferenceScore = CursorUtil.getColumnIndexOrThrow(_cursor, "preferenceScore");
          final TrackPreferenceEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpTrackId;
            _tmpTrackId = _cursor.getString(_cursorIndexOfTrackId);
            final int _tmpPlayCount;
            _tmpPlayCount = _cursor.getInt(_cursorIndexOfPlayCount);
            final int _tmpCompletionCount;
            _tmpCompletionCount = _cursor.getInt(_cursorIndexOfCompletionCount);
            final int _tmpSkipCount;
            _tmpSkipCount = _cursor.getInt(_cursorIndexOfSkipCount);
            final int _tmpRecommendationSelectCount;
            _tmpRecommendationSelectCount = _cursor.getInt(_cursorIndexOfRecommendationSelectCount);
            final long _tmpLastSkippedAtMs;
            _tmpLastSkippedAtMs = _cursor.getLong(_cursorIndexOfLastSkippedAtMs);
            final long _tmpLastPlayedAtMs;
            _tmpLastPlayedAtMs = _cursor.getLong(_cursorIndexOfLastPlayedAtMs);
            final float _tmpPreferenceScore;
            _tmpPreferenceScore = _cursor.getFloat(_cursorIndexOfPreferenceScore);
            _result = new TrackPreferenceEntity(_tmpTrackId,_tmpPlayCount,_tmpCompletionCount,_tmpSkipCount,_tmpRecommendationSelectCount,_tmpLastSkippedAtMs,_tmpLastPlayedAtMs,_tmpPreferenceScore);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
