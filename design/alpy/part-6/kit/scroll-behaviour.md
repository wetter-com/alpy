# Scroll behaviour: what stays, what scrolls away (D380, 12 Nov 2026)

One rule app-wide: the **bottom** stays, the **top** scrolls away. The bottom navigation bar (global: Home · Map · Ski areas · Profile; in-area: Home · Weather · Lifts · Pistes · 3D map) is always visible and carries navigation, so the top bars do not need to stay. Note: the HTML frames draw every top bar at the top of a 360 x 800 frame (and the full-length review renders at the top of the page); that is the rest position, not a pinned bar. The class `kit-top-app-bar--fixed` only draws the bar at that rest position in a static frame (absolute in the frame); it never means sticky. A frame drawn SCROLLED (the states pages, `data-review-scroll`) hides Home's place bar and the ski area page's Back / heart (`kv-top-gone`, kit-visual 26a): they have scrolled away, the status bar sits over the page. Changed 12 Nov (QA fix round, QA 1 M1, QA 2 21).

| Element | Screens | Behaviour | Compose |
| --- | --- | --- | --- |
| Bottom navigation bar | every tab screen, every in-area screen | **Sticky**, always visible | `Scaffold(bottomBar = NavigationBar)` |
| "Share with your group" (Filled M, full width) | Your ski brief (`brief`) | **Sticky at the bottom** of the screen (the brief has no nav bar), always reachable; the page scrolls under it, a short fade above it | `Scaffold(bottomBar = ShareBar)` |
| Home's top bar: the place selector ("Kaltenbach ▾") and, on Home, the Today · Tomorrow switch row with it | `hometom`, `hometoday`, `homeoff`, `live`, off-season Home | **Not sticky**: scrolls away with the page | plain content at the top of the `LazyColumn` (no `TopAppBar` scroll behaviour) |
| Ski area page: Back and the favourite heart over the photo | `page`, `pageon` | **Not sticky**: scroll away with the photo header; the system back gesture still works | header item of the `LazyColumn` |
| Map controls (Today · Tomorrow, score · sun, 3D tools) | `map`, `area`, `sun3d`, onboarding maps | Fixed at the top of the map (D368 (1), D370 (1)); the map does not scroll | overlay `Box` on the map |
| Ski areas tab: the title "Ski areas" over the short sky, the search bar and the sort chips | `resorts` | **Not sticky** (the one rule above; confirmed by Erfan, D382 (5)): scrolls away with the list | plain content at the top of the `LazyColumn` |
| Your ski brief: its top bar (Back, title) | `brief` | **Not sticky** (the one rule; confirmed, D382 (5)): scrolls away; "Share with your group" stays at the bottom | header item of the `LazyColumn` |
| Profile and Settings: their top bars | `profile`, `settings` | **Not sticky** (the one rule; confirmed, D382 (5)) | header item of the `LazyColumn` |
| Weather's 16-day picker | `forecast` | As drawn (at rest under the top); docking under the bar on scroll was explored (D5) and is parked (D377) | — |

Open call (Claude, for Erfan): on the ski area page, many Android apps bring the top bar back on a small scroll up (`TopAppBarDefaults.enterAlwaysScrollBehavior`). Erfan's rule is "not sticky"; if he wants Back reachable mid-page without the gesture, enterAlways is the M3 way. Not built.
