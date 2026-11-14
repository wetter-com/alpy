# Section link card

Proposed DS addition, approved with row 1 on 29 Oct (D184; moves into the Styleguide and the Figma library with the rest of the kit at the end of the build) (29 Oct 2026, QA fix round after D172) · CSS `kit.css` (Section link card) · gallery `kit.html` (#row1, official cards) · screen `page`.
Why: one link pattern for the section cards (Weather, Lifts, Pistes) (QA M5, D172 "every block says what it is and where it leads", one CTA per card). Every section card under the brief is one whole-card target with a destination hint in its head; no foot Text buttons.

```html
<article class="alpy-card kit-card--page kit-link-card" role="link" tabindex="0" aria-label="… Opens …" data-to="forecast">
  <div class="kit-card__body kit-card__body--even">
    <div class="kit-link-card__head"><span class="alpy-icon alpy-icon--cloud"></span><h2 class="kit-link-card__title">Weather</h2><span class="kit-link-card__hint">Forecast and radar</span><span class="alpy-icon alpy-icon--chevron-right"></span></div>
    … content …
    Freshness line (source · age)
  </div>
</article>
```
| Part | Size | Token |
| --- | --- | --- |
| Card (forecast, Alpy's own) | `alpy-card` + `kit-card--page`: white, no edge, Elevation/1, corner large 16, padding 16, gap 12 | `surface-container-lowest`, `elevation-1` |
| Card (`--official`, the resort's data) | library Outlined card: white, 1 dp `outline-variant`, no shadow (Elevation/1 on hover); the source line ("Resort website · 16:40") carries the official signal, no mark (D174) | `surface-container-lowest`, `outline-variant` |
| Head | min 24: icon 20 (the section's in-area bar icon) + title Title/Medium + hint (pushed to the end) + chevron 24 (−4 start margin) | `alpy-title`; hint and chevron `on-surface-variant` |
| Hint (`__hint`) | a noun destination, Label/Medium, never a verb: "Hourly forecast", "All lifts", "All pistes" | `on-surface-variant` (5.9:1) |
| Freshness | closes every card that shows live or forecast data | library |

## States
| State | Change |
| --- | --- |
| Enabled | as above |
| Hovered | 8 % state layer over the whole card (official also Elevation/1) |
| Pressed | 10 % state layer |
| Focused | 3 dp focus ring 2 dp outside the card |
| Data states | owned by the content part: `weather-card.md`, `official-status.md`; the card stays a target in every state (broken opens the destination, which explains) |
Target: the whole card (≥ 48 dp high). TalkBack reads one `aria-label`: section, the key values, source and age, "Opens …".

Compose: `Card(onClick, colors = surfaceContainerLowest, elevation = 1.dp)` / `OutlinedCard(onClick)` for official; head `Row { Icon; Text; Spacer(weight 1f); Text(hint); Icon(chevron) }`. iOS: `NavigationLink` styled as a rounded white container (shadow, or stroke for official).

## Teaser variant
Teaser variant: rejected (D175 to D179), replaced by the brief-template card (`area-page.md`, 3D map card).

## Changed 4 Nov (D254)
The ski area page no longer uses Section link cards: its teasers are library List items with a drill chevron inside a card (weather row in the day card, Lifts and Pistes rows in "Today on the mountain", the Follow the sun entry). The part stays for other screens that use it.

## Changed 4 Nov 2026 (D255)
The ski area page uses `kit-link-card` again, for the Weather card only ("Weather tomorrow ›"). Lifts and Pistes stay merged in `kit-today-card` (`area-page.md`).
