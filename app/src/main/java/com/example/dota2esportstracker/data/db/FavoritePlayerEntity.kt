package com.example.dota2esportstracker.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One favourite player, stored on the device.
 *
 * [lastKnownTeamId] and [lastKnownTeamName] record which team the player was in
 * when the row was last written. Week 2's "team change" notification works by
 * comparing those to the team OpenDota reports now.
 */
@Entity(tableName = "favorite_players")
data class FavoritePlayerEntity(
    @PrimaryKey val accountId: Long,
    val name: String,
    val lastKnownTeamId: Long? = null,
    val lastKnownTeamName: String? = null,
)
