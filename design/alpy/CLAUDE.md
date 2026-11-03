# Alpy design handoff: instructions for Claude

You are the developer's Claude in the Alpy Android repo. This folder (`design/alpy/`) is the complete design handoff from Erfan (UX/UI), delivery 2026-11-02, design system 0.3.4. There is no Figma file. The designer is not in the loop day to day: work from these files, and collect what is unclear in `design/alpy/QUESTIONS.md` instead of guessing.

## 1. First run: set up (once)

When the developer says "set up Alpy" (or this file is read for the first time):

1. Ask the developer before you edit anything, then add this one line to the project's root `CLAUDE.md` (create the file if there is none), so every later session loads these instructions:
   `@design/alpy/CLAUDE.md`
2. Read, in this order: `START_HERE.md`, `PROGRESS.md`, `design-system/README.md`, `design-system/CHANGELOG.md`, then each part's `SCREENS.md` (`onboarding/`, `part-1/`, `part-2/`, `part-3/`). Look at `overview.png` for the whole app.
3. Look at the codebase: what exists already (theme, navigation, components, data layer).
4. Propose a build plan to the developer (section 3) and wait for the go. Do not start coding before that.
5. Create `design/alpy/QUESTIONS.md` with the header in section 6.

## 2. What is designed, and how far

`PROGRESS.md` and `OVERVIEW.html` list every screen of the app (the IA) in rows. Rows marked **Pixel-perfect** are final and in this delivery, in the part folder named there. Rows marked **Planned** are not designed yet: never build their look from anything in the repo or from the IA wording. Where an approved screen taps into a planned screen (`data-to` naming an id that has no file), build a plain placeholder destination with the screen's name and a note "Design comes later", so the navigation graph is complete.

## 3. Build order (propose this, adapt it to the codebase)

1. **Theme** from `design-system/tokens.json`: `MaterialTheme` colour scheme (M3 roles, same names), `AlpyTheme` for Alpy-only roles, typography (Figtree 400 to 800, Data styles with tabular figures), dimens, shapes, elevation. Light first; Dark is a draft.
2. **Library components** the screens use (`data-c` names them, specs in `design-system/components/*.md`, every variant in `design-system/gallery.html`). Build each once.
3. **Kit parts** (`kit-` classes, specs in `<part>/kit/*.md`, CSS in `kit.css`): proposed design system additions the screens need. Every part folder of this delivery carries the same, complete kit; build each kit part once as a shared composable, tokens only.
4. **Screens, part by part, in flow order**: `onboarding` → `part-1` → `part-2` → `part-3`. The order, taps and states of each part are in its `SCREENS.md`. The navigation graph comes from the `data-to` attributes.
5. **Data states** for every data surface (section 5), from the states pages (`screens/*-states.html`) of each part.

After each screen: put the running screen next to `renders/<id>@2x.png` (and the `-full` render for scrolling screens) and fix differences in size, spacing, colour and copy before moving on.

## 4. How to read the files

| Question | Source |
| --- | --- |
| Colours, type, spacing, radius, elevation | `design-system/tokens.json` (Compose names). Never hard-code a value a token covers |
| A component's sizes, states, colours per part | `design-system/components/*.md`, `design-system/gallery.html` |
| A kit part | `<part>/kit/<name>.md`, `<part>/kit.css`, `<part>/kit.html` |
| What a screen looks like, its copy and layout | `<part>/screens/<id>.html` (open in Chrome) and `<part>/renders/<id>@2x.png` |
| Which component an element is | its `data-c` attribute |
| Where a tap leads | its `data-to` attribute and `SCREENS.md` |
| States of a screen | `<part>/screens/<id>-states.html` or `row3-states.html` and their renders |
| Icons, weather and warning icons, illustrations | `design-system/assets/` (Android: `assets/android/drawable-*` WebP for weather, warning icons and illustrations); screen-only art in `<part>/assets/` |

The HTML is a reference, not code to ship. Build in Compose. Screen ids are stable; `areas` in a `data-to` means the screen `areas-a`.

## 5. Rules that must survive implementation

- One Filled (blue, pill) main action per screen; selection uses `secondary`, not `primary`. Bottom sheets are white (surface container lowest).
- Status (open, closed, live, broken) never by colour alone: icon plus word.
- Every live value shows its age and source (Freshness line), except inside the evening brief and on healthy 3D map sheets.
- Official resort data (lifts, pistes, warnings) stays visually apart from Alpy's own forecast and day score.
- Every data surface has these states: healthy, degraded, fallback (cached or ski area directory), broken, and "could change" where a forecast is uncertain. A missing day score shows no number and no bar.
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

A new delivery replaces `design/alpy/` as a whole (keep `QUESTIONS.md`). After an update: read `design-system/CHANGELOG.md` entries newer than the version the app is on, `PROGRESS.md` for newly finished rows, and the changed parts' `SCREENS.md` ("Changed in ..." notes), then propose the update plan.
