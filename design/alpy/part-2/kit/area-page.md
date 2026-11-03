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
