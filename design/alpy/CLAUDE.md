# Alpy design handoff: instructions for Claude

You are the developer's Claude in the Alpy Android repo. This folder (`design/alpy/`) is the complete design handoff from Erfan (UX/UI), delivery 2026-11-12, design system 0.3.4. There is no Figma file. The designer is not in the loop day to day: work from these files, and collect what is unclear in `design/alpy/QUESTIONS.md` instead of guessing.

## 0. Which situation are you in? (decide this first, nobody will tell you)

The developer may hand you this zip without a word. Work it out yourself:
- **Update (most likely):** the repo already has `design/alpy/` from an earlier delivery, or the root `CLAUDE.md` already has the line `@design/alpy/CLAUDE.md`, or the app already has Alpy screens (delivery 1 of 2 Nov 2026 had `onboarding`, `part-1` to `part-3`). Then: replace `design/alpy/` with this folder as a whole (keep `QUESTIONS.md`), skip section 1's setup steps 1 and 5, and follow **section 7 (Updates)** now, starting from the changelog entry "Since delivery 2026-11-02".
- **First run:** none of the above. Follow section 1.
Either way, end with a plan for the developer and wait for the go before you change code.

## 1. First run: set up (once)

When the developer says "set up Alpy" (or this file is read for the first time):

1. Ask the developer before you edit anything, then add this one line to the project's root `CLAUDE.md` (create the file if there is none), so every later session loads these instructions:
   `@design/alpy/CLAUDE.md`
2. Read, in this order: `START_HERE.md`, `PROGRESS.md`, `SCREENS_CHANGELOG.md` (what changed in screens of earlier deliveries; if the app already has Alpy screens, apply it first), `design-system/README.md`, `design-system/CHANGELOG.md`, then each part's `SCREENS.md` (`onboarding/`, `part-1/` to `part-8/`). Look at `overview.png` for the whole app and at `<part>/previews/*.webp` for each screen.
3. Look at the codebase: what exists already (theme, navigation, components, data layer).
4. Propose a build plan to the developer (section 3) and wait for the go. Do not start coding before that.
5. Create `design/alpy/QUESTIONS.md` with the header in section 6.

## 2. What is designed, and how far

`PROGRESS.md` and `OVERVIEW.html` list every screen of the app (the IA) in rows. Rows marked **Pixel-perfect** are final and in this delivery, in the part folder named there. Rows marked **Planned** are not designed yet: never build their look from anything in the repo or from the IA wording. Where an approved screen taps into a planned screen (`data-to` naming an id that has no file), build a plain placeholder destination with the screen's name and a note "Design comes later", so the navigation graph is complete.

## 3. Build order (propose this, adapt it to the codebase)

1. **Theme** from `design-system/tokens.json`: `MaterialTheme` colour scheme (M3 roles, same names), `AlpyTheme` for Alpy-only roles, typography (Figtree 400 to 800, Data styles with tabular figures), dimens, shapes, elevation. Light first; Dark is a draft and comes only from the design system's Dark tokens (no Dark screen frames ship).
2. **Library components** the screens use (`data-c` names them, specs in `design-system/components/*.md`, every variant in `design-system/gallery.html`). Build each once.
3. **Kit parts** (`kit-` and `kv-` classes, specs in `<part>/kit/*.md`, CSS in `kit.css` and the visual layer `kit-visual.css`, linked after it): proposed design system additions the screens need. Every part folder of this delivery carries the same, complete kit; build each kit part once as a shared composable, tokens only.
4. **Screens, part by part, in flow order**: `onboarding` → `part-1` → `part-2` → `part-3` → `part-4` → `part-5` → `part-6` → `part-7` → `part-8`. The order, taps and states of each part are in its `SCREENS.md`. The navigation graph comes from the `data-to` attributes.
5. **Data states** for every data surface (section 5), from the states pages (`screens/*-states.html`) of each part.

After each screen: put the running screen next to its preview `<part>/previews/<id>.webp` (or `<part>/screens/<id>.html` open in Chrome at 360 dp wide) (and the `-full` frame for scrolling screens) and fix differences in size, spacing, colour and copy before moving on. Read sizes and colours from the HTML's classes and the CSS it links, not by eye.

## 4. How to read the files

| Question | Source |
| --- | --- |
| Colours, type, spacing, radius, elevation | `design-system/tokens.json` (Compose names). Never hard-code a value a token covers |
| A component's sizes, states, colours per part | `design-system/components/*.md`, `design-system/gallery.html` |
| A kit part | `<part>/kit/<name>.md`, `<part>/kit.css`, `<part>/kit.html` |
| What a screen looks like, its copy and layout | `<part>/screens/<id>.html`: read its markup (`data-c`, `data-to`, copy) and the CSS it links (`design-system/`, `kit.css`, `kit-visual.css`); open it in Chrome to see it. To SEE a screen without a browser, look at `<part>/previews/<id>.webp` (a picture of the same frame; long frames in screen-height pieces `<id>-1.webp`, `<id>-2.webp`, ...); the HTML is the design and wins where they differ |
| Which component an element is | its `data-c` attribute |
| Where a tap leads | its `data-to` attribute and `SCREENS.md` |
| States of a screen | `<part>/screens/<id>-states.html`, `row<N>-states.html` or `d368-avalanche-states.html`, all HTML (`?row=N` shows one row) |
| Icons, weather and warning icons, illustrations | `design-system/assets/` (Android: `assets/android/drawable-*` WebP for weather, warning icons and illustrations); screen-only art in `<part>/assets/` |

The HTML is a reference, not code to ship. Build in Compose. Paths like `review/<name>.html` or `renders/<name>@2x.png` named inside the kit specs are the designer's working files: the frame of the same name is `<part>/screens/<name>.html`, and the pictures ship as `<part>/previews/<id>.webp`. Screen ids are stable; `areas` in a `data-to` means the screen `areas-a`.

## 5. Rules that must survive implementation

- One Filled (blue, pill) main action per screen; selection uses `secondary`, not `primary`. Bottom sheets are white (surface container lowest).
- Status (open, closed, live, broken) never by colour alone: icon plus word.
- Every live value keeps its age and source in the data model and the accessible name, but the Freshness line shows on screen only when the data is not fresh (stale, fallback, broken). Healthy data shows no Freshness line (decision D256, 4 Nov 2026).
- Official resort data (lifts, pistes, warnings) stays visually apart from Alpy's own forecast and day score.
- Every data surface has these states: healthy, degraded, fallback (cached or ski area directory), broken, and "could change" where a forecast is uncertain. A missing day score shows no number and no bar.
- Sticky: only the bottom navigation bar and the brief's "Share with your group" bar. Every top bar scrolls away with the page (`kit/scroll-behaviour.md`).
- Touch targets 48 dp, 56 dp for actions used on the mountain. Text contrast 4.5:1, key data 7:1.
- Copy in the screens is final English copy unless `SCREENS.md` says otherwise. German uses "du".
- Example content (places, lift names, photos marked as stand-ins, the 3D map image) is placeholder for live data.

## 6. Questions for the designer

Never invent a design. When something is missing, unclear or not buildable, use the closest library component as a marked placeholder and add one line to `design/alpy/QUESTIONS.md`:

```
# Questions for Erfan (Alpy UX/UI)
| Date | Part / screen id / element | Question | What we did meanwhile |
| --- | --- | --- | --- |
```

Tell the developer when new lines were added, so they can send the file in one go.

## 7. Updates

A new delivery replaces `design/alpy/` as a whole (keep `QUESTIONS.md`). After an update: read `SCREENS_CHANGELOG.md` entries newer than the delivery the app is built from (screens and kit parts already built: what changed, which files, what to change in code), `design-system/CHANGELOG.md` entries newer than the version the app is on, `PROGRESS.md` for newly finished rows, and the changed parts' `SCREENS.md` ("Changed in ..." notes), then propose the update plan.

Screens that left the app stay out: `lastlift` (Last lift home), `homebefore` (Home days before the trip), `daysheet` (the day sheet), `restday` (No ski day tomorrow). If the app has placeholders or code for them (for example placeholder destinations from an earlier delivery), propose removing them and re-pointing their links as the current `data-to` attributes say (Home's last lift card opens nothing; the 12:30 last lift push opens Lifts). Their specs may still appear in a kit or one states page; they are marked "do not build".

## 8. German strings (may arrive separately)

The English copy in the screens is final. A German translation is being prepared from a strings table (`Alpy_strings_EN-DE.xlsx` or `.csv`: columns Key, English, German, Type, Max characters, Screens, Placeholders). It may reach the developer directly, without the designer. When it arrives: the Key column is the Android string resource name; put English in `res/values/strings.xml` and German in `res/values-de/strings.xml`; `%1$s` placeholders are already Android format; example names (ski areas, lifts, huts) are data, not strings. Check German lengths against the screens (German runs about a third longer) and list any text that does not fit in `QUESTIONS.md`.
