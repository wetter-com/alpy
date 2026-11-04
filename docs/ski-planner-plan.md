# Ski planner ("alpy" design) – implementation plan

Source: UX team's *User Journey.pdf* (9 phases, problems P1–P20 / opportunities O1–O20) and
*MoodBoard.pdf* (4 visual versions of Onboarding, Resorts, Resort detail, Evening brief,
Morning update, Insights). Decisions taken on 2026-10-06 (user had no preference, defaults applied):

- Visual direction: **MoodBoard version 3** ("real imagination": photo backgrounds, navy ink,
  warm cards, frosted glass). Switched from version 2 on 2026-10-09 at the user's request.
- Name: **Alpy** (renamed 2026-11-04; application ID and `snowthority.*` keys unchanged); icon stays; screens follow the alpy design.
- **3D map**: the evaluated prototype (MapLibre GL JS, `prototypes/ski-3d-map`) runs bundled inside a
  native Compose screen (WebView + JS bridge). Native MapLibre has no stable 3D terrain on Android yet;
  the bridge keeps the map swappable later.
- The planner is the app's start experience. The earlier wetter.com-style list stays in
  `:feature:ski` (`list/`) for the main-app integration but is no longer shown.
- **All data is mocked** (`planner/data/MockSkiData.kt`) behind `PlannerRepository`, so the real
  API can replace it without touching screens.

## Scope (journey → screen)

| Phase | Journey item | Status in design | Screen / component |
|---|---|---|---|
| 1 Pick resort | O1 match resorts to the group's skill, difficulty mix, altitude, sun | Decided | Resorts (best-match sort, filters, match reasons) |
| 1 | O2 two similar resorts next to the favourite | New idea | Resort detail · "Similar resorts" |
| 1 | Data risk: not a live resort | – | "No live status · basic data" label |
| 2 Set up | O3 sample brief, explain, ask for notifications | Decided, key moment | Onboarding (trip, group, sample brief, notifications) |
| 2 | O4 general mode until a trip is set | Decided | Brief tab "Snow near you" |
| 3 Countdown | Countdown card, forecast range when uncertain | In app | Brief tab countdown card |
| 5 Evening 19:00 | O9 brief: where, when, why + data freshness | Decided, key moment | Evening brief + "See day plan" |
| 5 | O10 summit vs valley, sun and shade by hour | Decided | Insights |
| 5 | O11 share the plan in one tap | New idea | Share action on the brief |
| 6 Morning 07:00 | O12 only what changed overnight, readable in the notification | Decided, key moment | Morning update + notification |
| 6 | O13 leave-by time from travel time and first lift | Decided | Brief / day plan |
| 7 Ski | Today's plan and live lifts | In app | Day plan |
| 7 | O16 time left to reach the last lift home | New idea | Day plan banner |
| all | Map with pistes, lifts, livecams, cloud shadows | Prototype approved | Map tab |
| all | Data freshness labels (live, x min ago, fallback, could change, degraded) | Data risk row | `FreshnessChip` everywhere |

Not in scope (parked or no data source): daily countdown push (O5), packing checklist (O6),
arrival card and travel time from hotel (O7, O8), lift-closure alerts (O14), offline mode (O15),
day stats, gear reminder, trip recap, first-snow alert (O17–O20), accommodation, lift queues.

## Architecture

```
:feature:ski
  planner/data        models, PlannerRepository (interface), MockSkiData, PlannerStore (prefs)
  planner/designsystem  colours, type, cards, chips, FreshnessChip, WeatherGlyph, charts,
                      PlannerGlass (Haze backdrop blur, PhotoHeaderScreen, glass pills/circles)
  planner/onboarding  welcome → trip → group → sample brief → notifications
  planner/home        bottom navigation: Brief · Resorts · Map · Profile
  planner/brief       brief tab (general, countdown, evening, morning, ski day; evening brief and
                      morning update are shown inline in the tab), day plan
  planner/resorts     list with search, filters, best-match sort
  planner/detail      resort detail
  planner/insights    summit/valley temperature, snow, wind limit, sun and shade
  planner/map         WebView map host, JS bridge, native sheets (livecam, lift, piste)
  planner/profile     trip, group, notifications, demo clock, data sources
  planner/notify      notification channels, daily workers (19:00 brief, 06:30 morning update)
assets/map            bundled map (index.html, app.js, clouds.js, data, vendored MapLibre GL JS)
```

Demo clock: Profile lets testers switch between *countdown*, *evening* and *morning* so every journey
phase can be shown without waiting for the real time of day.

## Verification

Unit tests for the mock repository and best-match ranking; build both flavors; run on the
Pixel emulator and screenshot every screen against the moodboard.

## Status (2026-10-06)

Implemented in `:feature:ski/planner` and verified on the Pixel emulator (mock flavor):
onboarding (4 steps + welcome), Brief tab in all five phases (general, countdown, evening, morning,
ski day), evening brief, morning update, day plan, Resorts (search, filter chips, filter sheet,
best-match sort with reasons, favourites), resort detail (stats, summit hourly, live lifts, difficulty
mix, similar resorts), insights (7-day snow, summit vs valley temperature, wind limit, sun and shade),
3D map tab (embedded MapLibre, layers, lift list, ride-along, livecam and lift/piste sheets, cloud
shadow timeline), profile (trip, group, notifications with test buttons, demo clock, data sources),
daily notifications via WorkManager with deep links into the brief and morning update.

Unit tests: `PlannerLogicTest` (journey phase per date and time, best-match ranking, leave-by time,
mocked lift names exist in the bundled map data).

Open items:
- UI texts are English and inline in Kotlin; move them to `strings.xml` before translation.
- Replace `MockPlannerRepository` with the API implementation (same interface).
- Real cloud-shadow source in `assets/map/clouds.js` (`CloudShadowProvider`), real livecam streams.
- Licensed satellite imagery and self-hosted map fonts before release.
- Lift open/closed on the map is matched by lift name to the mock data; needs stable IDs from the API.

## Status (2026-10-09) – version 3 and flow

Look:
- Photo headers per screen (`res/drawable-nodpi/planner_bg_*.webp`) taken from MoodBoard.pdf page 3 by
  `scripts/design/extract_backgrounds.py`. The baked-in UI was removed by inpainting, so a few soft
  smudges remain; they sit under the glass elements. Replace with the original photos from the design
  team (and confirm their licence) before release.
- Frosted glass ("Apple blur") with Haze 1.7.3: floating tab bar, top bars, search, map panels, and a
  frosted status strip that fades in on scroll. Blur needs Android 12+; older devices get a tinted scrim.
- Navy ink, warm cards, ExtraBold titles, charts restyled to the moodboard.

Flow:
- Bottom tabs keep their own back stack (state saved and restored per tab).
- Evening brief and morning update open inline in the Brief tab (notification deep links switch the
  phase), instead of separate screens. Phase changes start at the top of the page.
- One shared map WebView, created only when the Map tab is first opened (faster start).
- Onboarding: system back steps back; duplicate date options removed.

Emulator note: if the Pixel emulator hangs on start ("System UI isn't responding"), cold boot it with
`emulator -avd Pixel_10_Pro_XL -no-snapshot-load`.

## Review pass (2026-10-10)

Design (checked side by side with MoodBoard.pdf version 3): dark status bar icons over light photos,
48 dp glass buttons and pills, compact three-step evening timeline, "11 → 15 cm" change lines with an
outline gondola icon, the lift to watch shown in the collapsed lift list, round temperature axis steps,
filter badge counting every active filter, card glow warm top-left and cool bottom-right.

Fixes from the code review:
- Map view state (selected resort, camera, 3D, layers) lives in `MapBridge` with the WebView: tab switches keep
  the user's camera, "Open 3D map" always re-centres, the switches always match the page. The WebView pauses
  in the background; malformed map events are dropped instead of crashing.
- Notifications: one-shot work chained to the exact next 19:00 / 06:30 (time-zone and DST safe), posted only
  when the brief is due for the trip; "Restart set-up" cancels them. Tapping one no longer recreates the app,
  and the deep link is applied once.
- Brief tab re-checks its phase every minute; evening/morning labels name the trip's ski day (`briefDay`).
- "Change trip" starts from the saved trip, group and notification choices and returns to the tabs as they were.
- Dates are formatted in English to match the English UI copy (switch with the move to `strings.xml`).
- Accessibility: tab roles, switch rows, selection states, stepper and favourite labels, chart descriptions.
