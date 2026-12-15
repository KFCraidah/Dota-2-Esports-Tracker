# Dota 2 Esports Tracker

An Android app for following professional Dota 2 matches: recent results, live
games, favourite teams and players, and notifications when a favourite team
starts playing or a favourite player changes team.

Built as a course project, mostly with AI assistance, in about two weeks.

Data: [OpenDota](https://docs.opendota.com/). No API key and no backend server
of our own.

## Features

| Screen | What it does |
| --- | --- |
| **Pro matches** | Recent professional matches from `/proMatches`, grouped into series (Bo1/Bo3/Bo5) so both games of a series appear together. |
| **Match detail** | One match from `/matches/{id}`: both line-ups, heroes, K/D/A, GPM/XPM and net worth. |
| **Live** | Currently running pro games from `/live`, with score, net worth lead and a **Watch** button that opens the tournament's stream. Refreshes every 30 s while the screen is open. |
| **Favourites** | Pick favourite teams and players. Opening a team lists the players OpenDota has on it, with the games each has played for it and when they last played. Stored locally in Room; favourites drive the notifications. |
| **Settings** | One switch that turns all notifications on and off, plus a shortcut to Android's own notification settings if the system has blocked them. |

### Look

The app is dark whatever the phone's own setting is, with the Dire red as the
accent and the Radiant green reserved for a won match. Dynamic colour is
deliberately off, so the palette does not change with the user's wallpaper. The
light scheme still exists and works (`Dota2EsportsTrackerTheme(darkTheme = false)`).

### Notifications

* **Match started** – a favourite team appears in `/live`. Tapping the
  notification opens the tournament's stream; if the organiser broadcasts on
  several channels at once, each channel gets its own button.
* **Team change** – a favourite player's team in `/proPlayers` differs from the
  team we last saw them on.

Both kinds have their own notification channel, so the user can silence one
without losing the other. An event is stored in Room once it has been shown, so
the same match or transfer never notifies twice.

## Tech stack

* Kotlin, Jetpack Compose, Material 3
* MVVM: ViewModel + StateFlow + Repository. Manual dependency wiring in
  `AppContainer` (no Hilt/Dagger)
* Navigation Compose with type-safe `@Serializable` routes
* Retrofit + OkHttp + kotlinx.serialization
* Room (favourites, last known player teams, already-notified events)
* DataStore Preferences (the notifications on/off setting)
* WorkManager (periodic background checks)
* Coil (team and hero images)

Dependency versions live in `gradle/libs.versions.toml`.

Min SDK 26.

## Project structure

Single `app` module, packages under `com.example.dota2esportstracker`:

```
data/api         Retrofit interface and DTOs
data/db          Room entities, DAOs, database
data/repository  repositories combining API and DB
ui/              screens (matches, matchdetail, live, favorites, settings),
                 their ViewModels, shared components and theme
work/            WorkManager workers, scheduling, event detection logic
notifications/   channels, notification builders, stream link map
util/            small helpers (formatting, error messages)
```

Data flows one way: API/DB → Repository → ViewModel (StateFlow) → Compose UI.
Composables never call the API or the database directly.

## Building and running

```
gradlew.bat assembleDebug      # build
gradlew.bat testDebugUnitTest  # unit tests
gradlew.bat lintDebug          # lint
```

On macOS/Linux use `./gradlew` instead.

Open the project in Android Studio and run it on an emulator or a device with
API 26 or newer. Nothing needs to be configured: there are no API keys and no
secrets.

### Testing the notifications

WorkManager will not run periodic work ahead of its schedule, so the quickest
way to trigger a check by hand is to **toggle the Settings switch off and back
on**: that cancels and re-enqueues the work, which then runs within seconds.
Add a team that is currently playing (see the Live screen) to your favourites
first.

## Tests

Unit tests cover the parts where a mistake is easy to make and hard to see:

* JSON parsing of every DTO against real OpenDota responses
* grouping matches into series
* formatting (durations, timestamps, K/D/A)
* the "is this a new event?" logic for both notification types
* stream link lookup

Run them with `gradlew.bat testDebugUnitTest`: 94 tests, all passing. There
are no UI tests; the screens are checked with Compose previews and by hand on
the emulator.

## Course presentation

`docs/presentation/` holds the 20-minute course talk:

* `Dota2EsportsTracker-esitys.pptx` – 15 slides in Finnish, with speaker notes
* `demo-kasikirjoitus.md` – the demo runbook: preparation, step by step script,
  fallbacks for a failing network, timing table and likely questions
* `deck.js` – the pptxgenjs generator the deck is built from, so it can be
  regenerated: `node deck.js` with `pptxgenjs` installed
* `images/` – the screenshots used on the slides

## Known limitations

See [docs/report-notes.md](docs/report-notes.md) for the full list. The short
version:

* Notifications are checked every 15 minutes at best (WorkManager's minimum
  period), so "match started" can arrive late.
* OpenDota has no schedule of upcoming matches, so the app cannot show what is
  about to be played — only what is already live.
* A stream link points at the tournament's main channel, not at the exact game.
* The `/live` data itself carries the broadcast delay the tournament applies
  (900 seconds in the games we sampled); the app cannot remove it.
* `/live` keeps finished games on its list with the clock frozen. The app
  drops any game that has already reached `/proMatches`, but a game that has
  only just ended can linger for a moment.
* The team on a player's record is often out of date. The app shows when a
  player last played instead of pretending the team name is current.
* OpenDota has no position or role data worth showing, and its team lists
  include coaches. The team screen shows games played for the team instead,
  which is what separates a regular from a stand-in.
* Some tournament games have no registered team on either side. They would
  read "Unknown team vs Unknown team", so the match and live lists leave them
  out. One named side is enough to keep a game.
