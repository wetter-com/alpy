# Ski area page: page scaffold, page card, brief activation card

Proposed DS addition, approved with row 1 on 29 Oct (D184; moves into the Styleguide and the Figma library with the rest of the kit at the end of the build) (28 Oct 2026, order reworked 29 Oct, D172; lower half reworked in the QA fix round, D173) · CSS `kit.css` (ROW 1 · SKI AREA PAGE) · gallery `kit.html` · screen `screens/page.html` (full length: `review/page-full.html`, `renders/page-full@2x.png`).
Why: the third level of the map flow (22 Oct part 4): should I go here tomorrow, and when; weather, webcams, official data, the way into the piste plan and the 3D sun, and the brief activation.

## Page scaffold (`.kit-page-app`, `.kit-scroll`, `.kit-hero--area`)
| Part | Size | Token |
| --- | --- | --- |
| Page | frame background | `background` (slate-50) |
| Hero art | top 160 (`card-media`, a fifth of the frame), library `first-sun-hero-top-light.svg`, crop 50 % 62 %; light veil under the status bar (64), fade into the page over its last 64 | art, `background` |
| Top app bar | Small, pinned, transparent at rest (`.is-scrolled` once scrolled): Back, spacer, favourite Icon button (filled heart `--kit-favourite`, toggles), Share | library Top app bar |
| Scroll body | padding 160 16 (nav + inset + 32); column gap 16; children never shrink | |
| Title block | library Screen header: area name Headline/Large, one subtitle line (valley, country, the place you start from) | |
The title starts where the hero has faded: no text on art. The frame shows the first 800 dp; the page scrolls under the pinned top bar.

## Page card (`.alpy-card.kit-card--page`)
The library Card on white with no edge and Elevation/1 (D116, D118, D119). The library Elevated card is the 93 % glass float for scenes and is not used on app pages.
| Part | Size | Token |
| --- | --- | --- |
| Body (`.kit-card__body`) | padding 16 16 8 (8 so a closing Text button keeps its 48 target inside), gap 12; `--even` padding 16 | |
| Context row (`.kit-card__row`) | context Label/Small Prominent left, Freshness line right | `on-surface-variant` |
| Card title (`.kit-card__title`) | Title/Medium | `alpy-title` |
| Edge Text button (`.kit-button--edge`) | library Text button S, label aligned with the content edge (−12 start margin), optional trailing chevron | `on-surface` |
| Section head (`.kit-section-head`) | Title/Medium + trailing note (Freshness line) or Text button, inset 4 | `alpy-title` |

## The day card (composition, no new part)
Context "Tomorrow, Saturday" + Freshness "Forecast · 17:00"; Day score pill L (`kit-day-score--start`, hugs its content) ("8.2 Great ski day"); hour strip (`hour-bars.md`); edge Text button "What makes a great ski day ›" (opens the inline explainer, `map-sheet.md`).
The day sits in the context line, not after the pill: pill L plus "· Saturday" needs about 340 dp and the card has 296. Copy system C stays: the day is always next to the score.
States: as the top pick header (`map-sheet.md`): could change (Freshness `--degraded` + a `--could-change` Data state banner above the strip), cached (`--fallback`), broken (pill None "No forecast for tomorrow yet", no strip, D137).

## Brief activation card (`.alpy-card--splash.kit-brief-cta`)
The library Splash card (brand moment) with: title "Get your ski brief" Title/Large, one line "Where it's best tomorrow, every evening at 19:00." Body/Medium, the library spot `spot-evening-brief-light.svg` (88 wide) on the right, then the screen's one Filled M button "Start my ski brief" (full width) → `stay`. After activation the card turns into the "Ski brief on" row (`pageon`, row 3).
States of the button: library (hover, pressed, focus, disabled not used).

**Second brief-template card on a screen** (3D map card, D179): it uses the Outlined M button (library `buttons.md`, `--outlined`), full width, because the screen's one Filled action is taken by the brief card (D21). Same Splash card, gradient (warm top left, blue bottom right), padding, spot size and rhythm; nothing else changes. Interaction states of the button come from the library (hover 8 %, pressed 10 %, focus ring; disabled not used: the entry is always available).

### 3D map card: data states
The card shows no forecast values, only a pitch, so it has no Freshness line. Copy changes with the sun forecast; the button always opens `sun3d`, which shows the details and explains.
| State | Title | Body | Button |
| --- | --- | --- | --- |
| Healthy | Follow the sun | Sunny slopes and terraces tomorrow, hour by hour. | Open 3D sun map → sun3d |
| No sun tomorrow (overcast all day) | No sun tomorrow | Cloudy all day. Explore the slopes in 3D anyway. | stays |
| Broken (sun path not computed) | Follow the sun | Sun times are not loading. | stays, still → sun3d |
| Fallback (cached sun forecast) | as healthy | as healthy: the sun path is geometry and does not age; a cached cloud forecast shows its age in `sun3d`, not here | stays |
| Could change | does not apply: no values on the card. If a value is added later (for example "sun until 14:00"), it takes the library Info chip `--could-change` | | |
The spot stays the same in every state (decoration, `spot-sun-shade.md`). Drawn in `kit.html` (#row1).

## Order on the page (D172)
Header · day card (answer: day score, hours, "What makes a great ski day ›") · brief card (the one Filled action, inside the first 800 dp) · then the sections in the order of the in-area bar, left to right = top to bottom:
1. **Weather**: Weather card (`weather-card.md`), whole card → `forecast`, hint "Hourly forecast ›" (was "Forecast and radar", D188); Live cams row (`webcam.md`, D217) 12 below it as part of the section, Live badge and place caption on every tile (no time under the tiles), each tile → `webcam`.
2. **Lifts**: official card → `lifts`, hint "All lifts ›" (`official-status.md`).
3. **Pistes**: official card → `pistemap`, hint "All pistes ›" (was "Piste map", D187).
4. **3D map**: Splash card + kit-brief-cta, spot-sun-shade (`spot-sun-shade.md`), Outlined M "Open 3D sun map" → sun3d (D179). Title "Follow the sun", body "Sunny slopes and terraces tomorrow, hour by hour." States: see the brief activation card section.
**One link pattern under the brief** (QA M5): every section card (Weather, Lifts, Pistes) is a Section link card (`link-card.md`): one whole-card target, icon + title + noun hint + chevron in the head, Freshness last; no foot Text buttons. Forecast cards are white and elevated; official cards are white and outlined, the source line ("Resort website · 16:40") carries the official signal (D173, D174: no mark). Same radius (16), padding (16) and gap (12) on every card.
Spacing: 16 between cards; 12 from the Weather card to the Live cams head, 24 from the cams to Lifts (proximity). No target appears twice on the page (except the bar, which is navigation).
Placeholder photos: Wikimedia Commons, CC BY / BY-SA (credits in `webcam.md`).

Compose: `Scaffold(topBar = TopAppBar, bottomBar = AreaNavigationBar) { LazyColumn(contentPadding = 16.dp, verticalArrangement = spacedBy(16.dp)) }`, cards `Card(colors = surfaceContainerLowest, elevation = 1.dp)`. iOS: `ScrollView` + `LazyVStack(spacing: 16)`, cards as rounded white containers with a soft shadow.

## Changed 4 Nov (D254): declutter, the page is an overview
Erfan: "the resort page is cluttered and looking overwhelming". Same lean approach as Home (D251). Supersedes the order and the day card above where they differ. CSS: `kit.css`, block `/* D254: ski area page declutter */` (end of file). Backup: `before_d254/`.
Page length (review full-length frame): `page` about 1,340 dp (was about 1,820), `pageon` about 1,315 dp (was about 1,860).

**Order:** header · day card · brief card · Live cams · Today on the mountain · Follow the sun. Still the in-area bar order (Weather = weather row + cams, Lifts, Pistes, 3D map).

| Element | Now | Was |
| --- | --- | --- |
| Subtitle | "Zillertal, Austria" | "Zillertal, Austria · lifts from Kaltenbach" (the valley station is in the cams and the Lifts tab) |
| Day card (`kit-day-card`, proposed DS addition) | Context "Tomorrow, Saturday" + Freshness; pill L + quiet help Icon button (`alpy-icon-button` + `kit-icon-button--quiet`, help icon, 48 target) that opens the explainer; lean hour strip (`strip(..., lean=True)`: Best chip, bars, axis); hairline (inset 16); ONE weather row: library List item two-line interactive, weather icon 32 (`kit-week__wx`), "Sunny until 14:00, then clouds" / "Feels like −12°, gusts 55 km/h", chevron → `forecast` | Colour key, lift bracket, Text button "What makes a great ski day ›"; separate Weather card |
| Brief card (`kit-brief-cta--compact`) | Spot 64 (was 88), 12 between parts; copy and Filled M unchanged → `stay` | Spot 88, gap 16 |
| Live cams | Unchanged (D217) | |
| Today on the mountain (`kit-today-card`, proposed DS addition) | Library Card outlined (official on white, D173) + `kit-card--list`: context "Today on the mountain" + ONE Freshness "Resort website · 16:40"; two library List items two-line interactive with drill chevron: gondola "**18 of 21** lifts open" / "Lifts run 08:30 to 16:00" → `lifts`; piste "**52 of 60 km** pistes open" / "Snow 45 to 160 cm, valley to top" → `pistemap` | Two official link cards (Lifts with the closed lift names, Pistes), two source lines |
| Follow the sun (`kit-feature-entry`, proposed DS addition) | Splash card with ONE drill-in List item: spot-sun-shade 56, title "Follow the sun" (Title/Medium, alpy-title), "Sunny slopes and huts, hour by hour", chevron → `sun3d`; min height 80 | Splash promo card, Title/Large, spot 88, Outlined M "Open 3D sun map" |

Data states of the new parts: SUPERSEDED by the drawn states, see "Data states, drawn (QA M3, 4 Nov)" at the end of this file. Old text kept for history: the day card keeps the top pick header states (could change, cached, broken: pill None, no strip, D137); the weather row takes the Freshness of the context row (one forecast, one age); broken forecast = the row says "Forecast not loading" with no chevron. Today on the mountain: stale = the Freshness line `--degraded` with its age, directory fallback = `--fallback` "Resort directory", broken = one row "Lift and piste status not loading" (no rows); the rows still open their tabs. The D251 loading, no-score and uncertain states stay parked (D254).
Compose: day card = `Card { Column { header; Row { DayScorePill; IconButton(help) }; HourStrip; HorizontalDivider(start = 16.dp); ListItem(weather) } }`; Today = `OutlinedCard { header; ListItem; ListItem }`; feature entry = `Card(splash) { ListItem }`.

## Changed 4 Nov 2026 (D255, D256): supersedes the D254 section where they differ
Drawn now (`page`, `pageon`): day card = context "Tomorrow, Saturday", pill + help icon, lean hour strip; NO weather row and no hairline (the Weather card is back as its own card, `weather-card.md`). Order: day card, brief card, Weather card, Live cams, `kit-today-card`, `kit-feature-entry`. `kit-today-card`: two ONE-line drill rows ("18 of 21 lifts open", "52 of 60 km pistes open"), no supporting lines, no Freshness on healthy data (source and age are screen-reader text, `kit-sr-only`). `kit-feature-entry`: "Follow the sun" only, no supporting line. Non-healthy data states keep their visible Freshness or banner (drawn: next section).

## Data states, drawn (QA M3, 4 Nov 2026)
Review file `review/page-states.html` (generator `gen_page_states.py`, which runs gen_row1.py's page source; `?row=1..5`), renders `renders/page-states-1@2x.png` to `-5@2x.png`. Healthy = `screens/page.html` itself. Rule: healthy shows no Freshness line (D256); every other state shows exactly ONE signal per card (its Freshness line in the context row or at the card's foot) or ONE library Data state banner for the whole page (offline). No new parts: library Freshness kinds, Data state banner, Snackbar; kit `kit-could-change`, `kit-day-score--none`, `spot-no-sun-light.svg`.
| Part | State | What changes |
| --- | --- | --- |
| Day card | Could change | one quiet line under the strip (`kit-could-change`, help icon): "Wind could come before 13:00." (D197) |
| Day card | Forecast late (degraded) | context row Freshness `--degraded` "Forecast · 11:00" |
| Day card | No day score yet (D137) | pill `kit-day-score--none` (default size, remove icon) "No day score yet"; no number, no strip, no help icon; the rest of the page as healthy |
| Weather card | Forecast late / stale | Freshness `--degraded` "Forecast · 11:00" closes the card (same forecast as the day card, each card says its own age) |
| Weather card | Not loading (broken) | head kept; summary and tiles replaced by Freshness `--broken` "Forecast not loading"; the card still opens `forecast` |
| Today on the mountain | Lift page stale | context row Freshness `--degraded` "Last update 09:10"; rows keep the last counts; "not updated since 09:10" in the rows' accessible names |
| Today on the mountain | Ski area directory (fallback) | context row Freshness `--fallback` "Ski area directory"; rows "**21** lifts", "**60 km** of pistes" (no open counts) |
| Today on the mountain | Not loading (broken) | context row Freshness `--broken` "Not loading"; rows "Lifts", "Pistes" (names only), still open their tabs |
| Follow the sun | No sun tomorrow | spot `spot-no-sun-light.svg` (D183), title "No sun tomorrow"; still → `sun3d` |
| Follow the sun | Offline | two-line row: "Follow the sun" / "Opens when online" (Home map tile line); tap = library Snackbar "The 3D map opens when you're back online" |
| Whole page | Offline | ONE `alpy-data-banner--offline` under the title, "You're offline. Saved at 18:40."; cards keep saved values, no Freshness lines; webcams lose the Live badge (saved stills, age = the banner's) |
Weather card "could change" and the sun entry "broken" (sun times not loading) are not drawn: not asked in M3; they follow `weather-card.md` (quiet line, D197) and the 3D map card table above (title kept, still → sun3d).

## Changed 5 Nov 2026 (D268)
- `kit-feature-entry`: a plain sun (`kit-feature-entry__sun`, flat weather icon d_100, 48 dp) instead of the spot illustration; title "Follow the sun" and one line "Sunny slopes on the 3D map" (`kit-feature-entry__line`, on-surface). No sun tomorrow: cloud-only icon d_130, "No sun tomorrow" / "See the slopes in 3D".
- `kit-today-card` states: no visible source label for stale or directory data (the rows carry the state; screen readers hear the source and age); "Not loading" stays.

D269 (5 Nov): the entry line is ONE line, never wraps (`white-space: nowrap`): "Sunny slopes on the 3D map"; no sun: "See the slopes in 3D"; offline: "Opens when you're online".


## Changed 12 Nov (D380): scroll behaviour
See `kit/scroll-behaviour.md`: the bottom nav bar and the brief's Share bar are sticky; Home's place bar and the ski area page's Back and favourite scroll away with the page.
