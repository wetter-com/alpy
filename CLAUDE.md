Project rules:
- Kotlin + Jetpack Compose
- Use MVVM
- Avoid global state
- Prefer immutable data
- Always output diffs if possible
- Use existing naming conventions
Design system (Alpy, source of truth for the UI):
@design/alpy/CLAUDE.md
- The handoff in `design/alpy/` (delivery 2026-11-02, design system 0.3.4) is the master; the Figma library mirrors it.
  A new delivery replaces `design/alpy/` as a whole (keep `design/alpy/QUESTIONS.md`).
- Applied Alpy design system version: 0.3.4 (2026-11-02). Apply every newer entry of
  `design/alpy/design-system/CHANGELOG.md` (or the Figma Changelog page) before UI work, then update this note.
- Planned tabs (Home, Resort, Profile) keep the current Brief, Resorts and Profile screens until their design arrives
  (developer's decision, 2026-11-03).
- The weekly sync is done by the `alpy-design-sync` agent (.claude/agents/alpy-design-sync.md).
