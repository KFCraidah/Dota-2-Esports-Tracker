package com.example.dota2esportstracker.ui.theme

import androidx.compose.ui.graphics.Color

/*
 * The palette is built around two colours that any Dota player recognises:
 * the warm red of the Dire side as the accent, and the Radiant green as the
 * secondary. Everything else is a cool, almost black grey, so the team logos
 * and the scores are the brightest things on the screen.
 *
 * Material 3 asks for one colour per "role" rather than per widget. A Card,
 * for example, picks its background from surfaceContainerHighest on its own,
 * which is why those roles are listed here even though no code names them.
 */

// --- Dark scheme: the one the app uses ---

val DireRed = Color(0xFFFF7A62)
val OnDireRed = Color(0xFF4A1004)
val DireRedContainer = Color(0xFF6B2412)
val OnDireRedContainer = Color(0xFFFFDAD2)

val RadiantGreen = Color(0xFFA9CB5A)
val OnRadiantGreen = Color(0xFF253500)
val RadiantGreenContainer = Color(0xFF374D00)
val OnRadiantGreenContainer = Color(0xFFC5E875)

val StreamCyan = Color(0xFF7CC8DC)
val OnStreamCyan = Color(0xFF00363F)
val StreamCyanContainer = Color(0xFF004E5A)
val OnStreamCyanContainer = Color(0xFFA8E6F5)

/** The window background. Kept in sync with `window_background` in colors.xml. */
val NightBackground = Color(0xFF0B0E11)
val OnNight = Color(0xFFE3E6EA)
val NightVariant = Color(0xFF1A2026)
val OnNightVariant = Color(0xFFBFC7D0)

// Cards, sheets and menus stack on top of the background; each step is a
// little lighter than the one below it.
val NightContainerLowest = Color(0xFF070A0C)
val NightContainerLow = Color(0xFF10151A)
val NightContainer = Color(0xFF141A20)
val NightContainerHigh = Color(0xFF1A2128)
val NightContainerHighest = Color(0xFF202830)

val NightOutline = Color(0xFF8A939D)
val NightOutlineVariant = Color(0xFF39424A)

// --- Light scheme: kept working, but not what the app opens in ---

val DayRed = Color(0xFFB13A1E)
val DayRedContainer = Color(0xFFFFDAD2)
val OnDayRedContainer = Color(0xFF3F0B00)

val DayGreen = Color(0xFF4F6600)
val DayGreenContainer = Color(0xFFC9EB7B)
val OnDayGreenContainer = Color(0xFF161F00)

val DayCyan = Color(0xFF00687A)
val DayCyanContainer = Color(0xFFA8E6F5)
val OnDayCyanContainer = Color(0xFF001F26)

val DayBackground = Color(0xFFFBF9F8)
val OnDay = Color(0xFF1B1C1E)
val DayVariant = Color(0xFFE6E1DE)
val OnDayVariant = Color(0xFF4A4745)
val DayOutline = Color(0xFF7C7876)
val DayOutlineVariant = Color(0xFFCDC8C5)
