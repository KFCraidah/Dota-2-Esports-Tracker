package com.example.dota2esportstracker.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One favourite team, stored on the device.
 *
 * A Room entity is simply a class that describes one table row. The property
 * names become column names, and [teamId] is the primary key, so the same team
 * can never end up in the table twice.
 */
@Entity(tableName = "favorite_teams")
data class FavoriteTeamEntity(
    @PrimaryKey val teamId: Long,
    val name: String,
    /** Short form such as "TS". Missing for some teams in the OpenDota data. */
    val tag: String? = null,
    val logoUrl: String? = null,
)
