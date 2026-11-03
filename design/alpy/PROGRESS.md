# Alpy: the whole app and how far the design is

Delivery 2026-11-02. 17 of 33 screens are designed pixel-perfect (about 52 %). The rows follow the final IA (26 Oct): it fixes which screens exist and how they connect, never their look. Only the screens in the part folders show the look.

App structure: onboarding (three stories, privacy, favourite ski area) ends on the Map tab. Global tabs: Home · Map · Resort · Profile. Inside a ski area: the ski area page with the in-area bar Home · Weather · Lifts · Pistes · 3D map. The ski brief (19:00 every evening, 06:30 only if conditions change) is turned on from a ski area page.

## Onboarding

Status: Pixel-perfect · in `onboarding/`

| Id | Screen | Files |
| --- | --- | --- |
| `story1` | Story 1 · score map | `onboarding/screens/story1.html`, `onboarding/renders/story1@2x.png` |
| `story2` | Story 2 · sun and shade | `onboarding/screens/story2.html`, `onboarding/renders/story2@2x.png` |
| `story3` | Story 3 · lift closures | `onboarding/screens/story3.html`, `onboarding/renders/story3@2x.png` |
| `privacy` | Privacy choices | `onboarding/screens/privacy.html`, `onboarding/renders/privacy@2x.png` |
| `areas-a` | Favourite ski area | `onboarding/screens/areas-a.html`, `onboarding/renders/areas-a@2x.png` |
| `mapfirst` | Map, first visit | `onboarding/screens/mapfirst.html`, `onboarding/renders/mapfirst@2x.png` |
| `skipped` | Map, areas skipped | `onboarding/screens/skipped.html`, `onboarding/renders/skipped@2x.png` |

## Row 1 · Map tab and ski area page

Status: Pixel-perfect · in `part-1/`

| Id | Screen | Files |
| --- | --- | --- |
| `map` | Map tab | `part-1/screens/map.html`, `part-1/renders/map@2x.png` |
| `area` | Area sheet | `part-1/screens/area.html`, `part-1/renders/area@2x.png` |
| `page` | Ski area page | `part-1/screens/page.html`, `part-1/renders/page@2x.png` |

## Row 2 · In-area tabs

Status: Pixel-perfect · in `part-2/`

| Id | Screen | Files |
| --- | --- | --- |
| `forecast` | Weather tab | `part-2/screens/forecast.html`, `part-2/renders/forecast@2x.png` |
| `lifts` | Lifts tab | `part-2/screens/lifts.html`, `part-2/renders/lifts@2x.png` |
| `pistemap` | Pistes tab | `part-2/screens/pistemap.html`, `part-2/renders/pistemap@2x.png` |
| `sun3d` | 3D map tab | `part-2/screens/sun3d.html`, `part-2/renders/sun3d@2x.png` |

## Row 3 · Ski brief activation

Status: Pixel-perfect · in `part-3/`

| Id | Screen | Files |
| --- | --- | --- |
| `stay` | Where are you staying? | `part-3/screens/stay.html`, `part-3/renders/stay@2x.png` |
| `optin` | Ski brief opt-in | `part-3/screens/optin.html`, `part-3/renders/optin@2x.png` |
| `pageon` | Ski area page, brief on | `part-3/screens/pageon.html`, `part-3/renders/pageon@2x.png` |

## Row 4 · Home, tomorrow

Status: Planned · not designed yet

| Id | Screen | Purpose (from the IA) |
| --- | --- | --- |
| `hometom` | Home · Tomorrow (start tab) | The answer first: tomorrow's top pick and its best hours; both maps as small tiles underneath |
| `brief` | Your ski brief | Where it is best tomorrow and why, your areas compared, where not, day-of checklist, official warnings apart, Share |
| `share` | Share sheet | Send the brief to the group |
| `place` | Place switcher | Change where you stay |

## Row 5 · Home, today and on the mountain

Status: Planned · not designed yet

| Id | Screen | Purpose (from the IA) |
| --- | --- | --- |
| `hometoday` | Home · Today | 06:30: what changed overnight, your areas now, official lift counts with their age |
| `live` | Closure alert | On the mountain: a lift on your plan closes, what to do now |
| `lastlift` | Last lift home | When to head back to the valley |

## Row 6 · Home, other states

Status: Planned · not designed yet

| Id | Screen | Purpose (from the IA) |
| --- | --- | --- |
| `homeoff` | Home · brief not on | Your areas scored for tomorrow and the way to the brief |
| `homebefore` | Home · days before | Before the first ski day: a countdown that works for any number of days |
| `daysheet` | Day sheet | One ski day in detail |
| `restday` | No ski day tomorrow | Still useful when no skiing is planned |

## Row 7 · Resort, Profile, Settings

Status: Planned · not designed yet

| Id | Screen | Purpose (from the IA) |
| --- | --- | --- |
| `resorts` | Resort tab | All ski areas with detailed data; purpose (list, favourites or search) still open |
| `profile` | Profile | Your areas and stay; charts that fill up over the season |
| `settings` | Settings | Notifications first: four switches |

## Row 8 · Seasonal and missing data

Status: Planned · not designed yet

| Id | Screen | Purpose (from the IA) |
| --- | --- | --- |
| `offseason` | Off-season | No fake scores: says when the season starts |
| `noscore` | Day score missing | No number, no bar; the last data with its age and source |
