package com.vani.music.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        TrackEntity::class,
        UserCollectionEntity::class,
        CollectionTrackCrossRef::class,
        RecentSearchEntity::class,
        TrackAnalysisEntity::class,
        TrackPreferenceEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class VaniDatabase : RoomDatabase() {
    abstract fun trackDao(): TrackDao
    abstract fun userCollectionDao(): UserCollectionDao
    abstract fun recentSearchDao(): RecentSearchDao
    abstract fun trackAnalysisDao(): TrackAnalysisDao
    abstract fun preferenceDao(): PreferenceDao

    companion object {
        @Volatile
        private var instance: VaniDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `track_analysis` (
                        `trackId` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `primaryMood` TEXT,
                        `confidence` REAL,
                        `energy` REAL,
                        `spectralCentroidHz` REAL,
                        `estimatedBpm` INTEGER,
                        `topStylesEncoded` TEXT,
                        `topMoodTagsEncoded` TEXT,
                        `embeddingBytes` BLOB,
                        `modelVersion` TEXT NOT NULL,
                        `analysedAtMs` INTEGER NOT NULL,
                        `errorMessage` TEXT,
                        PRIMARY KEY(`trackId`),
                        FOREIGN KEY(`trackId`) REFERENCES `tracks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_track_analysis_primaryMood` ON `track_analysis` (`primaryMood`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_track_analysis_status` ON `track_analysis` (`status`)")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `track_preferences` (
                        `trackId` TEXT NOT NULL,
                        `playCount` INTEGER NOT NULL,
                        `completionCount` INTEGER NOT NULL,
                        `skipCount` INTEGER NOT NULL,
                        `recommendationSelectCount` INTEGER NOT NULL,
                        `lastSkippedAtMs` INTEGER NOT NULL,
                        `lastPlayedAtMs` INTEGER NOT NULL,
                        `preferenceScore` REAL NOT NULL,
                        PRIMARY KEY(`trackId`),
                        FOREIGN KEY(`trackId`) REFERENCES `tracks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `tracks` ADD COLUMN `isExcluded` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_tracks_isExcluded` ON `tracks` (`isExcluded`)")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `tracks` ADD COLUMN `manualMood` TEXT")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_tracks_manualMood` ON `tracks` (`manualMood`)")
            }
        }

        fun getInstance(context: Context): VaniDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    VaniDatabase::class.java,
                    "vani_library.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5).build().also { instance = it }
            }
    }
}
