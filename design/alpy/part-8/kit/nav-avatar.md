# Nav avatar (the Profile item of the Navigation bar, with the game character as its icon)

Proposed DS addition (4 Nov 2026, row 7, D266; happy = the library sun D267, D271; subtle rays in the bar D272, kept D273; finish 5 Nov) · CSS `kit.css` (ROW 7 block, "Row 7 game moods + nav avatar": `.kit-nav-avatar`) · assets `assets/char-nav-<n>-<mode>.svg` (n = 1 Nussi, 2 Pips, 3 Hops; mode = `happy`, `neutral`, `frozen`), drawn by `gen_row7.py` (`nav_svg`) · every state `review/row7-kit.html?part=2` (renders/row7-kit-2@2x.png, "Nav avatar") · true-size check `review/nav-avatar.html` (renders/nav-avatar@1x.png, @2x) · frames: every row 7 frame with the nav bar (`resorts`, `profile` and their states) · gallery `kit.html#row7` · generator `nav()` in `gen_row7.py`.
Why: the Profile tab icon becomes the last played Snow Rush animal (D266, journal 18: the game character on the profile with the streak status). At 24 dp the full illustration says nothing, so the avatar is a favicon: simplified, no scene, the streak mode shown by colour. PLACEHOLDER art until the game art (named only here and in review captions).

## Anatomy
```html
<nav class="alpy-nav-bar" aria-label="Main">
  … Home · Map · Resort (library items) …
  <a class="alpy-nav-item is-selected" aria-current="page" aria-label="Profile, streak met today">
    <span class="alpy-nav-item__indicator"><img class="kit-nav-avatar" src="assets/char-nav-1-happy.svg" alt=""></span>Profile
  </a>
</nav>
```
| Part | Spec |
|---|---|
| Item | the library Navigation item unchanged (padding 4 0, gap 4, indicator 56 × 32, label Label/Medium always visible: "Profile") |
| `kit-nav-avatar` neutral, frozen | 24 × 24 in the library icon slot (`--alpy-size-icon`), corner full, above the indicator's state layer (as the library icon); a 2 dp ring in the bar colour (`--alpy-stroke-indicator`, `surface-container-lowest`) keeps the disc apart from the selected indicator; on the bar the ring is invisible |
| `kit-nav-avatar` happy | 32 × 32 (icon + `space-8`, the indicator height), centred in the 56 × 32 indicator, no ring and no corner (the 1.25 dp gap between disc and rays keeps it apart from the indicator). kit.css matches the happy file by name (`.kit-nav-avatar[src$="-happy.svg"]`) |
| Art (neutral, frozen: 48 grid shown at 24; happy: 64 grid shown at 32) | a FLAT disc in the mode colour; the animal's head and shoulders only, at 84 % (happy 96 % of its 23 dp disc) so a ring of disc colour shows round the head; bold simple shapes (squirrel: head, pointed ears, tail tip, scarf; penguin: white face, beanie; rabbit: long ears, goggles); no trees, sun art, cloud, snow base or flakes |
| Mode colour | `happy` the library sun: disc `sun-300` (`--alpy-sun`) + five short round-capped rays (the Alpy ray shape, D183) in `sun-400` at left, upper left, top, upper right, right: 1.5 dp thick, 2.5 dp long, 1.25 dp clear of the disc, very minimal and subtle (D272) · `neutral` disc `slate-200`, animal in its colours · `frozen` disc `ice-300`, the animal icy (`ice-100` and white, `blue-400` accessories, a white frost cap). The face (closed happy eyes, open dots, worried brows) is a second cue only |
Tokens: `--alpy-size-icon`, `--alpy-space-8`, `--alpy-stroke-indicator`, `--md-sys-color-surface-container-lowest`, `--md-sys-shape-corner-full`; mode colours in the SVGs = the primitives behind `--kit-mood-*`.

## States
| State | Look |
|---|---|
| Unselected | no indicator; the avatar in full colour (never a line icon); label `on-surface-variant` |
| Selected | library indicator `secondary-container` behind the avatar; the 2 dp ring separates them (happy: the gap to the rays does, the rays stay inside the indicator); label `on-surface` |
| Hovered / pressed / focused | the library state layer on the indicator, around the avatar; focus ring on the indicator (library) |
| Disabled | not used: the Profile tab is never disabled |
| Mode | `happy` (streak met today) · `neutral` (still time today; also the first visit and the day after a skip) · `frozen` (streak broken). Always the same mode as the Profile hero (D266). Built 10 Nov: `happy` on every global nav bar (D357 #4), its name "Profile" only (QA G2-m2) until OPEN_CALLS 112 |
| Another animal | the file of the last played animal (`char-nav-2-*`, `char-nav-3-*`), same rules |
| Art missing (not loaded) | fall back to the library `profile` icon (line, filled when selected); the accessible name keeps the streak |
| Offline | unchanged (the art is bundled; the streak counts on the phone) |

## Accessibility
The accessible name starts with the visible label and adds the mode (label in name, WCAG 2.5.3): "Profile, streak met today" · "Profile, play today to keep your streak" · "Profile, streak broken" · "Profile, no streak yet". **Since 11 Nov (QA G2-m2), on every global nav bar the D357 #4 pass draws (rows 1 to 6, row 8, onboarding: `visual.py` `NAV_AVATAR_ITEM`), the name is the visible label only, "Profile", until the mood call (OPEN_CALLS 112) is decided:** those frames cannot know the player's streak (the first visit has never played, the off season has no streak), and a screen reader must never claim a streak that does not exist. When 112 is decided, the name follows the mode the bar draws, with the mode words above. Row 7's own frames (`gen_row7.py`: Resort tab, Profile, their states, the kit and the true-size check) keep their D266 names, drawn with the mode they show. The image is decorative (`alt=""`). Status never by colour alone: the mode is in the name and in words on the Profile screen; the disc colour is the at-a-glance cue. Target: the whole item (≥ 48).

## Check at true size (`renders/nav-avatar@1x.png`)
At 24 dp the three modes read apart by colour: sun yellow, slate, ice blue. The happy rays are a hint at 1x and read as a sun from 2x. Faces and species details show from about 2x (phones are 2.6x to 3x). The neutral disc is the weakest on the white bar, on purpose: "no colour" is the neutral read.

## Roll-out (shared change, finish step to 0.4.0)
**Changed 10 Nov (D357 #4):** rolled out to every global nav bar (all rows, 186 bars), the `happy` pose everywhere for now (Erfan: "when the streak and everything is okay"); whether the mode follows the streak (D266: neutral before today's streak, on the first visit) is open (OPEN_CALLS 112). The text below is history.
Built on every row 7 frame with the nav bar. Every other approved screen with the navigation bar (rows 1 to 6: Home, Map and their states) still shows the library `profile` icon; switching them to the avatar is a shared change for the finish step (re-render each, a line in the developer changelog, D252). The library Navigation item spec gets an "avatar icon" variant at the same step.

## Compose / iOS
Compose: `NavigationBarItem(icon = { Image(painterResource(R.drawable.char_nav_1_neutral), null, Modifier.size(24.dp).border(2.dp, MaterialTheme.colorScheme.surfaceContainerLowest, CircleShape).clip(CircleShape)) }, label = { Text("Profile") }, modifier = Modifier.semantics { contentDescription = "Profile, play today to keep your streak" })`; happy: `Image(painterResource(R.drawable.char_nav_1_happy), null, Modifier.size(32.dp))` (no border, no clip: the drawable carries the disc and its rays). iOS: a tab bar item with the same image (template rendering off, `.renderingMode(.original)`), the mode in the accessibility label; the 32 happy image is scaled to the tab bar's 25 pt icon box, so the rays shrink: check at true size before shipping (iOS adaptation call).

## Open calls (to confirm)
- (10 Nov) The mode on every bar: happy everywhere (built) or D266's modes (OPEN_CALLS 112). The first point below is done (D357 #4).
- The roll-out to rows 1 to 6 (finish step). Until then the canvas shows two Profile icons (final QA E3): row 7 frames the avatar, rows 1 to 6 and row 8 the library icon (D274), so Home to Resort swaps the icon; fine for the handoff only if the finish step comes soon. Erfan's call.
- iOS tab bar icon size for the happy sun (rays at 25 pt).

Changed 11 Nov (D367): on the Profile's own frames (row 7) the avatar keeps following the state shown, as the hero: played today happy; not played yet, the skip just used and the first visit neutral (the first visit's wave is the hero art only, `profile-hero-hello`; the avatar has no hello pose); broken frozen. The leaderboard podium shows "You" with this same avatar file (40 dp, `kv-podium__av--you`), so the player recognises themselves; the other players are plain discs (`profile-player-<n>`), never a mood.

Changed 11 Nov (QA G2-m2): the accessible name on every global nav bar of the D357 #4 roll-out is "Profile" (the visible label only, no mode) until OPEN_CALLS 112 is decided; Compose `contentDescription = "Profile"` there. Row 7's frames unchanged.

Changelog: 4 Nov (D266) three modes by colour, favicon art. 5 Nov happy = sun-300 (D267, D271), five subtle sun-400 rays at 32 dp (D272, kept D273). 5 Nov finish: every mode selected and not drawn in `review/row7-kit.html?part=2`.

Changed 12 Nov (D380 (1)): a brand-new user (onboarding and the first Home, before the first game) never sees the happy "played today" avatar. On `mapfirst`, `skipped`, `homeoff` (+ `review/homeoff-full.html`, the homeoff frames of `review/row6-main.html` and `row6-states.html`) the Profile item shows `char-nav-1-neutral.svg` (the first-visit mode of the Profile: neutral; the avatar has no hello pose) and its accessible name is "Profile, no streak yet" (true for a new user, so it claims no streak; QA G2-m2 kept). Written by `d368_f.py` (step nav), so a `build.py` rerun keeps it. story1 to 3, privacy and areas-a have no nav bar. Every other global bar keeps the happy avatar until OPEN_CALLS 112.
