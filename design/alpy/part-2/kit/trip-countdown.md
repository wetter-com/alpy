# Trip countdown

Proposed DS addition (3 Nov 2026, row 6, main state only) · CSS `kit.css` (ROW 6 · HOME, OTHER STATES) · screen `homebefore` (+ `review/homebefore-full.html`).
Why: the days before the first ski day need a reason to open Alpy (D106, D107: O5 countdown with snow news) without a planner. The count is the news; the brief is what it leads to.

## Anatomy
```html
<article class="alpy-card alpy-card--splash kit-trip">
  <div class="kit-card__body">
    <div class="kit-trip__top">
      <div class="kit-trip__text"><h2 class="kit-trip__count"><span class="kit-trip__number">4</span><span class="kit-trip__words">days to go</span></h2>
        <p class="kit-trip__date">First ski day: <b>Saturday 12 Dec</b></p></div>
      <img class="kit-trip__art" src="…/spot-evening-brief-light.svg" alt="">
    </div>
    <p class="kit-trip__brief"><span class="alpy-icon alpy-icon--notifications-active"></span><span>Your first brief arrives <b>Friday at 19:00</b></span></p>
    <button class="alpy-button alpy-button--text alpy-button--s kit-button--edge"><span class="alpy-icon alpy-icon--edit"></span>Edit ski days</button>
  </div>
</article>
```
| Part | Spec |
| --- | --- |
| Card | library Splash card (brand moment, same gradient as "Get your ski brief"), page card padding 16 / 16 / 8, gap 12 |
| Number | Display/Large (57/64, 800), `alpy-title`, tabular; 1 to 99 days, no per-day marks (D116) |
| Words | Title/Large `alpy-title` on the number's baseline, gap 8: "days to go"; 1 day: "day to go" |
| Date | Body/Medium `alpy-on-surface-secondary`, the day Title/Small `on-surface` |
| Spot | library `spot-evening-brief` 88 (the brief's spot: what the countdown leads to), frameless (D177) |
| Brief line | after a hairline (16 above): `notifications-active` 20 in `alpy-title` + Body/Medium, time Title/Small. No push implied (the first push is the 19:00 brief, D242) |
| Link | the card's one link (D172, D215): Text S edge "Edit ski days" → Settings, ski days row (row 7). 40 high, 48 dp target |

## States (built 4 Nov 2026: `review/row6-kit.html`, `review/row6-states.html` row 2)
| State | Change |
| --- | --- |
| 4 days (main, `homebefore`) | as above |
| Any number of days (12, 2) | the number changes, nothing else; 12 days: the brief line names the date without the weekday ("11 Dec at 19:00", keeps one line); 2 days: "tomorrow at 19:00" |
| The day before (Friday) `.kit-trip__count--tomorrow` + `.kit-trip--nobrief` | the number gives way to the sentence "Tomorrow is your first ski day" (Headline/Small, `alpy-title`, 2 lines beside the spot, `text-wrap: balance`), date line "**Saturday 12 Dec**", then Edit ski days right under it (no hairline, no brief line). Home adds the top pick tomorrow under it (tomorrow is in day-score range, D116) as hometom before 19:00: "Your ski brief comes at 19:00" in place of its link, so the card drops its own brief line (QA Q5, 4 Nov: one card per situation, "19:00" said once) |
| The ski day itself | Home Today (row 5); no countdown |
| Link hovered / pressed / focused | library Text button states (8 % / 10 % layer, 3 dp ring) |
| Not interactive | the card itself; only the link is a target |
No live data: no Freshness line, also offline (the count runs on the device clock). Dark (draft): Splash dark, number `alpy-title` dark.

Compose: `Card` with `Row { Column { Row(verticalAlignment = Alignment.Bottom) { Text(days, displayLarge); Text(…, titleLarge) }; Text(date) }; Image(spot) }`, `HorizontalDivider`, `Row { Icon; Text }`, `TextButton`. iOS: the same card; `.monospacedDigit()` on the number.

## r6 look on Home: the player's character, Ready (8 Nov 2026, D334 #6, picked D335 #4; kit-visual section 14)
On Home before your ski days the countdown opens onto the band's sheet (kit/visual-answer.md 1f); its art slot shows the player's game character ready for the first ski day (goggles up, skis, a wave, on a snow mound): `<img class="kit-trip__art kv-ready" src="../assets/visual/ready-nussi.svg" style="--kv-ready-w:81.6px" alt="" aria-hidden="true">`, 81.6 x 90 dp (fitted art, crop check clean), bleeding 8 dp above and below the slot and 4 dp to the right. The player's Profile pick (Nussi by default; Pips has its own `ready-pips`; any other animal falls back to Nussi). The day before, the sentence card under the hero carries the same figure (`row6-states`).
Calm frames (kit/visual-peek.md rule 3: an offline banner, the forecast or Snow news not loading) keep the phone at night (`brief-phone`), no character. Dark: `ready-nussi-dark.svg` (the moonlight rim). Placeholder art in the game's hand (art needed). Compose: the same `Image` slot with the vector drawable; iOS the same.
