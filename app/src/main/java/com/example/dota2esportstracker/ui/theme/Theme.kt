package com.example.dota2esportstracker.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = DireRed,
    onPrimary = OnDireRed,
    primaryContainer = DireRedContainer,
    onPrimaryContainer = OnDireRedContainer,
    secondary = RadiantGreen,
    onSecondary = OnRadiantGreen,
    secondaryContainer = RadiantGreenContainer,
    onSecondaryContainer = OnRadiantGreenContainer,
    tertiary = StreamCyan,
    onTertiary = OnStreamCyan,
    tertiaryContainer = StreamCyanContainer,
    onTertiaryContainer = OnStreamCyanContainer,
    background = NightBackground,
    onBackground = OnNight,
    surface = NightBackground,
    onSurface = OnNight,
    surfaceVariant = NightVariant,
    onSurfaceVariant = OnNightVariant,
    surfaceContainerLowest = NightContainerLowest,
    surfaceContainerLow = NightContainerLow,
    surfaceContainer = NightContainer,
    surfaceContainerHigh = NightContainerHigh,
    surfaceContainerHighest = NightContainerHighest,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
)

private val LightColorScheme = lightColorScheme(
    primary = DayRed,
    primaryContainer = DayRedContainer,
    onPrimaryContainer = OnDayRedContainer,
    secondary = DayGreen,
    secondaryContainer = DayGreenContainer,
    onSecondaryContainer = OnDayGreenContainer,
    tertiary = DayCyan,
    tertiaryContainer = DayCyanContainer,
    onTertiaryContainer = OnDayCyanContainer,
    background = DayBackground,
    onBackground = OnDay,
    surface = DayBackground,
    onSurface = OnDay,
    surfaceVariant = DayVariant,
    onSurfaceVariant = OnDayVariant,
    outline = DayOutline,
    outlineVariant = DayOutlineVariant,
)

/**
 * The app's Material 3 theme.
 *
 * Two deliberate choices:
 *
 * 1. The app is dark by default, whatever the phone's own setting is. An
 *    esports app is watched next to a stream, and the dark surfaces let the
 *    team colours stand out. Pass `darkTheme = false` (or change the default
 *    to `isSystemInDarkTheme()`) to follow the system instead.
 * 2. Dynamic colour is not used. It would repaint the app from the user's
 *    wallpaper, which throws away the Dota palette.
 */
@Composable
fun Dota2EsportsTrackerTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    // The status and navigation bar icons are drawn by the system, so it has
    // to be told which way round they go. Without this, a phone in light mode
    // would paint dark icons on top of our dark background.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val insets = WindowCompat.getInsetsController(window, view)
            insets.isAppearanceLightStatusBars = !darkTheme
            insets.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
