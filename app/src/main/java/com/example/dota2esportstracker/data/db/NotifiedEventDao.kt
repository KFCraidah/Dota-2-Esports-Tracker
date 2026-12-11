package com.example.dota2esportstracker.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/** Keeps track of which events have already produced a notification. */
@Dao
interface NotifiedEventDao {

    @Query("SELECT eventId FROM notified_events")
    suspend fun allIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<NotifiedEventEntity>)

    /** Old rows can go: the matches they refer to ended long ago. */
    @Query("DELETE FROM notified_events WHERE notifiedAtMillis < :cutoffMillis")
    suspend fun deleteOlderThan(cutoffMillis: Long)
}
