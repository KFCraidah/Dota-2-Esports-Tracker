package com.example.dota2esportstracker.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * The app's local SQLite database, managed by Room.
 *
 * `version` must be raised whenever the tables change, and a migration written
 * for it. `exportSchema = false` keeps the build from writing schema JSON files
 * we do not need in a project this size.
 */
@Database(
    entities = [FavoriteTeamEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun favoriteTeamDao(): FavoriteTeamDao

    companion object {
        private const val DATABASE_NAME = "dota2_tracker.db"

        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DATABASE_NAME,
            ).build()
    }
}
