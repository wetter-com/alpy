#!/usr/bin/env node
/**
 * Builds the `mock` flavour's alpine demo scenario from the web app's (Berlin, spring) weather fixtures: winter
 * temperatures, fresh snow, a stormy afternoon on day 1, a snow line, a storm warning and a written forecast.
 * The values are made up for demos; only the shapes are the API's. All dates start at BASE_DATE; the app's
 * FixtureInterceptor moves them to today.
 *
 * Usage: node scripts/fixtures/alpine-scenario.mjs   (after dump-fixtures.mjs)
 */
import { readFileSync, writeFileSync } from "node:fs";
import { resolve, dirname } from "node:path";
import { fileURLToPath } from "node:url";

const BASE_DATE = "2025-01-10"; // keep in sync with FixtureInterceptor.SCENARIO_START
const dir = resolve(dirname(fileURLToPath(import.meta.url)), "../../app/src/mock/assets/fixtures");
const read = (name) => JSON.parse(readFileSync(resolve(dir, `${name}.json`), "utf8"));
const write = (name, data) => writeFileSync(resolve(dir, `${name}.json`), JSON.stringify(data, null, 2) + "\n");

const DAY_MS = 86_400_000;
/** Moves every ISO date in the JSON so that the first forecast day becomes BASE_DATE. */
function rebase(data) {
    const first = data.forecast.dailyForecasts[0].date.slice(0, 10);
    const shift = Date.parse(BASE_DATE) - Date.parse(first);
    const text = JSON.stringify(data).replace(/\d{4}-\d{2}-\d{2}(?=T)/g, (d) =>
        new Date(Date.parse(d) + shift).toISOString().slice(0, 10));
    return JSON.parse(text);
}

const SNOW = [14, 10, 0, 0, 4, 0, 7, 12, 3, 0, 0, 0, 5, 0];
const DAY_GUSTS = [86, 45, 30, 25, 40, 35, 55, 60, 30, 20, 25, 30, 40, 35];
const COLD = 14; // °C colder than the Berlin spring days

function winterize(day, i) {
    const s = day.summary;
    if (s) {
        s.freshSnow = SNOW[i] ?? 0;
        s.temperature.min -= COLD;
        s.temperature.max -= COLD;
        if (s.windchill) { s.windchill.min -= COLD + 6; s.windchill.max -= COLD + 4; }
        s.snowLine = { min: 800, max: 1100, unit: "m" };
        s.wind.gusts.value = DAY_GUSTS[i] ?? 30;
        if (SNOW[i] > 0) {
            s.prec.probability = 90;
            s.weatherAggregated.text = "Schneefall";
            s.sunHours = Math.min(s.sunHours ?? 0, 2);
            s.clouds.avg = 8;
        }
    }
    for (const space of day.spaces ?? []) {
        space.temperature.min -= COLD;
        space.temperature.max -= COLD;
    }
    day.hourly?.forEach((hour) => {
        hour.temperature.avg -= COLD;
        const h = Number(hour.date?.slice(11, 13) ?? hour.to.slice(11, 13));
        const stormy = i === 0 && h >= 12 && h <= 15;
        hour.wind.gusts.value = stormy ? [65, 78, 86, 72][h - 12] : 25 + (h % 5) * 5;
        if (hour.windchill != null) hour.windchill -= COLD + 6;
    });
}

const ncast = rebase(read("weather_ncast_nearby"));
ncast.forecast.dailyForecasts.forEach(winterize);
if (ncast.nowcast) {
    ncast.nowcast.temperature -= COLD;
    ncast.nowcast.weatherAggregated.text = "Schneefall";
}
write("weather_ncast_alpine", ncast);

const fcast = rebase(read("weather_fcast_nearby"));
fcast.forecast.dailyForecasts.forEach(winterize);
write("weather_fcast_alpine", fcast);

write("warnings_nearby_alpine", {
    regionId: "70000001",
    regionName: "Zillertal",
    highestWarnGroup: "STORM",
    highestWarnGroupText: "Sturmwarnung",
    highestWarnGroupCode: 2,
    activeWarnings: [{
        id: "alpine-storm-1",
        groupCodes: [2],
        groups: ["STORM"],
        headline: "Amtliche WARNUNG vor STURMBÖEN",
        severity: 2,
        severityLabel: "Markantes Wetter",
        onset: `${BASE_DATE}T11:00:00+01:00`,
        effective: `${BASE_DATE}T06:00:00+01:00`,
        expires: new Date(Date.parse(BASE_DATE) + DAY_MS).toISOString().slice(0, 10) + "T06:00:00+01:00",
    }],
});

write("forecast_texts_alpine", {
    items: [{
        date: `${BASE_DATE}T00:00:00+01:00`,
        long: [
            "Am Vormittag schneit es kräftig, oberhalb von 1100 m kommen bis zum Abend 10 bis 15 cm Neuschnee zusammen.",
            "Am Nachmittag frischt der Westwind stürmisch auf, auf den Gipfeln sind Böen bis 85 km/h möglich.",
        ],
        short: ["Schneefall, am Nachmittag stürmisch."],
    }],
});
console.log("alpine scenario written");
