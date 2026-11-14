# Settings list and tab top bars

Proposed DS additions, small (4 Nov 2026, row 7: D246; fix round Q1, Q5, Q6, M5 to M7, M12, M14; 5 switches D257; the morning update and the change alert named together D268; finish 5 Nov) · CSS `kit.css` (ROW 7 block: tab bar, quiet gear, settings rows, unavailable rows, the reason line, the blocked card) · screen `settings` (full length `review/settings-full.html`); tab bars on `resorts`, `profile` · states `review/row7-states.html?row=3` (renders/row7-states-3@2x.png) · every part state `review/row7-kit.html?part=2` (renders/row7-kit-2@2x.png) · gallery `kit.html#row7` · generator `gen_row7.py` (`settings_body`, `switch_row`, `nav_row`, `BLOCKED`).
Why: one honest place for the pushes Alpy designed and the few inputs it needs (D246), built from library List items so it costs the developer nothing new; the tab bars of Resort and Profile share one look.

## Anatomy
```html
<header class="alpy-top-app-bar kit-top-app-bar--fixed">…<button class="alpy-icon-button" aria-label="Back to Profile">…arrow_back…</button><h1 class="alpy-top-app-bar__title">Settings</h1>…</header>
<main class="kit-scroll kit-scroll--page">
  <section class="kit-home-section">
    <div class="kit-section-head"><h2 class="kit-section-head__title">Notifications</h2></div>
    <article class="alpy-card kit-card--page kit-card--list"><div>
      <label class="alpy-list-item alpy-list-item--two alpy-list-item--interactive kit-settings-row">
        <span class="alpy-icon alpy-icon--dark-mode"></span>
        <span class="alpy-list-item__text"><span class="alpy-list-item__headline">Evening brief</span><span class="alpy-list-item__supporting">19:00 before your ski days</span></span>
        <span class="alpy-switch is-selected"><input type="checkbox" role="switch" checked aria-label="Evening brief: 19:00 before your ski days"><span class="alpy-switch__track"><span class="alpy-switch__handle"></span></span></span>
      </label> …
    </div></article>
  </section> …
</main>
```
| Part | Spec |
| --- | --- |
| Settings page | pushed full screen from the gear on Profile; library Top app bar small (Back + "Settings") on the page colour; no navigation bar; `kit-scroll--page` ends 24 above the gesture inset |
| Groups | `kit-home-section` head (Title/Medium `alpy-title`) + `alpy-card kit-card--page kit-card--list` (white, Elevation/1, library inset dividers). Order (D246): Notifications, Your ski trip, App, Privacy and data |
| Switch row `kit-settings-row` | library List item `--two --interactive` as a `<label>`: leading icon 24 `alpy-title`, headline Body/Large, ONE supporting line Body/Medium `alpy-on-surface-secondary` (it says when the push comes: switch rows need it, D256), library Switch (on = `secondary`); the whole row toggles (72 high). Every headline and line fits one line beside the switch at 360 (about 180 dp: measured) |
| Notifications (5) | Evening brief "19:00 before your ski days" (`dark_mode`; "19:00 every evening" without ski days, D242; kept while the brief is pending with Falco, 4 Nov part 4) · Morning update "06:30 and on any change" (`sunrise`; the 06:30 morning update and the change alert named together in one row, D268: the change alert = the day score of your areas, favourites within 150 km, changed since 18:00, 4 Nov part 4) · Lift closures "Where you ski that day" (`lift`, M6) · Last lift home "12:30 reminder on ski days" (`schedule`, a reminder time, not a lift time, M5) · Streak reminder "20:00 if you haven't played" (`play_arrow`; 4 h before the streak breaks at midnight, after the 19:00 brief so the two never stack; time to confirm, 4 Nov part 2) |
| Drill-in row | library List item `--two --interactive` + `kit-row--drill`: icon, headline, the current value as the line, chevron; one target |
| Your ski trip | Where you stay "Kaltenbach · Zillertal, Tyrol" (the one stay format, M12) or "Not set" → place sheet; Ski days (optional, D242) "Sat 12 to Fri 18 Dec · 5 days" or "Not set" (final QA M5: the Evening brief line already says "19:00 every evening") → the ski days picker (Q5, below) |
| Ski days picker (NOT DESIGNED: Erfan's call on scope) | not the M3 date range picker: ski days are rarely one range (12 to 15 plus 18 Dec). A calendar with single-day selection (M3 date picker look, multi-select), as a modal sheet; saved days show as "Sat 12 to Fri 18 Dec · 5 days" |
| App / Privacy and data | Units "°C, cm, km"; Language "English"; Privacy choices "Measuring app use: allowed" → the privacy sheet in its from-Settings state (privacy-sheet.md, Q6; the canvas connector points at the `privacy` frame because that state exists only as a state cell: read it as the dismissable from-Settings sheet, final QA M7); Data sources "Where every number comes from"; About Alpy "Version 1.0" |
| Tab bar `kit-top-app-bar--tab` | Resort ("Ski areas") and Profile: library Top app bar small, title on the 20 edge of the section heads (row padding 4 + 16, M14), no Back, page colour at rest |
| Quiet gear `kit-icon-button--quiet` | library standard icon button, `settings` in `on-surface-variant` (D114: small and light); on Profile only (D246) → settings |
| Blocked card `kit-status-card--settings` | the row 5 status card without a spot: title Title/Large `alpy-title` with the flat alert disc (`kit-status-disc--alert` + `priority_high`, D229) before the words, ONE line: "Alerts can't reach you" (final QA M17: "Your brief and alerts can't reach you" wrapped, D260), one line Body/Medium, ONE Filled M full width; body gap 16 |
| Unavailable row | library disabled List item + Switch (`is-disabled`, `input disabled`), the stored position kept (D218: unavailable, not off); the leading icon greys with the text. A line that says WHY stays readable: `kit-settings-row__why` keeps `alpy-on-surface-secondary` (M7) |
Tokens: `--md-sys-color-secondary` (switch on), `--alpy-state-disabled-content` / `--alpy-state-disabled-container`, `--alpy-on-surface-secondary`, `--alpy-title`, `--md-sys-color-on-surface-variant`, `--kit-status-alert-container`, `--alpy-space-12/16/24`.

## Behaviour: switching a push on (final QA Q3, 5 Nov)
- Onboarding never asks Android for notifications; the brief opt-in does (D224). So a user who never turned the brief on (`homeoff`, D243) reaches Settings with Android's notification permission (POST_NOTIFICATIONS, Android 13+) never asked.
- Defaults for that user: all five switches OFF; where you stay and ski days "Not set". No status card: nothing the user chose is lost. (Call for Erfan: or only the brief off and the other four preset on, waiting for the permission.)
- Switching ANY row on while the permission was never asked first shows Android's own permission dialog (the OS dialog, drawn as on the opt-in). Allow: the switch stays on. Don't allow: the switch falls back off and the blocked card appears (state "Notifications blocked"). Below Android 13 there is no dialog; the switch simply turns on.
- Switching the Evening brief on without a stay first opens the approved stay sheet "Where are you staying?" (the `place` / `stay` sheet: search, Use my location, nearby tiles; its Continue saves the stay), then the dialog: the steps of the approved opt-in (D38, D224) without its hero. Dismissing the stay sheet leaves the switch off. (Route: call for Erfan.)
- Developer note: on Android 13+ `NotificationManagerCompat.areNotificationsEnabled()` is false before the permission is asked, so "never asked" and "blocked" need a stored flag ("asked once"); never asked = all off and no card; asked and refused = the blocked card. After two refusals Android stops showing the dialog: the switch then opens the blocked card's route (Android's notification settings for Alpy).

## States (built: `review/row7-states.html?row=3`, 7 cells; `review/row7-kit.html?part=2`)
| State | Change |
| --- | --- |
| Healthy (main, `settings`) | the Profile user (Q1): notifications allowed, all five on, ski days set |
| Notifications never turned on (final QA Q3) | all five off, no card; where you stay and ski days "Not set"; any switch-on asks Android first, the Evening brief opens the stay sheet first (Behaviour above). Defaults and route: calls for Erfan |
| Ski days not set | Ski days "Not set"; the Evening brief line "19:00 every evening" says what that means, once (D242, final QA M5) |
| Notifications blocked for Alpy in Android | the blocked card first in Notifications (D218): "Alerts can't reach you" (one line, M17), "Notifications for Alpy are off in Android.", Filled M "Turn on notifications" (opens Android's notification settings for Alpy). The five switch rows are unavailable, not off. Back from Android re-checks; the card goes and the switches work as they were |
| One channel blocked in Android (kit only) | only that row is unavailable, its line says "Off in Android settings" and stays readable (M7) |
| Evening brief off | its switch off (a choice, no alert). The 06:30 morning update has no brief to update, but the change alert still runs (it compares with 18:00, not with the brief, 4 Nov part 4): the Morning update row stays on and its line drops "06:30": "When conditions change" (call to confirm). Brief back on: the line returns. Lift closures, Last lift home and Streak reminder do not depend on the brief |
| Streak reminder off | only the switch; the streak keeps counting on Profile |
| Measuring app use not allowed | Privacy choices line "Measuring app use: not allowed"; it opens the same sheet to change it |
| Privacy choices opened | the privacy sheet from Settings (privacy-sheet.md): handle, scrim and Back close it; one line with the current choice; Deny or Accept stores it and closes back here |
| Switch row hovered / pressed / focused | library state layers 8 % / 10 %; focus ring 3 dp inside the row (the card clips outside rings) |
| Drill-in pressed / focused, gear pressed / focused | library states |
No data states: Settings holds your own choices (stored on the phone, synced later); offline changes nothing here. No error state.

## Accessibility
Switch rows: the `label` makes the whole row the target; the switch's name is headline + line ("Morning update: 06:30 and on any change"); unavailable switches are `disabled` (announced "dimmed / unavailable") with the line saying why where one exists. The blocked card title is an `h2`; the Filled button names its result ("opens Alpy's notification settings in Android"). Status never by colour alone (disc + words). Contrast: headlines ink, lines `alpy-on-surface-secondary` 9.9:1, icons `alpy-title`; disabled content 38 % (exempt; the card says what is lost). Targets: rows 72, Back and gear 40 in 48.

## Compose / iOS
Compose: `Scaffold(topBar = TopAppBar(navigationIcon = Back)) { LazyColumn { section("Notifications") { if (blocked) StatusCard(…); Card { ListItem(leadingContent = Icon, supportingContent = Text(maxLines = 1), trailingContent = Switch(checked, onCheckedChange = null, enabled = !blocked), modifier = Modifier.toggleable(value, enabled = !blocked, role = Role.Switch)) } } … } }`; blocked = `NotificationManagerCompat.from(ctx).areNotificationsEnabled() == false` (per channel: `getNotificationChannel(id).importance == IMPORTANCE_NONE`); the action opens `Settings.ACTION_APP_NOTIFICATION_SETTINGS`. Notification channels = the five rows (the Morning update row is one channel for the 06:30 update and the change alert). iOS: `Form` with `Section`s and `Toggle`s (`.disabled(blocked)`), `UNUserNotificationCenter.getNotificationSettings` for the blocked state, the action opens `UIApplication.openNotificationSettingsURLString`; the gear in the Profile navigation bar.

## Open calls (to confirm)
- "Morning update" / "06:30 and on any change": D268's example ("Morning update and changes" / "06:30 and whenever conditions change") cut and wrapped at 360 (measured), so the shortest plain wording that keeps one line each. Alternative: two lines under the headline.
- Evening brief off: the line "When conditions change" (the 06:30 part has nothing to update without the brief).
- One switch for both the 06:30 update and the change alert (one channel), not two.
- Streak reminder at 20:00 (Falco).
- "Last lift home, 12:30 reminder on ski days" while no ski days are set: a ski day = any day you open Alpy at a ski area (Falco), or the switch only appears with ski days.
- About Alpy uses the `resorts` icon, the Resort tab symbol (QA M10, final QA M6): `info` for About and `link` or `help` for Data sources; Erfan's pick, kept as built.
- Notifications never turned on (final QA Q3): the defaults (all five off, or only the brief off) and the Evening brief route (stay sheet, then Android's dialog).
- Notification load and brand (final QA E5): five pushes, all on by default for an opted-in user: the 19:00 brief, the change alert (any time after 18:00), the 20:00 streak reminder one hour after the brief, every day, also for someone who never played. Options: the streak reminder off until the first run; one push per evening (the streak reminder skipped when the brief went out).
- Morning update copy (final QA E6): "06:30 and on any change" differs from the app-wide D270 wording "06:30 and whenever conditions change" and pre-decides "what counts as a change" (4 Nov part 4); with the brief off the headline still says "Morning update" over "When conditions change". Options: a two-line line "06:30, and whenever conditions change"; or a headline that holds in both states ("Changes" / "Updates").
- Privacy sheet from Settings keeps "You can change this anytime in Profile." (D155 verbatim, final QA E11) while the user is already there: keep verbatim, or drop the sentence in the from-Settings state only.
- The ski days picker frame (Q5, final QA E4): Settings "Ski days" and the approved `homebefore` "Edit ski days" lead to a row with no destination; draw it in row 7 or 8 (scope call).
- Theme (dark mode) left out until dark mode is designed.

Changelog: 4 Nov (row 7): switch rows, drill-in rows, tab bars, quiet gear; states: unavailable rows, the blocked status card, the inside focus ring; fix round: Q1, Q5, Q6, M5 to M7, M12, M14. 4 Nov (D257): five switches (change alert, streak reminder). 5 Nov finish: the change alert row named with the 06:30 morning update (D268), its brief-off line, the streak-reminder-off state; the old "Needs the evening brief" state retired. 5 Nov final QA fix round (`review/row7-final-qa.md`): the "never turned on" state and the switch-on behaviour (Q3), "Not set" for ski days (M5), the one-line blocked title (M17), the privacy connector note (M7). Backups `before_row7_finalfix/`.
