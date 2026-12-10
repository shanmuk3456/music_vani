package com.vani.music.data.db;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class VaniDatabase_Impl extends VaniDatabase {
  private volatile TrackDao _trackDao;

  private volatile UserCollectionDao _userCollectionDao;

  private volatile RecentSearchDao _recentSearchDao;

  private volatile TrackAnalysisDao _trackAnalysisDao;

  private volatile PreferenceDao _preferenceDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(5) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `tracks` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `artist` TEXT NOT NULL, `album` TEXT NOT NULL, `albumId` INTEGER NOT NULL, `durationMs` INTEGER NOT NULL, `contentUri` TEXT NOT NULL, `artworkUri` TEXT, `formatBadge` TEXT NOT NULL, `dateAddedSec` INTEGER NOT NULL, `dateModifiedSec` INTEGER NOT NULL, `sizeBytes` INTEGER NOT NULL, `isFavourite` INTEGER NOT NULL, `lastPlayedAtMs` INTEGER NOT NULL, `isExcluded` INTEGER NOT NULL, `manualMood` TEXT, PRIMARY KEY(`id`))");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_tracks_contentUri` ON `tracks` (`contentUri`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_tracks_artist` ON `tracks` (`artist`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_tracks_album` ON `tracks` (`album`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_tracks_dateAddedSec` ON `tracks` (`dateAddedSec`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_tracks_isExcluded` ON `tracks` (`isExcluded`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_tracks_manualMood` ON `tracks` (`manualMood`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `user_collections` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `createdAtMs` INTEGER NOT NULL, `updatedAtMs` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `collection_tracks` (`collectionId` TEXT NOT NULL, `trackId` TEXT NOT NULL, `position` INTEGER NOT NULL, PRIMARY KEY(`collectionId`, `trackId`), FOREIGN KEY(`collectionId`) REFERENCES `user_collections`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`trackId`) REFERENCES `tracks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_collection_tracks_trackId` ON `collection_tracks` (`trackId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `recent_searches` (`query` TEXT NOT NULL, `searchedAtMs` INTEGER NOT NULL, PRIMARY KEY(`query`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `track_analysis` (`trackId` TEXT NOT NULL, `status` TEXT NOT NULL, `primaryMood` TEXT, `confidence` REAL, `energy` REAL, `spectralCentroidHz` REAL, `estimatedBpm` INTEGER, `topStylesEncoded` TEXT, `topMoodTagsEncoded` TEXT, `embeddingBytes` BLOB, `modelVersion` TEXT NOT NULL, `analysedAtMs` INTEGER NOT NULL, `errorMessage` TEXT, PRIMARY KEY(`trackId`), FOREIGN KEY(`trackId`) REFERENCES `tracks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_track_analysis_primaryMood` ON `track_analysis` (`primaryMood`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_track_analysis_status` ON `track_analysis` (`status`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `track_preferences` (`trackId` TEXT NOT NULL, `playCount` INTEGER NOT NULL, `completionCount` INTEGER NOT NULL, `skipCount` INTEGER NOT NULL, `recommendationSelectCount` INTEGER NOT NULL, `lastSkippedAtMs` INTEGER NOT NULL, `lastPlayedAtMs` INTEGER NOT NULL, `preferenceScore` REAL NOT NULL, PRIMARY KEY(`trackId`), FOREIGN KEY(`trackId`) REFERENCES `tracks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '4395a6e8cf8c039b3cb8c55cd4662178')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `tracks`");
        db.execSQL("DROP TABLE IF EXISTS `user_collections`");
        db.execSQL("DROP TABLE IF EXISTS `collection_tracks`");
        db.execSQL("DROP TABLE IF EXISTS `recent_searches`");
        db.execSQL("DROP TABLE IF EXISTS `track_analysis`");
        db.execSQL("DROP TABLE IF EXISTS `track_preferences`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsTracks = new HashMap<String, TableInfo.Column>(16);
        _columnsTracks.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTracks.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTracks.put("artist", new TableInfo.Column("artist", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTracks.put("album", new TableInfo.Column("album", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTracks.put("albumId", new TableInfo.Column("albumId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTracks.put("durationMs", new TableInfo.Column("durationMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTracks.put("contentUri", new TableInfo.Column("contentUri", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTracks.put("artworkUri", new TableInfo.Column("artworkUri", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTracks.put("formatBadge", new TableInfo.Column("formatBadge", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTracks.put("dateAddedSec", new TableInfo.Column("dateAddedSec", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTracks.put("dateModifiedSec", new TableInfo.Column("dateModifiedSec", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTracks.put("sizeBytes", new TableInfo.Column("sizeBytes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTracks.put("isFavourite", new TableInfo.Column("isFavourite", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTracks.put("lastPlayedAtMs", new TableInfo.Column("lastPlayedAtMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTracks.put("isExcluded", new TableInfo.Column("isExcluded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTracks.put("manualMood", new TableInfo.Column("manualMood", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysTracks = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesTracks = new HashSet<TableInfo.Index>(6);
        _indicesTracks.add(new TableInfo.Index("index_tracks_contentUri", true, Arrays.asList("contentUri"), Arrays.asList("ASC")));
        _indicesTracks.add(new TableInfo.Index("index_tracks_artist", false, Arrays.asList("artist"), Arrays.asList("ASC")));
        _indicesTracks.add(new TableInfo.Index("index_tracks_album", false, Arrays.asList("album"), Arrays.asList("ASC")));
        _indicesTracks.add(new TableInfo.Index("index_tracks_dateAddedSec", false, Arrays.asList("dateAddedSec"), Arrays.asList("ASC")));
        _indicesTracks.add(new TableInfo.Index("index_tracks_isExcluded", false, Arrays.asList("isExcluded"), Arrays.asList("ASC")));
        _indicesTracks.add(new TableInfo.Index("index_tracks_manualMood", false, Arrays.asList("manualMood"), Arrays.asList("ASC")));
        final TableInfo _infoTracks = new TableInfo("tracks", _columnsTracks, _foreignKeysTracks, _indicesTracks);
        final TableInfo _existingTracks = TableInfo.read(db, "tracks");
        if (!_infoTracks.equals(_existingTracks)) {
          return new RoomOpenHelper.ValidationResult(false, "tracks(com.vani.music.data.db.TrackEntity).\n"
                  + " Expected:\n" + _infoTracks + "\n"
                  + " Found:\n" + _existingTracks);
        }
        final HashMap<String, TableInfo.Column> _columnsUserCollections = new HashMap<String, TableInfo.Column>(4);
        _columnsUserCollections.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserCollections.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserCollections.put("createdAtMs", new TableInfo.Column("createdAtMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserCollections.put("updatedAtMs", new TableInfo.Column("updatedAtMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysUserCollections = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesUserCollections = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoUserCollections = new TableInfo("user_collections", _columnsUserCollections, _foreignKeysUserCollections, _indicesUserCollections);
        final TableInfo _existingUserCollections = TableInfo.read(db, "user_collections");
        if (!_infoUserCollections.equals(_existingUserCollections)) {
          return new RoomOpenHelper.ValidationResult(false, "user_collections(com.vani.music.data.db.UserCollectionEntity).\n"
                  + " Expected:\n" + _infoUserCollections + "\n"
                  + " Found:\n" + _existingUserCollections);
        }
        final HashMap<String, TableInfo.Column> _columnsCollectionTracks = new HashMap<String, TableInfo.Column>(3);
        _columnsCollectionTracks.put("collectionId", new TableInfo.Column("collectionId", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCollectionTracks.put("trackId", new TableInfo.Column("trackId", "TEXT", true, 2, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCollectionTracks.put("position", new TableInfo.Column("position", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCollectionTracks = new HashSet<TableInfo.ForeignKey>(2);
        _foreignKeysCollectionTracks.add(new TableInfo.ForeignKey("user_collections", "CASCADE", "NO ACTION", Arrays.asList("collectionId"), Arrays.asList("id")));
        _foreignKeysCollectionTracks.add(new TableInfo.ForeignKey("tracks", "CASCADE", "NO ACTION", Arrays.asList("trackId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesCollectionTracks = new HashSet<TableInfo.Index>(1);
        _indicesCollectionTracks.add(new TableInfo.Index("index_collection_tracks_trackId", false, Arrays.asList("trackId"), Arrays.asList("ASC")));
        final TableInfo _infoCollectionTracks = new TableInfo("collection_tracks", _columnsCollectionTracks, _foreignKeysCollectionTracks, _indicesCollectionTracks);
        final TableInfo _existingCollectionTracks = TableInfo.read(db, "collection_tracks");
        if (!_infoCollectionTracks.equals(_existingCollectionTracks)) {
          return new RoomOpenHelper.ValidationResult(false, "collection_tracks(com.vani.music.data.db.CollectionTrackCrossRef).\n"
                  + " Expected:\n" + _infoCollectionTracks + "\n"
                  + " Found:\n" + _existingCollectionTracks);
        }
        final HashMap<String, TableInfo.Column> _columnsRecentSearches = new HashMap<String, TableInfo.Column>(2);
        _columnsRecentSearches.put("query", new TableInfo.Column("query", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRecentSearches.put("searchedAtMs", new TableInfo.Column("searchedAtMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysRecentSearches = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesRecentSearches = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoRecentSearches = new TableInfo("recent_searches", _columnsRecentSearches, _foreignKeysRecentSearches, _indicesRecentSearches);
        final TableInfo _existingRecentSearches = TableInfo.read(db, "recent_searches");
        if (!_infoRecentSearches.equals(_existingRecentSearches)) {
          return new RoomOpenHelper.ValidationResult(false, "recent_searches(com.vani.music.data.db.RecentSearchEntity).\n"
                  + " Expected:\n" + _infoRecentSearches + "\n"
                  + " Found:\n" + _existingRecentSearches);
        }
        final HashMap<String, TableInfo.Column> _columnsTrackAnalysis = new HashMap<String, TableInfo.Column>(13);
        _columnsTrackAnalysis.put("trackId", new TableInfo.Column("trackId", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTrackAnalysis.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTrackAnalysis.put("primaryMood", new TableInfo.Column("primaryMood", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTrackAnalysis.put("confidence", new TableInfo.Column("confidence", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTrackAnalysis.put("energy", new TableInfo.Column("energy", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTrackAnalysis.put("spectralCentroidHz", new TableInfo.Column("spectralCentroidHz", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTrackAnalysis.put("estimatedBpm", new TableInfo.Column("estimatedBpm", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTrackAnalysis.put("topStylesEncoded", new TableInfo.Column("topStylesEncoded", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTrackAnalysis.put("topMoodTagsEncoded", new TableInfo.Column("topMoodTagsEncoded", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTrackAnalysis.put("embeddingBytes", new TableInfo.Column("embeddingBytes", "BLOB", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTrackAnalysis.put("modelVersion", new TableInfo.Column("modelVersion", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTrackAnalysis.put("analysedAtMs", new TableInfo.Column("analysedAtMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTrackAnalysis.put("errorMessage", new TableInfo.Column("errorMessage", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysTrackAnalysis = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysTrackAnalysis.add(new TableInfo.ForeignKey("tracks", "CASCADE", "NO ACTION", Arrays.asList("trackId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesTrackAnalysis = new HashSet<TableInfo.Index>(2);
        _indicesTrackAnalysis.add(new TableInfo.Index("index_track_analysis_primaryMood", false, Arrays.asList("primaryMood"), Arrays.asList("ASC")));
        _indicesTrackAnalysis.add(new TableInfo.Index("index_track_analysis_status", false, Arrays.asList("status"), Arrays.asList("ASC")));
        final TableInfo _infoTrackAnalysis = new TableInfo("track_analysis", _columnsTrackAnalysis, _foreignKeysTrackAnalysis, _indicesTrackAnalysis);
        final TableInfo _existingTrackAnalysis = TableInfo.read(db, "track_analysis");
        if (!_infoTrackAnalysis.equals(_existingTrackAnalysis)) {
          return new RoomOpenHelper.ValidationResult(false, "track_analysis(com.vani.music.data.db.TrackAnalysisEntity).\n"
                  + " Expected:\n" + _infoTrackAnalysis + "\n"
                  + " Found:\n" + _existingTrackAnalysis);
        }
        final HashMap<String, TableInfo.Column> _columnsTrackPreferences = new HashMap<String, TableInfo.Column>(8);
        _columnsTrackPreferences.put("trackId", new TableInfo.Column("trackId", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTrackPreferences.put("playCount", new TableInfo.Column("playCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTrackPreferences.put("completionCount", new TableInfo.Column("completionCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTrackPreferences.put("skipCount", new TableInfo.Column("skipCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTrackPreferences.put("recommendationSelectCount", new TableInfo.Column("recommendationSelectCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTrackPreferences.put("lastSkippedAtMs", new TableInfo.Column("lastSkippedAtMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTrackPreferences.put("lastPlayedAtMs", new TableInfo.Column("lastPlayedAtMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTrackPreferences.put("preferenceScore", new TableInfo.Column("preferenceScore", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysTrackPreferences = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysTrackPreferences.add(new TableInfo.ForeignKey("tracks", "CASCADE", "NO ACTION", Arrays.asList("trackId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesTrackPreferences = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoTrackPreferences = new TableInfo("track_preferences", _columnsTrackPreferences, _foreignKeysTrackPreferences, _indicesTrackPreferences);
        final TableInfo _existingTrackPreferences = TableInfo.read(db, "track_preferences");
        if (!_infoTrackPreferences.equals(_existingTrackPreferences)) {
          return new RoomOpenHelper.ValidationResult(false, "track_preferences(com.vani.music.data.db.TrackPreferenceEntity).\n"
                  + " Expected:\n" + _infoTrackPreferences + "\n"
                  + " Found:\n" + _existingTrackPreferences);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "4395a6e8cf8c039b3cb8c55cd4662178", "15f565e7e55a0bfed62c29e2bb94e14f");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "tracks","user_collections","collection_tracks","recent_searches","track_analysis","track_preferences");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `tracks`");
      _db.execSQL("DELETE FROM `user_collections`");
      _db.execSQL("DELETE FROM `collection_tracks`");
      _db.execSQL("DELETE FROM `recent_searches`");
      _db.execSQL("DELETE FROM `track_analysis`");
      _db.execSQL("DELETE FROM `track_preferences`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(TrackDao.class, TrackDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(UserCollectionDao.class, UserCollectionDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(RecentSearchDao.class, RecentSearchDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(TrackAnalysisDao.class, TrackAnalysisDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(PreferenceDao.class, PreferenceDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public TrackDao trackDao() {
    if (_trackDao != null) {
      return _trackDao;
    } else {
      synchronized(this) {
        if(_trackDao == null) {
          _trackDao = new TrackDao_Impl(this);
        }
        return _trackDao;
      }
    }
  }

  @Override
  public UserCollectionDao userCollectionDao() {
    if (_userCollectionDao != null) {
      return _userCollectionDao;
    } else {
      synchronized(this) {
        if(_userCollectionDao == null) {
          _userCollectionDao = new UserCollectionDao_Impl(this);
        }
        return _userCollectionDao;
      }
    }
  }

  @Override
  public RecentSearchDao recentSearchDao() {
    if (_recentSearchDao != null) {
      return _recentSearchDao;
    } else {
      synchronized(this) {
        if(_recentSearchDao == null) {
          _recentSearchDao = new RecentSearchDao_Impl(this);
        }
        return _recentSearchDao;
      }
    }
  }

  @Override
  public TrackAnalysisDao trackAnalysisDao() {
    if (_trackAnalysisDao != null) {
      return _trackAnalysisDao;
    } else {
      synchronized(this) {
        if(_trackAnalysisDao == null) {
          _trackAnalysisDao = new TrackAnalysisDao_Impl(this);
        }
        return _trackAnalysisDao;
      }
    }
  }

  @Override
  public PreferenceDao preferenceDao() {
    if (_preferenceDao != null) {
      return _preferenceDao;
    } else {
      synchronized(this) {
        if(_preferenceDao == null) {
          _preferenceDao = new PreferenceDao_Impl(this);
        }
        return _preferenceDao;
      }
    }
  }
}
