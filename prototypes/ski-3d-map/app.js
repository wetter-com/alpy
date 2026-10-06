/* Snowthority 3D ski-area map – prototype. See README.md in this folder. */
const AREAS = {
  "portes-du-soleil": { name: "Portes du Soleil", center: [6.772, 46.205], zoom: 11.6, pitch: 62, bearing: -18, bounds: [6.60, 46.12, 6.95, 46.31] },
  zermatt: { name: "Zermatt · Saas-Fee", center: [7.80, 46.01], zoom: 11.2, pitch: 64, bearing: 20, bounds: [7.68, 45.88, 8.00, 46.14] },
  zillertal: { name: "Zillertal", center: [11.8225, 47.2682], zoom: 12.4, pitch: 64, bearing: -25, bounds: [11.60, 47.05, 12.12, 47.38] },
};

/*
 * Embedded mode (`?embedded=1`): the Android app hosts this page in a WebView. The HTML controls are
 * hidden, taps are reported to native code through `window.SkiNative` (a JavascriptInterface), and
 * native code drives the map through `window.skiMap` (see the API at the end of this file).
 */
const PARAMS = new URLSearchParams(location.search);
const EMBEDDED = PARAMS.has("embedded");
if (EMBEDDED) document.documentElement.classList.add("embedded");
function notify(method, payload) {
  try { if (window.SkiNative && typeof window.SkiNative[method] === "function") window.SkiNative[method](JSON.stringify(payload ?? null)); }
  catch (e) { console.warn("bridge", method, e); }
}
const EXAGGERATION = 1.25;
const DIFFICULTY = {
  novice: ["Anfänger", "#2bb24c"], easy: ["Leicht", "#398ff9"], intermediate: ["Mittel", "#e53935"], advanced: ["Schwer", "#1b1f27"],
  expert: ["Experte", "#1b1f27"], freeride: ["Freeride", "#f59e0b"], extreme: ["Extrem", "#f59e0b"], unknown: ["Unbekannt", "#9aa3ae"],
};
const LIFT_TYPE = {
  cable_car: "Pendelbahn", gondola: "Gondelbahn", mixed_lift: "Kombibahn", chair_lift: "Sessellift", drag_lift: "Schlepplift",
  "t-bar": "T-Bügellift", "j-bar": "Ankerlift", platter: "Tellerlift", rope_tow: "Seillift", magic_carpet: "Förderband", funicular: "Standseilbahn",
};
const LIFT_ORDER = ["cable_car", "funicular", "gondola", "mixed_lift", "chair_lift", "t-bar", "j-bar", "drag_lift", "platter", "rope_tow", "magic_carpet"];

const state = { area: "portes-du-soleil", data: {}, cams: [], markers: [], selected: null, is3d: true, ride: null, cloudHour: 0 };
const $ = (id) => document.getElementById(id);

const map = new maplibregl.Map({
  container: "map",
  center: [6.772, 46.205], zoom: 9.6, pitch: 0, bearing: 0, maxPitch: 80,
  attributionControl: { compact: true },
  style: {
    version: 8,
    glyphs: "https://demotiles.maplibre.org/font/{fontstack}/{range}.pbf",
    sources: {
      satellite: {
        type: "raster", tileSize: 256, maxzoom: 18,
        tiles: ["https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"],
        attribution: "Bild © Esri, Maxar, Earthstar Geographics",
      },
      dem: {
        type: "raster-dem", encoding: "terrarium", tileSize: 256, maxzoom: 14,
        tiles: ["https://s3.amazonaws.com/elevation-tiles-prod/terrarium/{z}/{x}/{y}.png"], attribution: "Gelände: Mapzen / AWS Terrain Tiles",
      },
      demHillshade: { type: "raster-dem", encoding: "terrarium", tileSize: 256, maxzoom: 14, tiles: ["https://s3.amazonaws.com/elevation-tiles-prod/terrarium/{z}/{x}/{y}.png"] },
    },
    layers: [
      { id: "satellite", type: "raster", source: "satellite", paint: { "raster-saturation": -0.1, "raster-contrast": 0.05 } },
      { id: "hillshade", type: "hillshade", source: "demHillshade", paint: { "hillshade-exaggeration": 0.25, "hillshade-shadow-color": "#1b2a3a" } },
    ],
    terrain: { source: "dem", exaggeration: EXAGGERATION },
    sky: { "sky-color": "#8fc3ff", "horizon-color": "#dbeeff", "fog-color": "#e8f2fb", "sky-horizon-blend": 0.6, "horizon-fog-blend": 0.6, "fog-ground-blend": 0.4, "atmosphere-blend": 0.8 },
  },
});
map.touchPitch.enable();
window.map = map;

// ---------- data ----------
async function loadJson(url) { const r = await fetch(url); if (!r.ok) throw new Error(url + " " + r.status); return r.json(); }

function stationsOf(fc) {
  const pts = [];
  for (const f of fc.features) if (f.properties.kind === "lift") {
    const c = f.geometry.coordinates;
    pts.push({ type: "Feature", geometry: { type: "Point", coordinates: c[0] }, properties: { liftId: f.properties.id, end: "bottom" } });
    pts.push({ type: "Feature", geometry: { type: "Point", coordinates: c[c.length - 1] }, properties: { liftId: f.properties.id, end: "top" } });
  }
  return { type: "FeatureCollection", features: pts };
}

// ---------- layers ----------
const pisteColor = ["match", ["get", "difficulty"], ...Object.entries(DIFFICULTY).flatMap(([k, v]) => [k, v[1]]), "#9aa3ae"];

function addAreaLayers() {
  map.addSource("area", { type: "geojson", data: { type: "FeatureCollection", features: [] }, promoteId: "id" });
  map.addSource("stations", { type: "geojson", data: { type: "FeatureCollection", features: [] } });
  map.addSource("selected", { type: "geojson", data: { type: "FeatureCollection", features: [] } });

  map.addLayer({ id: "piste-casing", type: "line", source: "area", filter: ["==", ["get", "kind"], "piste"],
    layout: { "line-join": "round", "line-cap": "round" },
    paint: { "line-color": "rgba(255,255,255,0.85)", "line-width": ["interpolate", ["linear"], ["zoom"], 11, 2, 16, 8] } });
  map.addLayer({ id: "pistes", type: "line", source: "area", filter: ["==", ["get", "kind"], "piste"],
    layout: { "line-join": "round", "line-cap": "round" },
    paint: { "line-color": pisteColor, "line-width": ["interpolate", ["linear"], ["zoom"], 11, 1.2, 16, 5.5],
      "line-dasharray": ["case", ["in", ["get", "difficulty"], ["literal", ["freeride", "extreme", "expert"]]], ["literal", [2, 1.2]], ["literal", [1, 0]]] } });
  map.addLayer({ id: "selected-glow", type: "line", source: "selected",
    layout: { "line-join": "round", "line-cap": "round" }, paint: { "line-color": "#fbbb21", "line-width": ["interpolate", ["linear"], ["zoom"], 11, 6, 16, 14], "line-opacity": 0.9, "line-blur": 1 } });
  map.addLayer({ id: "lift-casing", type: "line", source: "area", filter: ["==", ["get", "kind"], "lift"],
    paint: { "line-color": "#ffffff", "line-width": ["interpolate", ["linear"], ["zoom"], 11, 2.5, 16, 6] } });
  map.addLayer({ id: "lifts", type: "line", source: "area", filter: ["==", ["get", "kind"], "lift"],
    paint: { "line-color": "#1b1f27", "line-width": ["interpolate", ["linear"], ["zoom"], 11, 1.2, 16, 3] } });
  map.addLayer({ id: "stations", type: "circle", source: "stations", minzoom: 11.5,
    paint: { "circle-radius": ["interpolate", ["linear"], ["zoom"], 11.5, 2.5, 16, 6], "circle-color": "#1b1f27", "circle-stroke-color": "#fff", "circle-stroke-width": 1.5 } });
  map.addLayer({ id: "lift-labels", type: "symbol", source: "area", minzoom: 13, filter: ["all", ["==", ["get", "kind"], "lift"], ["has", "name"]],
    layout: { "symbol-placement": "line-center", "text-field": ["get", "name"], "text-font": ["Noto Sans Bold"], "text-size": 12, "text-keep-upright": true },
    paint: { "text-color": "#1b1f27", "text-halo-color": "#fff", "text-halo-width": 2 } });
  map.addLayer({ id: "piste-labels", type: "symbol", source: "area", minzoom: 14.2, filter: ["all", ["==", ["get", "kind"], "piste"], ["has", "name"]],
    layout: { "symbol-placement": "line", "text-field": ["get", "name"], "text-font": ["Noto Sans Regular"], "text-size": 11, "symbol-spacing": 400 },
    paint: { "text-color": pisteColor, "text-halo-color": "#fff", "text-halo-width": 1.8 } });
  const peakLayout = (size) => ({ "text-field": ["format", ["concat", "▲ ", ["get", "name"]], {}, "\n", {}, ["concat", ["to-string", ["get", "ele"]], " m"], { "font-scale": 0.85 }],
      "text-font": ["Noto Sans Bold"], "text-size": size, "text-anchor": "bottom", "symbol-sort-key": ["-", 0, ["get", "ele"]], "text-padding": 14 });
  const peakPaint = { "text-color": "#fff", "text-halo-color": "rgba(40,30,20,0.85)", "text-halo-width": 1.6 };
  map.addLayer({ id: "peaks", type: "symbol", source: "area", minzoom: 10.5, filter: ["all", ["==", ["get", "kind"], "peak"], [">=", ["get", "ele"], 2200]], layout: peakLayout(12), paint: peakPaint });
  map.addLayer({ id: "peaks-minor", type: "symbol", source: "area", minzoom: 13.2, filter: ["all", ["==", ["get", "kind"], "peak"], ["<", ["get", "ele"], 2200]], layout: peakLayout(11), paint: peakPaint });
}

// ---------- cloud shadows ----------
let clouds, cloudProvider;
function areaWidthM(b) { return (b[2] - b[0]) * 111320 * Math.cos(((b[1] + b[3]) / 2) * Math.PI / 180); }
function addCloudLayer() {
  clouds = new CloudShadowLayer();
  const b = AREAS[state.area].bounds, pad = 0.08;
  map.addSource("clouds", { type: "canvas", canvas: clouds.canvas, animate: true,
    coordinates: [[b[0] - pad, b[3] + pad], [b[2] + pad, b[3] + pad], [b[2] + pad, b[1] - pad], [b[0] - pad, b[1] - pad]] });
  map.addLayer({ id: "clouds", type: "raster", source: "clouds", paint: { "raster-opacity": 1, "raster-fade-duration": 0 } }, "piste-casing");
}
function applyCloudHour(i) {
  state.cloudHour = i;
  const s = cloudProvider.sample(i);
  clouds.setWeather(s, areaWidthM(AREAS[state.area].bounds) * 1.6);
  const clock = s.time ? s.time.substring(11, 16) : "";
  $("cloudsLabel").textContent = i === 0 ? `jetzt · ${clock}` : `+${i} h · ${clock}`;
  const dirs = ["N", "NO", "O", "SO", "S", "SW", "W", "NW"];
  $("cloudsMeta").textContent = `Bewölkung ${s.eighths}/8 · Wind ${dirs[Math.round(s.windDeg / 45) % 8]} ${s.windSpeed} ${s.windUnit}${s.text ? " · " + s.text : ""} · Beispieldaten`;
  notify("onCloudsChanged", { hour: i, clock, eighths: s.eighths, windDir: dirs[Math.round(s.windDeg / 45) % 8], windSpeed: s.windSpeed, windUnit: s.windUnit, text: s.text || null, maxHour: +$("cloudsTime").max });
}

// ---------- livecams ----------
const camImage = (pattern, w, h) => pattern.replace("<<WIDTH>>", w).replace("<<HEIGHT>>", h);
function renderCams() {
  state.markers.forEach((m) => m.remove()); state.markers = [];
  const show = document.querySelector('[data-layer="livecams"]').checked;
  for (const cam of state.cams.filter((c) => c.area === state.area)) {
    const el = document.createElement("div");
    el.className = "cam-marker"; el.title = cam.title;
    el.style.backgroundImage = `url(${camImage(cam.thumbnail, 200, 200)})`;
    el.innerHTML = '<span class="dot"></span>';
    el.style.display = show ? "block" : "none";
    el.addEventListener("click", (e) => { e.stopPropagation(); openCam(cam); });
    const marker = new maplibregl.Marker({ element: el, anchor: "bottom" }).setLngLat([cam.lng, cam.lat]).addTo(map);
    state.markers.push(marker);
  }
}
let camTimer;
function openCam(cam) {
  stopRide(); select(null);
  if (EMBEDDED) return notify("onLivecamSelected", { ...cam, image: camImage(cam.thumbnail, 1280, 720), preview: camImage(cam.thumbnail, 400, 225) });
  const small = camImage(cam.thumbnail, 400, 225);
  const large = () => camImage(cam.thumbnail, 1280, 720) + "?t=" + Math.floor(Date.now() / 60000);
  const now = new Date().toLocaleTimeString("de-DE", { hour: "2-digit", minute: "2-digit" });
  openSheet(`
    <div class="cam-media" style="background-image:url(${small})">
      ${cam.stream ? `<video id="camVideo" src="${cam.stream}" autoplay muted playsinline loop poster="${small}"></video>` : ""}
      <img id="camImg" src="${large()}" alt="${cam.title}" ${cam.stream ? 'style="display:none"' : ""} />
      <span class="live">LIVE</span><span class="cam-time" id="camTime">aktualisiert ${now}</span>
    </div>
    <h2>${cam.title}</h2>
    <div class="sub">Livecam · ${cam.elevation ? cam.elevation + " m" : ""}</div>
    <button class="btn secondary" id="camFly">Kamera-Standort in 3D ansehen</button>
    ${cam.demo ? `<div class="note">Demo-Standort: für Portes du Soleil fehlt im Prototyp der API-Token, das Bild stammt von der Livecam „${cam.imageFrom}“. Mit Token lädt die App hier die echten Livecams über <code>/livecams/nearby</code>.</div>` : ""}
  `);
  const video = $("camVideo");
  if (video) video.addEventListener("error", () => { video.remove(); $("camImg").style.display = "block"; }, { once: true });
  clearInterval(camTimer);
  camTimer = setInterval(() => { const img = $("camImg"); if (!img) return clearInterval(camTimer); img.src = large(); $("camTime").textContent = "aktualisiert " + new Date().toLocaleTimeString("de-DE", { hour: "2-digit", minute: "2-digit" }); }, 60000);
  $("camFly").onclick = () => { closeSheet(); map.flyTo({ center: [cam.lng, cam.lat], zoom: 14.5, pitch: 70, bearing: map.getBearing(), duration: 2500 }); };
}

// ---------- selection & sheet ----------
function openSheet(html) { $("sheetBody").innerHTML = html; $("sheet").classList.add("open"); $("sheet").setAttribute("aria-hidden", "false"); $("cloudsBar").style.visibility = "hidden"; }
function closeSheet() { $("sheet").classList.remove("open"); $("sheet").setAttribute("aria-hidden", "true"); clearInterval(camTimer); $("cloudsBar").style.visibility = "visible"; select(null); }
$("sheetClose").onclick = closeSheet;

function select(feature) {
  state.selected = feature;
  map.getSource("selected")?.setData({ type: "FeatureCollection", features: feature ? [feature] : [] });
}
const km = (m) => (m >= 1000 ? (m / 1000).toFixed(1).replace(".", ",") + " km" : Math.round(m) + " m");
function elevationAt(c) { const e = map.queryTerrainElevation({ lng: c[0], lat: c[1] }); return e == null ? null : e / EXAGGERATION; }

function showFeature(f) {
  stopRide();
  const p = f.properties, coords = f.geometry.coordinates;
  const full = state.data[state.area].features.find((x) => x.properties.id === p.id) || f;
  select(full);
  const a = elevationAt(full.geometry.coordinates[0]), b = elevationAt(full.geometry.coordinates[full.geometry.coordinates.length - 1]);
  const drop = a != null && b != null ? Math.abs(Math.round(b - a)) : null;
  if (EMBEDDED) {
    const hi = a != null && b != null ? Math.round(Math.max(a, b)) : null, lo = a != null && b != null ? Math.round(Math.min(a, b)) : null;
    return notify("onFeatureSelected", { kind: p.kind, id: p.id, name: p.name || null, liftType: p.liftType || null, liftTypeLabel: LIFT_TYPE[p.liftType] || null,
      difficulty: p.difficulty || null, difficultyLabel: p.difficulty ? (DIFFICULTY[p.difficulty] || DIFFICULTY.unknown)[0] : null,
      length: p.length, drop, top: hi, bottom: lo, capacity: p.capacity ? Number(p.capacity) : null });
  }
  if (p.kind === "lift") {
    const top = a != null && b != null ? Math.round(Math.max(a, b)) : null;
    openSheet(`
      <h2>${p.name || "Lift ohne Namen"}</h2>
      <div class="sub">${LIFT_TYPE[p.liftType] || p.liftType}</div>
      <div class="facts">
        <div class="fact"><div class="k">Länge</div><div class="v">${km(p.length)}</div></div>
        <div class="fact"><div class="k">Höhenunterschied</div><div class="v">${drop != null ? drop + " m" : "–"}</div></div>
        <div class="fact"><div class="k">Bergstation</div><div class="v">${top != null ? top + " m" : "–"}</div></div>
        <div class="fact"><div class="k">Kapazität</div><div class="v">${p.capacity ? p.capacity + " P/h" : "–"}</div></div>
      </div>
      <button class="btn" id="rideBtn">▶ Mitfahren (3D-Flug)</button>
      <div class="note">Status offen/geschlossen kommt in der App aus <code>/ski-areas/{id}/lifts</code> und wird über den Liftnamen zugeordnet.</div>`);
    $("rideBtn").onclick = () => { closeSheet(); ride(full); };
  } else {
    const [label, color] = DIFFICULTY[p.difficulty] || DIFFICULTY.unknown;
    openSheet(`
      <h2>${p.name || "Piste"}</h2>
      <div class="sub"><span class="badge" style="background:${color}">${label}</span></div>
      <div class="facts">
        <div class="fact"><div class="k">Länge</div><div class="v">${km(p.length)}</div></div>
        <div class="fact"><div class="k">Höhenunterschied</div><div class="v">${drop != null ? drop + " m" : "–"}</div></div>
        <div class="fact"><div class="k">Start</div><div class="v">${a != null && b != null ? Math.round(Math.max(a, b)) + " m" : "–"}</div></div>
        <div class="fact"><div class="k">Ziel</div><div class="v">${a != null && b != null ? Math.round(Math.min(a, b)) + " m" : "–"}</div></div>
      </div>
      <button class="btn" id="rideBtn">▶ Abfahrt in 3D</button>`);
    $("rideBtn").onclick = () => { closeSheet(); const c = full.geometry.coordinates; const down = a != null && b != null && b > a ? { ...full, geometry: { ...full.geometry, coordinates: [...c].reverse() } } : full; ride(down); };
  }
}

map.on("click", (e) => {
  if (state.ride) return stopRide();
  const box = [[e.point.x - 10, e.point.y - 10], [e.point.x + 10, e.point.y + 10]];
  const hits = map.queryRenderedFeatures(box, { layers: ["lifts", "pistes"] });
  const f = hits.find((h) => h.layer.id === "lifts") || hits[0];
  if (f) showFeature(f);
  else if (EMBEDDED) { select(null); notify("onDismiss", {}); }
  else if ($("sheet").classList.contains("open")) closeSheet();
});
map.on("mousemove", (e) => { const h = map.queryRenderedFeatures(e.point, { layers: ["lifts", "pistes"] }); map.getCanvas().style.cursor = h.length ? "pointer" : ""; });

// ---------- ride along (camera follows a lift or piste) ----------
function densify(coords) {
  const out = [], seg = [];
  let total = 0;
  for (let i = 0; i < coords.length - 1; i++) { const d = hav(coords[i], coords[i + 1]); seg.push(d); total += d; }
  return { coords, seg, total };
}
function hav(a, b) { const R = 6371000, r = Math.PI / 180, dLa = (b[1] - a[1]) * r, dLo = (b[0] - a[0]) * r;
  const s = Math.sin(dLa / 2) ** 2 + Math.cos(a[1] * r) * Math.cos(b[1] * r) * Math.sin(dLo / 2) ** 2; return 2 * R * Math.asin(Math.sqrt(s)); }
function pointAt(path, dist) {
  let d = dist;
  for (let i = 0; i < path.seg.length; i++) {
    if (d <= path.seg[i] || i === path.seg.length - 1) { const t = Math.min(1, d / path.seg[i]); const a = path.coords[i], b = path.coords[i + 1]; return [a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t]; }
    d -= path.seg[i];
  }
  return path.coords[path.coords.length - 1];
}
function bearing(a, b) { const r = Math.PI / 180, y = Math.sin((b[0] - a[0]) * r) * Math.cos(b[1] * r);
  const x = Math.cos(a[1] * r) * Math.sin(b[1] * r) - Math.sin(a[1] * r) * Math.cos(b[1] * r) * Math.cos((b[0] - a[0]) * r); return (Math.atan2(y, x) / r + 360) % 360; }
function ride(feature) {
  const path = densify(feature.geometry.coordinates);
  const duration = Math.min(22000, Math.max(8000, path.total * 6));
  select(feature);
  let hud = document.querySelector(".ride-hud"); if (!hud) { hud = document.createElement("div"); hud.className = "ride-hud"; document.body.appendChild(hud); }
  hud.textContent = `▶ ${feature.properties.name || "Fahrt"} · tippen zum Beenden`; hud.classList.add("on");
  notify("onRideChanged", { riding: true, name: feature.properties.name || null });
  const start = performance.now(); let bear = null;
  state.ride = { stop: false };
  const step = (now) => {
    if (!state.ride || state.ride.stop) return;
    const t = Math.min(1, (now - start) / duration), d = t * path.total;
    const here = pointAt(path, d), ahead = pointAt(path, Math.min(path.total, d + 250));
    const target = bearing(here, ahead); bear = bear == null ? target : bear + ((((target - bear) % 360) + 540) % 360 - 180) * 0.06;
    map.jumpTo({ center: here, zoom: 15.3, pitch: 72, bearing: bear });
    if (t < 1) requestAnimationFrame(step); else stopRide();
  };
  map.flyTo({ center: pointAt(path, 0), zoom: 15.3, pitch: 72, bearing: bearing(path.coords[0], pointAt(path, 250)), duration: 1800 });
  map.once("moveend", () => { if (state.ride) requestAnimationFrame(step); });
}
function stopRide() {
  const was = !!state.ride;
  if (state.ride) state.ride.stop = true; state.ride = null; document.querySelector(".ride-hud")?.classList.remove("on");
  if (was) notify("onRideChanged", { riding: false });
}

// ---------- lift list ----------
function openLiftList() {
  stopRide();
  const lifts = state.data[state.area].features.filter((f) => f.properties.kind === "lift");
  const groups = LIFT_ORDER.map((t) => [t, lifts.filter((l) => l.properties.liftType === t).sort((a, b) => (a.properties.name || "~").localeCompare(b.properties.name || "~", "de"))]).filter(([, l]) => l.length);
  openSheet(`<h2>Lifte</h2><div class="sub">${lifts.length} Anlagen · ${AREAS[state.area].name}</div><div class="lift-list">` +
    groups.map(([t, l]) => `<div class="group">${LIFT_TYPE[t]} (${l.length})</div>` + l.map((f) => `<div class="lift-row" data-id="${f.properties.id}"><span>${f.properties.name || "ohne Namen"}</span><span>${km(f.properties.length)}</span></div>`).join("")).join("") + "</div>");
  document.querySelectorAll(".lift-row").forEach((row) => row.onclick = () => {
    const f = lifts.find((l) => String(l.properties.id) === row.dataset.id);
    const c = f.geometry.coordinates, b = c.reduce((bb, p) => bb.extend(p), new maplibregl.LngLatBounds(c[0], c[0]));
    map.fitBounds(b, { padding: { top: 180, bottom: 320, left: 40, right: 70 }, pitch: 62, bearing: map.getBearing(), duration: 1600, maxZoom: 15.5 });
    map.once("moveend", () => showFeature(f));
  });
}

// ---------- area switching ----------
async function setArea(key, fly = true) {
  stopRide(); closeSheet();
  state.area = key; const a = AREAS[key];
  if (!state.data[key]) state.data[key] = await loadJson(`data/${key}.geojson`);
  const fc = state.data[key];
  map.getSource("area").setData(fc);
  map.getSource("stations").setData(stationsOf(fc));
  const b = a.bounds, pad = 0.08;
  map.getSource("clouds").setCoordinates([[b[0] - pad, b[3] + pad], [b[2] + pad, b[3] + pad], [b[2] + pad, b[1] - pad], [b[0] - pad, b[1] - pad]]);
  applyCloudHour(state.cloudHour);
  const count = (k) => fc.features.filter((f) => f.properties.kind === k).length;
  const cams = state.cams.filter((c) => c.area === key).length;
  $("areaTitle").textContent = a.name;
  $("areaStats").textContent = `${count("piste")} Pisten · ${count("lift")} Lifte · ${cams} Livecams`;
  document.querySelectorAll(".chip").forEach((c) => c.classList.toggle("active", c.dataset.area === key));
  $("btnLifts").title = `Liftliste (${count("lift")})`;
  renderCams();
  notify("onAreaChanged", { area: key, name: a.name, pistes: count("piste"), lifts: count("lift"), livecams: cams });
  if (fly) map.flyTo({ center: a.center, zoom: a.zoom, pitch: state.is3d ? a.pitch : 0, bearing: a.bearing, duration: 3500, essential: true });
}

// ---------- controls ----------
$("areaChips").innerHTML = Object.entries(AREAS).map(([k, a]) => `<button class="chip" data-area="${k}">${a.name}</button>`).join("");
document.querySelectorAll(".chip").forEach((c) => c.onclick = () => setArea(c.dataset.area));
$("btn3d").classList.add("active");
$("btn3d").onclick = () => {
  state.is3d = !state.is3d; $("btn3d").classList.toggle("active", state.is3d); $("btn3d").textContent = state.is3d ? "3D" : "2D";
  map.setTerrain(state.is3d ? { source: "dem", exaggeration: EXAGGERATION } : null);
  map.easeTo({ pitch: state.is3d ? 62 : 0, duration: 800 });
};
$("btnNorth").onclick = () => map.easeTo({ bearing: 0, duration: 600 });
map.on("rotate", () => { $("compass").style.transform = `rotate(${-90 - map.getBearing()}deg)`; });
$("btnLayers").onclick = () => $("layersPanel").classList.toggle("open");
$("btnLifts").onclick = openLiftList;
document.querySelectorAll("[data-layer]").forEach((cb) => cb.onchange = () => {
  const on = cb.checked, vis = on ? "visible" : "none";
  const groups = { pistes: ["piste-casing", "pistes", "piste-labels"], lifts: ["lift-casing", "lifts", "stations", "lift-labels"], peaks: ["peaks", "peaks-minor"], clouds: ["clouds"] };
  switch (cb.dataset.layer) {
    case "livecams": state.markers.forEach((m) => m.getElement().style.display = on ? "block" : "none"); break;
    case "clouds": clouds.visible = on; $("cloudsBar").classList.toggle("hidden", !on); map.setLayoutProperty("clouds", "visibility", vis); break;
    case "winter":
      map.setPaintProperty("satellite", "raster-saturation", on ? -0.75 : -0.1);
      map.setPaintProperty("satellite", "raster-brightness-min", on ? 0.35 : 0);
      map.setPaintProperty("satellite", "raster-contrast", on ? 0.15 : 0.05);
      break;
    default: groups[cb.dataset.layer].forEach((id) => map.setLayoutProperty(id, "visibility", vis));
  }
});
$("cloudsTime").oninput = (e) => applyCloudHour(+e.target.value);

// ---------- boot ----------
map.on("load", async () => {
  addAreaLayers();
  const [cams, cloudSample] = await Promise.all([loadJson("data/livecams.json"), loadJson("data/clouds_sample.json")]);
  state.cams = cams;
  cloudProvider = new CloudShadowProvider(cloudSample);
  $("cloudsTime").max = Math.min(12, cloudSample.hours.length - 1);
  addCloudLayer();
  const initial = PARAMS.get("area");
  await setArea(AREAS[initial] ? initial : state.area, !PARAMS.get("focus"));
  if (PARAMS.get("focus")) { const [lng, lat, zoom] = PARAMS.get("focus").split(",").map(Number); skiMap.focus(lng, lat, zoom || 13.2); }
  notify("onReady", { areas: Object.keys(AREAS) });
  // the animated cloud canvas keeps the map from ever becoming "idle", so poll tile loading instead
  const started = Date.now();
  const waitTiles = setInterval(() => { if (map.areTilesLoaded() || Date.now() - started > 8000) { clearInterval(waitTiles); $("loading").classList.add("done"); } }, 300);
});
map.on("error", (e) => console.warn("map error", e.error?.message || e));

// ---------- API for the native host ----------
window.skiMap = {
  setArea: (key) => AREAS[key] ? setArea(key) : null,
  focus: (lng, lat, zoom = 13.2, pitch = 64, bearing = null) => { stopRide(); map.flyTo({ center: [lng, lat], zoom, pitch: state.is3d ? pitch : 0, bearing: bearing ?? map.getBearing(), duration: 2600, essential: true }); },
  set3d: (on) => { if (state.is3d !== !!on) $("btn3d").click(); },
  resetNorth: () => map.easeTo({ bearing: 0, duration: 600 }),
  setLayer: (name, on) => { const cb = document.querySelector(`[data-layer="${name}"]`); if (cb && cb.checked !== !!on) { cb.checked = !!on; cb.onchange(); } },
  setCloudHour: (i) => { $("cloudsTime").value = i; applyCloudHour(+i); },
  clearSelection: () => { stopRide(); select(null); },
  ride: (id) => { const f = state.data[state.area]?.features.find((x) => x.properties.id === id); if (f) ride(f); },
  stopRide: () => stopRide(),
  showFeature: (id) => {
    const f = state.data[state.area]?.features.find((x) => x.properties.id === id); if (!f) return;
    const c = f.geometry.coordinates, b = c.reduce((bb, p) => bb.extend(p), new maplibregl.LngLatBounds(c[0], c[0]));
    map.fitBounds(b, { padding: { top: 160, bottom: 380, left: 40, right: 40 }, pitch: state.is3d ? 62 : 0, bearing: map.getBearing(), duration: 1600, maxZoom: 15.5 });
    map.once("moveend", () => showFeature(f));
  },
  lifts: () => JSON.stringify((state.data[state.area]?.features || []).filter((f) => f.properties.kind === "lift")
    .map((f) => ({ id: f.properties.id, name: f.properties.name || null, liftType: f.properties.liftType, liftTypeLabel: LIFT_TYPE[f.properties.liftType] || f.properties.liftType, length: f.properties.length }))),
};
