#!/usr/bin/env node
/**
 * Converts the ski-related translations of the web app (next-intl ICU JSON, 12 locales) into
 * Android string resources for :feature:ski.
 *
 *   node scripts/i18n/convert-strings.mjs <path-to-web-app-react-repo>
 *
 * Output: feature/ski/src/main/res/values[-xx]/strings_ski.xml (generated, do not edit).
 *
 * Rules
 *  - key `component.skiAreaList.resultsCount` -> `ski_component_skiAreaList_resultsCount`
 *  - `{name}` -> positional `%1$s` (argument order fixed by first appearance in the en-US source);
 *    `{count}` and `#` -> `%N$d`
 *  - `{count, plural, =0 {..} =1 {..} other {..}}` -> <plurals>; `=1` -> one, `=0` -> zero.
 *    Android ignores `zero` for most locales, so an extra `<key>_zero` string is emitted too.
 *  - `{x, select, a {..} b {..}}` -> one string per option: `<key>_a`, `<key>_b`.
 *    The `isWebview` select is resolved to its `mobile` branch (we are the native app).
 *  - rich-text tags (<bold>, <highlighted>) are stripped.
 */
import { readFileSync, writeFileSync, mkdirSync, readdirSync } from "node:fs";
import { resolve, dirname } from "node:path";
import { fileURLToPath } from "node:url";

const here = dirname(fileURLToPath(import.meta.url));
const projectRoot = resolve(here, "../..");
const webRepo = process.argv[2];
if (!webRepo) {
    console.error("usage: convert-strings.mjs <path-to-web-app-react-repo>");
    process.exit(1);
}
const translationsDir = resolve(webRepo, "application/src/i18n/translations");
const outRoot = resolve(projectRoot, "feature/ski/src/main/res");

const SOURCE_LOCALE = "en-US";
const LOCALE_TO_VALUES = {
    "en-US": "values",
    "de-DE": "values-de",
    "cs-CZ": "values-cs",
    "da-DK": "values-da",
    "es-ES": "values-es",
    "fr-FR": "values-fr",
    "it-IT": "values-it",
    "nl-NL": "values-nl",
    "pl-PL": "values-pl",
    "ro-RO": "values-ro",
    "sk-SK": "values-sk",
    "sv-SE": "values-sv",
};

/** Namespaces used by the four ski screens (see `useTranslations("...")` in the ski components). */
const INCLUDE = [
    /^component\.skiArea/,
    /^page\.skiArea\./,
    /^component\.precRisk\./,
    /^component\.weatherDiagram\.precRisk\./,
    /^component\.sunHoursText\./,
    /^component\.lightbox\./,
    /^component\.locationTiles\./,
    /^component\.locationsNearby\./,
    /^component\.currentWeather\./,
    /^component\.slider\./,
];

const INT_ARGS = new Set(["count"]);

/**
 * Plural quantities Android (and lint's MissingQuantity / UnusedQuantity) expects per language.
 * Forms the web translation does not have are filled from "other"; "zero" is never emitted
 * (the =0 form is exposed as a separate `<key>_zero` string).
 */
const QUANTITIES = {
    values: ["one", "other"], "values-da": ["one", "other"], "values-de": ["one", "other"], "values-nl": ["one", "other"],
    "values-sv": ["one", "other"], "values-es": ["one", "many", "other"], "values-fr": ["one", "many", "other"],
    "values-it": ["one", "many", "other"], "values-ro": ["one", "few", "other"], "values-cs": ["one", "few", "many", "other"],
    "values-pl": ["one", "few", "many", "other"], "values-sk": ["one", "few", "many", "other"],
};
/** Languages whose "one" also matches numbers other than 1 (French: 0 and 1): the text must show the number. */
const ONE_IS_NOT_ONLY_ONE = new Set(["values-fr"]);

/** Only keys the Kotlin code uses are generated (lint UnusedResources); scanned from :feature:ski. */
function usedResourceNames(dir, out = new Set()) {
    for (const entry of readdirSync(dir, { withFileTypes: true })) {
        const path = resolve(dir, entry.name);
        if (entry.isDirectory()) usedResourceNames(path, out);
        else if (entry.name.endsWith(".kt")) {
            for (const m of readFileSync(path, "utf8").matchAll(/R\.(?:string|plurals)\.(ski_\w+)/g)) out.add(m[1]);
        }
    }
    return out;
}
const USED = usedResourceNames(resolve(projectRoot, "feature/ski/src/main/kotlin"));

// ---------- ICU mini parser ----------
function parseMessage(str) {
    let i = 0;
    function parseNodes(stopAtBrace) {
        const nodes = [];
        let text = "";
        const flush = () => { if (text) { nodes.push({ type: "text", value: text }); text = ""; } };
        while (i < str.length) {
            const ch = str[i];
            if (ch === "}" && stopAtBrace) { flush(); return nodes; }
            if (ch === "{") {
                flush();
                i++;
                nodes.push(parseArgument());
                continue;
            }
            if (ch === "'" && str[i + 1] === "{") { // ICU quoting of a literal brace
                text += "{"; i += 2; continue;
            }
            text += ch; i++;
        }
        flush();
        return nodes;
    }
    function parseArgument() {
        const readUntil = (stops) => { let out = ""; while (i < str.length && !stops.includes(str[i])) { out += str[i]; i++; } return out; };
        const name = readUntil([",", "}"]).trim();
        if (str[i] === "}") { i++; return { type: "arg", name }; }
        i++; // the comma after the name
        const kind = readUntil([",", "}"]).trim();
        if (kind !== "plural" && kind !== "select") throw new Error(`unsupported ICU argument type "${kind}"`);
        i++; // the comma after the kind
        const options = {};
        while (i < str.length && str[i] !== "}") {
            while (/\s/.test(str[i])) i++;
            const sel = readUntil(["{", " ", "\t", "\n"]).trim();
            while (/\s/.test(str[i])) i++;
            if (str[i] !== "{") throw new Error(`expected "{" after selector "${sel}"`);
            i++;
            options[sel] = parseNodes(true);
            i++; // closing brace of the option
            while (/\s/.test(str[i])) i++;
        }
        i++; // closing brace of the argument
        return { type: kind, name, options };
    }
    return parseNodes(false);
}

/** Expands plural/select nodes into flat variants: [{ selectors: {argName: selector}, nodes }] */
function expand(nodes) {
    let variants = [{ selectors: {}, nodes: [] }];
    for (const node of nodes) {
        if (node.type === "plural" || node.type === "select") {
            const next = [];
            for (const v of variants) {
                for (const [sel, branch] of Object.entries(node.options)) {
                    const branchNodes = branch.map((n) =>
                        n.type === "text" ? { type: "text", value: n.value.replace(/#/g, `\u0000${node.name}\u0000`) } : n,
                    );
                    next.push({
                        selectors: { ...v.selectors, [node.name]: sel },
                        nodes: [...v.nodes, ...branchNodes],
                    });
                }
            }
            variants = next;
        } else {
            variants = variants.map((v) => ({ ...v, nodes: [...v.nodes, node] }));
        }
    }
    return variants.map((v) => ({
        ...v,
        // turn the `#` markers into arg nodes
        nodes: v.nodes.flatMap((n) => {
            if (n.type !== "text") return [n];
            return n.value.split("\u0000").map((piece, idx) => (idx % 2 === 1 ? { type: "arg", name: piece } : { type: "text", value: piece }));
        }),
    }));
}

function argOrder(nodes, order = []) {
    for (const n of nodes) {
        if (n.type === "arg") { if (!order.includes(n.name)) order.push(n.name); }
        else if (n.type === "plural" || n.type === "select") {
            if (!order.includes(n.name)) order.push(n.name);
            Object.values(n.options).forEach((b) => argOrder(b, order));
        }
    }
    return order;
}

function escapeText(s) {
    return s
        .replace(/<\/?[a-zA-Z]+>/g, "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/'/g, "\\'")
        .replace(/"/g, '\\"')
        .replace(/%/g, "%%")
        .replace(/\n/g, "\\n");
}

function render(nodes, order) {
    let out = nodes
        .map((n) => {
            if (n.type === "text") return escapeText(n.value);
            const idx = order.indexOf(n.name) + 1;
            const type = INT_ARGS.has(n.name) ? "d" : "s";
            return `%${idx}$${type}`;
        })
        .join("");
    if (/^[@?]/.test(out)) out = "\\" + out;
    return out;
}

const PLURAL_QUANTITY = { "=0": "zero", "=1": "one", "=2": "two", zero: "zero", one: "one", two: "two", few: "few", many: "many", other: "other" };

function androidName(key) {
    return "ski_" + key.replace(/[^A-Za-z0-9]+/g, "_");
}

// ---------- main ----------
function flatten(obj, prefix = "", out = {}) {
    for (const [k, v] of Object.entries(obj)) {
        const key = prefix ? `${prefix}.${k}` : k;
        if (v && typeof v === "object") flatten(v, key, out);
        else out[key] = String(v);
    }
    return out;
}

const locales = readdirSync(translationsDir).filter((f) => f.endsWith(".json")).map((f) => f.replace(".json", ""));
const messages = Object.fromEntries(locales.map((l) => [l, flatten(JSON.parse(readFileSync(resolve(translationsDir, `${l}.json`), "utf8")))]));
const sourceKeys = Object.keys(messages[SOURCE_LOCALE]).filter((k) => INCLUDE.some((re) => re.test(k))).sort();

// argument order per key comes from the source locale
const orders = Object.fromEntries(sourceKeys.map((k) => [k, argOrder(parseMessage(messages[SOURCE_LOCALE][k]))]));

let problems = 0;
for (const locale of locales) {
    const valuesDir = LOCALE_TO_VALUES[locale];
    if (!valuesDir) { console.warn(`! no values folder mapping for ${locale}, skipped`); continue; }
    const lines = [
        '<?xml version="1.0" encoding="utf-8"?>',
        `<!-- GENERATED by scripts/i18n/convert-strings.mjs from web-app-react ${locale}.json. Do not edit. -->`,
        '<resources xmlns:tools="http://schemas.android.com/tools" tools:ignore="MissingTranslation">',
    ];
    let missing = 0;
    for (const key of sourceKeys) {
        const raw = messages[locale][key];
        if (raw === undefined) { missing++; continue; }
        const name = androidName(key);
        const isUsed = (n) => USED.has(n);
        let nodes;
        try { nodes = parseMessage(raw); } catch (e) { problems++; console.error(`✘ ${locale} ${key}: ${e.message}`); continue; }
        const order = orders[key].length ? orders[key] : argOrder(nodes);

        // resolve the isWebview select to the "mobile" branch
        nodes = nodes.map((n) => (n.type === "select" && n.name === "isWebview" ? { type: "group", nodes: n.options.mobile ?? n.options.other ?? [] } : n))
            .flatMap((n) => (n.type === "group" ? n.nodes : [n]));

        const plural = nodes.find((n) => n.type === "plural");
        const select = nodes.find((n) => n.type === "select");
        if (plural && select) { problems++; console.error(`✘ ${locale} ${key}: plural and select in one message is not supported`); continue; }

        if (plural) {
            const forms = {};
            let zeroString = null;
            for (const v of expand(nodes)) {
                const sel = v.selectors[plural.name];
                const quantity = PLURAL_QUANTITY[sel];
                if (!quantity) { console.warn(`! ${locale} ${key}: plural selector "${sel}" not representable, skipped`); continue; }
                const rendered = render(v.nodes, order);
                // the =0 form is used without arguments: its count is 0
                if (sel === "=0") { zeroString = rendered.replaceAll(`%${order.indexOf(plural.name) + 1}$d`, "0"); continue; }
                if (!(quantity in forms)) forms[quantity] = rendered;
            }
            if (isUsed(name)) {
                const placeholder = `%${order.indexOf(plural.name) + 1}$d`;
                const items = (QUANTITIES[valuesDir] ?? ["one", "other"]).map((quantity) => {
                    let text = forms[quantity] ?? forms.other ?? forms.one;
                    if (quantity === "one" && ONE_IS_NOT_ONLY_ONE.has(valuesDir) && !text.includes(placeholder)) {
                        text = /\b1\b/.test(text) ? text.replace(/\b1\b/, placeholder) : (forms.other ?? text);
                    }
                    return `        <item quantity="${quantity}">${text}</item>`;
                });
                lines.push(`    <plurals name="${name}">`, ...items, "    </plurals>");
            }
            if (zeroString !== null && isUsed(`${name}_zero`)) lines.push(`    <string name="${name}_zero">${zeroString}</string>`);
        } else if (select) {
            for (const v of expand(nodes)) {
                const option = `${name}_${v.selectors[select.name]}`;
                if (isUsed(option)) lines.push(`    <string name="${option}">${render(v.nodes, order)}</string>`);
            }
        } else if (isUsed(name)) {
            lines.push(`    <string name="${name}">${render(nodes, order)}</string>`);
        }
    }
    lines.push("</resources>", "");
    const xml = lines.join("\n");
    mkdirSync(resolve(outRoot, valuesDir), { recursive: true });
    writeFileSync(resolve(outRoot, valuesDir, "strings_ski.xml"), xml);
    console.log(`✔ ${locale.padEnd(6)} -> ${valuesDir}/strings_ski.xml  (${sourceKeys.length - missing} keys${missing ? `, ${missing} missing` : ""})`);
}
console.log(`${sourceKeys.length} source keys processed`);
process.exit(problems ? 1 : 0);
