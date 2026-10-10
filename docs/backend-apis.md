# Backend APIs for the ski app (what wetter.com already runs and pays for)

Source: read-only review of the wetter.com Android app (`WetterAndroidProject`, modules `:data`, `:notification`,
`:app`) and of the web app, 2026-10-10. No credentials are copied here. The ski app uses **its own** credentials
(`snowthority.*` in `local.properties`, see `local.properties.example`); the wetter.com apps' keys are not read.

## The backend: matlocq on api.wttr.io

| | wetter.com Android app | wetter.com web app (ski pages) |
|---|---|---|
| Base URL | `https://api.wttr.io/android/v2` (QA `https://qa.api.wttr.io/android/v2`) | `https://api.wttr.io/web-app/v2` (QA `qa.api.wttr.io/web-app/v2`) |
| Auth headers | `token`, `x-application-id` (per client app), `accept-language` (`de-DE`), `user-agent`, optional `test-variant` | `token`, `X-Application-ID`, `Accept-Language` |
| Client code | generated from `https://qa.api.wttr.io/android/v2/openapi.json` (needs auth) | hand-written |
| Location precision | lat/lng rounded to 4 decimals | – |

Each client app has its own `token` / `x-application-id`. **The ski app needs to be registered as a new client** by
the backend team; its values go into `snowthority.matlocq.*`. Ask at the same time which path it should use
(`/web-app/v2`, `/android/v2` or a new one), see the gaps below.

## What the ski planner needs, and where it comes from

| Planner need | Endpoint | Available in | Notes |
|---|---|---|---|
| Ski area detail (name, country, season, opening hours, mountain/valley coordinates with elevation, prices, contact) | `GET ski-areas/{id}` | web-app/v2 only | already in `MatlocqApi.getSkiArea` |
| Ski area list, filters, countries | `GET ski-areas/`, `GET ski-areas/countries` | web-app/v2 only | `getSkiAreas`, `getSkiAreaCountries` |
| Lifts and slopes (status, counts, lengths) | `GET ski-areas/{id}/lifts`, `.../slopes` | web-app/v2 only | live lift status for the planner's "Lifts right now" |
| Nearby / similar resorts | `GET ski-areas/nearby/{lat}/{lng}?limit&distance&status` | both (android/v2 also `minSlopeMeters`) | android/v2 returns no coordinates or snow |
| Snow depth mountain/valley, new snow, avalanche level | inside `ski-areas/{id}` (`snowInformation`, `avalancheInformation`) | web-app/v2 only | planner stat cards, Brief tiles |
| Hourly forecast at summit and in the valley | `GET weather/fcast/{lat}/{lng}` (`forecast.details[]`: temperature, prec incl. snow, clouds low/middle/high/eighths, wind speed/direction/gusts, windchill, isNight) | both | call twice: mountain and valley coordinates from the ski area |
| Daily forecast, sun hours, sunrise/sunset, snow line | `fcast` `dailyForecasts[]` (`astronomy`, `summary.sunHours`, `summary.snowLine`) | both | Insights, Brief |
| Now / next hours, radar-based precipitation | `GET weather/ncast/{lat}/{lng}` | both | morning update "what changed" |
| Livecams near a resort | `GET livecams/nearby/{lat}/{lng}?limit&distance` (`streamUrl`, thumbnails, coordinates) | both | map livecam pins; `livecams/{id}`, `/search`, `/top` on android/v2 |
| Weather warnings | `GET warnings/{lat}/{lng}/` (severity, group, headline, onset/expires) | android/v2 | not avalanche warnings |
| Search (places and ski areas) | `GET search/all/{key}?locationsLimit&skiAreasLimit` | android/v2 | Resorts search |
| Reverse geocoding | `GET locations/search/nearBy/{lat}/{lng}` | android/v2 | "near you" |

## Gaps (nothing in either API today)

- **Lift opening and closing times, "could close after 14:00" wind risk per lift**: the planner's lift notes are mocked.
- **Gridded cloud cover** for the cloud shadows on the 3D map: only point values (`clouds.eighths` per hour). Sampling
  `fcast` on a small grid would work for a demo; a tile or grid product is the proper source.
- **Radar / precipitation tiles**: the apps use the web map `cs3.wettercomassets.com/wcomv6/maps/v1/webview/` in a
  WebView; there are no tile URL templates for MapLibre.
- **Avalanche bulletins** beyond the level in `ski-areas/{id}`.
- **Push for the ski app**: wetter.com sends pushes through Braze (custom attributes, no topics, no wetter.com
  endpoint). The planner's evening brief and morning update are local notifications and need no backend.

## Suggested next step

1. Register the ski app as a matlocq client (token, application ID).
2. Agree on the path: either allow the new client on `/web-app/v2` (has everything ski-specific) or publish
   `ski-areas/{id}`, `/lifts`, `/slopes` and the list on `/android/v2`.
3. Replace `MockPlannerRepository` with a repository on `MatlocqApi` (models stay; mapping per table above).

## Consent (implemented)

Same logic as the wetter.com app (`privacy` module): Usercentrics 2.28.2, the app's own first layer, the SDK's
second layer, **pay or okay**. See `core/consent` and `feature/ski/.../planner/consent`.

- First layer: "Free, with tracking → Accept & continue" or "Premium, without tracking → Subscribe", the partner
  count from the CMP, Privacy Center, privacy policy and imprint links (links hidden until configured).
- Declining or a partial choice in the Privacy Center brings a free user back to the first layer
  (`PURManager.shouldDisplayPUR`: any service not accepted).
- Premium: own settings ID, everything declined, no consent screen; services can be switched on in Profile → Privacy.
- Asked again when Usercentrics says so (new configuration), after 13 months, and checked on every return to the app.
- Settings ID per premium status and country (`UsercentricsSettingsId`): `snowthority.usercentrics.*`.
  Empty = decision kept on the device (development, mock flavour).
- Gated today: the 3D map (Esri imagery, AWS terrain, MapLibre fonts) and analytics. Livecam images come from
  wetter.com's own CDN; the feratel video streams are not played yet and will need a service when they are.
- Billing: `SubscriptionProvider`; the mock flavour has a demo Premium without payment, the live flavour waits for
  the Play product (`snowthority.billing.premiumProductId`) and Play Billing.

Before release, the privacy team should confirm the texts, the price and the Usercentrics configurations: pay or
okay is allowed in the EU under conditions (an equivalent paid option at a fair price), not required.
