# Visual brief card: "Get your ski brief" (kv-brief)

Proposed DS addition (6 Nov 2026, approved r6; D296 #4, D308, D316, D317, D320 #4; art redrawn 7 Nov, D326 #6; **8 Nov, D335 #3, D336 #3 #6, D337 #2: the art left the card, the player's character peeks over its top edge**) · CSS `kit-visual.css` sections 8 and 14 · written by `visual.py` (`brief_card`, `_brief_state`, `perch()`) · art `peek-brief-<animal>[-on|-denied][-dark].svg` (`gen_character_art.py`; art needed).
Why: the entry was cluttered (D294 #11). It is its own section (not a slab torn off the day block, D317), its picture says "a brief arrives in the evening" (a notification on a phone at night, D316), title kept large, few words, the button smaller (D296 #4). Since D335 the messenger is the player's game character (kit/visual-peek.md): outside, on top of the card (V2), only its head, nightcap and the paw holding up the phone (D336 #6), so the card keeps no art and the text has the whole width.

## 1. Anatomy
Fix 2 (8 Nov, QA A-m7): the perch holds the peek and the card, nothing else (the snippet had the card nested in its own card).
```html
<div class="kv-perch kv-perch--brief" style="--kv-peek-w:78.6px;--kv-peek-h:47.6px;--kv-peek-edge:47.6px">
  <img class="kv-peek" src="../assets/visual/peek-brief-nussi.svg" data-dark-src="../assets/visual/peek-brief-nussi-dark.svg" alt="" aria-hidden="true">
  <section class="alpy-card kv-brief kit-brief-cta kit-brief-cta--compact" aria-labelledby="pg-brief">
    <div class="kit-card__body">
      <div class="kit-brief-cta__top">
        <div class="kit-brief-cta__text"><h2 class="kit-brief-cta__title" id="pg-brief">Get your ski brief</h2><p class="kit-brief-cta__body">Every evening at 19:00.</p></div>
      </div>
      <button class="alpy-button alpy-button--filled alpy-button--s" data-to="stay">Start my ski brief</button>
    </div>
  </section>
</div>
```
| Part | Light | Dark |
| --- | --- | --- |
| Card | white (surface-container-lowest), corner large 16, Elevation/1, no border | the night card: `--kv-night-a` #1d4373 to `--kv-night-b` #10233c (160°) with the dark dust tile, no shadow |
| Body | padding 16, gap 16 | same |
| Top | the text alone, full width (no art column since D335 #3) | same |
| Title | the kit title size, title ink (blue-700) | the kit's Dark title |
| Line | Body/Medium, secondary; ONE short line ("Every evening at 19:00.") | same |
| Art | **none in the card** (D335 #3). The peek `peek-brief-nussi.svg` (78.6 x 47.6) stands behind the card's top edge, 8 dp from its right edge, its box 16 dp under the hero's card edge (D337 #2, was 8): the nightcapped head and the paw holding up the phone (blue-700 body, the night screen); on the phone the notification banner a little wider than the phone, over the top of its screen (white with a blue-200 hairline), its app tile blue-700 with a **yellow bell** (sun-300, 7.1:1), and under it a **small white moon** with blue-300 moonlight. The bell is the biggest thing on the phone and its first read (the banner 17.5 grid units high; the bell 12.9 x 8.3 units on its 13.1 tile; the moon 6.6 across with one faint halo; D337 #2, D338, D339: the bell 2.0x the moon's height). No stars, no disc (D335 #3) | `peek-brief-nussi-dark.svg`: the same drawing with the moonlight rim; the banner blue-600 with a blue-400 edge (a white banner would be the brightest thing on the night card) |
| Button | the one Filled main action, size S, full width (D21) | same |
Placement: its own card after the hero inside its perch (`kv-perch--brief`): the peek's box 16 dp under the hero's card edge, the card under the peek (553.6 on `page`); never inside the day block. A calm screen (broken data, an offline banner, a warning: `calm()`) shows the card without the peek and without art. (Before D337: 8 below the hero, `.kit-scroll > .kv-hero + .kv-brief`, still used by frames not yet redone.) On Home (`homeoff`, part-6) the kit's plain Splash brief card takes the compact variant first (`home_brief`), so the card is the page's card, one look per job (D288); it sits 8 under Home's hero (under the banner and the day switch alone when the forecast is broken).

## 2. States (part-3: `_brief_state` in visual.py, called by `brief_card` when the card is not the Get card)
The kit's brief-on states (brief-on.md) keep their content, marks (D218, D229) and taps; they take this card surface (white in Light, the night card in Dark), no art in the card, and the peek with the state on its banner (D337).
| State | Where | Title | Line | Action | Art |
| --- | --- | --- | --- | --- | --- |
| Get | page, stay and optin behind the sheet, row3-states "not now" | "Get your ski brief" | "Every evening at 19:00." | Filled S full width "Start my ski brief" → stay | peek, yellow bell (`peek-brief-<animal>`) |
| Get on Home (part-6) | homeoff, homeoff-full, row6-main, row6-states homeoff cells | "Get your ski brief" | "Every evening at 19:00." (the kit: "Where it's best tomorrow, every evening at 19:00.", the page's copy, D243) | Filled S full width "Start my ski brief" → page | peek, yellow bell |
| On | pageon, pageon-full | success disc + "Ski brief on" | "**19:00** every evening, **06:30** and whenever conditions change." | Text S edge "Open tomorrow's brief ›" → brief | peek, the yellow bell (D346 #3: no check; the `-on` files equal the Get files, kept as names) on the banner's tile (`-on`) |
| On before 19:00 | row3-states | success disc + "Ski brief on" | "First one tonight at **19:00**, then **06:30** and whenever conditions change." | none | peek, the yellow bell (D346 #3: no check; the `-on` files equal the Get files, kept as names) (`-on`) |
| Notifications denied | row3-states | amber disc + "Your 19:00 brief can't reach you" | "It waits on Home, but Alpy can't tell you it's there." | Filled S full width "Turn on notifications" (was M) | none since Fix 1 #11e (calm, a caution state); the drawn `-denied` file (a muted grey bell) is not used |
- **No art in the card in any state** (D337): the status titles have the whole width (OPEN_CALLS 20, the 64 art, is closed by this). Built on every frame with the card (page, stay, optin, pageon, row3-states, homeoff, row6; `_brief_state` and `brief_card` are shared).
- **Notifications denied is calm** (Fix 1 #11e, 8 Nov): no peek on the denied card (a caution state, kit/visual-peek.md rule 3); the `-denied` art stays drawn, unused.
- **Rhythm of the on card** (kit refinement, kit-visual section 8): with the Text link as the last child, gap 12 and 8 under the link (the button's own 40 height carries the space, as kit/brief-on.md); the other states keep this card's padding 16 and gap 16.
- Kit gallery: `review/row3-kit.html` shows the three states on the snow page and on the night page (review only).
- Measured (row3-kit): Light title 10.5:1, line 9.9:1, times and link 15.7:1, Filled label 5.6:1, success disc 8.2:1 against the card; the amber disc is decorative (aria-hidden, the title carries the status, D229; 1.6:1, as approved). Dark on the night card's lighter top (#1d4373): title 8.2:1, line 6.5:1, times and link 8.7:1, Filled 7.8:1 (button vs card 5.0:1), success disc 5.6:1, amber disc 6.1:1.

## 3. Accessibility
Light: title 10.5:1, line 9.9:1, button label 5.6:1, button vs card 5.6:1. Dark: title 8.2:1, line 6.5:1, button label 9.1:1 (r3/r4 measured).
The peek is decoration (`aria-hidden`, `alt=""`, pointer-events none), 41 dp from the nearest text (the hour labels above); the card's text and its button are untouched. Art inks: phone blue-700 on the page 9.8:1, bell sun-300 on the blue-700 tile 7.1:1, the check the same, moon white on the night screen 10.9:1 or more, Dark rim blue-300 7.7:1 on the night page.

## 4. Android (Compose)
`Card` with `CardDefaults.cardColors(containerColor = surfaceContainerLowest)` in Light and a `Brush.linearGradient` background in Dark (`isSystemInDarkTheme()`); the peek as `PeekBehind(card, pose)` (kit/visual-peek.md 5) with one drawable per state and animal (`drawable` and `drawable-night`). iOS: the same vectors as PDF in a `ZStack` behind the card.

## Changed 8 Nov 2026 (Fix 1)
- **#11e:** notifications denied: no character (calm, visual-peek.md).
- **#7:** On, with the snackbar ("Tomorrow's brief is ready", "Your first brief arrives tonight at 19:00"): on the return from the opt-in the page brings the card into view so the card AND the next card's head (with its snow load) end 8 dp above the snackbar (Compose: `bringIntoView` on that rect, once). The snackbar then lies on card content only, never on "Open tomorrow's brief", a card's edge, its load or its title. The page has scrolled, so the top bar takes its scrolled surface (the area name is still in view, no bar title). Frames: `screens/pageon.html`, `review/row3-states.html` (on before 19:00).


## Changed 12 Nov (D380): scroll behaviour
See `kit/scroll-behaviour.md`: the bottom nav bar and the brief's Share bar are sticky; Home's place bar and the ski area page's Back and favourite scroll away with the page.
