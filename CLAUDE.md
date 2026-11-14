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
- The app builds the 17 screens of onboarding and parts 1 to 3, plus Snow Rush in the onboarding. The 14 screens new
  in delivery 2 (parts 4 to 8, pisteplan) and every planned screen are empty "To be continued…" placeholders
  (`ToBeContinued`); build them only when the developer asks (developer's decision, 2026-11-14).
- The weekly sync is done by the `alpy-design-sync` agent (.claude/agents/alpy-design-sync.md).
