# Visual change card: "Changed since last night's brief" (kit-change + kv-pass + the windsock spot)

Kit refinement of `kit-change` (status-card.md) + proposed DS addition: the windsock spot (6 Nov 2026, approved r6; D294 #4, D295, D296 #1, D308, D316, D320 #2, #3) · CSS `kit-visual.css` section 7 · written by `visual.py` (`change_pass`) · art `windsock-spot.svg`, `windsock-spot-dark.svg` (art needed).
Why: the change card was cluttered (D296 #1): the title, the evidence (in your brief → now) and the actions are three blocks; the wind mood comes from a small windsock in the family style, not a yellow disc (D295).

## 1. Anatomy
```html
<article class="alpy-card kit-card--page kit-status-card kit-change kv-pass" aria-labelledby="td-change">
  <div class="kit-card__body kv-pass__main">
    <div class="kit-card__row"><span class="kit-card__context">Changed since last night's brief</span><span class="kit-sr-only">Forecast · 06:00</span></div>
    <h2 class="kit-status-card__title" id="td-change"><span>Wind at Hochzillertal</span></h2>
    <div class="kit-change__delta" role="img" aria-label="Hochzillertal today: in your brief great, 8.2; now good, 5.4">
      <span class="kit-change__step"><span class="kit-change__when">In your brief</span><span class="kit-day-score kit-day-score--row kit-day-score--was kit-day-score--great">…Great 8.2…</span></span>
      <span class="alpy-icon alpy-icon--arrow-forward kit-change__arrow" aria-hidden="true"></span>
      <span class="kit-change__step"><span class="kit-change__when">Now</span><span class="kit-day-score kit-day-score--row kit-day-score--good">…Good 5.4…</span></span>
    </div>
  </div>
  <div class="kit-card__body kv-pass__stub kv-tear"><ul class="kit-why kit-why--quiet">…two action lines…</ul></div>
</article>
```
| Part | Spec | Token |
| --- | --- | --- |
| Card | a pass (visual-pass.md): title and evidence above the tear, the action lines below | |
| Windsock spot | 40 dp (`--kv-spot-pic`; was 48) at 16 / 16 from the top-right, inside the padding (D320 #2); drawn as the main part's background (no element, no target); title and context end 8 before it (`padding-right: 40 + 8`). Since D337 part 2 (8 Nov) the art is the Why's blue and white windsock (D335 #2, `why_art.wind`, one drawing for both, kit/why-rows.md) | proposed DS addition, art needed |
| Title | no status disc (the windsock carries the mood, D295) | |
| Delta (D329, 7 Nov: "Now leads"; replaces the D320 #3 box) | no box: the new score as the row pill (Title/Medium verdict, Title/Large number, one baseline, padding 6 16) with "now" after it (Body/Large, secondary ink); under it, 8 apart, last night's value struck through ("Great 8.2", Title/Small, secondary ink, tabular) with "in your brief" (Body/Medium), indented 16; the strike is red: `--md-sys-color-error`, 2 dp (`--alpy-stroke-indicator`), so the change reads at once; 12 below the title (`kv-delta--lead`, built by `visual.py` `_delta_lead`) | kit refinement |
| Past value | the was pill in its band colour (`--kv-score-ink-great` for a great past value, D294 #4): verdict Label/Medium, value Title/Small, gap 4, aligned to the top + 8 | |
| Now pill | the kit row pill in its band (the second colour in the box) | |
| Actions | the kit's quiet why rows, plain icons (D262), under the tear | |
Copy: the context is "Changed since last night's brief" (r6, round 5 onward).

## 2. States
The windsock is only for a wind cause. Other causes (snow, sun, cold; better or worse) keep the same card with NO spot until their spot is drawn (OPEN_CALLS 4): the title and context then run full width (no 48 dp padding). Dark: the dark windsock; the delta has no box (D329).

Saved or stale forecast (part-5, `hometoday` offline): the visible Freshness line in the context row wraps to its own line under "Changed since last night's brief" (`flex-wrap`, the Freshness `flex: 1 0 100%`); the windsock keeps its corner.

## 3. Accessibility
"In your brief" label 5.8:1 (Light) / 5.9:1 (Dark); the past value 7.5:1 / 7.1:1 (key data); windsock silhouette 10.5:1 Light, 13.3:1 Dark (the blue and white windsock, `_d335w` measure). The delta box is one `role="img"` with the full sentence.

## 4. Android (Compose)
The pass shape for the card; the windsock as a 40 dp `Image` aligned `TopEnd` with 16 dp padding inside the main part; the delta a `Column`: the pill `Row` with "now", then the old value as `Text` with `TextDecoration.LineThrough` drawn in `colorScheme.error` 2 dp (a `drawBehind` line, since Compose strikes in the text colour) and "in your brief".

## Changed 8 Nov 2026 (Fix 1 #11a, QA A-m1)
The red strike (D329) marks a change for the **worse**. When the new score is higher than last night's (`kv-delta--better`, set from the two values), last night's value is struck in its own secondary ink: red never sits on good news.

### The wind spot (D348 #3, 9 Nov 2026)
The change card's top-right picture for a wind cause is a real spot illustration (`assets/visual/windsock-spot.svg`, `why_art.wind_spot`): a pale round ground, a snowy rise, the pole with a small yellow tip, a tapered blue and white sock with a soft underside shade and a highlight, two wind lines and two blown Alpy snowflakes; 48 grid at 40 dp; Dark: the night disc (`-dark`). The brief's Why uses the plain windsock (`why-wind.svg`) in its reason list (D352).
