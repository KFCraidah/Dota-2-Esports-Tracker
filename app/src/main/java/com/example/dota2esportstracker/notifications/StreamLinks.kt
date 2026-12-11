package com.example.dota2esportstracker.notifications

/**
 * Where to send the user when they tap a notification.
 *
 * OpenDota does not tell us which channel is broadcasting a match, so this is
 * a small hand-written map from tournament to its main Twitch channel. The
 * link therefore points at the tournament's channel, **not** at the exact
 * game, and the tournament may not even be live on it at that moment.
 *
 * Adding a tournament means adding one line to one of the two lists below.
 */
object StreamLinks {

    /** Shown when the tournament is not in the map. */
    const val DOTA_DIRECTORY_URL = "https://www.twitch.tv/directory/category/dota-2"

    private const val DREAMLEAGUE = "https://www.twitch.tv/dreamleague"

    /**
     * Keyed by OpenDota's `leagueid`. This is the only thing the `/live`
     * endpoint gives us, since it carries no league name.
     *
     * League ids change every season, so prefer adding a keyword below when
     * the tournament has a stable name.
     */
    private val urlByLeagueId: Map<Long, String> = mapOf(
        20635L to DREAMLEAGUE, // DreamLeague Season 30
    )

    /**
     * Matched against the league name, lower-cased. Survives a new season,
     * because the season number is not part of the keyword.
     */
    private val urlByNameKeyword: List<Pair<String, String>> = listOf(
        "dreamleague" to DREAMLEAGUE,
    )

    /**
     * The best link we have for a tournament, falling back to Twitch's Dota 2
     * directory when it is unknown.
     */
    fun urlFor(leagueId: Long?, leagueName: String? = null): String {
        urlByLeagueId[leagueId]?.let { return it }

        val name = leagueName?.lowercase()
        if (name != null) {
            urlByNameKeyword.firstOrNull { entry -> name.contains(entry.first) }
                ?.let { entry -> return entry.second }
        }

        return DOTA_DIRECTORY_URL
    }

    /** True when the link really is the tournament's own channel. */
    fun isKnownTournament(leagueId: Long?, leagueName: String? = null): Boolean =
        urlFor(leagueId, leagueName) != DOTA_DIRECTORY_URL
}
