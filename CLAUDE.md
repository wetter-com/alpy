Project rules:
- Kotlin + Jetpack Compose
- Use MVVM
- Avoid global state
- Prefer immutable data
- Always output diffs if possible
- Use existing naming conventions
Design system (Alpy, source of truth for the UI):
@design/alpy/CLAUDE.md
- The handoff in `design/alpy/` (delivery 2026-11-12, design system 0.3.4) is the master; the Figma library mirrors it.
  A new delivery replaces `design/alpy/` as a whole (keep `design/alpy/QUESTIONS.md`).
- Applied Alpy design system version: 0.3.4 (delivery 2026-11-12, `SCREENS_CHANGELOG.md` "Since delivery 2026-11-02"). Apply every newer entry of
  `design/alpy/design-system/CHANGELOG.md` (or the Figma Changelog page) before UI work, then update this note.
- The app builds all 31 screens of delivery 2: onboarding (with Snow Rush), parts 1 to 8 and the official piste map
  (parts 4 to 8 and pisteplan built 2026-11-26). `ToBeContinued` stays only for pages without a design (Units, Data
  sources, About, the live-cam viewer); placeholders inside the built screens are listed in `design/alpy/QUESTIONS.md`.
- The weekly sync is done by the `alpy-design-sync` agent (.claude/agents/alpy-design-sync.md).
