package com.example.dota2esportstracker.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.PendingIntentCompat
import androidx.core.net.toUri
import com.example.dota2esportstracker.R
import com.example.dota2esportstracker.work.MatchStartedEvent

/** Identifier of the channel the user can turn off in Android's settings. */
const val MATCH_STARTED_CHANNEL_ID = "match_started"

/**
 * Creates the notification channels. Safe to call on every app start: Android
 * ignores a channel that already exists.
 *
 * Channels have been required since Android 8, and this app's minSdk is 26,
 * so there is no older code path to worry about.
 */
fun createNotificationChannels(context: Context) {
    val channel = NotificationChannel(
        MATCH_STARTED_CHANNEL_ID,
        context.getString(R.string.channel_match_started_name),
        NotificationManager.IMPORTANCE_DEFAULT,
    ).apply {
        description = context.getString(R.string.channel_match_started_description)
    }

    val manager = context.getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(channel)
}

/**
 * Shows one "a favourite team is playing" notification.
 *
 * Tapping it opens the tournament's stream in whatever app handles the link.
 * Returns false when the user has not granted the notification permission, in
 * which case nothing is shown and the caller should not record the event as
 * notified.
 */
fun showMatchStartedNotification(context: Context, event: MatchStartedEvent): Boolean {
    if (!canPostNotifications(context)) return false

    val teamName = event.favoriteTeamName
        ?: context.getString(R.string.notification_unknown_team)
    val title = when (val opponent = event.opponentName) {
        null -> context.getString(R.string.notification_match_started_title_solo, teamName)
        else -> context.getString(R.string.notification_match_started_title, teamName, opponent)
    }

    val streamUrl = StreamLinks.urlFor(event.leagueId)
    val body = if (StreamLinks.isKnownTournament(event.leagueId)) {
        context.getString(R.string.notification_match_started_body)
    } else {
        context.getString(R.string.notification_match_started_body_unknown_league)
    }

    val viewStream = Intent(Intent.ACTION_VIEW, streamUrl.toUri())
    val pendingIntent = PendingIntentCompat.getActivity(
        context,
        // A per-match request code keeps one notification from replacing the
        // intent of another.
        event.matchId.toInt(),
        viewStream,
        0,
        false,
    )

    val notification = NotificationCompat.Builder(context, MATCH_STARTED_CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_menu_compass)
        .setContentTitle(title)
        .setContentText(body)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .build()

    NotificationManagerCompat.from(context).notify(event.matchId.toInt(), notification)
    return true
}

/**
 * Android 13 and newer require the user to grant POST_NOTIFICATIONS before
 * anything can be shown; on older versions it is granted at install time.
 */
fun canPostNotifications(context: Context): Boolean =
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        true
    } else {
        ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }
