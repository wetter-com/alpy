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
- The app contains only the screens of the handoff (17 screens) plus Snow Rush in the onboarding. Every planned
  screen (Home, Resort, Profile, the brief, live cam, ...) is a "To be implemented soon" placeholder (`ComingSoon`);
  build it only when its design arrives (developer's decision, 2026-11-11).
- The weekly sync is done by the `alpy-design-sync` agent (.claude/agents/alpy-design-sync.md).
