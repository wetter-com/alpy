# Screens: Ski brief activation from the ski area page

Part `part-3`, package date 2026-11-02. Frame 360 x 800 dp, Android, light. Open `screens/<id>.html` in Chrome; images in `renders/<id>@2x.png`. Taps into other parts name the target id; those screens come in their part package.

## Row 3: ski brief activation (approved)

Flow: ski area page (`page`, part-1) → "Start my ski brief" on the "Get your ski brief" card → `stay` → `optin` → Android notification dialog → `pageon`. Nothing personal is asked before this point; the stay is asked only here.

| Id | Screen | What it does | Taps (data-to) | Notes |
| --- | --- | --- | --- | --- |
| `stay` | Where are you staying? (sheet over `page`) | Asks the place the brief picks areas within reach of. Elevated search bar ("Village, hotel or address"), "Use my location" (library Filled S) right under it, "Near Hochzillertal" with three outlined place tiles; the picked tile has a 2 dp outline and a check; Continue (Filled L) disabled until a pick | Continue → optin; drag down or Back → page | One sheet colour: white (D214). Typing works without location permission. Places beyond reach show as a disabled tile with the reason, or the Empty state when nothing within reach matches. States: results, no results, location found, denied, offline in `row3-states` |
| `optin` | Know tonight where to ski tomorrow (sheet over `page`) | The one opt-in (D38): the evening spot with two labels on the art, "19:00 every evening" and "06:30 only if conditions change"; "For your stay in Kaltenbach."; Turn on my ski brief / Not now | Turn on my ski brief → Android notification dialog (Android 13+) → pageon; Not now → page | No freshness inside brief content (D11). Activation fails (offline, server): snackbar with Retry, nothing shows as on (`row3-states`) |
| `pageon` | Ski area page, brief on | `page` unchanged except the brief card: flat green disc + "Ski brief on", "Where to ski tomorrow, for your stay in Kaltenbach.", 19:00 / 06:30 rows, "Open tomorrow's brief ›"; snackbar "Tomorrow's brief is ready" (activated at or after 19:00) | Open tomorrow's brief → brief; rest as on page | Before 19:00: no link, snackbar "Your first brief arrives tonight at 19:00" (`kit/brief-on.md`). Notifications denied: amber disc + "Your 19:00 brief can't reach you", Filled "Turn on notifications" (`row3-states`) |
| `pageon-full` | Full length | The whole scroll of `pageon` | | Reference only |
| `row3-states` | States page | Every stay, opt-in and brief card state above | | Reference only |
| `row3-kit` | Kit cells | Flat status discs (on, alert) at 1x and 4x, in use | | Reference only |

Targets in other parts: page, forecast, lifts, pistemap, sun3d, map (parts 1 and 2), brief, hometom (later parts).

Changed in part-1 by this row: the `page` weather card shows Sun / Feels like / Gusts (no "Next snow", D216) and the webcam section is "Live cams" with a Live badge and no times (D217).

## Kit parts first used in this part

Brief sheet: content groups, elevated search, place tiles with the selection check, opt-in art labels (`kit/brief-sheet.md`); brief card on, before 19:00, notifications denied, flat status disc (`kit/brief-on.md`). CSS in the ROW 3 block of `kit.css`.

## Open points (product, not design)

- Is the brief global (all areas within reach of the stay) or tied to the area it was started from? The "on" card sits on the area page.
- Does the brief run all season until turned off? A stay has no dates.
- "Not now" keeps the stay that was entered.
- Live cams: at night a resort feed is dark or shows the last image; the stand-in photos are daylight (stale state "Image from 16:45" without the badge, `kit/webcam.md`).
- Village names and the notification examples are example data.
