# Rest day card

Proposed DS addition (3 Nov 2026, row 6, main state only) · CSS `kit.css` (ROW 6, `.kit-rest`) · screen `restday`.
Why: on an evening before a day without skiing there is no brief and no push (D106); Home still has to make sense (D108) and offer the one useful move.

## Anatomy
The status card of row 5 (`kit-status-card`, kit/status-card.md) without a status disc: nothing is wrong.
| Part | Spec |
| --- | --- |
| Title | Title/Large `alpy-title`: "No ski day tomorrow" |
| Body | Body/Medium: "No brief tonight. Your next ski day is **Friday**." (the day Title/Small `on-surface`) |
| Spot | library `spot-evening-brief-sunset` 64 (a quiet evening). **r6 on Home (D340 #3):** the player's character resting (`rest-<animal>`, Nussi by default: a big steaming mug held in front, eyes closed, no ski gear (D346); 74.6 x 82.5 dp, bleeds 8 above and below the slot like the countdown's Ready; `kv-rest`, kit-visual 15b). Calm frames (a data banner, broken data) and "Your ski days are over" keep the spot |
| Link | the card's one link, Text S edge with `add`: "Add Thursday as a ski day" (adds it in place; library Snackbar "Thursday added as a ski day" with Undo; Home turns into hometom's before-19:00 state) |
Card gap 8 (the link sits close to the text it acts on). Then, on the screen: "Tomorrow in your areas" (Freshness in the section head) and the Map tiles, with tomorrow's numbers.

## States (built 4 Nov 2026: `review/row6-kit.html`, `review/row6-states.html` row 4)
| State | Change |
| --- | --- |
| Next ski day Friday (main) | as above |
| Next ski day far away | "No brief tonight. Your next ski day is in 9 days, **Friday 25 Dec**." (days and date: a weekday alone is ambiguous that far ahead) |
| Thursday added | the card goes; Home becomes hometom's before-19:00 state for Thursday (top pick with "Your ski brief comes at 19:00"); library Snackbar "Thursday added as a ski day" with Undo (4 s) |
| Thursday added offline | the same, saved on the phone and synced later; the Snackbar makes no brief promise: "Thursday added. Your brief is set when you're back online." with Undo (QA M9) |
| Ski days over (last ski day was today) | title "Your ski days are over", "No brief tonight. Add ski days for your next trip.", link "Add more ski days" → settings. To confirm: whether the brief goes back to every evening once all ski days are past (D242) |
| After 19:00 (not drawn) | the same card; adding Thursday then makes the brief come right away |
| Link hovered / pressed / focused | library Text button states |
The screen's data states (forecast late, an area without a score, offline) change only the sections below the card; the card needs no forecast.
