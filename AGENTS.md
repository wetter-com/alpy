# AGENTS.md

Same rules as the wetter.com Android app (`WetterAndroidProject/AGENTS.md`), adapted to this repository.

## Project Overview

Alpy (formerly Snowthority), the wetter.com ski app: Kotlin, Jetpack Compose, MVVM, built as library modules so they can move
into the wetter.com app later. The module list lives in the `include(...)` block of `settings.gradle.kts`:

```bash
awk '/^include\(/,/^\)/' settings.gradle.kts
```

## Commands

CI (`bitbucket-pipelines.yml`) is the single source of truth for build, test and quality commands:

```bash
grep -E '\./gradlew' bitbucket-pipelines.yml
```

| Purpose                            | Command                                                   |
|------------------------------------|-----------------------------------------------------------|
| Static analysis + lint (MUST PASS) | `./gradlew detekt :app:lintDevLiveDebug :app:lintDevMockDebug :app:lintStoreLiveDebug` |
| Run all unit tests                 | `./gradlew testDebugUnitTest`                             |
| Build debug APKs                   | `./gradlew :app:assembleDevLiveDebug :app:assembleDevMockDebug` |
| Run tests for one module           | prefix the test task with the module, e.g. `:core:consent:` |
| Run a single test class/method     | append `--tests "com.wetter.ski.MyClass.myMethod"`        |

Detekt runs with the wetter.com `detekt.yml` (`warningsAsErrors: true`, `autoCorrect = true`, formatting rules).
Android lint runs with the wetter.com `lint.xml`, `warningsAsErrors = true` and `abortOnError = true`, and **no
baseline**: the project has zero detekt findings, zero lint issues and zero Kotlin compiler warnings, and must stay so.

Install the pre-push hook (runs detekt) once per clone:

```bash
git config core.hooksPath git-hooks
```

## Gradle Output for Agents

- Use `--console=plain --warning-mode=none`, prefer module-specific tasks.
- Redirect the full output to a temporary log file and print a short summary; show the last 80–120 lines only on failure.

## Architecture

- **DI**: Koin only. Use `koinViewModel()` / `koinInject()` in Composables.
- **Async**: coroutines and Flow only.
- **Modules**: `:feature:ski` (screens), `:core:network` (matlocq API), `:core:consent` (Usercentrics, pay or okay),
  `:core:host` (interfaces the host app implements), `:core:ui`, `:core:common`; `:app` is the thin demo shell.
- **Host boundary**: feature code talks to the host only through `:core:host` interfaces (consent, subscription,
  location, navigation, analytics) so the modules can move into the wetter.com app unchanged.

## Code Standards

- **Kotlin only** — no Java files.
- **Strings**: all user-facing text via `stringResource()`. No hardcoded UI strings. The ski-area strings are generated
  for the 12 locales by `scripts/i18n/convert-strings.mjs` from the web app's translations (only keys the code uses).
- **Unused code**: remove unused methods, variables, classes, files and resources (lint `UnusedResources` is an error).
- **Credentials**: only the ski app's own `snowthority.*` keys (see `local.properties.example`); never the wetter.com
  apps' keys, never committed.
- **Magic numbers**: named constants, or a file-level `@file:Suppress("MagicNumber")` only for design tokens,
  drawing code, animation curves and mock data (as the wetter.com theme files do).

### Readability

- **Comments**: only when essential; prefer clear names and structure.
- **Function names**: descriptive.
- **KDoc**: public / `internal` API and non-obvious data classes only.
- **Named arguments** where they make a call clearer.

## Boundaries

|               | Rule                                                                         |
|---------------|------------------------------------------------------------------------------|
| **Always**    | Run `./gradlew detekt` and lint before considering a task complete           |
| **Always**    | Write/update unit tests when changing business logic                         |
| **Ask first** | Modifying Koin modules, navigation graph, or consent/privacy code            |
| **Ask first** | Adding new dependencies or changing versions (they follow the wetter.com app) |
| **Never**     | Add Java files                                                               |
| **Never**     | Commit secrets, API keys or credentials                                      |
| **Never**     | Skip or disable detekt rules, or add a lint baseline                         |

## Testing

- Unit tests for all business logic changes.
- **MockK** for mocking, **AssertJ** for assertions — not JUnit assertions or Mockito.
- Group test phases with blank lines — no `// Given / When / Then` comments.

## Known gaps to the wetter.com rules

- The planner speaks English, German, French and Italian (`res/values*/strings_planner_*.xml`, keys
  `ski_planner_*`); only these four ship (`localeFilters`). The mock data (`MockSkiData.kt`) is still English.
- The existing unit tests use JUnit assertions; new tests use AssertJ, existing ones are migrated when touched.

## Key Files & Configuration

- `detekt.yml`, `lint.xml` — copied from the wetter.com app (lint.xml adds three version checks, see the comment)
- `git-hooks/pre-push` — detekt before every push
- `local.properties.example` — the ski app's own credential keys
- `docs/ski-planner-plan.md`, `docs/backend-apis.md` — planner scope, matlocq APIs, consent rules
- Build variants: `dev` / `store` × `live` / `mock` × `debug` / `release` (no `storeMock`). `mock` uses fixtures and a
  local consent engine.
- Analytics: `PlannerEvents` (feature) → `SkiAnalytics` → Firebase in `:app`, only with the analytics consent.
- Dark theme: `PlannerColors` reads the current `PlannerPalette` (light/dark), set by `PlannerTheme`.
