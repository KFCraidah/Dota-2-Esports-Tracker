package com.example.dota2esportstracker.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** Formats a match duration as `m:ss`, for example 1625 seconds -> "27:05". */
fun formatDuration(totalSeconds: Int): String {
    val safeSeconds = totalSeconds.coerceAtLeast(0)
    val minutes = safeSeconds / 60
    val seconds = safeSeconds % 60
    return String.format(Locale.ROOT, "%d:%02d", minutes, seconds)
}

/**
 * Formats an OpenDota start time (Unix seconds) as a short local date and time.
 * The pattern follows the device locale, so it reads naturally in any country.
 */
fun formatStartTime(
    epochSeconds: Long,
    zoneId: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault(),
): String = Instant.ofEpochSecond(epochSeconds)
    .atZone(zoneId)
    .format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).withLocale(locale))
