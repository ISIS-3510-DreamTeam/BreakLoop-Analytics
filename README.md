# BreakLoop Analytics

Spring Boot service that reads Firestore directly (via `FirebaseConfig`) and exposes aggregated analytics plus a static dashboard.

| Endpoint | Description |
|---|---|
| `GET /api/analytics/focus` | Focus Mode session totals |
| `GET /api/analytics/bq12?from=yyyy-MM-dd&to=yyyy-MM-dd&minUsers=5` | BQ12 (below) |
| `GET /api/analytics/bq19` | BQ19 (below) |
| `GET /api/analytics/bq20` | BQ20 (below) |
| `/dashboard` | Static dashboard |

## Dashboard

Run the app (needs Google application default credentials for Firestore) and open `http://localhost:8080/dashboard`.
It is plain HTML/CSS/JS in `src/main/resources/static/dashboard/index.html`, with no build step.

### Adding a section

In the `<script>` of `index.html`, add one call:

```js
addSection({
  id: 'bq6', bq: 'BQ6', owner: 'Pablo', title: 'Optional heading',
  question: 'The business question',
  endpoint: '/api/analytics/your-endpoint',          // omit to show "Pending"
  render: (data, body) => { body.append(/* build DOM from data */); }
});
```

For a section with its own controls (like BQ12), pass `setup: body => {...}` instead of `endpoint`/`render`.
Helpers available: `el(tag, attrs, ...children)`, `fetchJson(url)`, `barChart(rows)`, `pct(x)`.
To replace a "pending" placeholder, remove its entry from the pending list at the bottom and call `addSection` with an `endpoint`.

## BQ12 — place and time of offline-activity acceptance

**Question (Type 4):** At which times and places do users accept each category of offline activity the most?

**Place** is the user's saved label for where the visit happened: `HOME`, `UNIVERSITY`, `OTHER`, or `UNLABELED` when none was set. Time is `timeOfDay`: `MORNING`, `AFTERNOON`, `EVENING`, `NIGHT`.

**Formula.** Group = `category × timeOfDay × placeLabel`.
- Each element of `shownSuggestions` adds 1 to `shown` in its group.
- `accepted` adds 1 to the group of the shown item whose `activityId` equals `acceptedActivityId`, only when `outcome = ACCEPTED`. One interaction yields at most one acceptance.
- `acceptanceRate = accepted / shown`.

**Threshold (k-anonymity).** A group (and any category / timeOfDay / place total, outcome count or decline-reason breakdown) is hidden when fewer than `minUsers` distinct users (default 5) contributed. Hidden groups are counted in `suppressedGroups`.

**Open visits.** `PENDING` older than 2 hours is counted as `NO_ACTIVITY` with reason `UNKNOWN` and reported as `inferred`; more recent ones are ignored (`ignoredPending`).

**Outcomes and reasons per category.** `ACCEPTED` is counted under the accepted item's category; `OTHER_ACTIVITY` / `NO_ACTIVITY` and `declineReason` are counted once under each distinct category shown in that visit.

**Date filtering.** On `openedAt`, in memory (no composite index), with day boundaries in `America/Bogota`. Defaults: last 30 days.

**Fields read** from `collectionGroup("suggestionInteractions")` (via `.select`): `openedAt`, `timeOfDay`, `placeLabel`, `shownSuggestions`, `outcome`, `acceptedActivityId`, `declineReason`.
`latitude` and `longitude` are never read: place is answered by the label, so precise location adds privacy risk without adding information. The uid is taken from the document path only to count distinct users, and never appears in responses, logs or the dashboard.

## BQ19 — profile visits and streaks

**Question (Type 3):** Do users who visit friends' profiles at least 3 times a week maintain longer streaks than users who don't?

**Population:** users with at least one document in `users/{uid}/friends`. **Visits:** `profileViews` with `viewedAt` in the last 7 days (rolling, computed on each request). **Groups:** 3 or more visits vs fewer than 3. Each group reports users, average and median `streak` (from `progress/current`, 0 when missing). Groups under 5 users are still returned, flagged `lowSample`. The card also plots visits against streak (`points`: visits, streak and number of users, no ids) and refreshes every 5 seconds. The comparison is observational: it does not show that visits cause longer streaks.

Synthetic data: `scripts/seed_bq19.py` (dry run unless `--apply`) creates `test_user_bq19_*` users. Their visits age out of the window after a week; run it again to refresh them.

## BQ20 — friend profile load time by source

**Question (Type 1):** How much faster are a friend's profile details (name, streak and pet) shown when they come from the memory cache or local storage than when they come from the network?

**Data:** `users/{uid}/profileLoadEvents` written by the Flutter app, each with `source` (`memory`, `disk` or `network`), `loadMs` and `timestamp`. Each opening of a friend's profile logs the first source shown (memory or disk) and, when online, the time until Firestore answered, so every load has a network time to compare with. **Result:** for each source, loads, median and average `loadMs`, and how many times faster its median is than the network one. Sources under 5 loads are still returned, flagged `lowSample`. Photos and pet images are loaded separately and are not included.

Synthetic data: `scripts/seed_bq20.py` (dry run unless `--apply`) creates `test_user_bq20_*` users.

## Tests

```
./mvnw test -Dtest='Bq*Test'
```
These need no credentials. (`BreakloopAnalyticsApplicationTests` loads the full context and may need them.)

## Focus analytics — quick run (Windows)

To run the focus analytics, use:

```powershell
correr spring boot

mvn spring-boot:run
Invoke-RestMethod http://localhost:8080/api/analytics/focus
```

.\mvnw.cmd spring-boot:run
 http://localhost:8080/api/analytics/focus
