package com.example.dota2esportstracker.notifications

/**
 * Where to send the user when they tap a notification.
 *
 * OpenDota does not tell us which channel is broadcasting a match, so this is
 * a small hand-written map from tournament to its main Twitch channel. The
 * link therefore points at the tournament's channel, **not** at the exact
 * game, and the tournament may not even be live on it at that moment.
 *
 * ## Adding a tournament
 *
 * Add one line to [urlByNameKeyword]. That is the list to reach for: a
 * keyword such as "dreamleague" keeps working when the next season arrives,
 * while a league id is valid for exactly one tournament.
 *
 * [urlByLeagueId] exists for the case the keyword cannot handle: two
 * tournaments with similar names, or an event whose league name says nothing
 * useful. An entry there wins over a keyword.
 */
object StreamLinks {

    /** Shown when the tournament is not in the map. */
    const val DOTA_DIRECTORY_URL = "https://www.twitch.tv/directory/category/dota-2"

    /** ESL runs both DreamLeague and ESL One on the same channel. */
    private const val ESL_DOTA2 = "https://www.youtube.com/@esldota2"

    /**
     * Matched against the lower-cased league name, which the worker looks up
     * from the recent pro matches. Keep the keyword to the part of the name
     * that does not change between seasons.
     */
    private val urlByNameKeyword: List<Pair<String, String>> = listOf(
        "dreamleague" to ESL_DOTA2,
        // The keyword is compared with `contains`, so it has to be spelled
        // the way the league name is: OpenDota writes "ESL One Raleigh 2026".
        "esl one" to ESL_DOTA2,
    )

    /**
     * Exceptions keyed by OpenDota's `leagueid`, for tournaments a keyword
     * cannot identify. Checked before the keywords.
     */
    private val urlByLeagueId: Map<Long, String> = emptyMap()

    /**
     * The best link we have for a tournament, falling back to Twitch's Dota 2
     * directory when it is unknown.
     *
     * [leagueName] may be null: `/live` does not carry it, and the lookup that
     * fills it in is allowed to fail. The id map is the only thing that can
     * help then.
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
