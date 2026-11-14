# Season moments (Profile) (RETIRED)

**RETIRED 5 Nov 2026 (row 7 finish, D257):** the Profile shows the game (kit/game-profile.md); real-world season stats are deferred (journal 22). Not used by any screen, state or kit cell. CSS kept only in the HISTORY sub-block of the kit.css row 7 block (for review/profile-mid-full.html and the 4 Nov review files); it never moves into the Styleguide. Text below = history.

Proposed DS addition (4 Nov 2026, row 7 rework after D248, direction approved D250; states 4 Nov; fix round 4 Nov: V2, V3, M8, M9) · CSS `kit.css` (ROW 7 + "Row 7 states") · screen `profile` · states `review/row7-states.html?row=2` (renders/row7-states-2@2x.png) · every tile state `review/row7-kit.html` · gallery `kit.html#row7`.
Why: light, honest gamification (D101, D248): four illustrated moments earned from real data, each with an anticipation hook from the forecast, so Profile gives a reason to come back and ski more. Never a badge wall, no friends, no vertical metres (D246).

## Anatomy
```html
<section class="kit-home-section">
  <div class="kit-section-head"><h2 class="kit-section-head__title">Season moments</h2><span class="kit-section-head__count">0 of 4</span></div>
  <ul class="kit-moments">
    <li class="alpy-card kit-card--page kit-moment kit-moment--soon" aria-label="(spoken)">
      <span class="kit-moment__art"><img src="…/spot-morning-update-light.svg" alt=""></span>
      <span class="kit-moment__name">Bluebird day</span>
      <span class="kit-moment__rule">A Great ski day under blue sky</span>
      <span class="kit-moment__status"><span class="kit-moment__label">Next chance</span><span class="kit-moment__value">Tomorrow · 7 h sun</span></span>
    </li>
    <li class="alpy-card alpy-card--splash kit-moment kit-moment--earned">
      <span class="kit-moment__art"><img …><span class="kit-status-disc"><span class="alpy-icon alpy-icon--check"></span></span></span>
      … <span class="kit-moment__label">Earned</span><span class="kit-moment__value">Sat 12 Dec</span> …
    </li>
  </ul>
  <div class="kit-section-foot"><span class="alpy-freshness alpy-freshness--updated">…Forecast · 17:00</span></div>
</section>
```
| Part | Spec |
| --- | --- |
| Section | `kit-home-section` "Season moments" + `kit-section-head__count` "0 of 4" (Label/Medium `alpy-on-surface-secondary`, tabular) |
| Grid `kit-moments` | 2 × 2, columns `minmax(0, 1fr)`, gap 12; a list (`ul`), each tile a `li` |
| Tile `kit-moment` | page card (`alpy-card kit-card--page`, white, Elevation/1, corner large), padding 16, gap 2 |
| Art `__art` | a library spot (D178: frameless, soft disc, shapes break out), 80 wide, nudged 4 up and left, 8 under it |
| Name `__name` | Title/Medium `alpy-title` |
| Rule `__rule` | how it is earned, Body/Small `alpy-on-surface-secondary`, two lines kept (min-height 32) so the statuses of a row align |
| Status `__status` | after a hairline (1 dp `outline-variant`, 12 above and below): ONE shape on every tile (D216): label Label/Small `on-surface-variant` over the value Title/Small ink, gap 2 |
| Progress `__bar` | Sun chaser only: 5 segments (one per sunny ski day), 6 high, gap 4, corner full, `alpy-chart-grid`; reached = `alpy-chart-sun` (decoration: the value "4 of 5" says it) |
| Earned tile `--earned` | the lit tile: library Splash card (warm glow) + `kit-status-disc` success (24, `alpy-success` with the white `check`, D229) on the spot's lower right, 2 dp white ring; the label in `alpy-success`, Label/Small prominent, WITHOUT a second check (V3: one check per tile, the disc; the word and the disc carry "earned", never colour alone) |
| Forecast age `kit-section-foot` | under the grid, the row 5 section foot: Freshness "Forecast · 17:00" (the age of every "Next chance" value, M9); offline "Saved · 17:00" (fallback); not shown when no tile has a forecast value (no ski days set) |

## Moments
| Moment | Spot | Earned when | Next chance |
| --- | --- | --- | --- |
| First ski day | library `spot-plan-ready` | your first ski day of the season has passed | "Coming up · Sat 12 Dec": the date, the same shape as "Earned · Sat 12 Dec" (V2: the hero already says "tomorrow") |
| Bluebird day | library `spot-morning-update` | a Great day score (band 7+, D164 placeholder) and sun (≥ 6 h in lift hours) at your area on a ski day | from the forecast of your areas on your next ski days: "Tomorrow · 7 h sun" |
| Powder day | library `spot-fresh-snow` | 20 cm of new snow in the morning report of your area on a ski day | "Mon · 10 to 20 cm" (the snow forecast for the night before; always a range, as the Weather tab's "Next snow", M8) |
| Sun chaser | session `spot-sun-shade` | 5 sunny ski days (≥ 6 h of sun in lift hours) this season | progress "So far · 0 of 5" + 5 segments |

## States (built 4 Nov: `review/row7-states.html?row=2`, `review/row7-kit.html`)
| State | Label · value |
| --- | --- |
| Coming up `--soon` | "Coming up" · "Sat 12 Dec" (the date, V2) |
| Next chance, soon `--soon` / later `--later` | "Next chance" · "Tomorrow · 7 h sun" / "Mon · 10 to 20 cm" / "Sun · 20 to 30 cm" (the day, then why, in the same shape on every tile; snow always a range, M8) |
| So far `--progress` | "So far" · "0 of 5" / "4 of 5" + segments |
| Earned (lit) `--earned` | "Earned" · the date "Sat 12 Dec"; just earned: "Today" (the state "a moment just earned", Sat 12 Dec 19:41: 1 of 4) |
| Earned again | "Earned 2 times" · "Sat 23 Jan" (the last date, no prefix: the same shape as the other dates, M8; spoken "last on Saturday 23 January") |
| No ski days set `--open` | no status at all: name, art and rule only (what can be earned); ONE quiet line under the section head says why: `calendar_today` + "They count on the ski days you set." (`kit-could-change--pending` look, not interactive); no forecast age under the grid |
| No forecast (next chance unknown) | "Next chance" · "Not known yet" (not drawn; the forecast broken state of Home applies) |
| Offline | the saved forecast; the screen's offline banner says "Next chances are from the 17:00 forecast."; the foot under the grid reads "Saved · 17:00" |
Tiles are NOT interactive in this round (no detail sheet designed): no hover, pressed, focused or disabled state. A missed chance moves on quietly (clouds came: "Tue · 7 h sun"), never "missed".

## Accessibility
Each tile one spoken label: "Bluebird day: a great ski day under blue sky. Next chance tomorrow: 7 hours of sun forecast at Hochzillertal." / "First ski day: ski your first day this season. Coming up on Saturday 12 December, tomorrow." / "First ski day: earned today." / "… Counts once you set ski days." Art `alt=""`. Earned is never colour only (check + word). Contrast on white: name 10.5:1, rule 9.9:1, label 6.3:1 (a label, not data), value ink; earned label `alpy-success` 8.2:1.

## Compose / iOS
Compose: `LazyVerticalGrid(GridCells.Fixed(2), horizontalArrangement = spacedBy(12.dp))` or a `FlowRow`; `MomentTile = Card(colors = if (earned) splash else page) { Box { Image(spot); if (earned) StatusDisc } ; Text(name); Text(rule, minLines = 2); HorizontalDivider; Text(label); Text(value); if (progress) SegmentBar }` with `Modifier.semantics(mergeDescendants = true)`; under the grid `Freshness("Forecast · 17:00")`. iOS: `LazyVGrid` with two flexible columns, `.accessibilityElement(children: .combine)`.

## Data calls (D250, Rajat and Falco, to confirm)
- A moment counts on a ski day you set (no GPS). Which area counts that day: Claude's proposal any of your areas; alternative the area of that evening's brief top pick.
- Powder = 20 cm in the resort website's morning report; sunny = 6 h of sun or more in lift hours (weather API); Great = the day score band 7+ (placeholder, D164).
- The next chance comes from the forecast of your areas on your next ski days, up to 7 days ahead (D244).
- Season snow on "Your areas" (the line "180 cm new snow this season") needs the daily reports stored for the season; example totals sit at or above the depth on top (M16); missing history shows "Season snow not reported yet" (state built).
- The Sun chaser spot (`spot-sun-shade`, the 3D map card spot) reads stronger than the three library spots and means the 3D map elsewhere (QA V4): Erfan's call (reuse a library sun spot, or lighten this one).
- Tiles look like cards but are not interactive (QA E12): kept until a detail sheet is decided.

Changelog: 4 Nov rework (D248): four moments replace the season charts. 4 Nov states: `--open` (no ski days), "Earned · Today", the quiet line above the grid. 4 Nov fix round: "Coming up · Sat 12 Dec" (V2), one check per earned tile (V3), snow as a range and "Earned 2 times · Sat 23 Jan" (M8), the forecast age under the grid (M9).
