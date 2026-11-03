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
/*
 * Look (moodboard version 3, "real imagery, neutral ski colours"): winter-graded imagery with snow above the tree
 * line, misty horizon like the photo headers, navy ink for lifts and labels. `dark` is the app's dark theme.
 */
const THEMES = {
  light: {
    sky: { "sky-color": "#a9cdef", "horizon-color": "#eef4fb", "fog-color": "#f3f6fa", "sky-horizon-blend": 0.7,
      "horizon-fog-blend": 0.85, "fog-ground-blend": 0.22, "atmosphere-blend": ["interpolate", ["linear"], ["zoom"], 0, 1, 12, 0.55] },
    ink: "#14213a", halo: "rgba(255,255,255,0.92)", brightnessMax: 1, shadow: "#5a6f92", highlight: "#fff3dc",
  },
  dark: {
    sky: { "sky-color": "#0b1424", "horizon-color": "#25344d", "fog-color": "#16202f", "sky-horizon-blend": 0.6,
      "horizon-fog-blend": 0.8, "fog-ground-blend": 0.3, "atmosphere-blend": ["interpolate", ["linear"], ["zoom"], 0, 1, 12, 0.5] },
    ink: "#eef3fa", halo: "rgba(11,20,36,0.9)", brightnessMax: 0.7, shadow: "#050a14", highlight: "#9fb6d8",
  },
};
/** Snow cover by elevation, drawn over the imagery (the satellite photos are mostly summer). */
const SNOW_COVER = ["interpolate", ["linear"], ["elevation"],
  950, "rgba(255,255,255,0)", 1300, "rgba(250,251,253,0.55)", 1700, "rgba(253,253,254,0.8)", 2400, "rgba(255,255,255,0.9)"];
/*
 * Map styles the user picks in the app (Profile, set-up, layers sheet):
 * - winter: winter-graded imagery with snow above the tree line (the default);
 * - natural: the imagery in true colours, for every season;
 * - relief: no photos, an illustrated shaded relief tinted by height, the calmest for planning.
 */
const RELIEF_TINT = {
  light: ["interpolate", ["linear"], ["elevation"],
    400, "#bfd6a6", 1000, "#d6e2bb", 1500, "#e8dec6", 2000, "#d8cdbd", 2450, "#eceef1", 2900, "#ffffff"],
  dark: ["interpolate", ["linear"], ["elevation"],
    400, "#1b2738", 900, "#213045", 1400, "#283850", 1900, "#33445f", 2300, "#435574", 2800, "#5a6d91"],
};
const STYLES = {
  winter: { photo: true, saturation: -0.35, brightnessMin: 0.08, contrast: 0.12, snow: true, relief: false, shade: 0.5 },
  natural: { photo: true, saturation: 0.05, brightnessMin: 0, contrast: 0.08, snow: false, relief: false, shade: 0.3 },
  relief: { photo: false, snow: false, relief: true, shade: 0.6, shadow: "#6f7f99", highlight: "#ffffff" },
};

/** Aerial lifts get moving cabins; drag lifts and carpets do not. */
const CABIN_LIFTS = ["cable_car", "gondola", "mixed_lift", "chair_lift", "funicular"];
const DIFFICULTY = {
  novice: ["Anfänger", "#2fa765"], easy: ["Leicht", "#2f7fd8"], intermediate: ["Mittel", "#d9443f"], advanced: ["Schwer", "#14213a"],
  expert: ["Experte", "#14213a"], freeride: ["Freeride", "#f59e0b"], extreme: ["Extrem", "#f59e0b"], unknown: ["Unbekannt", "#9aa3ae"],
};
const LIFT_TYPE = {
  cable_car: "Pendelbahn", gondola: "Gondelbahn", mixed_lift: "Kombibahn", chair_lift: "Sessellift", drag_lift: "Schlepplift",
  "t-bar": "T-Bügellift", "j-bar": "Ankerlift", platter: "Tellerlift", rope_tow: "Seillift", magic_carpet: "Förderband", funicular: "Standseilbahn",
};
const LIFT_ORDER = ["cable_car", "funicular", "gondola", "mixed_lift", "chair_lift", "t-bar", "j-bar", "drag_lift", "platter", "rope_tow", "magic_carpet"];

const state = { area: "portes-du-soleil", data: {}, cams: [], apiCams: {}, selected: null, is3d: true, ride: null, cloudHour: 0,
  style: "winter", theme: "light", cabins: true, flyToken: 0 };
const $ = (id) => document.getElementById(id);

const map = new maplibregl.Map({
  container: "map",
  center: [6.772, 46.205], zoom: 9.6, pitch: 0, bearing: 0, maxPitch: 80,
  attributionControl: { compact: true },
  // 3x phone screens render 2.25x the pixels of 2x for no visible gain on photos and terrain
  pixelRatio: Math.min(window.devicePixelRatio || 1, 2),
  // the widget set-up captures the map: keep the drawn frame readable there (costs a little speed, so only there)
  ...(PARAMS.has("snapshot") ? { canvasContextAttributes: { preserveDrawingBuffer: true } } : {}),
  fadeDuration: 200,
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
      { id: "paper", type: "background", paint: { "background-color": "#eef2f6" }, layout: { visibility: "none" } },
      { id: "relief-tint", type: "color-relief", source: "demHillshade", paint: { "color-relief-color": RELIEF_TINT.light },
        layout: { visibility: "none" } },
      { id: "satellite", type: "raster", source: "satellite", paint: { "raster-fade-duration": 200 } },
      { id: "snow-cover", type: "color-relief", source: "demHillshade", paint: { "color-relief-color": SNOW_COVER } },
      // light from the top left (warm) and shadows towards the bottom right (cool), like the app's cards
      { id: "hillshade", type: "hillshade", source: "demHillshade",
        paint: { "hillshade-exaggeration": 0.5, "hillshade-illumination-direction": 315, "hillshade-shadow-color": THEMES.light.shadow,
          "hillshade-highlight-color": THEMES.light.highlight, "hillshade-accent-color": THEMES.light.shadow } },
    ],
    terrain: { source: "dem", exaggeration: EXAGGERATION },
    sky: THEMES.light.sky,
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

  map.addSource("cabins", { type: "geojson", data: { type: "FeatureCollection", features: [] } });

  // a soft groomed-snow glow under each run, then a crisp white edge
  map.addLayer({ id: "piste-glow", type: "line", source: "area", filter: ["==", ["get", "kind"], "piste"],
    layout: { "line-join": "round", "line-cap": "round" },
    paint: { "line-color": "#ffffff", "line-opacity": 0.45, "line-blur": 3, "line-width": ["interpolate", ["linear"], ["zoom"], 11, 4, 16, 18] } });
  map.addLayer({ id: "piste-casing", type: "line", source: "area", filter: ["==", ["get", "kind"], "piste"],
    layout: { "line-join": "round", "line-cap": "round" },
    paint: { "line-color": "rgba(255,255,255,0.95)", "line-width": ["interpolate", ["linear"], ["zoom"], 11, 2.6, 16, 9] } });
  map.addLayer({ id: "pistes", type: "line", source: "area", filter: ["==", ["get", "kind"], "piste"],
    layout: { "line-join": "round", "line-cap": "round" },
    paint: { "line-color": pisteColor, "line-width": ["interpolate", ["linear"], ["zoom"], 11, 1.6, 16, 6],
      "line-dasharray": ["case", ["in", ["get", "difficulty"], ["literal", ["freeride", "extreme", "expert"]]], ["literal", [2, 1.2]], ["literal", [1, 0]]] } });
  map.addLayer({ id: "selected-glow", type: "line", source: "selected",
    layout: { "line-join": "round", "line-cap": "round" }, paint: { "line-color": "#fbbb21", "line-width": ["interpolate", ["linear"], ["zoom"], 11, 6, 16, 14], "line-opacity": 0.9, "line-blur": 1 } });
  map.addLayer({ id: "lift-casing", type: "line", source: "area", filter: ["==", ["get", "kind"], "lift"],
    paint: { "line-color": "rgba(255,255,255,0.9)", "line-width": ["interpolate", ["linear"], ["zoom"], 11, 2.2, 16, 5.5] } });
  map.addLayer({ id: "lifts", type: "line", source: "area", filter: ["==", ["get", "kind"], "lift"],
    paint: { "line-color": THEMES.light.ink, "line-width": ["interpolate", ["linear"], ["zoom"], 11, 1, 16, 2.4] } });
  map.addLayer({ id: "stations", type: "circle", source: "stations", minzoom: 12.8,
    paint: { "circle-radius": ["interpolate", ["linear"], ["zoom"], 12.8, 2, 16, 5], "circle-color": THEMES.light.ink,
      "circle-stroke-color": "#fff", "circle-stroke-width": 1.5 } });
  map.addLayer({ id: "cabins", type: "circle", source: "cabins", minzoom: 12,
    paint: { "circle-radius": ["interpolate", ["linear"], ["zoom"], 12, 1.8, 16, 4.5], "circle-color": THEMES.light.ink,
      "circle-stroke-color": "#ffffff", "circle-stroke-width": ["interpolate", ["linear"], ["zoom"], 12, 0.8, 16, 1.6] } });
  map.addLayer({ id: "lift-labels", type: "symbol", source: "area", minzoom: 13, filter: ["all", ["==", ["get", "kind"], "lift"], ["has", "name"]],
    layout: { "symbol-placement": "line-center", "text-field": ["get", "name"], "text-font": ["Noto Sans Bold"], "text-size": 12, "text-keep-upright": true },
    paint: { "text-color": THEMES.light.ink, "text-halo-color": THEMES.light.halo, "text-halo-width": 2 } });
  map.addLayer({ id: "piste-labels", type: "symbol", source: "area", minzoom: 14.2, filter: ["all", ["==", ["get", "kind"], "piste"], ["has", "name"]],
    layout: { "symbol-placement": "line", "text-field": ["get", "name"], "text-font": ["Noto Sans Regular"], "text-size": 11, "symbol-spacing": 400 },
    paint: { "text-color": pisteColor, "text-halo-color": "#fff", "text-halo-width": 1.8 } });
  const peakLayout = (size) => ({ "text-field": ["format", ["concat", "▲ ", ["get", "name"]], {}, "\n", {}, ["concat", ["to-string", ["get", "ele"]], " m"], { "font-scale": 0.85 }],
      "text-font": ["Noto Sans Bold"], "text-size": size, "text-anchor": "bottom", "symbol-sort-key": ["-", 0, ["get", "ele"]], "text-padding": 14 });
  const peakPaint = { "text-color": THEMES.light.ink, "text-halo-color": THEMES.light.halo, "text-halo-width": 1.8 };
  map.addLayer({ id: "peaks", type: "symbol", source: "area", minzoom: 10.5, filter: ["all", ["==", ["get", "kind"], "peak"], [">=", ["get", "ele"], 2200]], layout: peakLayout(12), paint: peakPaint });
  map.addSource("livecams", { type: "geojson", data: { type: "FeatureCollection", features: [] } });
  map.addImage("livecam-pin", livecamPin(), { pixelRatio: PIN_RATIO });
  map.addLayer({ id: "peaks-minor", type: "symbol", source: "area", minzoom: 13.2, filter: ["all", ["==", ["get", "kind"], "peak"], ["<", ["get", "ele"], 2200]], layout: peakLayout(11), paint: peakPaint });
}

/*
 * Livecams are a symbol layer inside the map, not HTML markers: HTML markers are moved by script after each map frame
 * and composited separately by the WebView, so on 3D terrain they lagged a frame and hopped whenever terrain tiles
 * of another detail level loaded (the flicker and vibration). Symbols are drawn with the terrain in the same frame.
 */
function addLivecamLayer() {
  map.addLayer({ id: "livecams", type: "symbol", source: "livecams",
    // the cam's own photo tile once it has loaded, the camera pin until then
    layout: { "icon-image": ["coalesce", ["image", ["get", "icon"]], ["image", "livecam-pin"]], "icon-anchor": "bottom",
      "icon-allow-overlap": true, "icon-ignore-placement": true, "icon-size": ["interpolate", ["linear"], ["zoom"], 10, 0.75, 14, 1] } });
}

/*
 * Photo tiles (the look the livecams had as HTML markers): the cam's thumbnail in a white rounded frame with a red
 * live dot and a pointer, drawn into the map like the pin. The thumbnail comes from the app (`/livecam/...`, same
 * origin), because the image CDN does not allow the page to draw its photos.
 */
const TILE = 46, TILE_BORDER = 3, TILE_RADIUS = 13;
const camPhotoId = (cam) => (cam.thumbnail.match(/variants\/([A-Za-z0-9]+)\//) || [])[1] || null;
async function loadCamTile(cam) {
  const key = `cam-${cam.id}`, photo = camPhotoId(cam);
  if (!photo || map.hasImage(key)) return false;
  try {
    const { data } = await map.loadImage(`/livecam/${photo}/200_200.jpg`);
    if (!map.hasImage(key)) map.addImage(key, camTile(data), { pixelRatio: PIN_RATIO });
    return true;
  } catch (e) { return false; }
}
function camTile(img) {
  const s = PIN_RATIO, size = TILE * s, h = (TILE + 10) * s, c = document.createElement("canvas");
  c.width = size + 8 * s; c.height = h + 4 * s;
  const g = c.getContext("2d"), x = 4 * s, y = 2 * s, b = TILE_BORDER * s, r = TILE_RADIUS * s;
  g.shadowColor = "rgba(20,33,58,0.4)"; g.shadowBlur = 8 * s; g.shadowOffsetY = 2 * s;
  g.fillStyle = "#ffffff";
  g.beginPath(); g.roundRect(x, y, size, size, r); g.fill();
  g.beginPath(); g.moveTo(x + size / 2 - 7 * s, y + size - 1); g.lineTo(x + size / 2, y + size + 8 * s); g.lineTo(x + size / 2 + 7 * s, y + size - 1); g.fill();
  g.shadowColor = "transparent";
  // the photo, cropped to a square inside the frame
  g.save(); g.beginPath(); g.roundRect(x + b, y + b, size - 2 * b, size - 2 * b, r - b); g.clip();
  const side = Math.min(img.width, img.height);
  g.drawImage(img, (img.width - side) / 2, (img.height - side) / 2, side, side, x + b, y + b, size - 2 * b, size - 2 * b);
  g.restore();
  // live dot
  g.fillStyle = "#e0343b"; g.strokeStyle = "#ffffff"; g.lineWidth = 2 * s;
  g.beginPath(); g.arc(x + size - 3 * s, y + 3 * s, 6 * s, 0, Math.PI * 2); g.fill(); g.stroke();
  return g.getImageData(0, 0, c.width, c.height);
}
const PIN_RATIO = 2;
/** The livecam pin: a white rounded tile with a navy camera, a red live dot and a pointer, like the app's glass tiles. */
function livecamPin() {
  const s = PIN_RATIO, w = 40 * s, h = 48 * s, c = document.createElement("canvas");
  c.width = w; c.height = h;
  const g = c.getContext("2d"), ink = "#14213a", tile = 34 * s, x = (w - tile) / 2, y = 4 * s, r = 11 * s;
  g.shadowColor = "rgba(20,33,58,0.35)"; g.shadowBlur = 6 * s; g.shadowOffsetY = 2 * s;
  g.fillStyle = "#ffffff";
  g.beginPath(); g.roundRect(x, y, tile, tile, r); g.fill();
  g.beginPath(); g.moveTo(w / 2 - 6 * s, y + tile - 1); g.lineTo(w / 2, h - 2 * s); g.lineTo(w / 2 + 6 * s, y + tile - 1); g.fill();
  g.shadowColor = "transparent";
  // camera body and lens
  g.fillStyle = ink;
  g.beginPath(); g.roundRect(x + 8 * s, y + 11 * s, 14 * s, 12 * s, 3 * s); g.fill();
  g.beginPath(); g.moveTo(x + 22 * s, y + 15 * s); g.lineTo(x + 27 * s, y + 12 * s); g.lineTo(x + 27 * s, y + 22 * s); g.lineTo(x + 22 * s, y + 19 * s); g.fill();
  g.fillStyle = "#ffffff"; g.beginPath(); g.arc(x + 15 * s, y + 17 * s, 3 * s, 0, Math.PI * 2); g.fill();
  // live dot
  g.fillStyle = "#e0343b"; g.strokeStyle = "#ffffff"; g.lineWidth = 2 * s;
  g.beginPath(); g.arc(x + tile - 3 * s, y + 3 * s, 5 * s, 0, Math.PI * 2); g.fill(); g.stroke();
  return g.getImageData(0, 0, w, h);
}

// ---------- cloud shadows ----------
let clouds, cloudProvider;
function areaWidthM(b) { return (b[2] - b[0]) * 111320 * Math.cos(((b[1] + b[3]) / 2) * Math.PI / 180); }
function addCloudLayer() {
  clouds = new CloudShadowLayer();
  const b = AREAS[state.area].bounds, pad = 0.08;
  map.addSource("clouds", { type: "canvas", canvas: clouds.canvas, animate: false,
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
  const fromApi = state.apiCams[state.area] || [];
  const cams = fromApi.length ? fromApi : state.cams.filter((c) => c.area === state.area);
  const show = () => map.getSource("livecams")?.setData({ type: "FeatureCollection",
    features: cams.map((c) => ({ type: "Feature", geometry: { type: "Point", coordinates: [c.lng, c.lat] },
      properties: { id: c.id, icon: `cam-${c.id}` } })) });
  show();
  // lay the symbols out again once the photos are there (the layer then uses them instead of the pin)
  Promise.all(cams.map(loadCamTile)).then((added) => { if (added.some(Boolean)) show(); });
}

/** The app's livecams near the resort (wetter.com matlocq `livecams/nearby`), Base64 JSON; replace the demo cams. */
function setLivecams(base64) {
  const bytes = Uint8Array.from(atob(base64), (ch) => ch.charCodeAt(0));
  const [w, south, e, north] = AREAS[state.area].bounds;
  const inArea = (c) => c.lng >= w && c.lng <= e && c.lat >= south && c.lat <= north;
  // only cams inside the ski area; without any the page keeps its own cams for the area
  const cams = JSON.parse(new TextDecoder().decode(bytes)).filter(inArea).map((c) => ({ ...c, area: state.area, demo: false }));
  state.apiCams[state.area] = cams;
  renderCams();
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
  const cam = map.getLayer("livecams") && map.queryRenderedFeatures(e.point, { layers: ["livecams"] })[0];
  if (cam) return openCam([...(state.apiCams[state.area] || []), ...state.cams].find((c) => c.id === cam.properties.id));
  const hits = map.queryRenderedFeatures(box, { layers: ["lifts", "pistes"] });
  const f = hits.find((h) => h.layer.id === "lifts") || hits[0];
  if (f) showFeature(f);
  else if (EMBEDDED) { select(null); notify("onDismiss", {}); }
  else if ($("sheet").classList.contains("open")) closeSheet();
});
map.on("mousemove", (e) => { const h = map.queryRenderedFeatures(e.point, { layers: ["lifts", "pistes", "livecams"] }); map.getCanvas().style.cursor = h.length ? "pointer" : ""; });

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
  state.flyToken++;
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

// ---------- look: winter grading and light/dark theme ----------
function applyLook() {
  const t = THEMES[state.theme], s = STYLES[state.style] || STYLES.winter, dark = state.theme === "dark";
  const show = (id, on) => map.setLayoutProperty(id, "visibility", on ? "visible" : "none");
  show("satellite", s.photo);
  if (s.photo) {
    map.setPaintProperty("satellite", "raster-saturation", s.saturation);
    map.setPaintProperty("satellite", "raster-brightness-min", s.brightnessMin);
    map.setPaintProperty("satellite", "raster-brightness-max", t.brightnessMax);
    map.setPaintProperty("satellite", "raster-contrast", s.contrast);
  }
  show("snow-cover", s.snow);
  show("paper", s.relief);
  show("relief-tint", s.relief);
  if (s.relief) {
    map.setPaintProperty("paper", "background-color", dark ? "#121b2b" : "#eef2f6");
    map.setPaintProperty("relief-tint", "color-relief-color", dark ? RELIEF_TINT.dark : RELIEF_TINT.light);
  }
  map.setPaintProperty("hillshade", "hillshade-exaggeration", s.shade);
  // relief has its own soft grey-blue shading; the photo styles take the theme's
  const shadow = s.relief && !dark ? s.shadow : t.shadow, highlight = s.relief && !dark ? s.highlight : t.highlight;
  map.setPaintProperty("hillshade", "hillshade-shadow-color", shadow);
  map.setPaintProperty("hillshade", "hillshade-accent-color", shadow);
  map.setPaintProperty("hillshade", "hillshade-highlight-color", highlight);
  map.setSky(t.sky);
  map.setPaintProperty("lifts", "line-color", t.ink);
  ["stations", "cabins"].forEach((id) => map.setPaintProperty(id, "circle-color", t.ink));
  ["lift-labels", "peaks", "peaks-minor"].forEach((id) => { map.setPaintProperty(id, "text-color", t.ink); map.setPaintProperty(id, "text-halo-color", t.halo); });
  document.documentElement.classList.toggle("dark", state.theme === "dark");
  if (state.sun) applySun();
}

// ---------- sun and shade (the Alpy 3D map tab): light from the sun's direction at the chosen hour ----------
// the key colours of the design (kit map3d: sun-300 glow on the sunny slopes, ice-900 faintly in the shade)
const SUN_LIGHT = { highlight: "rgba(245,210,91,0.5)", shadow: "rgba(22,58,80,0.6)" };
function applySun() {
  if (!map.getLayer("hillshade")) return;
  const sun = state.sun;
  map.setPaintProperty("hillshade", "hillshade-illumination-anchor", sun ? "map" : "viewport");
  map.setPaintProperty("hillshade", "hillshade-illumination-direction", sun ? ((sun.azimuth % 360) + 360) % 360 : 315);
  try { map.setPaintProperty("hillshade", "hillshade-illumination-altitude", sun ? Math.max(2, Math.min(80, sun.altitude)) : 45); } catch (e) { /* older style spec */ }
  if (!sun) return;
  map.setPaintProperty("hillshade", "hillshade-exaggeration", 1);
  map.setPaintProperty("hillshade", "hillshade-highlight-color", sun.altitude > 0 ? SUN_LIGHT.highlight : "rgba(0,0,0,0)");
  map.setPaintProperty("hillshade", "hillshade-shadow-color", SUN_LIGHT.shadow);
  map.setPaintProperty("hillshade", "hillshade-accent-color", SUN_LIGHT.shadow);
}

// ---------- ambient motion: drifting cloud shadows and moving lift cabins ----------
/*
 * One slow ticker instead of a render loop: the map only redraws when something moved (12 times a second), not 60
 * times a second for as long as it is open; nothing runs while the page is hidden or the user moves the map.
 */
const AMBIENT_MS = 83, CABIN_TIME_LAPSE = 6;
let cabinPaths = [], cabinsShown = false;
function prepareCabins(fc) {
  cabinPaths = fc.features
    .filter((f) => f.properties.kind === "lift" && CABIN_LIFTS.includes(f.properties.liftType) && f.geometry.type === "LineString")
    .map((f) => {
      const p = densify(f.geometry.coordinates);
      p.count = Math.max(2, Math.min(12, Math.round(p.total / 180)));
      p.speed = f.properties.liftType === "chair_lift" ? 2.5 : 5; // m/s
      return p;
    });
}
function updateCabins(now) {
  const source = map.getSource("cabins");
  if (!source) return;
  if (!state.cabins || map.getZoom() < 12) {
    if (cabinsShown) source.setData({ type: "FeatureCollection", features: [] });
    cabinsShown = false;
    return;
  }
  const view = map.getBounds(), features = [], t = (now / 1000) * CABIN_TIME_LAPSE;
  for (const p of cabinPaths) {
    if (!view.contains(p.coords[0]) && !view.contains(p.coords[p.coords.length - 1])) continue;
    const spacing = p.total / p.count, offset = (t * p.speed) % spacing;
    for (let i = 0; i < p.count; i++) features.push({ type: "Feature", geometry: { type: "Point", coordinates: pointAt(p, offset + i * spacing) }, properties: {} });
  }
  source.setData({ type: "FeatureCollection", features });
  cabinsShown = features.length > 0;
}
setInterval(() => {
  if (document.hidden || !map.loaded() || map.isMoving()) return;
  const now = performance.now();
  if (clouds?.visible && clouds.step(now)) { const src = map.getSource("clouds"); src.play(); src.pause(); }
  updateCabins(now);
}, AMBIENT_MS);

// ---------- snapshot for the home-screen map widget ----------
/*
 * Captures the current view without the moving extras (cloud shadows, lift cabins, livecam pins) and labels, scaled to at most
 * [maxWidth] pixels, and hands it to the app as a JPEG (Base64). Only works on a page opened with `?snapshot=1`.
 */
async function snapshot(maxWidth = 900) {
  // the widget writes its own text, so the map's labels go too
  const extras = ["clouds", "cabins", "livecams", "peaks", "peaks-minor", "lift-labels", "piste-labels"]
    .filter((id) => map.getLayer(id));
  const shown = extras.filter((id) => map.getLayoutProperty(id, "visibility") !== "none");
  shown.forEach((id) => map.setLayoutProperty(id, "visibility", "none"));
  const started = Date.now();
  while (!map.areTilesLoaded() && Date.now() - started < 8000) await new Promise((r) => setTimeout(r, 200));
  await new Promise((r) => { map.once("render", r); map.triggerRepaint(); });
  const source = map.getCanvas(), scale = Math.min(1, maxWidth / source.width);
  const out = document.createElement("canvas");
  out.width = Math.round(source.width * scale); out.height = Math.round(source.height * scale);
  out.getContext("2d").drawImage(source, 0, 0, out.width, out.height);
  const image = out.toDataURL("image/jpeg", 0.86).split(",")[1];
  shown.forEach((id) => map.setLayoutProperty(id, "visibility", "visible"));
  notify("onSnapshot", { image, area: state.area });
}

// ---------- area switching ----------
async function setArea(key, fly = true) {
  stopRide(); closeSheet();
  state.area = key; const a = AREAS[key];
  if (!state.data[key]) state.data[key] = await loadJson(`data/${key}.geojson`);
  const fc = state.data[key];
  map.getSource("area").setData(fc);
  map.getSource("stations").setData(stationsOf(fc));
  prepareCabins(fc);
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
  if (fly) {
    const token = ++state.flyToken;
    map.flyTo({ center: a.center, zoom: a.zoom, pitch: state.is3d ? a.pitch : 0, bearing: a.bearing, duration: 3500, essential: true });
    // a slow drone-like turn after arriving; any touch or other camera move ends it
    map.once("moveend", () => {
      if (token === state.flyToken && !state.ride) map.easeTo({ bearing: a.bearing + 14, duration: 16000, easing: (x) => x });
    });
  }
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
  const groups = { pistes: ["piste-glow", "piste-casing", "pistes", "piste-labels"], lifts: ["lift-casing", "lifts", "stations", "cabins", "lift-labels"], peaks: ["peaks", "peaks-minor"], clouds: ["clouds"] };
  switch (cb.dataset.layer) {
    case "livecams": map.setLayoutProperty("livecams", "visibility", vis); break;
    case "clouds": clouds.visible = on; $("cloudsBar").classList.toggle("hidden", !on); map.setLayoutProperty("clouds", "visibility", vis); break;
    case "winter": state.style = on ? "winter" : "natural"; applyLook(); break;
    default: groups[cb.dataset.layer].forEach((id) => map.setLayoutProperty(id, "visibility", vis));
  }
});
$("cloudsTime").oninput = (e) => applyCloudHour(+e.target.value);

// ---------- boot ----------
map.on("load", async () => {
  addAreaLayers();
  applyLook();
  const [cams, cloudSample] = await Promise.all([loadJson("data/livecams.json"), loadJson("data/clouds_sample.json")]);
  state.cams = cams;
  cloudProvider = new CloudShadowProvider(cloudSample);
  $("cloudsTime").max = Math.min(12, cloudSample.hours.length - 1);
  addCloudLayer();
  addLivecamLayer();
  const initial = PARAMS.get("area");
  await setArea(AREAS[initial] ? initial : state.area, !PARAMS.get("focus"));
  if (PARAMS.get("focus")) { const [lng, lat, zoom] = PARAMS.get("focus").split(",").map(Number); skiMap.focus(lng, lat, zoom || 13.2); }
  notify("onReady", { areas: Object.keys(AREAS) });
  // the ambient ticker redraws the map a few times a second, so poll tile loading instead of waiting for "idle"
  const started = Date.now();
  const waitTiles = setInterval(() => { if (map.areTilesLoaded() || Date.now() - started > 8000) { clearInterval(waitTiles); $("loading").classList.add("done"); } }, 300);
});
map.on("error", (e) => console.warn("map error", e.error?.message || e));

// ---------- API for the native host ----------
window.skiMap = {
  setArea: (key) => AREAS[key] ? setArea(key) : null,
  focus: (lng, lat, zoom = 13.2, pitch = 64, bearing = null) => { stopRide(); state.flyToken++; map.flyTo({ center: [lng, lat], zoom, pitch: state.is3d ? pitch : 0, bearing: bearing ?? map.getBearing(), duration: 2600, essential: true }); },
  set3d: (on) => { if (state.is3d !== !!on) $("btn3d").click(); },
  resetNorth: () => map.easeTo({ bearing: 0, duration: 600 }),
  setLivecams: (base64) => setLivecams(base64),
  snapshot: (maxWidth) => snapshot(maxWidth),
  // applied as soon as the style's layers exist (map.loaded() stays false while tiles load)
  setStyle: (name) => { if (STYLES[name]) { state.style = name; if (map.getLayer("satellite")) applyLook(); } },
  setTheme: (dark) => { state.theme = dark ? "dark" : "light"; if (map.getLayer("satellite")) applyLook(); },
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
  /** Sun and shade: the sun's azimuth and altitude in degrees; null turns it off (the style's own shading). */
  setSun: (azimuth, altitude) => {
    state.sun = azimuth == null ? null : { azimuth, altitude };
    if (!map.getLayer("satellite")) return;
    if (state.sun) applySun(); else { applySun(); applyLook(); }
  },
  /** Selects a lift by its name (the official lift list names lifts, the map data has ids). */
  showLiftNamed: (name) => {
    const n = String(name).toLowerCase();
    const f = state.data[state.area]?.features.find((x) => x.properties.kind === "lift" && (x.properties.name || "").toLowerCase() === n);
    if (f) window.skiMap.showFeature(f.properties.id);
  },
  lifts: () => JSON.stringify((state.data[state.area]?.features || []).filter((f) => f.properties.kind === "lift")
    .map((f) => ({ id: f.properties.id, name: f.properties.name || null, liftType: f.properties.liftType, liftTypeLabel: LIFT_TYPE[f.properties.liftType] || f.properties.liftType, length: f.properties.length }))),
};
