#!/usr/bin/env python3
"""Extracts the "Real Imaginations" (version 3) background photos from the UX moodboard.

The moodboard PDF is one flattened 12000 x 3461 image. For every screen we crop the photo band at
the top of the phone frame, inpaint the UI that is baked into it (back buttons, pills, search bar,
logo) and save it as WebP into :feature:ski's drawables.

Usage: scripts/fonts/.venv/bin/python scripts/design/extract_backgrounds.py ~/Downloads/MoodBoard.pdf
(needs pymupdf, pillow, opencv-python-headless in that venv)
"""
import io, os, sys
import cv2, numpy as np, pymupdf
from PIL import Image

Image.MAX_IMAGE_PIXELS = None
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
OUT = os.path.join(ROOT, "feature/ski/src/main/res/drawable-nodpi")
S = 4.0  # image pixels per PDF point

pdf = pymupdf.open(os.path.expanduser(sys.argv[1] if len(sys.argv) > 1 else "~/Downloads/MoodBoard.pdf"))
page = pdf[2]  # version 3
xref = page.get_images(full=True)[0][0]
board = Image.open(io.BytesIO(pdf.extract_image(xref)["image"])).convert("RGB")

PHONE_TOP, PHONE_H = 73, 632  # points
# name: (x0 pt, x1 pt, band height as fraction of phone height, UI boxes to remove as fractions of the band (x0, y0, x1, y1))
SCREENS = {
    "onboarding": (1089.9, 1381.3, 0.62, [(0.03, 0.03, 0.31, 0.13)]),
    "resorts": (1406.4, 1697.7, 0.155, [(0.02, 0.08, 0.97, 0.52)]),
    "detail": (1723.2, 2015.0, 0.165, [(0.015, 0.09, 0.155, 0.56), (0.455, 0.09, 0.595, 0.56), (0.585, 0.12, 0.955, 0.52)]),
    "evening": (2040.9, 2330.0, 0.165, [(0.0, 0.09, 0.145, 0.56), (0.575, 0.12, 0.99, 0.52)]),
    "morning": (2356.0, 2647.0, 0.165, [(0.0, 0.09, 0.155, 0.56), (0.565, 0.12, 0.955, 0.52)]),
    "insights": (2672.4, 2963.3, 0.15, [(0.0, 0.08, 0.15, 0.56), (0.575, 0.11, 0.945, 0.5)]),
}

for name, (x0, x1, frac, boxes) in SCREENS.items():
    inset = 5  # points: drop the phone frame's border
    box = (round((x0 + inset) * S), round((PHONE_TOP + inset) * S), round((x1 - inset) * S), round((PHONE_TOP + PHONE_H * frac) * S))
    img = np.array(board.crop(box))
    h, w = img.shape[:2]
    mask = np.zeros((h, w), np.uint8)
    # the phone frame's rounded top corners show the page background: fill them as well
    r = round(34 * S)
    corners = np.full((h, w), 255, np.uint8)
    cv2.rectangle(corners, (r, 0), (w - r, h), 0, -1)
    cv2.rectangle(corners, (0, r), (w, h), 0, -1)
    cv2.circle(corners, (r, r), r, 0, -1)
    cv2.circle(corners, (w - r, r), r, 0, -1)
    mask |= corners
    for bx0, by0, bx1, by1 in boxes:
        cv2.rectangle(mask, (int(bx0 * w), int(by0 * h)), (int(bx1 * w), int(by1 * h)), 255, -1)
    if mask.any():
        img = cv2.inpaint(img, cv2.dilate(mask, np.ones((9, 9), np.uint8)), 25, cv2.INPAINT_TELEA)
        # soften the inpainted areas so they blend with the fog
        blurred = cv2.GaussianBlur(img, (0, 0), 18)
        soft = cv2.GaussianBlur(mask.astype(np.float32) / 255, (0, 0), 20)[..., None]
        img = (img * (1 - soft) + blurred * soft).astype(np.uint8)
    out = Image.fromarray(img)
    if out.width > 1080:
        out = out.resize((1080, round(out.height * 1080 / out.width)), Image.LANCZOS)
    path = os.path.join(OUT, f"ski_ski_planner_bg_{name}.webp")
    out.save(path, "WEBP", quality=86, method=6)
    print(f"{name}: {out.size} -> {os.path.relpath(path, ROOT)} ({os.path.getsize(path) // 1024} KB)")
