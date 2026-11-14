# Week timeline

Proposed DS addition (3 Nov 2026, row 6, main state only) · CSS `kit.css` (ROW 6) · screens `homebefore`, `daysheet` (behind).
Why: D123: the days before the first ski day as a timeline: one borderless white card, date badges joined by a line, rows tappable.

## Anatomy
Section "This week" (kit-home-section) with Freshness "Forecast · 06:00" in the head; a page card list (`kit-card--list`, padding 4 0); library two-line List items without dividers (the line joins them):
| Part | Spec |
| --- | --- |
| Date badge `.kit-date-badge` | leading slot, 48 x 52, corner 12, 1 dp `outline` (the M3 boundary role, QA V2), white; weekday Label/Small `on-surface-variant` over the date Title/Medium tabular. `--first` (the first ski day, the goal): `alpy-title` fill, `on-primary` text. No other modifiers (the brief row uses the plain badge) |
| Line | 2 dp `outline` (slate-400, a continuous visible line, QA V2), drawn by the badge (`::before` up, `::after` down, (72 − 52) / 2 = 10 each) so the row's state layer stays free; none above the first badge, none below the last |
| Text | headline Title/Medium `alpy-title`, supporting Body/Medium; where only (D242) |
| Trailing | flat weather icon 32 (session `assets/weather-flat/`), then the chevron for a tappable row; a row without a target keeps the chevron's footprint (`.kit-week__gap`) so trailing icons align |
| Note | one quiet line under the card (kit-could-change look): "The weekend forecast can still change." |

Rows in the main state: Fri 11 "Your first brief at 19:00 / Where to ski on Saturday" (not interactive: nothing to open yet), Sat 12 `--first` "First ski day / Sunny at Hochzillertal" (`d_100`) → daysheet, Sun 13 "Ski day / Clouds at Hochzillertal" (`d_130`, plain cloudy, QA Q1) → daysheet (same template). No day score beyond tomorrow (D116).

## States (built 4 Nov 2026: `review/row6-kit.html`, `review/row6-states.html` rows 2 and 3)
| State | Change |
| --- | --- |
| Healthy (main) | as above, section Freshness "Forecast · 06:00" |
| Row hovered / pressed / focused | library List item states on the interactive rows (8 % / 10 % layer, ring); the line stays (drawn by the badge) |
| Outside the forecast range (12 days ahead) | section "Your trip" (they are not this week, and the brief row is not a ski day; QA M10), no Freshness, no weather icon, supporting line "Forecast comes Sat 5 Dec" (QA M1) (the forecast reaches 7 days ahead: assumption, Rajat); rows still open the day sheet ("Too early to tell"); no note |
| The day before (Friday) | rows start with Saturday (the brief tonight is on the countdown card) |
| Forecast late | section Freshness degraded "Forecast · Mon 17:00" (the last run; runs are 06:00 and 17:00; the weekday, not "yesterday", in every age line, QA M2) |
| Offline | section Freshness fallback "Saved · 06:00" (one saved wording, QA M4) |
| Broken (no forecast, nothing saved) | rows keep date, badge and headline (the days are yours, not forecast data), supporting line "No forecast right now", no weather icon; section Freshness broken "Forecast not loading" (as row 5); the could-change note is hidden; rows still open the day sheet (its broken state). QA Q4 |
| More ski days than this week | the week ends Sunday, later days appear the next week |

Compose: `LazyColumn` items `ListItem(leadingContent = { DateBadge(day, date, first) }, …)`, the line in `DateBadge` via `drawBehind`. iOS: `List` rows with the same badge.
