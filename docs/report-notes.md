# Report notes: limitations and design decisions

Notes for the course report. Everything here is a deliberate choice or a limit
of the data source, not a bug waiting to be fixed.

## 1. Notifications arrive at most every 15 minutes

Android's `WorkManager` enforces a minimum period of 15 minutes for
`PeriodicWorkRequest`, and even that is a *target*, not a promise: the system
batches background work and may delay it further when the device is dozing.

Consequences:

* A "match started" notification can arrive up to ~15 minutes after the game
  actually began. For a Bo3 that is acceptable; for a short game it can mean
  the notification arrives when the game is nearly over.
* There is no way around this without a push backend (a server that watches
  the API and sends FCM messages), which was out of scope for this project.

The live-match check runs every 15 minutes; the team-change check runs every
6 hours, because transfers happen on a scale of days and polling `/proPlayers`
more often would waste requests.

Both are scheduled as *unique* work, so rotating the screen or restarting the
app cannot schedule them twice.

## 2. OpenDota has no schedule of upcoming matches

The API exposes finished matches (`/proMatches`), running matches (`/live`) and
players/teams/heroes — but nothing about *future* games. There is therefore no
"next match in 2 hours" view and no pre-game reminder; the app can only react
once a game is already live.

Liquipedia has schedule data, but their terms forbid scraping their pages, so
it was not used.

## 3. Stream links point at the tournament, not at the match

Neither `/live` nor `/proMatches` says where a game is being broadcast. The app
keeps a small hand-written map in `notifications/StreamLinks.kt` from a
tournament to its channel(s).

Design details worth mentioning in the report:

* **Matching is done by league *name*, not league id.** Every season gets a new
  league id ("DreamLeague Season 30" is a different id from Season 29), so an
  id-based map would need updating constantly. A keyword such as
  `"dreamleague"` keeps working across seasons. A league-id map still exists as
  an exception path for cases where the name is not usable.
* **One tournament can have several channels.** EPL, for example, broadcasts on
  two English Kick channels at once so that two concurrent matches can both be
  shown. The app therefore stores a *list* of channels per tournament; the
  notification gets one button per channel and the Live screen shows a small
  menu. Nothing in the data tells us which channel carries which match, so the
  user picks.
* **The keyword has to be the name OpenDota registers, not the name the
  broadcast uses.** CIS Battle 5 is registered as "PREMIER SERIES 2"
  (league id 19635), so a keyword of "cis battle" would never have fired. The
  only way to find this out is to read the real response; the tournament's own
  branding is no guide.
* **Unknown tournaments fall back** to the Twitch Dota 2 directory
  (`twitch.tv/directory/category/dota-2`), and the notification text says so
  instead of pretending to know.

## 4. Live data has the tournament's own broadcast delay

`/live` contains a `delay` field — the delay the *tournament* applies to its
own broadcast so that players cannot be spied on. In the games we sampled it
was 900 seconds (15 minutes). This is not the app's refresh rate and the app
cannot reduce it: OpenDota does not have the real-time state either.

The card used to show this number as "15 min delay", and that was removed,
because it measures the wrong thing from the viewer's point of view. Watching
CIS Battle 5 on Twitch next to the app, the app was about **five minutes
ahead of the stream**: the data lags the real game by 15 minutes, but the
broadcast lags it by more still. A label saying "delay" therefore suggested
the app was behind what the user was watching, when in fact it can spoil it.

What the app *can* control is how fresh its copy of that delayed data is. The
Live screen re-fetches `/live` every 30 seconds while it is open, and stops as
soon as the user navigates away (`repeatOnLifecycle(RESUMED)`), so the polling
never continues in the background.

## 4b. `/live` keeps finished games on its list

A game that has ended does not disappear from `/live`. It stays there with its
score, its net worth lead and its clock frozen at the final values. Two games
of the same Bo3 can therefore appear to be running at the same time between
the same two teams, which is impossible.

Measured example (14.12.2026):

| match_id | `/live` says | `/matches/{id}` says |
| --- | --- | --- |
| 9142613548 | live, 7-38, clock 2030 s | started 10:19, duration 2030 s, ended ~10:53 |
| 9142686573 | live, 37-13, clock 1995 s | started 11:17, duration 1995 s, ended ~11:51 |

Both were still listed as live at 12:25. Note that each frozen clock equals
that match's final duration exactly.

There is no "finished" flag in the `/live` response, so the app cross-checks
instead: a match id that has already appeared in `/proMatches` has certainly
ended and is dropped from the live list. Both ids above were in `/proMatches`
within the hour. The same list is fetched anyway for the league names, so the
filter costs no extra request; it is cached for five minutes, which is short
enough to notice a game ending while the app is open.

If `/proMatches` cannot be fetched, the unfiltered list is shown rather than
an error. The filter also protects the notifications, which read the same
list: without it the app could announce that a favourite team "is playing" a
match that finished an hour earlier.

## 4c. `/proPlayers` is not a roster

The `team_id` on a player record is whatever team OpenDota last associated
that account with. It is not maintained, and it shows:

Measured from the full `/proPlayers` response (15.12.2026, 5814 players):

| | |
| --- | --- |
| players with a `team_id` | 4473 |
| of those, no professional match in 180 days | 1165 |
| teams whose listed membership is exactly five players | 130 |
| teams listed with one player | 1635 |
| teams listed with six or more | 40 |

A Dota team fields five players and one to three coaches, so a membership of
one or of eight is simply wrong. The causes are visible in the data: players
keep a team on their record for years after leaving, coaches are listed among
the players, and disbanded organisations never get cleaned up.

Things that do *not* fix it:

* Filtering to players who have played recently. It changes the shape of the
  error but not its size: only 41 teams then have exactly five members.
* The `is_locked` flag (Valve's roster lock). Only 373 players carry it, and
  it is no more consistent: Team Liquid shows four locked players while five
  played their most recent match. `locked_until` was empty for every player.

### The membership endpoint helps, but does not solve it

`/teams/{team_id}/players` is the one place OpenDota states membership rather
than leaving it to be inferred, and the team screen now uses it. For Team
Liquid it returns 67 people with five marked `is_current_team_member`, which
is the right number. It also carries `games_played` *for that team*:

| | games for Team Liquid | current member |
| --- | --- | --- |
| m1CKe | 1809 | yes |
| Boxi | 1780 | yes |
| tOfu | 408 | yes |
| Malr1ne | 77 | yes |
| Jabbz | **7** | yes |

Jabbz is one of the team's coaches. Nothing in the response says so — there
is no role or position field anywhere in it — but seven games against 1809
says it clearly enough, which is why the app shows the number and sorts by
it.

Two limits remain. The list cannot name the five who actually play, and a
borrowed player is missing from it: Wisper played for Liquid on 13.12.2026
but OpenDota has him as an LGD Gaming player, which is correct — a stand-in
is not a member.

### Position data does not exist in a usable form

`fantasy_role` on `/proPlayers` is the only role-like field, and it does not
survive contact with known players:

| player | real position | `fantasy_role` |
| --- | --- | --- |
| Yatoro | 1 | 1 |
| Larl | 2 | 4 |
| Collapse | 3 | 1 |
| Boxi | 4 | 2 |
| Miposhka | 5 | 2 |
| Malr1ne | 2 | 0 |

Two mid players get 4 and 0. The app therefore shows no position at all.

### What the app does instead

It refuses to state what it cannot know:

* Every player row carries `last_match_time` when it is older than six
  months, so "Evil Geniuses" reads as "Evil Geniuses · last pro match
  26.8.2021". The user sees the evidence rather than a bare claim.
* A team's player list comes from the membership endpoint, is sorted by games
  played for that team, and shows that number on every row. It is called a
  list of players rather than a roster, and no position is claimed.
* Player search puts players who still play above namesakes who stopped years
  ago.
* The team change notification ignores players with no professional match in
  six months. On a dormant account a changed team id is the database being
  corrected, not a transfer, and announcing it would be announcing old news.

The only fully accurate source for who plays for a team is the match data
itself: the five accounts that played the team's last game. The app does not
do this because it would cost one `/matches/{id}` request per team, and that
answer has the opposite flaw — it counts stand-ins as members.

## 4d. Games between two unregistered teams are not listed

A tournament game is sometimes returned with no team registered on either
side: `radiant_name` and `dire_name` are both missing. Measured on 15.12.2026,
3 of the 100 games in `/proMatches` were like this, and 0 of the 3 tournament
games in `/live`.

The app can only render such a game as "Unknown team vs Unknown team". There
is no team to tap through to, no team to favourite, and the series winner
cannot be trusted either, because wins are counted per team identity. The row
carries no information at all, so the list leaves it out. One named side is
still enough to keep the game: the other side is then simply its opponent.

The filter sits in the repositories (`MatchesRepository.getProMatchSeries`
and `toLiveProMatches`), not in the UI, so both screens and the notification
code see the same filtered data.

## 5. Rate limits

OpenDota's free tier allows roughly 60 requests per minute and 3000 per day
(measured from the `X-Rate-Limit-Remaining-*` response headers). The app stays
far below that:

* league names are fetched once and cached in memory,
* the background workers make one request per run,
* the Live screen's 30-second polling only runs while that screen is visible.

Cloudflare reports `cf-cache-status: DYNAMIC` for `/live`, i.e. responses are
not cached by the CDN, so every poll is a real request.

## 6. Duplicate notifications are prevented in the database

Each notified event gets an id (`match_started:<matchId>` or
`team_change:<accountId>:<teamId>`) stored in a Room table. The worker only
notifies about ids it has not seen. Rows older than 7 days are pruned so the
table cannot grow forever.

For team changes, the comparison uses the **team id**, not the team name —
organisations rename themselves without any player moving.

A player who disappears from `/proPlayers` is skipped rather than reported as
having left their team: the API omitting a player is not evidence of a
transfer.

## 7. Things deliberately left out

* **No accounts, no login, no ads, no payments.** Favourites live only on the
  device.
* **No own backend.** Everything talks directly to OpenDota.
* **No hero statistics screen.** It was the lowest-priority feature and time
  ran out.
* **No UI tests.** Compose previews plus manual testing on the emulator were
  judged a better use of the remaining time.
* **Dependency upgrades suggested by lint were not applied** (Compose BOM,
  core-ktx, activity-compose, test libraries). Upgrading a working project in
  its final days risks breaking a build for no visible benefit; the warnings
  are documented rather than silenced.

## 8. What was verified by hand on the emulator

* "Match started" notification: posted, opened the correct stream, and used the
  `match_started` channel.
* Settings switch: with notifications off, `dumpsys jobscheduler` showed zero
  scheduled jobs for the app; with it on, two.
* League-name matching: a notification for a DreamLeague game resolved the
  channel purely from the league name, with the league-id map empty.
* Live auto-refresh: `/live` requests exactly 30 seconds apart while the screen
  was open, and none at all after switching tabs.
* Stale live games: the two "simultaneous" games between the same two teams
  disappeared from the Live screen once the `/proMatches` cross-check was in.
* Database migration to version 4: installed over an existing database,
  favourites survived and the app did not crash.
* Unregistered teams: eight screens of scrolling through the match list with
  no "Unknown team" row anywhere, confirmed by reading the view hierarchy and
  not only by looking.

Two things could not be seen in the running app, because no suitable real event
occurred during development: the **team-change notification** and the
**multi-channel Watch menu**. Both are covered by unit tests and, for the menu,
by a Compose preview.
