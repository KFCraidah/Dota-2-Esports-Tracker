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
    entities = [FavoriteTeamEntity::class, FavoritePlayerEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun favoriteTeamDao(): FavoriteTeamDao

    abstract fun favoritePlayerDao(): FavoritePlayerDao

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

        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DATABASE_NAME,
            )
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
