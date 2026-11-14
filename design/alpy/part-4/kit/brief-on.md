# Brief card: on and notifications off

Proposed DS addition (1 Nov 2026, row 3; rework 1 Nov after D215, D218; 06:30 wording 2 Nov, D221; status marks round 5, 2 Nov, D226; round 6 variants A and B, 2 Nov, D228) · CSS `kit.css` (ROW 3 · SKI BRIEF ACTIVATION) · screens `pageon` (+ `review/pageon-full.html`), states `review/row3-states.html`.
Why: after the opt-in the "Get your ski brief" card (`area-page.md`) changes IN PLACE, so the user sees on the page they came from that it worked, when it arrives and what to do next. Same Splash card, same spot, same position: the change reads as "this turned on".

## States of the brief card
| State | Title (status: icon + words, never colour alone) | Body | Then | Action |
| --- | --- | --- | --- | --- |
| Off (`page`) | "Get your ski brief" | Where it's best tomorrow, every evening at 19:00. | spot 88 | Filled M "Start my ski brief" → stay |
| On, after 19:00 (`.kit-brief-cta--on`, `pageon`) | status mark **on** (green, spot style) + "Ski brief on" | Where to ski tomorrow, for your stay in Kaltenbach. | spot 64; Brief schedule compact: `dark-mode` 19:00 Every evening · `sunrise` 06:30 Only if conditions change | edge Text button "Open tomorrow's brief ›" → brief (D215: the link says what it does with the brief) |
| On, before 19:00 (`.kit-brief-cta--on.kit-brief-cta--before`) | as above | First one tonight at 19:00, for your stay in Kaltenbach. | spot 64; Brief schedule compact | none: there is no brief yet, so nothing to open |
| Notifications denied (`.kit-brief-cta--off`) | status mark **alert** (amber, spot style; the circled `error` stays for errors) + "Your 19:00 brief can't reach you" (2 lines; D218: say what is lost, not "Notifications off") | It waits on Home, but Alpy can't tell you it's there. | spot 64 | Filled M "Turn on notifications" → Android's notification settings for Alpy |
| Not now | as Off; the stay stays saved, so the button later opens the opt-in step directly | | | |

Title Title/Large `alpy-title`, gap 8 to the status mark (top-aligned, so it sits on the first line when the title wraps); body Body/Medium `alpy-on-surface-secondary`; the card keeps the library Splash gradient and the page card radius, padding and rhythm. No Freshness line: no live values (D11). One call to action per card (D172). The "on" card has no Filled button: the page then has none (nothing left to start). Changing the place or the times, or turning the brief off, lives in Profile (later row), never on this card (D215).

## Status marks, round 6 (D228): two flat variants, Erfan picks (proposed DS addition)
Erfan (D226): message, meaning and colours right, but the mark must fit the card's spot. Round 5's glossy 3D marks read as 1990s download-site spam and are **rejected** (D228). Round 6 rule: minimal and flat like the DS icons and the spot art: flat fills only, no gloss, highlight arcs, sparkles, bevel, drop shadow or gradient.
Shared part `.kit-status-disc` (CSS only, tokens): a solid disc in the status colour with a DS line glyph. On = `--alpy-success` (green-700) disc + `--alpy-on-success` check (DS `check`, 7:1+). Alert = `--kit-status-alert-container` (amber-300, the spot's sun tone; **light primitive mapped once in kit.css, no light role covers it**) + `--kit-status-on-alert` = `--alpy-caution` (amber-700, 5.2:1) exclamation (`kit-icon--priority-high`, session `assets/icon-priority-high.svg`: the DS error/warning exclamation alone, 1.8 stroke, round caps). Dark (draft): success and caution roles of the dark theme (green-300 + green-900, amber-300 + amber-900). Decorative (`aria-hidden`): the title words carry the status.
| Variant | Review | Placement | Size | Strength | Risk |
| --- | --- | --- | --- | --- | --- |
| A · Disc in the title | `review/marks-a.html` → `renders/marks-a@2x.png` | before the title words in `.kit-brief-cta__status` (gap 8, top-aligned, 2 down so it centres on the first 28 line) | disc 24 (`--alpy-size-icon`, as the library chip avatar), glyph 18 | status next to the words, seen first; plain M3 icon in a container | closest to a stock status icon; little tie to the spot |
| B · Badge on the spot | `review/marks-b.html` → `renders/marks-b@2x.png` | on the lower right edge of the 64 spot (`.kit-brief-cta__spot`, right 2, bottom 0); the title stays plain words | disc 20 (`--alpy-size-icon-sm`), glyph 16, 2 cut-out ring in the card surface (`--alpy-stroke-control`, not a shadow) | the art itself turns on or warns (D226: match the illustration); calm title; one recognisable pattern (avatar status badge) | smaller, 64 dp from the words; the words must carry the status (they do) |
Compose: A `Box(Modifier.size(24.dp).background(success, CircleShape)) { Icon(check, null, Modifier.size(18.dp), tint = onSuccess) }` in the title `Row`; B the same disc 20 in a `Box` over the spot `Image`, `Alignment.BottomEnd`, with a 2 dp `border` in the card surface. iOS: the same, 24 / 20 pt.
Rejected (D228): round 5 `.kit-status-mark` (`assets/mark-brief-on-light.svg`, `mark-brief-alert-light.svg`, generator `_tmp/gen_marks.py`): glossy discs with highlights and sparkles. Still referenced by `screens/pageon.html` and `review/row3-states.html` until Erfan picks; then `gen_row3.py` switches to the picked variant and the old SVGs and the `.kit-status-mark` rule go. Also retired: `check-circle` / `warning` line icons as the status (D226).

## Snackbar on activation (`.alpy-snackbar.kit-snackbar`)
Library Snackbar over the in-area bar, 12 above it, 16 side margins. The brief for tomorrow is computed at 19:00, so the text depends on when the user turns it on:
| Activated | Snackbar | Action | Duration |
| --- | --- | --- | --- |
| Before 19:00 | "Your first brief arrives tonight at 19:00" | none | 4 s |
| At or after 19:00 (the `pageon` screen, 19:24) | "Tomorrow's brief is ready" | none (the card link "Open tomorrow's brief ›" is the one route, QA row 3) | 4 s |

## Activation fails (`review/row3-states.html`, optin · activation fails)
Offline or a server error after "Turn on my ski brief": the opt-in sheet stays open with its button, a two-line library Snackbar (`.kit-snackbar--sheet.kit-snackbar--over-actions`, 12 above the action group) says "Couldn't turn on your ski brief. Try again when you're online." with the action "Retry". Nothing shows as on: the page keeps "Get your ski brief", no "on" card, no confirmation snackbar.

Morning note wording, everywhere (opt-in, this card, specs, D221): "Only if conditions change" ("score" alone is not understood by every user). The opt-in shows the note itself instead of a describing line (D220).

Compose: the card is one `Card` with `when (briefState)`; the snackbar from the page `Scaffold`'s `SnackbarHost`. iOS: the same card; a short overlay above the tab bar for the confirmation.

## Changed 4 Nov (D254)
The card is `kit-brief-cta--compact` in every state (get, on, before 19:00, denied): spot 64, 12 between parts. The on state says the times in ONE body line, values as Title/Small in ink: "**19:00** every evening, **06:30** only if conditions change." (was a sentence "Where to ski tomorrow, for your stay in Kaltenbach." plus two schedule rows; the stay is no longer repeated here). Before 19:00: "First one tonight at **19:00**, then at **06:30** only if conditions change." The link "Open tomorrow's brief ›" and the snackbars are unchanged. Body uses `text-wrap: balance`.

## Changed 4 Nov 2026 (D255)
The times sentence ("19:00 every evening, 06:30 only if conditions change.") wraps to two lines at 360 dp next to the spot; accepted (one sentence, no extra element).

## Changed 5 Nov 2026 (D268)
Copy names both pushes (the 4 Nov change alert and the 06:30 update): "19:00 every evening, 06:30 and whenever conditions change." Before 19:00: "First one tonight at 19:00, then 06:30 and whenever conditions change."
