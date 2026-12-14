package com.example.dota2esportstracker.notifications

/** One place a tournament can be watched. [label] is what the button says. */
data class StreamChannel(val label: String, val url: String)

/**
 * Where to send the user when they tap a notification.
 *
 * OpenDota says nothing about broadcasts, so this is a small hand-written map
 * from tournament to the channels it runs on. Two consequences follow, and
 * both are deliberate:
 *
 *  - The link points at a *channel*, not at the game, and the tournament may
 *    not even be live on it at that moment.
 *  - Organisers run several channels in parallel (EPL has `epldota_en1` and
 *    `epldota_en2`) precisely so that two matches can be shown at once. The
 *    app cannot know which one carries this match, so it offers all of them
 *    and lets the user choose instead of guessing.
 *
 * ## Adding a tournament
 *
 * Add one line to [channelsByNameKeyword]. That is the list to reach for: a
 * keyword such as "dreamleague" keeps working when the next season arrives,
 * while a league id is valid for exactly one tournament.
 *
 * List the channels in preference order; the first one is what tapping the
 * notification itself opens. On YouTube, link to the channel's `/streams`
 * page: it lists every broadcast the channel has running, so one entry covers
 * parallel matches. Kick and Twitch have no such page, so each channel there
 * needs its own entry.
 *
 * [channelsByLeagueId] exists for the case a keyword cannot handle: two
 * tournaments with similar names, or an event whose league name says nothing
 * useful. An entry there wins over a keyword.
 */
object StreamLinks {

    /** Shown when the tournament is not in the map. */
    const val DOTA_DIRECTORY_URL = "https://www.twitch.tv/directory/category/dota-2"

    /** ESL runs both DreamLeague and ESL One on the same channel. */
    private val eslDota2 = listOf(
        StreamChannel("YouTube", "https://www.youtube.com/@esldota2/streams"),
    )

    /**
     * EPL broadcasts on Kick, on two English channels at the same time, one
     * per concurrent match.
     */
    private val eplDota = listOf(
        StreamChannel("EN1", "https://kick.com/epldota_en1"),
        StreamChannel("EN2", "https://kick.com/epldota_en2"),
    )

    /**
     * The CIS Battle tournaments. OpenDota registers them under the name
     * "PREMIER SERIES", not under the name the broadcast uses, so the keyword
     * has to be the registered one.
     */
    private val cisDota2 = listOf(
        StreamChannel("Twitch", "https://www.twitch.tv/cisdota2"),
    )

    /**
     * Matched against the lower-cased league name, which the worker looks up
     * from the recent pro matches. Keep the keyword to the part of the name
     * that does not change between seasons, and spell it the way OpenDota
     * does: the comparison is a plain `contains`, so "esl one" matches and
     * "eslone" would never fire.
     */
    private val channelsByNameKeyword: List<Pair<String, List<StreamChannel>>> = listOf(
        "dreamleague" to eslDota2,
        "esl one" to eslDota2,
        "epl" to eplDota,
        "premier series" to cisDota2,
    )

    /**
     * Exceptions keyed by OpenDota's `leagueid`, for tournaments a keyword
     * cannot identify. Checked before the keywords.
     */
    private val channelsByLeagueId: Map<Long, List<StreamChannel>> = emptyMap()

    /** The fallback when the tournament is unknown. */
    private val dotaDirectory = listOf(StreamChannel("Twitch", DOTA_DIRECTORY_URL))

    /**
     * Every channel we know of for a tournament, best first, or a single
     * entry pointing at Twitch's Dota 2 directory when it is unknown.
     *
     * [leagueName] may be null: `/live` does not carry it, and the lookup that
     * fills it in is allowed to fail. The id map is the only thing that can
     * help then.
     */
    fun channelsFor(leagueId: Long?, leagueName: String? = null): List<StreamChannel> {
        channelsByLeagueId[leagueId]?.let { return it }

        val name = leagueName?.lowercase()
        if (name != null) {
            channelsByNameKeyword.firstOrNull { entry -> name.contains(entry.first) }
                ?.let { entry -> return entry.second }
        }

        return dotaDirectory
    }

    /** The single best link, for callers that can only use one. */
    fun urlFor(leagueId: Long?, leagueName: String? = null): String =
        channelsFor(leagueId, leagueName).first().url

    /** True when the link really is the tournament's own channel. */
    fun isKnownTournament(leagueId: Long?, leagueName: String? = null): Boolean =
        urlFor(leagueId, leagueName) != DOTA_DIRECTORY_URL
}
