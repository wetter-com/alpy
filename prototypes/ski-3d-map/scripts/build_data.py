#!/usr/bin/env python3
"""Builds the prototype's data files.

- OSM Overpass dumps (pistes, lifts, peaks) -> data/<area>.geojson
- wetter.com fixtures (livecams, ncast hourly clouds/wind) -> data/livecams.json, data/clouds_sample.json

Usage: python3 scripts/build_data.py   (run from prototypes/ski-3d-map)
OSM data (c) OpenStreetMap contributors, ODbL.
"""
import json, math, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
REPO = os.path.abspath(os.path.join(ROOT, "..", ".."))
FIX = os.path.join(REPO, "core/network/src/test/resources/fixtures")
OUT = os.path.join(ROOT, "data")
os.makedirs(OUT, exist_ok=True)

LIFT_TYPES = {"cable_car", "gondola", "mixed_lift", "chair_lift", "drag_lift", "t-bar", "j-bar", "platter", "rope_tow", "magic_carpet", "funicular"}


def hav(a, b):
    r = 6371000.0
    la1, lo1, la2, lo2 = map(math.radians, (a[1], a[0], b[1], b[0]))
    d = math.sin((la2 - la1) / 2) ** 2 + math.cos(la1) * math.cos(la2) * math.sin((lo2 - lo1) / 2) ** 2
    return 2 * r * math.asin(math.sqrt(d))


def convert(src, dst):
    elements = json.load(open(src))["elements"]
    feats = []
    for e in elements:
        t = e.get("tags", {})
        if e["type"] == "node":
            ele = t.get("ele", "").replace(",", ".").split(" ")[0]
            try:
                ele = round(float(ele))
            except ValueError:
                continue
            feats.append({"type": "Feature", "geometry": {"type": "Point", "coordinates": [round(e["lon"], 6), round(e["lat"], 6)]},
                          "properties": {"kind": "peak", "name": t.get("name"), "ele": ele}})
            continue
        coords = [[round(p["lon"], 6), round(p["lat"], 6)] for p in e.get("geometry", [])]
        if len(coords) < 2:
            continue
        length = round(sum(hav(coords[i], coords[i + 1]) for i in range(len(coords) - 1)))
        if "piste:type" in t:
            if t.get("area") == "yes":
                continue
            props = {"kind": "piste", "id": e["id"], "name": t.get("piste:name") or t.get("name") or t.get("piste:ref") or t.get("ref"),
                     "difficulty": t.get("piste:difficulty") or "unknown", "grooming": t.get("piste:grooming"), "length": length}
        else:
            lift = t.get("aerialway") or ("funicular" if t.get("railway") == "funicular" else None)
            if lift not in LIFT_TYPES:
                continue
            props = {"kind": "lift", "id": e["id"], "name": t.get("name") or t.get("ref"), "liftType": lift, "length": length,
                     "capacity": t.get("aerialway:capacity"), "occupancy": t.get("aerialway:occupancy"), "duration": t.get("aerialway:duration")}
        feats.append({"type": "Feature", "geometry": {"type": "LineString", "coordinates": coords}, "properties": {k: v for k, v in props.items() if v is not None}})
    json.dump({"type": "FeatureCollection", "features": feats}, open(dst, "w"), separators=(",", ":"))
    kinds = {}
    for f in feats:
        kinds[f["properties"]["kind"]] = kinds.get(f["properties"]["kind"], 0) + 1
    print(f"{os.path.basename(dst)}: {kinds}, {os.path.getsize(dst)//1024} KB")


convert(os.path.join(HERE, ".osm_portes-du-soleil.json"), os.path.join(OUT, "portes-du-soleil.geojson"))
convert(os.path.join(HERE, ".osm_zermatt.json"), os.path.join(OUT, "zermatt.geojson"))
convert(os.path.join(HERE, ".osm_zillertal.json"), os.path.join(OUT, "zillertal.geojson"))

# ---- livecams: real positions (Zermatt/Saas-Fee) from the API fixture ----
cams = []
for c in json.load(open(os.path.join(FIX, "livecams_nearby.json"))):
    pattern = (c.get("thumbnails") or {}).get("pattern")
    stream = next((m["url"] for m in c.get("media") or [] if m.get("mimeType", "").startswith("video")), None)
    cams.append({"id": c["id"], "title": c["title"], "lat": c["coordinates"]["latitude"], "lng": c["coordinates"]["longitude"],
                 "elevation": c["coordinates"].get("elevation"), "thumbnail": pattern, "stream": stream, "area": "zermatt", "demo": False})

# ---- Portes du Soleil: demo positions at real lift stations, images borrowed from the fixture cams ----
pds_spots = [
    ("Avoriaz - Village", 46.1913, 6.7738, 1800),
    ("Les Gets - Les Chavannes", 46.1478, 6.6547, 1490),
    ("Châtel - Super-Châtel", 46.2577, 6.7686, 1650),
    ("Champéry - Croix de Culet", 46.1802, 6.8352, 1963),
    ("Morgins - Portes du Soleil", 46.2351, 6.8601, 1350),
    ("Morzine - Le Pleney", 46.1682, 6.6969, 1500),
]
# only these fixture cams currently return real images (the Zermatt ones serve a "no image" placeholder)
WORKING_IMAGES = ["5bea0829ce012", "5bea0829dfdac", "62628177e70b7013206ca723", "62612ff6274d9d31f8116543"]
image_sources = [c for c in cams if c["id"] in WORKING_IMAGES]
for i, (title, lat, lng, ele) in enumerate(pds_spots):
    src = image_sources[i % len(image_sources)]
    cams.append({"id": f"demo-{i}", "title": title, "lat": lat, "lng": lng, "elevation": ele, "thumbnail": src["thumbnail"],
                 "stream": src["stream"], "area": "portes-du-soleil", "demo": True, "imageFrom": src["title"]})
# ---- Zillertal: demo positions near lift stations, images borrowed from the fixture cams ----
zil_spots = [
    ("Hochzillertal - Kristallhütte", 47.2600, 11.8300, 2147),
    ("Spieljoch - Bergstation", 47.3330, 11.8170, 1865),
    ("Hintertuxer Gletscher - Gefrorene Wand", 47.0757, 11.6665, 3250),
    ("Zillertal Arena - Übergangsjoch", 47.2421, 11.9974, 2000),
    ("Mayrhofen - Penken", 47.1711, 11.8180, 2000),
]
for i, (title, lat, lng, ele) in enumerate(zil_spots):
    src = image_sources[(i + 1) % len(image_sources)]
    cams.append({"id": f"demo-zil-{i}", "title": title, "lat": lat, "lng": lng, "elevation": ele, "thumbnail": src["thumbnail"],
                 "stream": src["stream"], "area": "zillertal", "demo": True, "imageFrom": src["title"]})
json.dump(cams, open(os.path.join(OUT, "livecams.json"), "w"), indent=1, ensure_ascii=False)
print(f"livecams.json: {len(cams)} cams")

# ---- cloud sample: hourly cloud cover and wind from the ncast fixture ----
ncast = json.load(open(os.path.join(FIX, "weather_ncast_nearby.json")))
hours = []
for day in ncast["forecast"]["dailyForecasts"]:
    for h in day.get("hourly", []):
        cl, w = h.get("clouds") or {}, h.get("wind") or {}
        hours.append({"from": h["from"], "eights": cl.get("eights"), "low": cl.get("low"), "middle": cl.get("middle"), "high": cl.get("high"),
                      "windDeg": w.get("degree"), "windSpeed": w.get("speed"), "windUnit": w.get("unit"),
                      "text": (h.get("weatherAggregated") or {}).get("text")})
json.dump({"source": "wetter.com ncast fixture (sample location)", "hours": hours[:36]}, open(os.path.join(OUT, "clouds_sample.json"), "w"), indent=1, ensure_ascii=False)
print(f"clouds_sample.json: {min(36, len(hours))} hours, first: {hours[0] if hours else None}")
