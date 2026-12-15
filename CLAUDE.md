# Dota 2 Esports Tracker

Android app for following professional Dota 2 matches. Course project (vibe coding course), built mostly with AI assistance in about two weeks. The developer is a beginner in mobile development.

## How to work with me

- Reply to me in Finnish. Write code, identifiers, comments and commit messages in English.
- I am new to Android. Briefly explain what each change does and why, in plain language, so I can learn from it.
- Work in small steps: one feature at a time. After each step tell me how to run and check it (emulator or device) before moving on.
- Before big changes (new library, new module, changing architecture), propose it and wait for my OK.
- Do not add libraries or tools that are not listed below without asking.
- If something is unclear or an assumption is needed, state the assumption in one line and continue, unless it is hard to undo.
- Keep the project simple. Prefer the straightforward solution over a clever one.
- Do not touch the IDE configuration (.idea/), keystores, or `local.properties`.

## Scope

In scope: Android only, one `app` module, no own backend server.
Out of scope: iOS, own server or push notification backend, scraping Liquipedia or any HTML pages, accounts/login, ads, payments.

## Features (MVP, in priority order)

1. **Match list**: recent pro matches (teams, score, winner, league, duration, time).
2. **Match details**: players, heroes, K/D/A, GPM/XPM, net worth for one match.
3. **Favorites**: user picks favorite teams and players; saved locally.
4. **Live matches**: list of currently live pro games.
5. **Notifications** (the core feature, built in week 2):
   - "Match started": a favorite team is playing a live match. The notification opens a link to the stream.
   - "Team change": a favorite player moved to a different team.
   - Optional: "Match ended" with the result.
6. **Hero stats** (only if time remains): pick/win rates.

## Tech stack (fixed)

- Language: Kotlin
- UI: Jetpack Compose + Material 3
- Navigation: Navigation Compose
- Architecture: MVVM. ViewModel + StateFlow + Repository. No Hilt/Dagger; use simple manual dependency creation (e.g. a small `AppContainer`).
- Networking: Retrofit + OkHttp + kotlinx.serialization
- Local database: Room (favorites, last known player teams, already-notified events)
- Settings: DataStore (e.g. notifications on/off)
- Background work: WorkManager (periodic work)
- Images: Coil
- Build: Gradle with version catalog (`gradle/libs.versions.toml`). Add dependencies there.
- Min SDK 26. Use the target/compile SDK the project template created.

## Data source: OpenDota API

Base URL: `https://api.opendota.com/api/`. Docs: https://docs.opendota.com/. No API key needed for basic use.

Endpoints to use: `/proMatches`, `/matches/{match_id}`, `/live`, `/proPlayers`, `/teams`, `/teams/{team_id}/players`, `/heroes`, `/heroStats`.

Rules and limitations:
- Check field names against the real JSON response before writing data classes. Do not guess fields. Make fields nullable or give defaults when the API can omit them, and use `ignoreUnknownKeys = true`.
- OpenDota has **no schedule of upcoming matches**. Do not invent one. "Match started" is detected by polling `/live`.
- Respect rate limits: cache responses, do not poll more often than needed, and never poll in a loop faster than WorkManager allows.
- Handle errors gracefully: no network, timeouts, empty lists, 429 responses. Show a clear message in the UI instead of crashing.
- Show a small credit in the app: "Data: OpenDota".
- Never scrape or auto-fetch Liquipedia pages (forbidden by their API terms).

## Notifications design

- Use `WorkManager` `PeriodicWorkRequest` (minimum interval is 15 minutes; this is acceptable and should be mentioned in the report). Unique work name so it is not scheduled twice.
- The worker compares the new data to the stored state in Room and notifies only about **new** events. Store notified event ids (e.g. match id) so the same event never triggers twice.
- Team change detection: store each favorite player's last known team (from `/proPlayers`) and compare.
- Create notification channels. Request `POST_NOTIFICATIONS` permission at runtime on Android 13+ and handle denial.
- Notification tap opens a stream link with `ACTION_VIEW`.

## Stream links

- Keep a small hardcoded map in code from league/tournament (by league id or name) to a Twitch channel URL (e.g. the tournament's main channel).
- If the league is unknown, fall back to the Twitch Dota 2 directory: `https://www.twitch.tv/directory/category/dota-2`.
- Do not claim the link is for the exact match; it points to the tournament's main channel.
- Make the map easy to extend (one file, simple data).

## Project structure

Single module `app`, packages under the app's base package:

- `data/api`: Retrofit interface, DTOs
- `data/db`: Room entities, DAOs, database
- `data/repository`: repositories combining API and DB
- `ui/...`: screens (`matches`, `matchdetail`, `favorites`, `live`, `settings`), their ViewModels, shared components, theme
- `work`: WorkManager workers and scheduling
- `notifications`: channels, notification builders, stream link map
- `util`: small helpers

Data flows one way: API/DB -> Repository -> ViewModel (StateFlow) -> Compose UI. Composables do not call the API or database directly.

## UI guidelines

- Material 3, dark theme friendly (esports feel), also works in light theme.
- Every screen handles three states: loading, error (with retry), and empty.
- Keep screens simple and readable. No custom design system.

## Build and check

Run these after meaningful changes and tell me the result:

- Build: `./gradlew assembleDebug` (on Windows `gradlew.bat assembleDebug`)
- Unit tests: `./gradlew testDebugUnitTest`
- Lint (occasionally): `./gradlew lintDebug`

Write a few simple unit tests for parsing and for the notification "is this new?" logic. Do not spend time on UI tests.

## Git

- Commit small, working steps with clear messages.
- Never commit secrets, API keys, `local.properties`, or build output.
- Keep `.gitignore` correct.

## Token usage tracking

I am tracking token usage for the whole project (checked with `ccusage`) to find out what the project costs. Do not change my tooling for this. Just avoid wasteful work: do not re-read large files without need, do not dump long logs, keep answers focused.

## Plan

Week 1 (foundation):
- [x] Project builds and runs; dependencies set up in the version catalog
- [x] Retrofit + DTOs for `/proMatches`, repository, match list screen
- [x] Match detail screen (`/matches/{id}`)
- [x] Room database and favorites (teams, players); favorites screen
- [x] Navigation between screens; loading/error/empty states

Week 2 (notifications and finish):
- [x] Live matches screen (`/live`)
- [x] WorkManager worker + notification channels + permission handling
- [x] "Match started" notification with stream link
- [x] "Team change" notification
- [x] Settings screen (notifications on/off)
- [x] Polish, bug fixes, README, report notes (limitations: 15 min polling, no schedule data, stream link goes to the tournament channel)

Hero stats (item 6 of the MVP list) was left out: time went into data quality
fixes instead, which mattered more for the app actually being trustworthy.

All features are done. The remaining work is the course presentation.

## Definition of done for each step

- It builds and runs on the emulator without crashing.
- I understand what changed (short explanation given).
- The change is committed.
