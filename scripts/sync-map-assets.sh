#!/bin/sh
# Copies the 3D map (prototypes/ski-3d-map) into the Android assets of :feature:ski.
# The prototype is the single source of truth; run this after changing it.
set -e
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SRC="$ROOT/prototypes/ski-3d-map/"
DEST="$ROOT/feature/ski/src/main/assets/map/"
mkdir -p "$DEST"
rsync -a --delete --exclude scripts --exclude README.md --exclude serve.py --exclude '.osm_*' "$SRC" "$DEST"
echo "map assets synced to $DEST ($(du -sh "$DEST" | cut -f1))"
