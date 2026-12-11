package com.example.dota2esportstracker.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One event the user has already been notified about.
 *
 * The background worker runs every 15 minutes and sees the same live match
 * several times in a row, so without this table the user would get the same
 * notification over and over. [eventId] is built from the kind of event and
 * its subject, for example `match_started:9135075814`.
 */
@Entity(tableName = "notified_events")
data class NotifiedEventEntity(
    @PrimaryKey val eventId: String,
    /** Unix milliseconds, used to clean out rows that no longer matter. */
    val notifiedAtMillis: Long,
)
