# Notification preview

Proposed DS addition · CSS `kit.css` (NOTIFICATION PREVIEW) · gallery `kit.html`.
Why: onboarding shows what Alpy sends, as an illustration of an Android notification inside the story art (D41, D49, D50, D155). It is not UI: no tap, no focus.

```html
<div class="kit-notification kit-notification--story" role="img" aria-label="Example notification at 19:00: …">
  <div class="kit-notification__header"><span class="kit-notification__app"><span class="alpy-icon alpy-icon--resorts-filled"></span></span><span class="kit-notification__meta">Alpy · 19:00</span></div>
  <p class="kit-notification__title">Hintertux: great ski day tomorrow, 9.0</p>
  <p class="kit-notification__body">Best from 08 to 13. Skip Spitzingsee.</p>
</div>
```
| Part | Size | Token |
| --- | --- | --- |
| Card | padding 12 16 16, gap 4, corner 28 | `surface-container-lowest`, Elevation/4 |
| App icon | 20 circle, glyph 12 (`resorts-filled`, placeholder until the app icon exists) | `alpy-title` / `on-primary` |
| Meta | Label/Small, "Alpy · 19:00" tabular | `on-surface-variant` |
| Title | Title/Small | `on-surface` |
| Body | Body/Medium, one line | `alpy-on-surface-secondary` |
| `--story` position | top 52, sides 24 | over the art, never over markers (D135, D149) |

Copy: a gripping title that answers (D50), one body line with one more highlight; it must match the art (the map's top pick); day score wording per `day-score.md` Copy. States: one (static). Nothing on it may look tappable: no expand chevron, no action buttons (D165). `pointer-events: none`, `role="img"` with the full text.
Real notifications: Android `NotificationCompat` with the app's small icon and colour; this part is only the onboarding picture. iOS: same picture with the iOS notification shape (corner 20, app icon left) in the iOS adaptation.
