package com.example.dota2esportstracker.notifications

import android.Manifest
import android.annotation.SuppressLint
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
import com.example.dota2esportstracker.MainActivity
import com.example.dota2esportstracker.R
import com.example.dota2esportstracker.work.MatchStartedEvent
import com.example.dota2esportstracker.work.TeamChangeEvent

/** Identifiers of the channels the user can turn off in Android's settings. */
const val MATCH_STARTED_CHANNEL_ID = "match_started"
const val TEAM_CHANGE_CHANNEL_ID = "team_change"

/**
 * A tag keeps the two kinds of notification in separate numbering spaces, so
 * a player id can never overwrite a notification about a match id.
 */
private const val TEAM_CHANGE_TAG = "team_change"

/**
 * Creates the notification channels. Safe to call on every app start: Android
 * ignores a channel that already exists.
 *
 * Channels have been required since Android 8, and this app's minSdk is 26,
 * so there is no older code path to worry about.
 */
fun createNotificationChannels(context: Context) {
    val matchStarted = NotificationChannel(
        MATCH_STARTED_CHANNEL_ID,
        context.getString(R.string.channel_match_started_name),
        NotificationManager.IMPORTANCE_DEFAULT,
    ).apply {
        description = context.getString(R.string.channel_match_started_description)
    }

    val teamChange = NotificationChannel(
        TEAM_CHANGE_CHANNEL_ID,
        context.getString(R.string.channel_team_change_name),
        // A transfer is news, not something to interrupt the user for.
        NotificationManager.IMPORTANCE_LOW,
    ).apply {
        description = context.getString(R.string.channel_team_change_description)
    }

    val manager = context.getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(matchStarted)
    manager.createNotificationChannel(teamChange)
}

/**
 * Android refuses to draw more than three buttons on a notification, so a
 * tournament with more channels than this shows only the first few.
 */
private const val MAX_STREAM_ACTIONS = 3

/**
 * Shows one "a favourite team is playing" notification.
 *
 * Tapping it opens the tournament's first channel. When the organiser runs
 * several channels in parallel, each one also gets a button, because nothing
 * in the data says which of them is showing this particular match.
 *
 * Returns false when the user has not granted the notification permission, in
 * which case nothing is shown and the caller should not record the event as
 * notified.
 */
// The permission is checked by canPostNotifications() on the first line, but
// lint cannot follow a check that lives in another function.
@SuppressLint("MissingPermission")
fun showMatchStartedNotification(context: Context, event: MatchStartedEvent): Boolean {
    if (!canPostNotifications(context)) return false

    val teamName = event.favoriteTeamName
        ?: context.getString(R.string.notification_unknown_team)
    val title = when (val opponent = event.opponentName) {
        null -> context.getString(R.string.notification_match_started_title_solo, teamName)
        else -> context.getString(R.string.notification_match_started_title, teamName, opponent)
    }

    val channels = StreamLinks.channelsFor(event.leagueId, event.leagueName)
    val body = when {
        !StreamLinks.isKnownTournament(event.leagueId, event.leagueName) ->
            context.getString(R.string.notification_match_started_body_unknown_league)
        channels.size > 1 ->
            context.getString(R.string.notification_match_started_body_several_channels)
        else -> context.getString(R.string.notification_match_started_body)
    }

    val builder = NotificationCompat.Builder(context, MATCH_STARTED_CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_menu_compass)
        .setContentTitle(title)
        .setContentText(body)
        .setContentIntent(streamIntent(context, event.matchId, 0, channels.first().url))
        .setAutoCancel(true)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)

    // A single channel needs no button: tapping the notification already
    // opens it, and an unlabelled extra button would only add noise.
    if (channels.size > 1) {
        channels.take(MAX_STREAM_ACTIONS).forEachIndexed { index, channel ->
            builder.addAction(
                // Zero means no icon, which is what modern Android draws
                // anyway; the label carries the meaning.
                0,
                channel.label,
                streamIntent(context, event.matchId, index, channel.url),
            )
        }
    }

    NotificationManagerCompat.from(context).notify(event.matchId.toInt(), builder.build())
    return true
}

/**
 * Opens one stream address.
 *
 * The request code mixes in the channel index so that two buttons of the same
 * notification never end up sharing a PendingIntent.
 */
private fun streamIntent(
    context: Context,
    matchId: Long,
    channelIndex: Int,
    url: String,
) = PendingIntentCompat.getActivity(
    context,
    matchId.toInt() * MAX_STREAM_ACTIONS + channelIndex,
    Intent(Intent.ACTION_VIEW, url.toUri()),
    0,
    false,
)

/**
 * Shows one "a favourite player changed team" notification.
 *
 * Unlike a match there is nothing external to open, so tapping it just brings
 * the app up. Returns false when the notification permission is missing.
 */
// Same as above: canPostNotifications() guards the notify() call below.
@SuppressLint("MissingPermission")
fun showTeamChangeNotification(context: Context, event: TeamChangeEvent): Boolean {
    if (!canPostNotifications(context)) return false

    val unnamed = context.getString(R.string.notification_team_change_unnamed_team)
    val previous = event.previousTeamName ?: unnamed
    val current = event.newTeamName ?: unnamed
    val body = when {
        event.newTeamId == null -> context.getString(R.string.notification_team_change_left, previous)
        event.previousTeamId == null -> context.getString(R.string.notification_team_change_joined, current)
        else -> context.getString(R.string.notification_team_change_moved, previous, current)
    }

    val openApp = Intent(context, MainActivity::class.java)
    val pendingIntent = PendingIntentCompat.getActivity(
        context,
        event.accountId.toInt(),
        openApp,
        0,
        false,
    )

    val notification = NotificationCompat.Builder(context, TEAM_CHANGE_CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_menu_myplaces)
        .setContentTitle(context.getString(R.string.notification_team_change_title, event.playerName))
        .setContentText(body)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .build()

    NotificationManagerCompat.from(context)
        .notify(TEAM_CHANGE_TAG, event.accountId.toInt(), notification)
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
