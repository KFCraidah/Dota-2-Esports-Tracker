package com.example.dota2esportstracker.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * The app's local SQLite database, managed by Room.
 *
 * `version` must be raised whenever the tables change, and a migration written
 * for it. `exportSchema = false` keeps the build from writing schema JSON files
 * we do not need in a project this size.
 */
@Database(
    entities = [
        FavoriteTeamEntity::class,
        FavoritePlayerEntity::class,
        NotifiedEventEntity::class,
    ],
    version = 4,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun favoriteTeamDao(): FavoriteTeamDao

    abstract fun favoritePlayerDao(): FavoritePlayerDao

    abstract fun notifiedEventDao(): NotifiedEventDao

    companion object {
        private const val DATABASE_NAME = "dota2_tracker.db"

        /**
         * Version 2 adds the favourite players table. Writing the migration by
         * hand, instead of letting Room wipe the database, keeps the teams the
         * user has already saved.
         *
         * The SQL has to match exactly what Room would create for
         * [FavoritePlayerEntity], or Room refuses to open the database.
         */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `favorite_players` (" +
                        "`accountId` INTEGER NOT NULL, " +
                        "`name` TEXT NOT NULL, " +
                        "`lastKnownTeamId` INTEGER, " +
                        "`lastKnownTeamName` TEXT, " +
                        "PRIMARY KEY(`accountId`))"
                )
            }
        }

        /** Version 3 adds the table that stops a notification repeating. */
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `notified_events` (" +
                        "`eventId` TEXT NOT NULL, " +
                        "`notifiedAtMillis` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`eventId`))"
                )
            }
        }

        /**
         * Version 4 remembers when a favourite player last played a
         * professional match.
         *
         * Without it a saved player had no date to show, and the screen said
         * "no pro matches on record" about players who play every week. The
         * column is nullable so that rows saved before this version keep
         * working until the next refresh fills them in.
         */
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `favorite_players` " +
                        "ADD COLUMN `lastProMatchEpochSeconds` INTEGER"
                )
            }
        }

        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DATABASE_NAME,
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .build()
    }
}
