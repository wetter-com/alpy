# wetter-ski-android

Native Android (Kotlin + Jetpack Compose) implementation of the wetter.com **ski-area screens**
that the wetter.com apps currently load from the `web-app-react` Next.js app in a WebView:

1. Ski-area list (`/skigebiete/`)
2. Ski-area overview (`/skigebiete/{country}/{name}-{id}/`)
3. Weather & snow (`.../wetter-schnee/`)
4. Slopes & lifts (`.../pisten-lifte/`)

The feature is built as **library modules** with a thin demo `:app`, so it can be dropped into the
multi-module wetter.com Android app later. Everything the WebView bridge used to provide
(config, consent, location, external navigation, analytics) is an interface in `:core:host`.

## Modules

| Module | Purpose |
|---|---|
| `:app` | Demo shell: `MainActivity`, NavHost, demo implementations of the host interfaces. Flavors `live` (real API) and `mock` (JSON fixtures). |
| `:feature:ski` | The four screens: ViewModels, UiState, mappers, navigation routes, ski strings (12 locales, `ski_` prefix). |
| `:core:network` | Retrofit/OkHttp client for the matlocq API, `@Serializable` DTOs, JSON fixtures for tests. |
| `:core:ui` | Theme (light/dark), typography, icons, reusable composables. |
| `:core:common` | Formatters, locale/country table, `SkiResult`. |
| `:core:host` | Interfaces the host app implements: `SkiHostConfigProvider`, `ConsentProvider`, `LocationProvider`, `SkiHostNavigator`, `SkiHostCallbacks`, `SkiAnalytics`. |

Stack: Kotlin 2.3, AGP 9.4, compileSdk 37, Compose (BOM 2026.09) / Material 3, Navigation Compose 2.9 (type-safe routes),
Koin, Coil 3, Retrofit + OkHttp + kotlinx-serialization, Robolectric + Compose UI tests, Turbine.

## Setup

1. Copy `local.properties.example` to `local.properties` and fill in the ski app's **own** credentials
   (`snowthority.matlocq.*`, `snowthority.usercentrics.*`, `snowthority.billing.*`, `snowthority.legal.*`).
   Do not use the wetter.com app's keys: the build does not read them. Until the ski app is registered the
   values stay empty; the mock flavour works without any. CI uses the same names in upper case with
   `SNOWTHORITY_` in front (e.g. `SNOWTHORITY_MATLOCQ_TOKEN`).
2. Build and install the demo app:

```bash
./gradlew :app:installLiveDebug
```

   or, without credentials, the fixture-backed flavor:

```bash
./gradlew :app:installMockDebug
```

3. Run unit tests, lint and detekt:

```bash
./gradlew testLiveDebugUnitTest lint
```

## Fixtures

`scripts/fixtures/dump-fixtures.mjs` converts the web app's Jest fixtures
(`application/src/testing/mockedResponses/*.ts`) to JSON for Kotlin tests and the `mock` flavor:

```bash
node scripts/fixtures/dump-fixtures.mjs /path/to/web-app-react
```

## Comparing with the web app

Run the web app locally (Node 22, pnpm) and open it in webview mode with the fake bridge:

```bash
cd /path/to/web-app-react/application && pnpm install && pnpm dev
```

- `http://localhost:3333/skigebiete/?webview=app&webviewFakeBridge=true`
- `http://localhost:3333/skigebiete/schweiz/portes-du-soleil-4105/?webview=app&webviewFakeBridge=true`
- `.../portes-du-soleil-4105/wetter-schnee/?webview=app&webviewFakeBridge=true#talwetter`
- `.../portes-du-soleil-4105/pisten-lifte/?webview=app&webviewFakeBridge=true`
