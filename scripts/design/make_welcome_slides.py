#!/usr/bin/env python3
"""Builds slides 2-4 of the welcome carousel (ski_planner_welcome_*.webp) from the version 3 moodboard.

The moodboard has only one full-height photo (the skier, ski_planner_bg_onboarding). For the other slides this takes
the photo strips at the top of three screens (morning sun, snowy forest, sunset chairlift), removes the baked-in
buttons, scales them to 1080 x 1500 and adds a little softness and grain so the upscaling reads as atmosphere.
Replace the outputs with the design team's original photos (same file names) when they are available.

Usage: scripts/fonts/.venv/bin/python scripts/design/make_welcome_slides.py ~/Downloads/MoodBoard.pdf
"""
import io, os, sys
import cv2, numpy as np, pymupdf
from PIL import Image, ImageFilter

Image.MAX_IMAGE_PIXELS = None
ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
OUT = os.path.join(ROOT, "feature/ski/src/main/res/drawable-nodpi")
S, W, H = 4.0, 1080, 1500
pdf = pymupdf.open(os.path.expanduser(sys.argv[1] if len(sys.argv) > 1 else "~/Downloads/MoodBoard.pdf"))
board = Image.open(io.BytesIO(pdf.extract_image(pdf[2].get_images(full=True)[0][0])["image"])).convert("RGB")

# name: (x0 pt, x1 pt, strip height as fraction of the phone (stops above the eyebrow text), UI boxes, centre on the sun)
SLIDES = {
    "morning": (2356.0, 2647.0, 0.165, [(0.0, 0.09, 0.155, 0.56), (0.565, 0.12, 0.955, 0.52)], True),
    "evening": (2040.9, 2330.0, 0.165, [(0.0, 0.09, 0.145, 0.56), (0.575, 0.12, 0.99, 0.52)], False),
    "insights": (2672.4, 2963.3, 0.15, [(0.0, 0.08, 0.15, 0.56), (0.575, 0.11, 0.945, 0.5)], False),
}
rng = np.random.default_rng(7)
for name, (x0, x1, frac, boxes, sun) in SLIDES.items():
    img = np.array(board.crop((round((x0 + 5) * S), round(78 * S), round((x1 - 5) * S), round((73 + 632 * frac) * S))))
    h, w = img.shape[:2]
    mask = np.zeros((h, w), np.uint8)
    r = round(34 * S)
    corners = np.full((h, w), 255, np.uint8)
    cv2.rectangle(corners, (r, 0), (w - r, h), 0, -1); cv2.rectangle(corners, (0, r), (w, h), 0, -1)
    cv2.circle(corners, (r, r), r, 0, -1); cv2.circle(corners, (w - r, r), r, 0, -1)
    mask |= corners
    for bx0, by0, bx1, by1 in boxes:
        cv2.rectangle(mask, (int(bx0 * w), int(by0 * h)), (int(bx1 * w), int(by1 * h)), 255, -1)
    img = cv2.inpaint(img, cv2.dilate(mask, np.ones((9, 9), np.uint8)), 25, cv2.INPAINT_TELEA)
    soft = cv2.GaussianBlur(mask.astype(np.float32) / 255, (0, 0), 20)[..., None]
    img = (img * (1 - soft) + cv2.GaussianBlur(img, (0, 0), 18) * soft).astype(np.uint8)
    im = Image.fromarray(img)
    scale = H / im.height
    im = im.resize((round(im.width * scale), H), Image.LANCZOS)
    if sun:  # keep the brightest spot of the sky in the left third
        gray = cv2.GaussianBlur(cv2.cvtColor(img, cv2.COLOR_RGB2GRAY), (0, 0), 15)
        x = int(np.argmax(gray[: h // 2].mean(axis=0)) * scale) - int(W * 0.35)
    else:
        x = (im.width - W) // 2
    x = min(max(x, 0), im.width - W)
    im = im.crop((x, 0, x + W, H)).filter(ImageFilter.GaussianBlur(1.6))
    a = np.array(im).astype(np.float32) + rng.normal(0, 4.5, (H, W))[..., None]
    Image.fromarray(np.clip(a, 0, 255).astype(np.uint8)).save(os.path.join(OUT, f"ski_planner_welcome_{name}.webp"), quality=82, method=6)
    print("wrote", f"ski_planner_welcome_{name}.webp")
