# Day sheet

Proposed DS addition (3 Nov 2026, row 6, main state only) · CSS `kit.css` (ROW 6) · screen `daysheet` (over `homebefore`).
Why: tapping a ski day ahead shows its forecast without a day score or a sun map (D116) and hands over to the area as it is now.

## Anatomy
The form sheet (`kit-form-sheet`: library modal Bottom sheet on white, handle, D214, D219):
| Part | Spec |
| --- | --- |
| Head row | context "Saturday 12 Dec · first ski day" + Freshness "Forecast · 06:00" |
| Header | `kit-form-sheet__header--spot`: title Headline/Small "Sunny at Hochzillertal" (your favourite area) + flat weather icon 56 (`d_100`; cloudy days `d_130`: the icon and the words say the same, QA Q1) |
| Stats `.kit-day-stats` | 16 under the header (QA V3), 3 equal columns, hairlines between and above / below, no fills (white elements, D219): head icon 16 + Label/Medium (Summit, Valley, New snow), value Data/Medium in `alpy-title` blue (Alpy's forecast; official values are ink, QA V4) with proportional figures (single values need no column alignment; the real minus `−` sits tight, "−1°", QA V3), unit Title/Small. Same shape for every value (D216) |
| Note | help icon 20 + Body/Medium: "This can still change. Your brief on Friday at 19:00 says where it's best." (could change in plain words; where only, D242) |
| Action | one Filled M "See Hochzillertal now" → the ski area page (action + object, D215) |
Drag down, scrim or Back → homebefore.

Open: "New snow" means new snow from now until that morning (to confirm the wording; the column has no room for "until Saturday").

## States (built 4 Nov 2026: `review/row6-kit.html`, `review/row6-states.html` row 3)
| State | Change |
| --- | --- |
| Healthy (main) | as above |
| Another ski day (Sunday) | same template: "Sunday 13 Dec · ski day", "Clouds at Hochzillertal", `d_130` (plain cloudy; the snow only in the stat) |
| Low confidence (could change, stronger) `.kit-day-sheet__note--strong` | the note in ink, "**Low confidence.**" first (Title/Small), the help icon in `alpy-caution` (icon only, D239): "Forecasts still disagree on Sunday's snow. Your brief on Saturday at 19:00 says where it's best." No chip, no banner (D197) |
| Too early to tell `.kit-day-sheet--early` | outside the forecast range: title "Too early to tell", no weather icon, no stats, no Freshness; one line in ink with `schedule`: when the forecast for this day comes and when the brief says where. The action stays |
| Forecast late | the degraded Freshness ("Forecast · Mon 17:00", the last run) does not fit beside the day: it moves to its own line LAST, above the action (`.kit-day-sheet__fresh`, row 5 V5 placement) |
| Offline | Freshness fallback "Saved · 06:00" (the one saved wording everywhere, "Saved · <run>", QA M4); the action stays live and reads "See Hochzillertal" (no "now" offline): one offline rule, an action into a page with its own offline state stays live (QA M3) |
| Broken (no forecast, nothing saved) | the "too early" layout (`.kit-day-sheet--early`): title "No forecast right now", no weather icon, no stats, no Freshness; one line in ink with `cloud-off`: "The forecast is not loading. We'll try again in 10 min." The action stays. QA Q4 |
| Action hovered / pressed / focused | library Filled button states |
| Gallery only `.kit-day-sheet--static` | in the page flow (kit.html, row6-kit), 24 bottom padding, all corners rounded |
