package com.example.dota2esportstracker.data.repository

import com.example.dota2esportstracker.data.api.ProMatchDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SeriesGroupingTest {

    private fun game(
        matchId: Long,
        startTime: Long,
        radiantTeamId: Long?,
        radiantName: String?,
        direTeamId: Long?,
        direName: String?,
        radiantWin: Boolean?,
        seriesId: Long? = 500,
        seriesType: Int? = 1,
    ) = ProMatchDto(
        matchId = matchId,
        startTimeEpochSeconds = startTime,
        radiantTeamId = radiantTeamId,
        radiantName = radiantName,
        direTeamId = direTeamId,
        direName = direName,
        radiantWin = radiantWin,
        seriesId = seriesId,
        seriesType = seriesType,
        leagueName = "DreamLeague Season 30",
    )

    @Test
    fun `counts wins per team even though teams swap sides between games`() {
        // Navi wins game 1 as radiant, loses game 2 as dire, wins game 3 as dire.
        val games = listOf(
            game(3, 300, radiantTeamId = 2, radiantName = "Liquid", direTeamId = 1, direName = "Navi", radiantWin = false),
            game(2, 200, radiantTeamId = 2, radiantName = "Liquid", direTeamId = 1, direName = "Navi", radiantWin = true),
            game(1, 100, radiantTeamId = 1, radiantName = "Navi", direTeamId = 2, direName = "Liquid", radiantWin = true),
        )

        val series = games.groupIntoSeries().single()

        // Team A is the radiant side of the first played game, so Navi.
        assertEquals("Navi", series.teamA.name)
        assertEquals("Liquid", series.teamB.name)
        assertEquals(2, series.teamA.wins)
        assertEquals(1, series.teamB.wins)
        assertEquals(SeriesFormat.BEST_OF_THREE, series.format)
        assertEquals("Navi", series.winner?.name)
    }

    @Test
    fun `sums the playing time of every game in the series`() {
        val games = listOf(
            game(1, 100, 1, "Navi", 2, "Liquid", radiantWin = true).copy(durationSeconds = 2145),
            game(2, 200, 2, "Liquid", 1, "Navi", radiantWin = true).copy(durationSeconds = 3070),
            game(3, 300, 2, "Liquid", 1, "Navi", radiantWin = true).copy(durationSeconds = 1531),
        )

        val series = games.groupIntoSeries().single()

        assertEquals(6746, series.totalDurationSeconds)
    }

    @Test
    fun `orders games oldest first regardless of input order`() {
        val games = listOf(
            game(3, 300, 2, "Liquid", 1, "Navi", radiantWin = false),
            game(1, 100, 1, "Navi", 2, "Liquid", radiantWin = true),
            game(2, 200, 2, "Liquid", 1, "Navi", radiantWin = true),
        )

        val series = games.groupIntoSeries().single()

        assertEquals(listOf(1L, 2L, 3L), series.games.map { it.matchId })
        assertEquals(100L, series.startTimeEpochSeconds)
        assertEquals(300L, series.latestStartTimeEpochSeconds)
    }

    @Test
    fun `does not merge games that have no series id`() {
        // Both series_id 0 and null mean "not part of a series".
        val games = listOf(
            game(1, 100, 1, "Navi", 2, "Liquid", radiantWin = true, seriesId = 0, seriesType = 0),
            game(2, 200, 3, "Spirit", 4, "Falcons", radiantWin = true, seriesId = null, seriesType = null),
            game(3, 300, 5, "Tundra", 6, "Gaimin", radiantWin = false, seriesId = 0, seriesType = 0),
        )

        val series = games.groupIntoSeries()

        assertEquals(3, series.size)
        assertEquals(listOf(1, 1, 1), series.map { it.games.size })
        assertEquals(listOf("Navi", "Spirit", "Gaimin"), series.map { it.winner?.name })
    }

    @Test
    fun `claims no winner while a Bo3 is still level`() {
        val games = listOf(
            game(1, 100, 1, "Navi", 2, "Liquid", radiantWin = true),
            game(2, 200, 2, "Liquid", 1, "Navi", radiantWin = true),
        )

        val series = games.groupIntoSeries().single()

        assertEquals(1, series.teamA.wins)
        assertEquals(1, series.teamB.wins)
        assertNull(series.winner)
    }

    @Test
    fun `claims no winner when earlier games of a Bo3 are outside the window`() {
        // Only the last game of a Bo3 was returned by the API. One win is not
        // enough to take a Bo3, so the series must not declare a winner.
        val games = listOf(
            game(3, 300, 1, "Navi", 2, "Liquid", radiantWin = true),
        )

        val series = games.groupIntoSeries().single()

        assertEquals(SeriesFormat.BEST_OF_THREE, series.format)
        assertEquals(1, series.teamA.wins)
        assertNull(series.winner)
    }

    @Test
    fun `a Bo5 needs three wins`() {
        val games = listOf(
            game(1, 100, 1, "Navi", 2, "Liquid", radiantWin = true, seriesType = 2),
            game(2, 200, 2, "Liquid", 1, "Navi", radiantWin = false, seriesType = 2),
        )

        val levelAfterTwo = games.groupIntoSeries().single()
        assertEquals(2, levelAfterTwo.teamA.wins)
        assertNull(levelAfterTwo.winner)

        val withThird = (games + game(3, 300, 2, "Liquid", 1, "Navi", radiantWin = false, seriesType = 2))
            .groupIntoSeries().single()
        assertEquals(3, withThird.teamA.wins)
        assertEquals("Navi", withThird.winner?.name)
    }

    @Test
    fun `scores a single game even when neither team is registered`() {
        val games = listOf(
            game(1, 100, null, null, null, null, radiantWin = false, seriesId = 0, seriesType = 0),
        )

        val series = games.groupIntoSeries().single()

        assertEquals(SeriesFormat.BEST_OF_ONE, series.format)
        assertEquals(0, series.teamA.wins)
        assertEquals(1, series.teamB.wins)
        assertEquals(series.teamB, series.winner)
    }

    @Test
    fun `scores a game where only one side is registered`() {
        // The unnamed team must be the opponent of the named one.
        val games = listOf(
            game(1, 100, 1, "Navi", null, null, radiantWin = true),
            game(2, 200, null, null, 1, "Navi", radiantWin = true),
        )

        val series = games.groupIntoSeries().single()

        assertEquals("Navi", series.teamA.name)
        assertEquals(1, series.teamA.wins)
        assertEquals(1, series.teamB.wins)
    }

    @Test
    fun `reports unknown format when a multi game series has no identifiable teams`() {
        val games = listOf(
            game(1, 100, null, null, null, null, radiantWin = true),
            game(2, 200, null, null, null, null, radiantWin = false),
        )

        val series = games.groupIntoSeries().single()

        assertEquals(SeriesFormat.UNKNOWN, series.format)
        assertNull(series.winner)
    }

    @Test
    fun `reports whether a series has a team worth naming`() {
        val named = listOf(
            game(1, 100, null, null, 2, "Liquid", radiantWin = true),
        ).groupIntoSeries().single()
        val blank = listOf(
            game(2, 200, null, "", null, "   ", radiantWin = true),
        ).groupIntoSeries().single()
        val anonymous = listOf(
            game(3, 300, null, null, null, null, radiantWin = true),
        ).groupIntoSeries().single()

        // One named side is enough, because the other one is its opponent.
        assertTrue(named.hasNamedTeam)
        assertFalse(blank.hasNamedTeam)
        assertFalse(anonymous.hasNamedTeam)
    }

    @Test
    fun `ignores games that have no result yet`() {
        val games = listOf(
            game(1, 100, 1, "Navi", 2, "Liquid", radiantWin = true),
            game(2, 200, 2, "Liquid", 1, "Navi", radiantWin = null),
        )

        val series = games.groupIntoSeries().single()

        assertEquals(1, series.teamA.wins)
        assertEquals(0, series.teamB.wins)
        assertNull(series.winner)
    }
}
