# Alpy: the whole app and how far the design is

Delivery 2026-11-12. All 31 screens of the app are designed pixel-perfect. The rows follow the final IA (12 Nov): it fixes which screens exist and how they connect. Only the screens in the part folders show the look: open their HTML in Chrome (there are no preview images; `overview.png` is the one picture of the whole app).

App structure: onboarding (three stories, privacy, favourite ski area) ends on the Map tab. Global tabs: Home · Map · Ski areas · Profile. Inside a ski area: the ski area page with the in-area bar Home · Weather · Lifts · Pistes · 3D map; the official piste map opens from the page. The ski brief (19:00 every evening, 06:30 and whenever conditions change) is turned on from a ski area page. Out of the app since 11 Nov (D368): the planning screens (days before, day sheet, no ski day tomorrow) and Last lift home.

## Onboarding

Status: Pixel-perfect · in `onboarding/`

| Id | Screen | Purpose (from the IA) | File |
| --- | --- | --- | --- |
| `story1` | Story 1 · score map | The score map: where to ski tomorrow. Stories move on by themselves or with a tap | `onboarding/screens/story1.html` |
| `story2` | Story 2 · sun and shade | The 3D sun and shade map: ski in the sun, hour by hour | `onboarding/screens/story2.html` |
| `story3` | Story 3 · lift closures | Lift closures: you hear it first | `onboarding/screens/story3.html` |
| `privacy` | Privacy choices | Privacy choices in a bottom sheet on Let's go | `onboarding/screens/privacy.html` |
| `areas-a` | Favourite ski area | The one question: your favourite ski areas. Skip shows the map anyway | `onboarding/screens/areas-a.html` |
| `mapfirst` | Map, first visit | Your areas scored for tomorrow, the top pick in front | `onboarding/screens/mapfirst.html` |
| `skipped` | Map, areas skipped | The best of the 61 ski areas; the heart adds it to your favourites | `onboarding/screens/skipped.html` |

## Row 1 · Map tab and ski area page

Status: Pixel-perfect · in `part-1/`

| Id | Screen | Purpose (from the IA) | File |
| --- | --- | --- | --- |
| `map` | Map tab | Day scores or 3D sun and shade; Today or Tomorrow and the layer switch fixed at the top | `part-1/screens/map.html` |
| `area` | Area sheet | Tap an area: its score and best hours in a sheet | `part-1/screens/area.html` |
| `page` | Ski area page | The answer, the avalanche danger, weather, live cams, official lifts and pistes, the piste map, the 3D map card | `part-1/screens/page.html` |
| `pisteplan` | Official piste map | The resort's official piste map from the page's Piste map card: zoom, download for offline, share | `part-1/screens/pisteplan.html` |

## Row 2 · Inside a ski area

Status: Pixel-perfect · in `part-2/`

| Id | Screen | Purpose (from the IA) | File |
| --- | --- | --- | --- |
| `forecast` | Weather | 16 days ahead: hour by hour for Today and Tomorrow, a day summary from day 3; the avalanche danger in its own section | `part-2/screens/forecast.html` |
| `lifts` | Lifts | Official lift status: first lift up and last lift down at the valley lift, filters Type and Sector, closed lifts last | `part-2/screens/lifts.html` |
| `pistemap` | Pistes | Every piste with its conditions, best first | `part-2/screens/pistemap.html` |
| `sun3d` | 3D map | Sunny slopes and huts by the hour | `part-2/screens/sun3d.html` |

## Row 3 · Turning the ski brief on

Status: Pixel-perfect · in `part-3/`

| Id | Screen | Purpose (from the IA) | File |
| --- | --- | --- | --- |
| `stay` | Where are you staying? | Where you stay, asked only now | `part-3/screens/stay.html` |
| `optin` | Ski brief opt-in | One opt-in: the brief at 19:00, then 06:30 and whenever conditions change | `part-3/screens/optin.html` |
| `pageon` | Ski area page, brief on | Back on the area page, the brief card is on | `part-3/screens/pageon.html` |

## Row 4 · Home, the evening before

Status: Pixel-perfect · in `part-4/`

| Id | Screen | Purpose (from the IA) | File |
| --- | --- | --- | --- |
| `hometom` | Home · Tomorrow | The start tab after the 19:00 brief: tomorrow's top pick, official warnings with the avalanche danger first, your areas, both maps as tiles | `part-4/screens/hometom.html` |
| `brief` | Your ski brief | Where it is best tomorrow and why, both maps as tiles, official warnings with the avalanche danger first, your areas compared; Share sticky at the bottom | `part-4/screens/brief.html` |
| `share` | Share sheet | Send the brief to your group, also to friends without Alpy | `part-4/screens/share.html` |
| `place` | Place switcher | Change where you stay | `part-4/screens/place.html` |

## Row 5 · Home on the ski day

Status: Pixel-perfect · in `part-5/`

| Id | Screen | Purpose (from the IA) | File |
| --- | --- | --- | --- |
| `hometoday` | Home · Today | 06:30: what changed overnight, today's top pick, official warnings with the avalanche danger first, your areas now, both maps as tiles | `part-5/screens/hometoday.html` |
| `live` | Home · on the mountain | A lift closure as a clear card, and the last lift down to the valley | `part-5/screens/live.html` |

## Row 6 · Home without the brief

Status: Pixel-perfect · in `part-6/`

| Id | Screen | Purpose (from the IA) | File |
| --- | --- | --- | --- |
| `homeoff` | Home · brief not on | Tomorrow's top pick, and one card to turn the brief on | `part-6/screens/homeoff.html` |

## Row 7 · Ski areas, Profile, Settings

Status: Pixel-perfect · in `part-7/`

| Id | Screen | Purpose (from the IA) | File |
| --- | --- | --- | --- |
| `resorts` | Ski areas tab | Search, Nearest or Snow height, your favourites, then every ski area as a photo card with tomorrow's day score | `part-7/screens/resorts.html` |
| `profile` | Profile | The bridge into the Snow Rush game: Nussi in the mood of your streak, Play, the streak, the leaderboard; privacy and data at the bottom | `part-7/screens/profile.html` |
| `settings` | Settings | Notifications first (five switches), then your ski trip, app, privacy and data | `part-7/screens/settings.html` |

## Row 8 · Off-season and missing day score

Status: Pixel-perfect · in `part-8/`

| Id | Screen | Purpose (from the IA) | File |
| --- | --- | --- | --- |
| `offseason` | Map · off-season | Open glaciers keep their day score, closed areas show when they open | `part-8/screens/offseason.html` |
| `offseason-home` | Home · off-season | The open glacier first; the brief pauses until your areas open | `part-8/screens/offseason-home.html` |
| `noscore` | Day score missing | No number, no bar, the reason in plain words; the ski area page still opens | `part-8/screens/noscore.html` |
