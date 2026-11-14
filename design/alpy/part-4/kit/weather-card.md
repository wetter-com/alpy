# Weather card

Proposed DS addition, approved with row 1 on 29 Oct (D184; moves into the Styleguide and the Figma library with the rest of the kit at the end of the build) (28 Oct 2026, reworked 29 Oct after D172 and the QA fix round; 1 Nov D216: third stat Gusts instead of "Next snow · Sun night") · CSS `kit.css` (Weather card) · gallery `kit.html` · screen `page`.
Why: weather is required on the ski area level (22 Oct part 4: sunny hours, bad-weather summary, snow radar, "go to full forecast" instead of a raw widget). D172: one call to action per card, less text; the snow radar folds into the one forecast link. QA M5: the whole card is the target (Section link card, `link-card.md`), the hint in the head names it; no foot Text button.

```html
<article class="alpy-card kit-card--page kit-link-card kit-weather" role="link" tabindex="0" aria-label="Weather Saturday: sunny until 14:00, then clouds. Sun 7 hours, feels like minus 12 degrees, gusts up to 55 kilometres per hour. Forecast 17:00. Opens the hourly forecast." data-to="forecast">
  <div class="kit-card__body kit-card__body--even">
    <div class="kit-link-card__head"><span class="alpy-icon alpy-icon--cloud"></span><h2 class="kit-link-card__title">Weather</h2><span class="kit-link-card__hint">Hourly forecast</span><span class="alpy-icon alpy-icon--chevron-right"></span></div>
    <div class="kit-weather__summary"><img src="…/weather/light/d_110.svg" alt=""><p class="kit-weather__text"><span class="kit-weather__day">Saturday</span><span class="kit-weather__line">Sunny until 14:00, then clouds.</span></p></div>
    <div class="kit-weather__stats"> 3 × <div class="kit-weather__stat"><span class="kit-weather__stat-head">icon + label</span><span class="kit-weather__value">7 h</span></div> (Sun 7 h · Feels like −12° · Gusts 55 km/h) </div>
    Freshness line "Forecast · 17:00"
  </div>
</article>
```
| Part | Size | Token |
| --- | --- | --- |
| Head | Section link card head: `cloud` 20 + "Weather" + hint "Hourly forecast" + chevron (the title loses the day: "Weather Saturday" + hint did not fit 296) | see `link-card.md` |
| Summary | glass weather icon 48 + day Label/Small Prominent ("Saturday") over one short line Body/Large, gap 12 | `on-surface-variant` / `on-surface` |
| Stats | 3 equal cells, gap 8; cell padding 8 8 8 12, corner medium 12: Sun "7 h", Feels like "−12°", Gusts "55 km/h": the three values of the Weather tab hero (`forecast`), tomorrow's values for the ski day. Every value has ONE shape: a short number with its unit, one line, fits its tile (D216). Next snow lives on the Weather tab (its own card), never here | `surface-container-low` |
| Stat head | icon 16 + Label/Small, one word or two (`sun` Sun, `temperature` Feels like, `wind_gust` Gusts) | `on-surface-variant` |
| Stat value | Data/Small tabular | `on-surface` (key data, 15:1) |
| Freshness | closes the card: "Forecast · 17:00" (moved from the head to the foot so every section card ends with its source) | library |

## Data states
| State | Change |
| --- | --- |
| Healthy | Freshness `--updated` "Forecast · 17:00" |
| Could change | Freshness `--degraded` "Forecast · 11:00, could change" + library Info chip `--could-change` after the summary line ("Clouds could come earlier") |
| Fallback (cached) | Freshness `--fallback` "Cached forecast · 14:00"; content as last known |
| Broken | Data state banner `--broken` "Weather for Hochzillertal is not loading. We try again in 10 min." instead of summary and stats; Freshness `--broken` "Forecast not loading"; the card still opens the forecast |
The whole card is the one target (states in `link-card.md`: hovered 8 %, pressed 10 %, focused ring). No "could change" on the page card in the healthy state (D172); it shows only when the forecast is uncertain (state below).
Compose: `Card(onClick) { Column { LinkCardHead; Row { Image; Column { Text(day); Text(line) } }; Row { repeat(3) { StatCell() } }; Freshness } }`. iOS: `VStack` inside a card, `Grid` for the stats.

## Stat rule (D216)
A stat row is a set of equals: same label length class (one or two words), same value shape (number + unit, or a short number like "−12°"), one line each, no phrase values ("Sun night"). QA checks each value against its neighbours. A value that needs a phrase belongs in its own card (Next snow on the Weather tab).

## Changed 4 Nov (D254)
On the ski area page the Weather card is gone: tomorrow's weather is ONE row inside the day card (`area-page.md`, `kit-day-card`): weather icon, the summary line, "Feels like −12°, gusts 55 km/h", chevron → `forecast`. Dropped there: the day label (it is in the context row), Sun 7 h (repeats "sunny until 14:00"), the stat tiles and the second "Forecast · 17:00" line. The Weather tab (`forecast`) keeps its hero and stats.

## Changed 4 Nov 2026 (D255, D256): back on the ski area page, lean
The Weather card IS on `page`/`pageon` again (the D254 "gone" note is superseded): head "Weather tomorrow ›" (`kit-link-card` head, no "Hourly forecast" hint), weather icon + ONE short line "Sunny until 14:00" (no day label), the three tiles Sun / Feels like / Gusts (D216). No Freshness line on healthy data (screen-reader text only); stale or broken forecasts show their Freshness line or banner as before. The whole card → forecast.
