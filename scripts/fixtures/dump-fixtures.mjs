#!/usr/bin/env node
/**
 * Dumps the web app's Jest fixtures (`application/src/testing/mockedResponses/*.ts`) to plain JSON
 * so they can be used as Kotlin test resources and by the `mock` app flavor.
 *
 * Usage: node scripts/fixtures/dump-fixtures.mjs <path-to-web-app-react-repo>
 *
 * The fixture files are TypeScript object literals wrapped in an SWR-like `queryResult`.
 * We strip type-only syntax and evaluate the literal; only the `.data` payload is written.
 */
import { readFileSync, writeFileSync, mkdirSync } from "node:fs";
import { resolve, dirname } from "node:path";
import { fileURLToPath } from "node:url";
import vm from "node:vm";

const here = dirname(fileURLToPath(import.meta.url));
const projectRoot = resolve(here, "../..");
const webRepo = process.argv[2];
if (!webRepo) {
    console.error("usage: dump-fixtures.mjs <path-to-web-app-react-repo>");
    process.exit(1);
}
const src = resolve(webRepo, "application/src/testing/mockedResponses");

// fixture file name -> output json name
const FIXTURES = {
    skiArea: "ski_area_4105",
    skiAreas: "ski_areas_page_1",
    skiAreaLifts: "ski_area_lifts",
    skiAreaSlopes: "ski_area_slopes",
    skiAreaNearby: "ski_areas_nearby",
    skiAreaCountries: "ski_area_countries",
    ncastNearby: "weather_ncast_nearby",
    fcastNearby: "weather_fcast_nearby",
    livecamsNearby: "livecams_nearby",
    locationBerlin: "location_berlin",
    playlist: "playlist",
    warningsNearby: "warnings_nearby",
    forecastTexts: "forecast_texts",
    climateNearby: "climate_nearby",
};

// the web fixture of the forecast texts is a single day; the API answers with `items` (types/forecastTexts.ts)
const RESHAPE = {
    forecastTexts: (data) => ("items" in data ? data : { items: [data] }),
};

const outDirs = [
    resolve(projectRoot, "core/network/src/test/resources/fixtures"),
    resolve(projectRoot, "app/src/mock/assets/fixtures"),
];
outDirs.forEach((d) => mkdirSync(d, { recursive: true }));

function toJs(ts) {
    return ts
        // remove single- and multi-line imports
        .replace(/^import[\s\S]*?from\s+"[^"]+";\s*$/gm, "")
        // drop the SWR wrapper spread
        .replace(/^\s*\.\.\.queryResult,\s*$/gm, "")
        // drop `as SomeType` casts
        .replace(/\s+as\s+[A-Za-z_][\w.<>\[\]|]*/g, "")
        // `export default foo;` -> `foo;` so the script evaluates to the object
        .replace(/^export\s+default\s+(\w+);?\s*$/m, "$1;");
}

let failures = 0;
for (const [name, outName] of Object.entries(FIXTURES)) {
    const file = resolve(src, `${name}.ts`);
    try {
        const js = toJs(readFileSync(file, "utf8"));
        const value = vm.runInNewContext(js, {}, { filename: file });
        if (!value || typeof value !== "object" || !("data" in value)) {
            throw new Error("fixture does not expose a .data payload");
        }
        const data = RESHAPE[name] ? RESHAPE[name](value.data) : value.data;
        const json = JSON.stringify(data, null, 2) + "\n";
        for (const dir of outDirs) writeFileSync(resolve(dir, `${outName}.json`), json);
        console.log(`✔ ${name}.ts -> ${outName}.json (${json.length} bytes)`);
    } catch (e) {
        failures++;
        console.error(`✘ ${name}.ts: ${e.message}`);
    }
}
process.exit(failures ? 1 : 0);
