package com.example.dota2esportstracker.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Read and write access to the favourite players table. */
@Dao
interface FavoritePlayerDao {

    @Query("SELECT * FROM favorite_players ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<FavoritePlayerEntity>>

    @Query("SELECT accountId FROM favorite_players")
    fun observeIds(): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(player: FavoritePlayerEntity)

    @Query("DELETE FROM favorite_players WHERE accountId = :accountId")
    suspend fun delete(accountId: Long)

    /**
     * Moves the stored baseline to the team the player is in now, so the next
     * team change is compared against the latest situation.
     */
    @Query(
        "UPDATE favorite_players SET lastKnownTeamId = :teamId, lastKnownTeamName = :teamName " +
            "WHERE accountId = :accountId"
    )
    suspend fun updateTeam(accountId: Long, teamId: Long?, teamName: String?)

    /**
     * Keeps the saved date in step with OpenDota, so that the favourites list
     * does not slowly drift into claiming a player stopped playing.
     */
    @Query(
        "UPDATE favorite_players SET lastProMatchEpochSeconds = :lastProMatch " +
            "WHERE accountId = :accountId"
    )
    suspend fun updateLastProMatch(accountId: Long, lastProMatch: Long?)
}
