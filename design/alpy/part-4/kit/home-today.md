# Home Today: module order by time of day

Proposed DS addition (2 Nov 2026, row 5 fix round, QA Q6) · no new CSS (it orders existing parts) · screens `hometoday` (06:31), `live` (10:44) · states `review/row5-states.html` (incl. "live · no news") · related `home-bar.md` (day switch), `status-card.md`, `last-lift.md`, `official-warning.md` (Home Today), `top-pick-card.md`.
Why: Home is the start tab (D139) and answers one question at a time, answer first. On a ski day the question changes with the clock: in the morning "what changed and where is it best", on the mountain "what broke and when must I head down", in the evening "tomorrow". The parts stay the same; only which ones show, and their order, follow the time. This table is what the developer builds; the frames are examples of it.

## Time windows (on a ski day; times are the area's own)
| Window | Default day when Home opens (note or app icon) | Module order under the day switch |
| --- | --- | --- |
| 00:00 to the 06:30 recheck | Today (the brief's day has begun) | top pick today (from last night's brief, Freshness "Forecast · Fri 17:00") · official warning if it touches the pick · Today in your areas · Maps. No change card yet (nothing rechecked) |
| 06:30 recheck to lift opening (example 08:30) | Today | change card (or the quiet line "No change since last night's brief"; a banner when the recheck is late or the forecast is broken) · top pick today · official warning if it touches the pick · Today in your areas ("19 of 21 open today") · Maps (`hometoday`) |
| Lifts running, until the last ride down of the area you ski today | Today | closure card while a lift you can reach is closed (one card for several; reopened = calm card for 30 min) · last lift card (+ caution line under 30 min) · official warning if it touches the area you ski today · Today in your areas ("18 of 21 open now") · Maps (`live`; with no closure: "live · no news", the last lift card leads) |
| Last ride down to 19:00 | Today | quiet line "Your ski brief comes at 19:00" · last lift card "Lifts closed for today" (the answer line, no big time) · Today in your areas ("Lifts closed for today") · Maps (`live` "after the last lift") |
| 19:00 to 24:00 | Tomorrow (`hometom`: the brief is the news) | Tomorrow's order (`home-bar.md`). Today stays one tap away with the after-the-last-ride view |

## When modules leave or arrive
| Module | Arrives | Leaves |
| --- | --- | --- |
| Change card | with the 06:30 recheck, only when something changed (the same moment the 06:30 note goes out) | when the lifts of the area you ski today open, or when you open that area (you have decided) |
| Top pick today | from 00:00 | when Alpy knows the area you ski today (the signal below); without a signal it stays all day |
| Closure card | with the resort website's change (push "Hochzillertal: Wedelexpress closed") | when the lift reopens (+ 30 min calm card), or after the last ride |
| Last lift card | when Alpy knows the area you ski today, from lift opening | at 19:00 (after the last ride it turns into "Lifts closed for today"); not shown when lift status is broken |
| Official warning | while a warning touches the pick (morning) or the area you ski today (on the mountain) | when it ends or no longer touches them |
| Today in your areas, Maps | always | never (last on the page, D148) |

## The "area you ski today" signal (call to confirm, QA Q12 open with Erfan)
The area you opened today, or your location while the app is open (if granted); never background location (Play policy, 13 Oct). With no signal: nothing on-mountain is sent (no closure push, no 12:30 push) and Home Today keeps the morning layout (top pick, your areas, maps) without closure or last lift cards. Erfan's call: whether to offer a one-time "Skiing Hochzillertal today?" instead.

## States
Every window keeps the data states of its parts (banners on top of the scroll, Freshness on each live card: outside the brief the age always shows, D11). Forecast and warnings come from the same weather feed: when it is down, the broken banner names both ("Today's forecast and warnings are not loading"), so a warning never drops silently (D218, QA R3). Lift data stale: no closure card (we cannot know of one), the degraded banner says so. Lifts from the directory only or broken: no closure card; the last lift card shows the usual hours, or is not shown when nothing is known. Forecast broken: no change card, no pick, rows without a pill (D137); official lift news still shows.
Compose: one `LazyColumn` whose items come from a `HomeTodayState(window, signal, data)` reducer; each part is its own composable (`ChangeCard`, `TopPickCard`, `ClosureCard`, `LastLiftCard`, `WarningCard`, `AreasSection`, `MapTiles`). iOS: the same list in a `ScrollView` + `LazyVStack`.
