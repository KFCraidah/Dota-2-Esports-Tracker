package com.example.dota2esportstracker.ui.preview

import com.example.dota2esportstracker.data.api.ProMatchDto
import com.example.dota2esportstracker.data.repository.MatchDetail
import com.example.dota2esportstracker.data.repository.MatchPlayer

/** Sample scoreboard for the match detail @Preview. */
val previewMatchDetail: MatchDetail = MatchDetail(
    matchId = 11,
    radiantName = "Team Spirit",
    direName = "Team Falcons",
    radiantScore = 41,
    direScore = 22,
    radiantWin = true,
    durationSeconds = 2412,
    startTimeEpochSeconds = 1_765_000_000,
    radiantPlayers = listOf(
        previewPlayer("Yatoro", "Juggernaut", 12, 2, 6, 712, 824, 28_450, 27),
        previewPlayer("Larl", "Puck", 9, 4, 11, 603, 791, 22_100, 26),
        previewPlayer("Collapse", "Magnus", 7, 3, 14, 521, 688, 18_900, 25),
        previewPlayer("Mira", "Rubick", 5, 5, 19, 342, 471, 11_250, 21),
        previewPlayer("Miposhka", "Oracle", 3, 6, 23, 298, 419, 9_870, 20),
    ),
    direPlayers = listOf(
        previewPlayer("Malr1ne", "Pangolier", 8, 7, 4, 498, 601, 17_300, 24),
        previewPlayer("Ammar", "Void Spirit", 6, 8, 5, 455, 572, 15_420, 23),
        previewPlayer("33", "Mars", 4, 9, 7, 376, 498, 12_800, 22),
        previewPlayer(null, "Earthshaker", 2, 9, 12, 281, 374, 8_640, 19),
        previewPlayer("Cr1t-", "Chen", 2, 8, 14, 254, 341, 7_930, 18),
    ),
)

private fun previewPlayer(
    displayName: String?,
    heroName: String,
    kills: Int,
    deaths: Int,
    assists: Int,
    goldPerMin: Int,
    xpPerMin: Int,
    netWorth: Int,
    level: Int,
) = MatchPlayer(
    displayName = displayName,
    heroName = heroName,
    kills = kills,
    deaths = deaths,
    assists = assists,
    goldPerMin = goldPerMin,
    xpPerMin = xpPerMin,
    netWorth = netWorth,
    level = level,
)

/**
 * Sample games for @Preview, shaped like real OpenDota data: a finished Bo3
 * where the teams swap sides, a Bo1, and a Bo3 that is still level at 1-1.
 */
val previewGames: List<ProMatchDto> = listOf(
    // Still running Bo3, newest game first just like the API returns them.
    ProMatchDto(
        matchId = 11,
        durationSeconds = 2480,
        startTimeEpochSeconds = 1796934611,
        radiantTeamId = 2, radiantName = "Team Liquid",
        direTeamId = 1, direName = "Natus Vincere",
        leagueName = "DreamLeague Season 30",
        radiantScore = 38, direScore = 23,
        radiantWin = true,
        seriesId = 101, seriesType = 1,
    ),
    ProMatchDto(
        matchId = 10,
        durationSeconds = 2145,
        startTimeEpochSeconds = 1796930000,
        radiantTeamId = 1, radiantName = "Natus Vincere",
        direTeamId = 2, direName = "Team Liquid",
        leagueName = "DreamLeague Season 30",
        radiantScore = 28, direScore = 19,
        radiantWin = true,
        seriesId = 101, seriesType = 1,
    ),

    // Finished Bo3: Kalmychata takes it 2-1 after swapping sides.
    ProMatchDto(
        matchId = 23,
        durationSeconds = 1625,
        startTimeEpochSeconds = 1796929000,
        radiantTeamId = 3, radiantName = "Kalmychata",
        direTeamId = 4, direName = "Red John",
        leagueName = "EPL Championship 2025-2026",
        radiantScore = 47, direScore = 13,
        radiantWin = true,
        seriesId = 102, seriesType = 1,
    ),
    ProMatchDto(
        matchId = 22,
        durationSeconds = 2843,
        startTimeEpochSeconds = 1796924000,
        radiantTeamId = 4, radiantName = "Red John",
        direTeamId = 3, direName = "Kalmychata",
        leagueName = "EPL Championship 2025-2026",
        radiantScore = 26, direScore = 36,
        radiantWin = false,
        seriesId = 102, seriesType = 1,
    ),
    ProMatchDto(
        matchId = 21,
        durationSeconds = 1980,
        startTimeEpochSeconds = 1796919000,
        radiantTeamId = 3, radiantName = "Kalmychata",
        direTeamId = 4, direName = "Red John",
        leagueName = "EPL Championship 2025-2026",
        radiantScore = 18, direScore = 31,
        radiantWin = false,
        seriesId = 102, seriesType = 1,
    ),

    // Bo1 with a team that has no registered name.
    ProMatchDto(
        matchId = 30,
        durationSeconds = 2468,
        startTimeEpochSeconds = 1796915000,
        radiantTeamId = null, radiantName = null,
        direTeamId = 5, direName = "Team Spirit",
        leagueName = "Riyadh Masters",
        radiantScore = 21, direScore = 38,
        radiantWin = false,
        seriesId = 0, seriesType = 0,
    ),
)
