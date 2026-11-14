# Last lift home: lift timer, card, countdown, ride rows

**Proposed DS addition** (2 Nov 2026, row 5; reworked 3 Nov, D237; polished 3 Nov, D238; fix round 3 Nov, `review/row5-rework-qa.md` Q1 to Q3, V1 to V8, M7, M8; IA ring 3 Nov, D239) · CSS `kit.css` (ROW 5, "Polish 3 Nov") · screens `live` (card), `lastlift` (countdown + ride rows) · main states `review/row5-rework.html` (`renders/row5-rework@2x.png`) · data states `review/row5-states.html` (rows 3 and 4, `renders/row5-states-3@2x.png`, `-4@2x.png`) · every part and interaction state `review/row5-kit.html` (`renders/row5-kit@2x.png`) · gallery `kit.html#row5`.

Why: the last ride down decides when the ski day ends (journal O16: the push goes out at lunch time, not on the move). D236: a countdown and the last ride times of the lifts that take you down, one way into the 3D map; no numbered route, no piste numbers (D191, D192). D237: the countdown is a VISUAL, the IA's ring timer improved, never an illustration. D238: the type around the ring is composed as one unit with it (no tiny centre text, no floating "left", no text squeezed beside the ring); the last 30 minutes are RED (error role), never amber. D239: the ring centre as the IA ring (`reference/ia-timer-ring.png`): ONE compact bold value over ONE small line; the deadline (16:00) is the biggest and first thing, the ring supports it; red only on icons and titles, never on description or instruction lines; under 30 min the value AND its line turn red together.
History: the sunset-spot card (2 Nov) in `before_row5_rework/`; the first ring version (D237: 112 ring with tiny centre text, catch line squeezed beside it, centred lines on `lastlift`, amber under 30 min) in `before_row5_polish/`; the polish (D238: 128 ring next to a Data/Large 16:00, two heroes; two stacked headings under the ring) in `before_row5_fix2/`; the fix round (176 ring as the one hero, "3 h 20 min" with mixed-size units, end labels "08:30 Lifts open" / "16:00 Your last lift", red answer lines) in `before_row5_d239/`.


## Changed 11 Nov 2026 (D368 (6), D369: the 11 Nov design review) · read this first
Alpy cannot work out a way down or alternatives from your position, so Last lift home is **only the last ride down to the valley station**: the last gondola or cable car down, no chain of lifts ("Catch Hochzillertal II, then Hochzillertal I" is gone), no alternatives. Written by `d368_c.py` (run by `d368.py`, the last step of `build.py`).
- **Section 2, the card (`live`):** kept: the head "Last lift home" with the gondola icon and the chevron, the deadline first and biggest (Data/Large), the lift timer S 112 beside it, the tear, the whole card one target, every state. Changed: the label "Last ride down" (directory: "Usual last ride down") over **16:15** (Hochzillertal I, the valley gondola; example data); under the tear one line, "**Hochzillertal I** to Kaltenbach" (the lift Title/Small); under 30 min the red disc and "**Head down now**" over "Hochzillertal I to Kaltenbach" (words in ink, D239). The card opens **Lifts** (`data-to="lifts"`), whose top answers the same question (valley to mountain, kit/visual-facts.md 1c). Accessible name: "Last lift home: last ride down 16:15, Hochzillertal I to Kaltenbach. 5 hours 31 minutes left. Opens Lifts."
- **Section 1, the ring:** the full circle is now **the valley lift's day**, its first ride up (08:30) to its last ride down (16:15): 465 min. At 10:44 "5:31" (dash 256.3 of 360). Under 30 min unchanged (red arc, value and line; never shorter than 12 degrees); the review cell's clock moved to 15:51 so it still shows 24 min left.
- **A lift down closes (14:10, Hochzillertal II):** the closure card names it; the last lift card does not change (the last ride down is still Hochzillertal I at 16:15). Open call: the valley lift itself closes (no last ride down to show) is not designed.
- **After the last ride (16:40):** "Lifts closed for today" / "The last ride down left at 16:15." (the accessible name keeps "to Kaltenbach"); opens Lifts.
- **The 12:30 push:** "Last ride down 16:15" / "Hochzillertal I to Kaltenbach." → Lifts.
- **Sections 3 to 5 (countdown card, ride rows, action) left the app** with the `lastlift` screen (file kept, marked "out of the app"; no screen links to it). The countdown section is gone from `review/row5-kit.html`; the `lastlift` row and the 3D map entry from it are gone from `review/row5-states.html`; record in `Sessions/2026-11-11_meeting-changes/before/C-html/`.

## 1. Lift timer (`kit-lift-timer`)
What the ring measures (D192, call to confirm): **today's lift day**, from the first lift up (08:30) to your last lift (16:00: the last ride of the first lift down from where you are). The full circle is the whole day, the deep blue arc is the time LEFT, drawn from 12 o'clock clockwise (it shrinks back to 12 as the day runs out). The centre says the same in one value: "5:16" over "h left" (D239, the IA ring).

```html
<div class="kit-lift-timer [kit-lift-timer--l] [kit-lift-timer--soon]" role="img" aria-label="5 hours 16 minutes left. Today's lift day runs from 08:30 to your last lift at 16:00.">
  <svg viewBox="0 0 100 100" aria-hidden="true">
    <circle class="kit-lift-timer__track" cx="50" cy="50" r="45" stroke-width="8"/>
    <circle class="kit-lift-timer__left"  cx="50" cy="50" r="45" stroke-width="8" pathLength="360" stroke-dasharray="{a} 360" transform="rotate(-90 50 50)"/>
  </svg>
  <p class="kit-lift-timer__centre"><span class="kit-lift-timer__value">5:16</span><span class="kit-lift-timer__unit">h left</span></p>
</div>
```
e = (now - first lift) / (your last lift - first lift), clamped 0 to 1; a = max(12, 360 x (1 - e)) while time is left (V8: the arc is never drawn shorter than 12 degrees; the number carries the urgency). It updates every minute on the device clock (keeps running offline). Value format: one hour or more "h:mm" over "h left" ("5:16", "2:05"); under 60 min the minutes only over "min left" ("24"). Never mixed-size units inside the value (D239).

| Part | S (Home card) | L (`lastlift` hero) | Token |
| --- | --- | --- | --- |
| Size | 112 (computed: `size-container-l` + `space-16`, no single token; QA final M5) | 136 (`size-container-xl`) | |
| Ring | full circle, r 45 and stroke 8 of 100 (S 9 dp, L 10.9 dp); arc from 12 o'clock clockwise, round caps; minimum arc 12 degrees | same | track `secondary-container`, arc `alpy-title` (deep blue: data, not an action, so not the Filled blue) |
| Value | Data/Medium 28/32, weight 800, tabular | Headline/Large 32/36, weight 800, tabular | `alpy-title` (the ring's colour: one unit with the arc, as the IA ring) |
| Line under it | Label/Medium 14/20 ("h left" / "min left"), right under the value (no gap: the value's line box gives the air) | same | `alpy-on-surface-secondary` |
| Optical centre | the pair centred in the ring with 2 at the bottom (the block's middle sits 1 above the ring's centre: digits plus an x-height line read centred) | same | |
| Clearance | widest value "7:59" (61 wide): 15 to the inner stroke edge sideways, about 9 at the glyph corners | "7:59" (69 wide): 21 sideways, about 14 at the corners | |
| Under 30 min (`--soon`) | arc, value AND its line RED together (D238, D239), never split colours | same | arc `md-sys-color-error`, value and line `alpy-error-text` (8.2:1) |

Not interactive. Accessible: one `role="img"` with the time left and what the ring spans. The grey track (`secondary-container`, 1.3:1 on white) is a redundant graphic (WCAG non-text exception, M8): the centre words carry the meaning; the arc (10.5:1 blue, 5.6:1 red) passes 3:1. The 12 degree minimum is computed in code, not a token; every other size is a token.

## 2. Last lift card (Home Today, `live`)
**Anatomy:** page card + `kit-link-card` (the whole card is one target, gloves). Body padding 16, gap 12.
| Part | Measure | Token |
| --- | --- | --- |
| Head | `gondola` 20 + Title/Medium "Last lift home" + chevron right (as the official cards), min 24 | `alpy-title`, chevron `on-surface-variant` |
| Main row | flex, gap 16, centred: left the deadline, right the lift timer S 112; 12 under the head | |
| Deadline | the biggest and FIRST thing on the card (D239): "Your last lift" Label/Medium 14/20 over "16:00" Data/Large 44/44 (weight 800, tabular), gap 2. The ring beside it supports it: its value (Data/Medium 28) is clearly smaller | `on-surface-variant`, `on-surface` |
| Route | full width, 12 under a hairline (never beside the ring): "Catch **Hochzillertal II**, then **Hochzillertal I**", Body/Medium with the lift names Title/Small; one line at 360 dp; a lift name never breaks before its number (`&nbsp;`) | `on-surface`, `outline-variant` |
| Under 30 min (`kit-lastlift__route--soon`) | the route line gets the error status disc 24 (`kit-status-disc--error`, `priority-high`, aligned to the first line): "**Head down now:** catch Hochzillertal II, then Hochzillertal I" (Body/Medium, the first words Title/Small), the words in INK (D239: red only on the icon, never on an instruction); two lines at 360 dp | disc `md-sys-color-error` / `on-error`, text `on-surface` |
| Caution Freshness | last, left, only when stale, saved or from the directory (D237, as D205) | Freshness roles |

| State | Look |
| --- | --- |
| Healthy (10:44) | 16:00 big on the left, the ring "5:16" over "h left" of 08:30 to 16:00; no source line (D237) |
| Under 30 min (15:36) | ring `--soon` ("24" over "min left", arc, value and line red) + the red disc on the route line, the words in ink. The 12:30 push already went out; no second push |
| A lift down closed (14:10, Q3) | the closure card above names it ("Hochzillertal II closed"); this card moves to the next lift down that runs: "Your last lift" 16:15, the ring counts to it ("2:05" over "h left"), route "Ski to the middle station, then **Hochzillertal I**" (a moved countdown names the stretch to ski) |
| Stale | unchanged look + `alpy-freshness--degraded` "Resort website · 09:10" last |
| Offline | the ring keeps counting on the device clock + `--fallback` "Saved · 10:43" last; offline banner on the page |
| Directory only (fallback) | label "Usually your last lift", the ring counts to it; `--fallback` "Ski area directory · usual hours" last (TouriSpo never named) |
| After the last ride (16:40) | head "Lifts closed for today", NO ring and no big past time (QA Q17): the answer "The last lift to Kaltenbach ran at 16:15." (Title/Medium, `kit-lastlift__line--answer`; the same words as the `lastlift` empty state, Q2); still opens `lastlift` |
| Broken (no times, nothing saved, no directory entry) | card not shown (`live` cell "lift status broken") |
| Dark (draft) | the same roles of the dark theme |

**Interaction states** (`kit-link-card`): enabled; hovered 8 % `on-surface` layer; pressed 10 %; focused 3 dp `alpy-focus-indicator` ring, 2 offset; disabled not used. Drawn in `review/row5-kit.html`.

## 3. Countdown card (`lastlift` hero)
**Anatomy:** page card, body padding 16, gap 16: context row "Hochzillertal to Kaltenbach" (Label/Small Prominent, left), then the Home card's main row, larger (`kit-lastlift__main kit-countdown__main`, 4 padding above and below): "Your last lift" over "16:00" Data/Large first and biggest on the left, the lift timer L 136 beside it (D239: one composition in both places, the deadline leads), then `kit-countdown__text`: 16 under a hairline, left-aligned like every card text, gap 8: ONE answer, "Catch Hochzillertal II by 16:00" (Title/Medium, `on-surface`). No "Then Hochzillertal I…" line (V7: the ride list right below names the lifts in order). Red only on the icon (D239): `kit-lastlift__urgent` = the error disc 24 (aligned to the first line) + short words Title/Medium in INK; an instruction under them hangs in the words' column, Body/Large in ink (`kit-lastlift__do`, gap 4). Not interactive.
| State | Look |
| --- | --- |
| Healthy (12:40) | "Your last lift" 16:00, the ring "3:20" over "h left"; "Catch Hochzillertal II by 16:00"; no source line |
| Under 30 min (15:36) | timer `--soon` (arc, "24" and "min left" red); the answer: error disc (`priority-high`) + "Head down now" (Title/Medium, ink) over "Catch Hochzillertal II by 16:00" (Body/Large, ink) |
| A lift down closed (14:10) | the ring counts to the next lift down that runs ("Your last lift" 16:15, "2:05" over "h left"); the answer: error disc with the block sign + "Hochzillertal II is closed" (ink), under it in ink "Ski to the middle station, catch Hochzillertal I by 16:15" (QA Q1b: name the stretch to ski first; the moved deadline in the text, QA call) |
| Usual hours (fallback) | fallback banner on the page; "Usually: catch Hochzillertal II by 16:00"; `--fallback` "Ski area directory · usual hours" last in the text block |
| Stale | degraded banner on the page ("Hochzillertal lift times last updated 11:05. They may have changed."); the ring counts to the last known time; `--degraded` "Resort website · 11:05" last |
| Offline | offline banner ("Times saved at 12:31; the countdown keeps running."); `--fallback` "Saved · 12:31" last |
| Closed for the day (16:40) | no countdown card: library Empty state (`spot-lifts-closed`) "The lifts down are closed for today", "The last lift to Kaltenbach ran at 16:15.", Freshness; NO action and no fixed 3D map action (QA Q1a, R1) |
| Broken | no countdown card: Empty state (`spot-source-offline`) "No lift times right now", "Check the boards at the lift stations.", `--broken` "Lift times not loading" once, Outlined M "Try again"; the 3D map action stays |

## 4. Ride rows (`lastlift`, "Lifts down to Kaltenbach")
Section head Title/Medium + help line "In the order you ride them" (`kit-section-help`), then a library **Outlined** card (official times on white, D173) with library two-line List items, **not interactive** (the screen has one action): `gondola` 24 in `alpy-title`, the lift name (Body/Large), where it takes you down in words ("To the middle station", "To Kaltenbach": the section title says "down"; the metres only in the accessible name, QA Q2, D192). Supporting copy is written to fit ONE line beside the widest trailing part ("Closed"), never an orphan word (V6), trailing `kit-ride-time`: the time (Title/Medium, tabular, `on-surface`) over what it is ("last ride", "usually"; Label/Small, `alpy-on-surface-secondary`). A closed lift shows the closed status instead: `kit-lift-status--closed` with the block sign (`kit-icon--block`, the one closed mark of row 5, D237, Q1) + "Closed" (red word `alpy-error-text`). The approved `lifts` list still uses the library minus (`do-not-disturb-on`): one shared change for the finish step (Erfan's go, approved screen).

## 5. Action
**Navigation bar (D326, 7 Nov):** Last lift home keeps the library navigation bar, Home selected (it is a screen of the Home tab: opened from Home Today's card or the 12:30 push); Home → Home Today (`live`), as Back. Fixed `kit-action-bar kit-action-bar--over-nav`, pinned just above the navigation bar (12 above and 20 below the button, D330: a little more air above the bar; kit.css block "D326"); the scroll (`kit-scroll--over-action-nav`) ends at the action row's top edge with a 12 dp fading edge, so no content runs under the action or the bar (Android: a Scaffold whose bottom bar is the action row over the NavigationBar). At 360 x 800: healthy, under 30 min and a lift down closed fit with no scroll (content ends 14 to 66 dp above the action); usual hours, stale and offline (a banner on top) scroll 60 dp, the second ride row fades out at the action's edge; closed for the day has no action, the scroll ends above the nav bar. ONE library Filled M "See the lifts down on 3D map" with `summit`, 56 high, full width → `sun3d`, opened on Today with the first lift down selected (review cell in `review/row5-states.html`, `sun3d.html` unchanged). No route line: a computed way down is open for Muhammad and Rajat (D236, QA Q3). After the last ride there is no fixed action. Filled button states: hovered, pressed, focused; disabled not used.

## Rules
- **A moved countdown names the stretch to ski (QA Q1b).** When a lift down is closed, the countdown moves to the next lift down that runs, and the text says what the skier must do first to reach it. Never "ride down with" a lift that does not start where the skier is.
- **One meaning per label (Q2).** "Your last lift" = the deadline you must make (the last ride of the first lift down from where you are: 16:00, or 16:15 when Hochzillertal II is closed); the ride rows keep "last ride" for each lift's own time; after closing, "The last lift to Kaltenbach ran at 16:15.".
- **Last ride down vs lift hours (QA Q14).** The ski area page and the Lifts tab show the lift hours (rides up); the last ride DOWN (Talfahrt) can be later (Hochzillertal I 16:15). Screens say "last ride" for these times, never "lifts run".
- **The deadline leads, the ring supports (D239, replaces V1).** 16:00 (Data/Large) is the biggest and first thing on the Home card and on `lastlift`; the ring beside it shows how much of the lift day is left, one bold value over one small line. One answer line under the hairline (V7).
- **Red only on icons and titles (D238, D239).** Under 30 min and a closed lift down use the error roles on the disc and the ring (arc, value and its line together); every description or instruction line stays in ink. Amber is not used on these parts.
- **Top bar (QA Q24).** Back is the library standard icon button, 40 visual with a 48 dp target, plus Android system back. Back (up) and the nav bar's Home both lead to Home Today (`live`), the Home tab's root (D326).
- **No page ending (D326 #4).** The r6 snow page and crystals stay; the ending art (`kv-ending`) is left out on every state (kit/visual-page.md).

Data to confirm (Rajat): what "your last lift" means: the last ride down that needs no ski-down alternative (QA R6); the lift graph (Muhammad) decides when a ski-down option such as "Ski to the middle station, catch Hochzillertal I by 16:15" is shown, so 16:00 is never presented as the only way when a later one exists. Also: last ride DOWN per lift on the resort websites; closure reasons (the scraper's reason field); which lifts lead down to the stay (lift graph from OSM, Muhammad); the area you are in today (D236 call).

Compose: timer `Box(Modifier.size(112.dp /* L 136 */), Alignment.Center) { Canvas { drawCircle(track, style = Stroke(9.dp)); val a = max(12f, 360f * (1 - e)); drawArc(if (soon) error else title, startAngle = -90f, sweepAngle = a, useCenter = false, style = Stroke(9.dp, cap = Round)) }; Column(Modifier.padding(bottom = 2.dp), horizontalAlignment = CenterHorizontally) { Text("5:16", dataMedium /* L headlineLarge */, color = if (soon) errorText else title); Text("h left", labelMedium, color = if (soon) errorText else onSurfaceSecondary) } }`; card `Card(onClick, elevation = 1.dp) { Column(Modifier.padding(16.dp), spacedBy(12.dp)) { Row(icon, title, Spacer(weight), chevron); Row(spacedBy(16.dp), CenterVertically) { Column(Modifier.weight(1f)) { Text(label); Text(time, dataLarge) }; LiftTimer(112.dp) }; HorizontalDivider(); if (soon) Row { StatusDisc(error); Text("Head down now: …") } else Text(route); [Freshness] } }`; countdown `Column(spacedBy(16.dp)) { Row(context); Row(spacedBy(16.dp), CenterVertically) { Column(Modifier.weight(1f)) { Text(label); Text(time, dataLarge) }; LiftTimer(136.dp) }; HorizontalDivider(); Column(spacedBy(8.dp)) { if (red) Row { StatusDisc(error); Column { Text(words, titleMedium); [Text(do, bodyLarge)] } } else Text(line, titleMedium); [Freshness] } }`; rows `ListItem(leadingContent = Icon(gondola), trailingContent = Column(End) { Text(time); Text(note) })`. iOS: the ring as a full `Circle()` track plus a `Circle().trim(from: 0, to: a/360)` rotated -90 degrees, the centre with `Text(timerInterval:)` styled per the table; the rest the same stacks.


Screen reader (QA R3): in the stale, offline and directory states the card's aria-label includes the caution ("Saved at 10:43."), since the label overrides the visible Freshness line. Tabular numbers on the timer (QA R1): the centre keeps its width as the minutes change; clearance to the stroke is measured on the widest value ("7:59").


QA final (3 Nov) notes:
- "Head down now" has two shapes with the same words (V3, intended): on the Home card one line, "**Head down now:** catch Hochzillertal II, then Hochzillertal I"; on `lastlift` a title "Head down now" over the instruction "Catch Hochzillertal II by 16:00". Both in ink, the red sits on the disc only (D239).
- `kit-lastlift__route--soon` is a state hook without its own style (M3): the disc and the ink words come from `kit-status-disc--error` and the route line.
- Compose (M4): stroke width = 8 % of the ring size on both sizes (S 9 dp, L 10.9 dp). iOS: format the time left as h:mm or m minutes yourself; `Text(timerInterval:)` would show seconds.
- Lift names (M8): bold in the closure table (names are the content, like the area rows, D234), regular in the ride rows (two-line list items, like the approved lifts list).
- Combined states (M7): under 30 min with a closure card open, the last lift card moves above the closure card (status-card.md, R4). A lift down closed AND under 30 min: the closed instruction leads ("Hochzillertal II is closed", ink, block disc), the ring turns red; no second red line.
- Screen reader (Q1): the card label ends with the time left ("5 hours 16 minutes left").
