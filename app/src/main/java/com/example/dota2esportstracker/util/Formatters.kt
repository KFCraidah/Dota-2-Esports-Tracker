package com.example.dota2esportstracker.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Formats a single game's duration as `m:ss`, for example 1625 -> "27:05". */
fun formatDuration(totalSeconds: Int): String {
    val safeSeconds = totalSeconds.coerceAtLeast(0)
    val minutes = safeSeconds / 60
    val seconds = safeSeconds % 60
    return String.format(Locale.ROOT, "%d:%02d", minutes, seconds)
}

/**
 * Groups thousands the Finnish way, for example 15420 -> "15 420".
 *
 * A non-breaking space is used so a net worth never gets split over two lines.
 */
fun formatThousands(value: Int): String =
    String.format(Locale.ROOT, "%,d", value).replace(',', ' ')

/** A duration split into whole hours and the remaining whole minutes. */
data class DurationParts(val hours: Int, val minutes: Int)

/**
 * Splits a total playing time for display. A Bo5 can run well over two hours,
 * so the `m:ss` form used for a single game becomes unreadable; the series
 * card shows hours and minutes instead. Seconds are dropped, not rounded.
 */
fun durationParts(totalSeconds: Int): DurationParts {
    val safeSeconds = totalSeconds.coerceAtLeast(0)
    return DurationParts(
        hours = safeSeconds / 3600,
        minutes = (safeSeconds % 3600) / 60,
    )
}

/**
 * Finnish date and time style, for example "10.12.2026 20.30".
 *
 * The pattern is fixed instead of locale dependent, because the app always
 * shows Finnish style timestamps regardless of the device language.
 */
private val finnishDateTimeFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d.M.yyyy H.mm", Locale.ROOT)

/**
 * Formats an OpenDota start time (Unix seconds) in the device's own time zone,
 * so a match played at 22.30 Finnish time reads as 22.30 for a user in Finland.
 */
fun formatStartTime(
    epochSeconds: Long,
    zoneId: ZoneId = ZoneId.systemDefault(),
): String = Instant.ofEpochSecond(epochSeconds)
    .atZone(zoneId)
    .format(finnishDateTimeFormatter)

/** Same style without the clock, for example "10.12.2026". */
private val finnishDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d.M.yyyy", Locale.ROOT)

/**
 * Formats a day, for dates where the hour carries no meaning, such as when a
 * player last played a professional match.
 */
fun formatDate(
    epochSeconds: Long,
    zoneId: ZoneId = ZoneId.systemDefault(),
): String = Instant.ofEpochSecond(epochSeconds)
    .atZone(zoneId)
    .format(finnishDateFormatter)
