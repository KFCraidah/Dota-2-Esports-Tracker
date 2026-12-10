package com.example.dota2esportstracker.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Formats a match duration as `m:ss`, for example 1625 seconds -> "27:05". */
fun formatDuration(totalSeconds: Int): String {
    val safeSeconds = totalSeconds.coerceAtLeast(0)
    val minutes = safeSeconds / 60
    val seconds = safeSeconds % 60
    return String.format(Locale.ROOT, "%d:%02d", minutes, seconds)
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
