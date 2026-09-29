# Snowthority 3D ski-area map – prototype

Clickable web prototype to evaluate a 3D ski-area map before building it natively.

**Features:** 3D terrain with satellite imagery, pistes coloured by difficulty, lifts with stations and
labels, peaks with elevation, tap a piste or lift for length / vertical drop, "ride along" 3D camera
flight along any lift or piste, lift list, animated cloud shadows with a 12-hour timeline, livecam
markers that open the current livecam image instantly, 2D/3D and winter-look toggles.

Areas: Portes du Soleil (requested example) and Zermatt / Saas-Fee (where the livecam fixture has real cams).

## Run

```bash
python3 prototypes/ski-3d-map/serve.py prototypes/ski-3d-map 8765
```

Open <http://localhost:8765/> (use the browser's mobile emulation), or `?area=zermatt`.

## Data

| Layer | Source in the prototype | Source in the product |
|---|---|---|
| Terrain | AWS Terrain Tiles (terrarium) | same, or MapTiler / Mapbox terrain |
| Imagery | Esri World Imagery (demo use only) | licensed imagery or vector outdoor style |
| Pistes, lifts, peaks | OpenStreetMap via Overpass, `scripts/build_data.py` | OSM extract per ski area, refreshed nightly |
| Lift status | – | matlocq `/ski-areas/{id}/lifts`, matched by name |
| Livecams | wetter.com fixture (Zermatt/Saas-Fee real; Portes du Soleil demo positions) | matlocq `/livecams/nearby/{lat}/{lng}/` |
| Cloud shadows | procedural, driven by hourly ncast cloud cover and wind from the fixture | wetter.com cloud-shadow API (plug into `CloudShadowProvider`) |

OSM data © OpenStreetMap contributors (ODbL).
