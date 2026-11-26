#!/usr/bin/env node
/**
 * Imports the Alpy handoff assets (design/alpy/) into the ski feature's resources, with the module's `ski_` prefix:
 *  - system and kit icons (one-colour SVG, 24 x 24) as vector drawables `ski_alpy_ic_<name>.xml`
 *  - the WebP raster set of the design system (illustrations with Dark variants) `ski_alpy_<name>.webp`
 *  - screen art and the flat weather icons (SVG with filters and gradients) rasterised with headless Chrome at
 *    every density from mdpi to xxhdpi, `drawable-<density>/ski_alpy_<name>.png`
 * and writes `AlpyWeatherIcons.kt`, the weather code to drawable table.
 *
 * Usage: node scripts/alpy/import-assets.mjs [--icons]   (needs Google Chrome; --icons converts the icons only)
 */
import { execFileSync } from "node:child_process";
import { copyFileSync, existsSync, mkdirSync, readdirSync, readFileSync, rmSync, writeFileSync } from "node:fs";
import { basename, dirname, resolve } from "node:path";
import { fileURLToPath } from "node:url";

const root = resolve(dirname(fileURLToPath(import.meta.url)), "../..");
const alpy = resolve(root, "design/alpy");
const res = resolve(root, "feature/ski/src/main/res");
const chrome = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome";

/** Icons the app uses (file names in design-system/assets/icons, without .svg). */
const ICONS = [
    "arrow_back", "arrow_drop_down", "chairlift", "check", "check_circle", "chevron_right", "close",
    "cloud", "cloud_off", "do_not_disturb_on", "drag_lift", "explore", "favorite", "favorite_filled", "fresh_snow",
    "gondola", "help", "home", "home_filled", "info", "live", "location_on",
    "magic_carpet", "map", "map_filled", "my_location", "piste", "play_arrow", "profile",
    "profile_filled", "remove", "resorts", "resorts_filled", "schedule", "search", "shade",
    "snow_depth", "summit", "sun", "temperature", "update", "warning",
    "wind_gust", "cable_car", "pause", "dark_mode",
    // parts 4 to 8 and the piste map viewer (delivery 2)
    "calendar_today", "download", "group", "language", "lift", "lock", "settings", "share", "sunrise", "tune",
    "zoom_in", "zoom_out",
];
/** Kit icons (part assets), name → file. */
const KIT_ICONS = { day_score: "icon-day-score.svg", priority_high: "icon-priority-high.svg" };
/** Illustrations of the WebP set (assets/android, all densities, Dark in drawable-night-*). */
const ILLUSTRATIONS = [
    "illustration_spot_evening_brief", "illustration_spot_fresh_snow", "illustration_spot_source_offline",
    "illustration_first_sun_scene",
];
/**
 * Screen art of the part folders, rasterised (paths under `<part>/assets/`, newest part first). The header skies
 * (`head_clear`, `head_snow`, `head_clouds`) and the area photo sit in drawable-nodpi and are not touched.
 */
const ART = [
    "basemap-tyrol", "badge-sun", "story-sunshade", "char-nav-1-happy", "char-nav-1-neutral",
    "visual/story-lift-gate", "visual/band-home-bluehour", "visual/ground-lift", "visual/glyph-sun-high",
    "visual/snow-dust-pellet", "visual/snow-near-pellet", "visual/cap-6", "visual/cap-12", "visual/cap-18",
    "visual/peek-brief-nussi", "visual/peek-choosing-nussi", "visual/peek-moresnow-nussi", "visual/peek-sun-nussi",
    "visual/dayfc-temp", "visual/lifts-up", "visual/pistes-section", "visual/pistes-section-notop",
    "visual/pistes-section-novalley", "visual/placed/page.snowfall", "visual/placed/forecast.snowfall",
    "visual/placed/lifts.snowfall", "visual/placed/pistemap.snowfall",
    "../../design-system/assets/warnings/avalanches_no-level", "../../design-system/assets/warnings/avalanches_tolerable",
    "../../design-system/assets/warnings/avalanches_difficult", "../../design-system/assets/warnings/avalanches_danger",
    "../../design-system/assets/warnings/avalanches_extreme",
    // parts 4 to 8 and the piste map (delivery 2): the worried peek, the reasons, the season card, the Profile
    "visual/peek-worried-nussi", "visual/peek-worried-wind-nussi", "visual/peek-asleep-nussi",
    "visual/why-snow", "visual/why-sun", "visual/why-wind", "visual/why-cloud", "visual/why-cold",
    "visual/reason-clock", "visual/reason-flag", "visual/windsock-spot", "visual/glyph-pistemap",
    "visual/profile-hero-happy", "visual/profile-hero-neutral", "visual/profile-hero-frozen",
    "visual/profile-hero-hello", "visual/profile-skip", "visual/profile-skip-none", "visual/profile-record",
    "visual/profile-flakes",
    // official weather warnings, levels 1 to 4 (the card of parts 4 and 5)
    "../../design-system/assets/warnings/wind_tolerable", "../../design-system/assets/warnings/wind_difficult",
    "../../design-system/assets/warnings/wind_danger", "../../design-system/assets/warnings/wind_extreme",
    "../../design-system/assets/warnings/snowfall_tolerable", "../../design-system/assets/warnings/snowfall_difficult",
    "../../design-system/assets/warnings/snowfall_danger", "../../design-system/assets/warnings/snowfall_extreme",
    "../../design-system/assets/warnings/heavy_rain_tolerable", "../../design-system/assets/warnings/heavy_rain_difficult",
    "../../design-system/assets/warnings/heavy_rain_danger", "../../design-system/assets/warnings/heavy_rain_extreme",
    "../../design-system/assets/warnings/frost_tolerable", "../../design-system/assets/warnings/frost_difficult",
    "../../design-system/assets/warnings/frost_danger", "../../design-system/assets/warnings/frost_extreme",
    "../../design-system/assets/warnings/fog_tolerable", "../../design-system/assets/warnings/fog_difficult",
    "../../design-system/assets/warnings/fog_danger", "../../design-system/assets/warnings/fog_extreme",
    "../../design-system/assets/warnings/thunderstorm_tolerable", "../../design-system/assets/warnings/thunderstorm_difficult",
    "../../design-system/assets/warnings/thunderstorm_danger", "../../design-system/assets/warnings/thunderstorm_extreme",
    "../../design-system/assets/warnings/glaze_tolerable", "../../design-system/assets/warnings/glaze_difficult",
    "../../design-system/assets/warnings/glaze_danger", "../../design-system/assets/warnings/glaze_extreme",
    "../../design-system/assets/warnings/general_tolerable", "../../design-system/assets/warnings/general_difficult",
    "../../design-system/assets/warnings/general_danger", "../../design-system/assets/warnings/general_extreme",
];

/** Screen art is spread over the part folders; the first part holding a file wins (newest part first). */
const PARTS = ["part-8", "part-7", "part-6", "part-5", "part-4", "part-3", "part-2", "part-1", "onboarding"]
    .map((p) => resolve(alpy, p, "assets"));
const inParts = (file) => {
    const hit = PARTS.map((dir) => resolve(dir, file)).find(existsSync);
    if (!hit) throw new Error(`missing art ${file}`);
    return hit;
};
const snake = (s) => s.replace(/-/g, "_");

// ---------------------------------------------------------------- vector drawables
function rectToPath(attrs) {
    const n = (k) => Number((attrs.match(new RegExp(`\\b${k}="([\\d.]+)"`)) || [])[1] ?? 0);
    const [x, y, w, h] = [n("x"), n("y"), n("width"), n("height")];
    const r = Math.min(n("rx") || n("ry"), w / 2, h / 2);
    if (!r) return `M${x},${y}h${w}v${h}h${-w}z`;
    return `M${x + r},${y}h${w - 2 * r}a${r},${r} 0 0 1 ${r},${r}v${h - 2 * r}a${r},${r} 0 0 1 ${-r},${r}` +
        `h${-(w - 2 * r)}a${r},${r} 0 0 1 ${-r},${-r}v${-(h - 2 * r)}a${r},${r} 0 0 1 ${r},${-r}z`;
}

function vectorDrawable(svg) {
    const view = (svg.match(/viewBox="([^"]+)"/) || [, "0 0 24 24"])[1].split(/\s+/).map(Number);
    const transform = (svg.match(/<g transform="scale\(([\d.]+)\) translate\(([-\d.]+) ([-\d.]+)\)"/) || []);
    const shapes = [];
    for (const m of svg.matchAll(/<(path|rect)\b([^>]*)\/?>/g)) {
        const [, tag, attrs] = m;
        const d = tag === "path" ? (attrs.match(/\bd="([^"]+)"/) || [])[1] : rectToPath(attrs);
        if (!d) continue;
        const evenOdd = /fill-rule="evenodd"/.test(attrs) ? '\n        android:fillType="evenOdd"' : "";
        shapes.push(`<path\n        android:fillColor="#FF000000"${evenOdd}\n        android:pathData="${d}" />`);
    }
    let body = shapes.join("\n    ");
    if (transform.length) {
        const [, scale, tx, ty] = transform;
        body = `<group android:scaleX="${scale}" android:scaleY="${scale}">
        <group android:translateX="${tx}" android:translateY="${ty}">
        ${shapes.join("\n        ")}
        </group>
    </group>`;
    }
    return `<?xml version="1.0" encoding="utf-8"?>
<!-- Alpy icon, generated by scripts/alpy/import-assets.mjs. Tint with the role named in the spec. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="${view[2]}"
    android:viewportHeight="${view[3]}">
    ${body}
</vector>
`;
}

const drawable = resolve(res, "drawable");
mkdirSync(drawable, { recursive: true });
// `ski_alpy_ic_block.xml` (part-5 `icon-block.svg`, a stroked sign) is converted by hand and kept
for (const f of readdirSync(drawable)) {
    if (f.startsWith("ski_alpy_ic_") && f !== "ski_alpy_ic_block.xml") rmSync(resolve(drawable, f));
}
for (const name of ICONS) {
    const file = resolve(alpy, `design-system/assets/icons/${name}.svg`);
    if (!existsSync(file)) throw new Error(`missing icon ${name}`);
    writeFileSync(resolve(drawable, `ski_alpy_ic_${name}.xml`), vectorDrawable(readFileSync(file, "utf8")));
}
for (const [name, file] of Object.entries(KIT_ICONS)) {
    writeFileSync(resolve(drawable, `ski_alpy_ic_${name}.xml`), vectorDrawable(readFileSync(inParts(file), "utf8")));
}

if (process.argv.includes("--icons")) {
    console.log(`${ICONS.length + Object.keys(KIT_ICONS).length} icons (icons only)`);
    process.exit(0);
}

// ---------------------------------------------------------------- one art file (--art=name,visual/name)
const DENSITIES = { mdpi: 1, hdpi: 1.5, xhdpi: 2, xxhdpi: 3 };
function rasterise(svgFile, name) {
    for (const [d, scale] of Object.entries(DENSITIES)) {
        mkdirSync(resolve(res, `drawable-${d}`), { recursive: true });
        rasteriseAt(svgFile, resolve(res, `drawable-${d}`, name), scale);
    }
}
function rasteriseAt(svgFile, out, scale) {
    const svg = readFileSync(svgFile, "utf8");
    const view = (svg.match(/viewBox="([^"]+)"/) || [])[1]?.split(/\s+/).map(Number);
    const w = Number((svg.match(/<svg[^>]*\bwidth="([\d.]+)"/) || [])[1] ?? view[2]);
    const h = Number((svg.match(/<svg[^>]*\bheight="([\d.]+)"/) || [])[1] ?? view[3]);
    execFileSync(chrome, [
        "--headless=new", "--disable-gpu", "--hide-scrollbars", `--force-device-scale-factor=${scale}`,
        "--default-background-color=00000000", `--window-size=${Math.ceil(w)},${Math.ceil(h)}`,
        `--screenshot=${out}`, `file://${svgFile}`,
    ], { stdio: "ignore" });
}
const artNames = (n) => `ski_alpy_${snake(basename(n).replace(/-light$/, "")).replace(/\./g, "_")}.png`;
const only = process.argv.find((a) => a.startsWith("--art="));
if (only) {
    const names = only.slice("--art=".length).split(",").filter(Boolean);
    for (const name of names) rasterise(inParts(`${name}.svg`), artNames(name));
    console.log(`${names.length} art files (art only)`);
    process.exit(0);
}

// ---------------------------------------------------------------- WebP raster set
const android = resolve(alpy, "design-system/assets/android");
for (const dir of readdirSync(android)) {
    for (const name of ILLUSTRATIONS) {
        const src = resolve(android, dir, `${name}.webp`);
        if (!existsSync(src)) continue;
        mkdirSync(resolve(res, dir), { recursive: true });
        copyFileSync(src, resolve(res, dir, `ski_alpy_${name.replace("illustration_", "")}.webp`));
    }
}

// ---------------------------------------------------------------- rasterised art
for (const d of Object.keys(DENSITIES)) {
    const dir = resolve(res, `drawable-${d}`);
    mkdirSync(dir, { recursive: true });
    for (const f of readdirSync(dir)) if (f.startsWith("ski_alpy_") && f.endsWith(".png")) rmSync(resolve(dir, f));
}
for (const name of ART) rasterise(inParts(`${name}.svg`), artNames(name));
const flat = dirname(inParts("weather-flat/d_100.svg"));
const codes = readdirSync(flat).filter((f) => f.endsWith(".svg")).map((f) => basename(f, ".svg")).sort();
for (const code of codes) rasterise(resolve(flat, `${code}.svg`), `ski_alpy_weather_${code}.png`);

writeFileSync(resolve(root, "feature/ski/src/main/kotlin/com/wetter/ski/feature/alpy/theme/AlpyWeatherIcons.kt"),
`// Generated by scripts/alpy/import-assets.mjs from design/alpy/part-*/assets/weather-flat. Do not edit.
package com.wetter.ski.feature.alpy.theme

import com.wetter.ski.feature.R

/** The flat weather icons by wetter.com icon code ("d_110" day, "n_110" night). */
internal val AlpyWeatherIcons: Map<String, Int> = mapOf(
${codes.map((c) => `    "${c}" to R.drawable.ski_alpy_weather_${c},`).join("\n")}
)
`);
console.log(`${ICONS.length + Object.keys(KIT_ICONS).length} icons, ${ILLUSTRATIONS.length} illustrations, ${ART.length} art, ${codes.length} weather icons`);
