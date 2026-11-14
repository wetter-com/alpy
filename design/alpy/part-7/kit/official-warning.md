# Official weather warning

Proposed DS addition (2 Nov 2026, row 4) · CSS `kit.css` (ROW 4) · screen `brief` (section "Official warnings", `review/brief-full.html`) · states `review/row4-states.html` · parts `review/row4-kit.html`.
Why: the brief shows official weather warnings APART from Alpy's forecast and day score (Define; D233: official weather warnings from the wetter.com weather API, a listed data source; avalanche levels have no source and are not shown). Official data sits on white, outlined, no shadow (D173), like the Lifts and Pistes cards. Fix round 2 Nov (QA Q10, Q11, Q14, Q16): level in words, the area it affects, who issued it, flat icon, placement rule.

```html
<section class="kit-home-section" aria-labelledby="warn">
  <div class="kit-section-head"><h2 class="kit-section-head__title" id="warn">Official warnings</h2></div>
  <article class="alpy-card alpy-card--outlined" aria-label="Official weather warning, level orange: wind, Saturday 16:00 to 22:00. Affects Hintertux: gusts up to 80 kilometres per hour on the summits. Issued by GeoSphere Austria.">
    <div class="kit-card__body kit-card__body--even">
      <div class="kit-warning">
        <img class="kit-warning__icon" src="assets/warnings-flat/wind_difficult.svg" alt="">
        <div class="kit-warning__text"><h3 class="kit-warning__title">Level 2 wind warning</h3><p class="kit-warning__when">Saturday 16:00 to 22:00</p>
          <p class="kit-warning__body">Affects Hintertux: gusts up to 80 km/h on the summits.</p><p class="kit-warning__source">Issued by GeoSphere Austria</p></div>
      </div>
    </div>
  </article>
</section>
```
| Part | Size | Token |
| --- | --- | --- |
| Section head | Title/Medium "Official warnings" (says what kind of data this is; no "Official" badge, D174) | `alpy-title` |
| Card | library Outlined card, corner 16, padding 16 | `surface-container-lowest`, `outline-variant` |
| Icon | the warning icon `<type>_<level>.svg`, 40, as a FLAT session copy (`assets/warnings-flat/`: no drop shadow, no glass highlight, one flat fill; D226, D228). Decoration: the level is in the title words. DS fix of the library icons at the finish step | art (no Dark variant yet) |
| Title | Title/Medium: the LEVEL as a number + the type ("Level 2 wind warning", D234; never the colour word). Levels from the feed: 1 tolerable (yellow), 2 difficult (orange), 3 danger (red), 4 extreme = violet (to confirm with Rajat: the feed's level field and scale) | `on-surface` |
| When | Label/Large tabular: day + hours | `on-surface` |
| Body | Body/Medium, one or two lines: the area of yours it affects first ("Affects Hintertux:"), then what it means on the hill, numbers with units | `alpy-on-surface-secondary` |
| Source | Body/Small, 2 more above: "Issued by <issuer>" from the feed's issuer field (example GeoSphere Austria for Tyrol; DWD, MeteoSwiss elsewhere; confirm with Rajat). No time inside the brief (D11); never the wetter.com brand | `alpy-on-surface-secondary` |
| Several | stacked in the same card, a hairline and 16 between them, the strongest first | `outline-variant` |
No Freshness line inside the brief (D11); the section head and the outlined card set it apart. Not interactive (no details screen in the MVP).

**Placement (QA Q11):** when a warning touches the top pick or one of your areas, the section sits directly under the top pick card (still its own outlined card, apart from the forecast); otherwise (no warning, feed down, or only areas you do not ski) it closes the brief. Example data must agree with the forecast: here the warning starts at 16:00 with Hintertux's Poor bars, and Hochzillertal is not affected (its Weather tab gusts 55 km/h stay true).

## States
| State | Look |
| --- | --- |
| One or more warnings | as drawn |
| No warning | the section stays in its place, with one quiet line instead of the card (`.kit-warning-none`): `check-circle` 20 + "No official weather warnings for Saturday." Body/Medium `alpy-on-surface-secondary`. The absence is an answer too |
| Feed not loading | the quiet line says "Official warnings are not loading right now." with `cloud-off` (never "no warnings" when we do not know) |
| Offline | as stored with the 19:00 brief |
Level: never by the icon colour alone (D192); the title names it in words. Whether to add the level's meaning (for example "level 2 of 4") waits for the feed's scale (call for Rajat).
Compose: `OutlinedCard { Row(spacedBy(16.dp)) { Image(warningIcon, Modifier.size(40.dp)); Column(spacedBy(4.dp)) { Text(title); Text(when); Text(body); Text(source, Modifier.padding(top = 2.dp)) } } }`. iOS: the same in a stroked rounded container.

## Home Today (row 5, 2 Nov 2026, QA Q5)
On the ski day the brief's warning must not disappear. On Home Today (`hometoday`, `live`) a warning shows **only when it touches the top pick or the area you ski today**, as the section "Official warnings" **directly under the top pick card** (its own Outlined card, apart from the forecast). Same card as in the brief, with two differences: the day is "Today" ("Today 16:00 to 22:00"), and outside the brief the age shows (D11): the source line carries the issue time, the original issue time, "Issued by GeoSphere Austria · Fri 17:10" (the brief already showed it; QA R4). No warning, a warning only for areas you do not ski today, or no warning to show: nothing on Home. Feed down: the warning is never dropped silently; the broken banner names it ("Today's forecast and warnings are not loading", D218, QA R3) (no quiet line; the brief and the area page carry the full list). Example: `hometoday` shows the Level 2 wind warning for Hintertux (the pick); `live` (skiing Hochzillertal, which it does not touch) shows none. State cell: `review/row5-states.html`, "hometoday · official warning".

## Changed 4 Nov 2026 (D258): lean card
Too texty (Erfan). The card is the library warning icon, the title "Level 2 wind warning" (level as a number, D234) and ONE line "Hintertux · 16:00 to 22:00" (where · when; the day comes from the brief or the Home tab), with a chevron: the whole card (`kit-warning-card`, role link) opens the issuer's warning page (web view, Rajat). The detail ("gusts up to 80 km/h on the summits") and the issuer ("Issued by GeoSphere Austria", issue time) are only in the accessible name. To check with Falco: whether the issuer must show on the card.

QA (4 Nov): the where · when line names the day: "Hintertux · Sat 16:00 to 22:00" in the brief and the share picture, "Hintertux · Today 16:00 to 22:00" on Home; Body/Medium under the Title/Medium title. The older "Home Today (row 5)" notes about the issuer line and its issue time are superseded by D258.
