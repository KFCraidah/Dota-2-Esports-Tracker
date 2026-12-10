package com.example.dota2esportstracker.ui.preview

import com.example.dota2esportstracker.data.api.ProMatchDto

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
