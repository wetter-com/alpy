# Visual resort card: the Ski areas tab, V2b "Postcard, revised" (kv-rc)

Changed 12 Nov (D382 (3), part H): every state of the tab drawn on V2b (section 2, review/row7-states.html?row=1, 16 cells); CSS kit-visual 27; generator Sessions/2026-11-11_meeting-changes/parts/gen_resorts_h.py.

Proposed DS addition (12 Nov 2026, part A4; D368 (8), D370 (6), D372 (5), D373 (3)) · CSS `kit-visual.css` section 24 "Resort cards" · screen `screens/resorts.html` · review `review/resorts-full.html`, `review/resorts-dark.html`, states `review/row7-states.html?row=1` · generator `Sessions/2026-11-11_meeting-changes/parts/gen_resorts_a4.py` (example data from `gen_resorts_v372.py`).
Why: the 11 Nov review asked for separate cards with the official status, the weather now, snow height, piste km, the season and the mountain height (data only from the reference, never its design). Round 3's V2b was picked (D373 (3)); V4 and the B2a rows are history.
Changed 12 Nov (D373 (3)): "highest point" became **"mountain height"** (Erfan's word; a top station height is what skiers call the mountain's height, and it fits the column at 12 px). Every label measured: smallest text 12 px (Body/Small, Label/Small Prominent), the design system's minimum (`foundations.md`); nothing below.

## 1. Anatomy
```html
<section class="kit-home-section" aria-labelledby="rs-fav" aria-describedby="rs-fav-day">
  <div class="kit-section-head"><h2 class="kit-section-head__title kit-section-head__title--icon" id="rs-fav">…Your favourites</h2>
    <span class="kit-sr-only" id="rs-fav-day">Day scores for tomorrow</span><span class="kv-rc-head-day" aria-hidden="true">Day score tomorrow</span></div>
  <div class="kv-rc-list">
    <article class="alpy-card alpy-card--interactive kit-card--page kv-rc">
      <span class="kv-rc__link" role="link" tabindex="0" aria-label="Hochzillertal. in your favourites. Open (resort website today at 16:40), season 5 Dec to 12 Apr. Great ski day tomorrow, … Mountain height 2,500 metres. 60 kilometres of pistes: 15 easy, 33 intermediate, 12 difficult. Opens the ski area" data-to="page"></span>
      <div class="kv-rc__head">
        <div class="kv-rc__photo"><img …><span class="alpy-info-chip kv-rc__badge kv-rc__badge--open">…Open</span>
          <button class="alpy-icon-button alpy-icon-button--xs alpy-icon-button--on-photo kv-rc__fav is-selected" aria-pressed="true" aria-label="Remove Hochzillertal from your favourites">…</button></div>
        <div class="kv-rc__title" aria-hidden="true"><span class="kv-rc__name">Hochzillertal</span></div></div>
      <div class="kv-rc__body" aria-hidden="true">
        <div class="kv-rc__facts">
          <span class="kv-rc-val kv-rc-val--wx"><span class="kv-rc-val__v"><img class="kv-rc-val__icon" …><span class="kv-rc-range">−9°<span class="kv-rc-to"> to </span>−3°</span></span><span class="kv-rc-val__m">now</span></span>
          <span class="kv-rc-val"><span class="kv-rc-val__v">160 cm</span><span class="kv-rc-val__m">snow height</span></span>
          <span class="kv-rc-val"><span class="kv-rc-val__v">2,500 m</span><span class="kv-rc-val__m">mountain height</span></span></div>
        <span class="kv-rc-pistes"><span class="kv-rc-pistes__km"><b>60 km</b> pistes</span><span class="kv-rc-bar"><i class="kv-rc-bar__easy" style="--v:15">15</i>…</span></span></div>
      <div class="kv-rc__foot" aria-hidden="true"><span class="kv-rc-season">Season <b>5 Dec to 12 Apr</b></span>
        <span class="kv-rc-score"><span class="kit-day-score kit-day-score--row kit-day-score--great">…Great 8.2…</span></span></div>
    </article>
  </div>
</section>
```

| Part | Spec | Token |
| --- | --- | --- |
| List | column, gap 12; separate cards | `--alpy-space-12` |
| Card | library Card interactive on the page (`kit-card--page`), the page's card light (`--kv-pass-light`), no shadow | Shape/Large |
| Link | the card's one target, under the heart (one card, one destination, D363) → `page` | focus: `--alpy-focus-indicator` |
| Photo | 328 x 136 (`--alpy-size-container-xl`), cover; placeholder until previews are sourced | `surface-container-high` while loading |
| Badge | library Info chip on the photo: 32 min, corner small 8, Label/Medium 14, icon 18; opaque `surface-container-lowest` + Elevation/2; top left, 8 in; wraps, never under the heart | Open: `--alpy-success` + check-circle; Closed: `--alpy-error-text` + cancel (icon `error`); No live status: `on-surface` + info (`on-surface-variant`) |
| Heart | Icon button on-photo XS (32 disc, icon 20), toggle, 48 target; top right, 8 in | selected `--kit-favourite` |
| Name | Title/Large 22, `--alpy-on-image`, on the night veil (40 dp fade, 66 % to 80 % night-950); wraps, never cut | |
| Facts | one row, space-between, gap 12; wraps to a second line at larger text (row gap 8) | |
| Value | Title/Small 14, ink, tabular | `on-surface` (No report: `on-surface-variant`) |
| Meaning | Body/Small **12** (the minimum) | `--alpy-on-surface-secondary` (9.9:1 Light, 9.5:1 Dark on the card) |
| Weather | library weather icon 32 (night set after dark) + ONE range "−9° to −3°", coldest to warmest on the mountain now; "to" Regular | |
| Pistes | km Title/Small + "pistes" Body/Small 12; ONE continuous bar 16 high, corner full, segments by km (min 20), each km Label/Small Prominent **12**, `--alpy-on-piste`; Dark: hairline outline | piste blue, red, black (reserved; numbers + the words in the accessible name) |
| Footer | solid hairline 16 in (the same card, D360); season left (Body/Medium word + Title/Small dates, ink), tomorrow's Day score right (`kit-day-score--row`) | `outline-variant` |
| Section head day | "Day score tomorrow", Label/Medium 14, secondary, its end on the pills' end; sr text on the section | |

## 2. States (review/row7-states.html?row=1)
| State | What changes |
| --- | --- |
| Healthy (screen) | as above |
| Outside the 61 (fallback, base data only) | badge "No live status" (neutral); "Usually 12 Dec to 6 Apr"; snow height "No report" (quiet); "Can't judge yet" in the pill's place. The badge is the not-fresh signal, no Freshness line |
| Closed today | badge "Closed"; tomorrow's score stays (conditions vs official status) |
| Before the season | badge "Closed"; row 8's `kit-opening-date` "Opens Wed 23 Dec" in the pill's place, no score |
| No score (in the 61) | `kit-score-missing--row` "Can't judge yet"; snow height "No report" when that is the reason |
| Loading (first load) | `kv-rc--loading`: the card's anatomy in library Skeleton parts at its real size (photo block 136, three fact blocks, km + bar, season + pill); no "Day score tomorrow" yet; one sr status "Loading ski areas" |
| Photo missing | `kv-rc__photo--none`: the slot tone (surface-container-high) + ONE neutral glyph (resorts 48, D170); no veil over a flat tone, the name in ink |
| Photo loading | `kv-rc__photo--loading`: the library Skeleton block in the photo slot; the veil stays (the name keeps its colour when the photo comes) |
| Search: typing, results | library Search bar focused + Clear; the matches replace both sections under one head that counts them ("2 ski areas") + "Day score tomorrow"; names and villages match |
| Search: no results | library Empty state (spot-no-results): "No ski area matches Cortina" / "Alpy covers ski areas in Austria, Germany and Switzerland." / Outlined "Show all ski areas" |
| Sorted by Snow height | the chip selected; the whole page sorts, most snow first, no report last; the card does not change |
| No favourites yet | "Your favourites" head without "Day score tomorrow", the quiet line "Tap the heart on a ski area to keep it here." (`kit-hint--fav`, not interactive) |
| Heart tapped | the heart fills at once; Snackbar "Added to your favourites" + Undo; nothing jumps |
| Data out of date (one area) | no status badge (a morning status is not today's); the degraded Freshness line closes the body: "Website not updated · 07:15" (`kv-rc__fresh`, the ONLY Freshness line on the tab, D256); the score stays |
| Resort websites not loading | degraded banner on the hero sheet "Resort reports are not loading. Weather and season dates still show."; every card "No live status", snow height "No report", "Can't judge yet"; Snow height chip disabled |
| Forecast late / not loading | broken banner "Tomorrow's forecast is not loading. We'll try again in 10 min." (late: degraded "Tomorrow's 17:00 forecast is late."); "No score yet" in the pill's place on every card (D381's word) |
| Offline | offline banner "You're offline. Saved at 18:40." (the age once); the saved list; search, sort and hearts work |
| Dark | offline and data out of date drawn in Dark (the night page; the cards on the night surface) |

## 3. Rules
- Freshness (D256): no line on healthy data; source and age in the link's accessible name.
- Copy: "snow height" (D371), "mountain height" (D373 (3)); never "snow depth" in copy. No distance on the card (D370 (6)).
- Status never by colour alone (icon + word). Text never on the sharp photo (the veil).

## 4. Platform
Android: Card with an image and a gradient overlay; the badges and the heart as overlays (Box). iOS: the same 1:1 (image card with an overlay).
