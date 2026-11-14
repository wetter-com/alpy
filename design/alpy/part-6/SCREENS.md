# Screens: Home without the brief

Part `part-6`, package date 2026-11-12. Frame 360 x 800 dp, Android, light. Open `screens/<id>.html` in Chrome: the HTML is the reference (a preview picture of each screen is in `previews/<id>.webp` (to look at; the HTML wins where they differ); Dark comes through the design system, no Dark frames). Taps into other parts name the target id; those screens come in their part package.

## Row 6: Home without the brief (approved; NEW in this delivery)

Flow: right after onboarding, before the brief is on, Home (the start tab) → `homeoff`. The planning screens of the first row 6 (`homebefore` days before the trip, `daysheet`, `restday` no ski day tomorrow) are **out of the app** (D368 (7)): do not build them. Ski days stay an optional setting in Settings (part-7).

| Id | Screen | What it does | Taps (data-to) | Notes |
| --- | --- | --- | --- | --- |
| `homeoff` | Home · brief not on, Friday 17:50, Tomorrow | Tomorrow's top pick exactly as `hometom` (Hintertux, 9.0 Great ski day, 12 bars, "Best conditions 08 to 13"), "Open Hintertux ›"; the "Get your ski brief" card with one Filled "Start my ski brief"; "Official warnings" (avalanche first, then the others, with the worried peek); "Tomorrow in your areas" as two-row cards; the two map tiles. The Profile nav icon shows Nussi in the new-user pose (neutral) until the first game (D380 (1)) | Open Hintertux, Start my ski brief, area cards → page; avalanche card → forecast; map tiles → map; "Set your stay" → place; Today → hometoday; nav | No stay known yet, so the top bar says "Set your stay" (and scrolls away with the page). The brief is turned on from a ski area page (part-3) |
| `homeoff-full` | Full length | The whole scroll | | Reference only |
| `row6-states` | States page | Row 1 = `homeoff`: forecast late, area without a score, could change, offline, broken (`row6-states.html?row=1`) | | Reference only. Rows 2 to 4 of the HTML still show the removed screens (homebefore, daysheet, restday): ignore them, they are not in the app |

Targets in other parts: page, map (part-1), forecast (part-2), hometom, place (part-4), hometoday (part-5), resorts, profile (part-7).

## Kit parts used in this part

No new kit part: the top pick card, the brief card, warnings, area cards and map tiles of parts 1, 4 and 5; the nav avatar's neutral pose (`kit/nav-avatar.md`, art `assets/char-nav-1-neutral.svg`). The kit folder still holds `kit/trip-countdown.md`, `kit/snow-news.md`, `kit/week-timeline.md`, `kit/day-sheet.md`: they belong to the removed screens, do not build them. `kit/rest-day.md` stays (part-8's off-season Home reuses its card).

## Open points (product and data, not design)

- Ski days: optional, edited in Settings; when all ski days are past, does the brief go back to every evening? To confirm.
- Places, dates and numbers are example data.

## Changed since delivery 2026-11-02

New part: nothing to migrate.
