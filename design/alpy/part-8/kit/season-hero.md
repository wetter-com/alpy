# Season hero and season trail (Profile) (RETIRED)

**RETIRED 5 Nov 2026 (row 7 finish, D257):** the Profile shows the game (kit/game-profile.md); real-world season stats are deferred (journal 22). Not used by any screen, state or kit cell. CSS kept only in the HISTORY sub-block of the kit.css row 7 block (for review/profile-mid-full.html and the 4 Nov review files); it never moves into the Styleguide. Text below = history.

Proposed DS addition (4 Nov 2026, row 7 rework after D248; trail decluttered D250; states 4 Nov; fix round 4 Nov: V1, Q4, M11, M17) · CSS `kit.css` (ROW 7 + "Row 7 states") · screen `profile` (full length `review/profile-full.html`, mid-season `review/profile-mid-full.html`) · states `review/row7-states.html?row=2` (renders/row7-states-2@2x.png) · every part state `review/row7-kit.html` · gallery `kit.html#row7`.
Why: Profile is about engagement, not information (D248): your season as a short climb to a goal, with one clear next step, from data we have only (the ski days you set, D242). No account, no GPS, no tracking (D246).

## Anatomy
```html
<article class="alpy-card alpy-card--splash kit-season-hero" aria-labelledby="pf-hero">
  <div class="kit-card__body">
    <div class="kit-card__row"><span class="kit-card__context">Season 2026/27</span></div>
    <div class="kit-season-hero__text" role="group" aria-label="(spoken summary)">
      <h2 class="kit-season-hero__title" id="pf-hero">Your season starts tomorrow</h2>
      <p class="kit-season-hero__line"><b>5 ski days</b> planned so far</p>
    </div>
    <div class="kit-season-trail" style="--n: 10" aria-hidden="true">
      <svg class="kit-season-trail__line" viewBox="0 0 90 64" preserveAspectRatio="none"><path class="kit-season-trail__track" d="M0 40 L90 13"/><path class="kit-season-trail__done" d="…"/></svg>
      <span class="kit-season-trail__step kit-season-trail__step--next" style="--i: 0"></span><span class="kit-season-trail__label kit-season-trail__label--start" style="--i: 0">Tomorrow</span>
      <span class="kit-season-trail__step" style="--i: 1"></span> …
      <span class="kit-season-trail__flag" style="--i: 9"><span class="alpy-icon alpy-icon--flag"></span></span><span class="kit-season-trail__label kit-season-trail__label--end" style="--i: 9">10 ski days</span>
    </div>
    <button class="alpy-button alpy-button--text alpy-button--s kit-button--edge"><span class="alpy-icon alpy-icon--edit"></span>Edit ski days</button>
  </div>
</article>
```
| Part | Spec |
| --- | --- |
| Card | library Splash card (`alpy-card--splash`: warm glow top left, ice bottom right), the brand moment as the trip countdown and the brief cards; body padding 16 16 8, gap 12 |
| Context | `kit-card__context` "Season 2026/27" (Label/Small prominent, `on-surface-variant`) |
| Headline | before the first ski day: a sentence, Headline/Small `alpy-title`, by when the first ski day is: "Your season starts tomorrow" / "Your season starts on Saturday" (2 to 6 days ahead; the date beyond a week: "on 19 December") / "Your season starts today" (the morning of the first ski day, until its evening) (Q4); from the first ski day: the count as the trip countdown, `kit-season-hero__count`: Display/Large number (tabular) + Title/Large words on its baseline, gap 8, `alpy-title` ("6 ski days"; "1 ski day") |
| Line | Body/Medium `alpy-on-surface-secondary`, the number bold Title/Small ink: "**5 ski days** planned so far" / "**4 more** to reach the flag"; gap 4 under the headline |
| Trail `kit-season-trail` | calm (D250), compact (V1). 64 high, margin-top −16: the box starts 16 above its slot, so its rising right end (the flag) sits beside the short hero line and the band between that line and the first bead is 32 (hero 248 high at 360, was 292). `--empty`: margin-top 0 (the no-ski-days line runs the full width). `--n` steps (10: the first goal; then 20, 30) placed from 16 to width − 16 (`--_in`), the first step 40 from the top (`--_y0`), rising 3 per step (`--_rise`). Line: an SVG in the same inset box (viewBox x 0 to (n − 1) × 10, y in dp, `preserveAspectRatio="none"`, `vector-effect: non-scaling-stroke`, round caps): the track 2 (`--alpy-stroke-indicator`) `outline-variant` from the first step to the flag; the done line 3 (`--alpy-stroke-indicator-primary`) `alpy-title` over the days skied (from 2 days on) |
| Step `__step` | ONE kind: every ski day you set (skied or planned) is an 8 dp bead in `alpy-title`. Days not set draw nothing (no outline dots, no numbers, no check discs) |
| Next `__step--next` | the same bead + a 4 dp warm halo (`tertiary-container`); its label under it (Label/Small prominent, ink, 12 under the bead centre; `--start` aligns it to the trail's left edge on the first step): "Tomorrow" when the next ski day is tomorrow, "Today" on the day itself, else the weekday "Fri" (within the week) (Q4) |
| Flag `__flag` | the DS `flag` icon alone, 20 (`--alpy-size-icon-sm`), `alpy-title`, its foot on the track end; label "10 ski days" under it (`--end`: right-aligned to the trail edge). Never "10 days": next to "Tomorrow" it reads as time (Q4, D192) |
| Label rules (Q4) | (1) the goal label steps back (is not drawn) when the next label would come within 8 dp of it: right edge of the next label > trail width − goal label width − 8 (at 360: "Tomorrow" from the 7th ski day on, a weekday from the 8th); the hero line already says "**4 more** to reach the flag". (2) The 10th ski day next: the halo bead sits under the flag, one label (the next one, `--end`). Compose measures both labels |
| Link | library Text button S, edge: with ski days set "Edit ski days" (leading `edit`, the `homebefore` wording, M11); without ski days the state's Filled M "Add ski days" (leading `add`). → Settings, Ski days row (D242) until the ski days picker exists; then the picker opens as a sheet over Profile (Q5). The card's one link (D172, D215); 40 high, 48 dp target |
Not a target as a whole; only the link (or the Filled action) is interactive.

## States (built 4 Nov: `review/row7-states.html?row=2`, `review/row7-kit.html`)
| State | Headline · line | Trail | Action |
| --- | --- | --- | --- |
| Early season (main, `profile`, Fri 11 Dec) | "Your season starts tomorrow" · "**5 ski days** planned so far" | 5 beads (12, 13, 14, 15, 18 Dec), the first with the halo and "Tomorrow"; "10 ski days" at the flag | Text "Edit ski days" |
| First ski day not tomorrow (kit, Thu 10 Dec) | "Your season starts on Saturday" · "**5 ski days** planned so far" | the first bead with the halo and "Sat" | Text "Edit ski days" |
| First ski day done (Sat 12 Dec evening) | "1 ski day" (singular) · "**9 more** to reach the flag" | bead 1 skied (no done line yet: it needs 2 days), bead 2 with halo "Tomorrow", 3 more planned | Text "Edit ski days" |
| Mid-season (Fri 29 Jan) | "6 ski days" · "**4 more** to reach the flag" | navy done line over 6 beads, the 7th with halo "Tomorrow", 1 more planned; the goal label steps back (rule 1) | Text "Edit ski days" |
| The 8th next, on Friday (kit) | "7 ski days" · "**3 more** to reach the flag" | the 8th bead with halo "Fri"; the goal label steps back | Text "Edit ski days" |
| The 10th next (kit) | "9 ski days" · "**1 more** to reach the flag" | navy line over 9 beads, the halo bead under the flag, one label "Tomorrow" (rule 2) | Text "Edit ski days" |
| No ski days set (D242: optional) | "Count your ski days" · "Add the days you ski and climb to the first flag." | `--empty`: the track to the flag alone, 64 high (no labels hang under it) | ONE Filled M "Add ski days" (`add`), full width, 4 more air above: the main action of the screen in this state (D21) |
| Link hovered / pressed / focused | library Text button states (8 % / 10 % layer, 3 dp ring) | | |
| Filled pressed / focused (no ski days) | library Filled states (10 % layer + shape morph, 3 dp ring) | | |
| Profile offline, or snow history missing | the hero is unchanged: it needs no live data (your ski days, the device clock) | | |
Not drawn, defined: **goal reached** (10 ski days): the flag bead lights (halo), line "**Flag reached.** Next flag at 20 days", the trail redraws for 11 to 20 the next day (call to confirm with the goal question below). **Season over** (after the last area closes): headline "12 ski days", line "Your season 2026/27", no "Tomorrow", no action; the off-season Home (row 8) leads. **More ski days than steps planned**: beads past the flag are not drawn; the line says "**3 more** planned after the flag".

## Accessibility
The trail is decorative (`aria-hidden`); the text group (`role="group"`) carries the spoken summary: "Your season starts tomorrow, Saturday 12 December. 5 ski days planned so far: 12, 13, 14, 15 and 18 December. 10 ski days reach the first flag." / "6 ski days this season. Next: tomorrow, Saturday 30 January, then Sunday 31. 4 more to reach 10 ski days, the first flag." / "Count your ski days. Add the days you ski and climb to the first flag at 10 ski days." Contrast on the Splash card (lightest point white): headline `alpy-title` 10.5:1, line 9.9:1, labels ink. Halo and track are decoration (no meaning by colour: the label "Tomorrow" and the count say it).

## Data
Skied = ski days you set that have passed (no GPS, D246); planned = ski days you set ahead (Settings, ski days). Nothing is counted on days you did not set.

## Compose / iOS
Compose: `Card(colors = splash) { Column { Text(context); Column(Modifier.semantics(mergeDescendants = true) { contentDescription = summary }) { headline; Text(line) }; SeasonTrail(steps, next, nextLabel, goal, Modifier.offset(y = (-16).dp).clearAndSetSemantics {}); TextButton or Button } }`; `SeasonTrail` = a `Canvas` for the track and done line + `Layout` placing beads, the halo (`drawCircle` with `tertiaryContainer`), the flag `Icon` and labels from ONE formula (x = in + i × (w − 2 × in) / (n − 1), y = 40 − 3 i), with the two label rules measured on the text.
Geometry lives in one place per platform (M17): in this HTML the SVG `viewBox="0 0 90 64"` and path `M0 40 L90 13` are written by `gen_row7.py` from the same constants as `kit.css` (`Y0, RISE, H = 40, 3, 64`); change both together. iOS: the same as a SwiftUI `Canvas` + overlays; `.accessibilityElement(children: .combine)` on the text, `.accessibilityHidden(true)` on the trail; `.monospacedDigit()` on the count.

## Open calls (D250, to confirm)
- The goal of 10 ski days is a goal nobody set (Claude's open point). Alternatives: the goal set by you in Settings; last season's count (needs history); no goal, only the count.
- The date in the tomorrow disc: gone with the D250 declutter (one bead kind, the label "Tomorrow", "Today" or the weekday).
- The track in `outline-variant` (about 1.3:1, QA M18) stays as calm as D250 asked; `outline` would read more clearly as the path. Erfan's eye.
- Which days count: only the ski days you set (no GPS); a day you set but did not ski still counts. To confirm with Falco.

Changelog: 4 Nov rework (D248): replaces the season charts (season-chart.md, retired). 4 Nov declutter (D250): one bead kind, halo + "Tomorrow" on the next day, the flag icon alone; no check discs, no date disc, no outline dots, no flag disc. 4 Nov states: no ski days (`--empty`, Filled M), 1 ski day (singular), the hero unchanged offline. 4 Nov fix round: compact trail (y0 40, rise 3, 64 high, margin −16; V1), "10 ski days" and the two label rules, "Tomorrow / Today / weekday" and the headline rule (Q4), "Edit ski days" with ski days set (M11), one geometry source (M17).
