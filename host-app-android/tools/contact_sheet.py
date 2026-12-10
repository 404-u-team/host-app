#!/usr/bin/env python3
"""Собирает скриншоты Roborazzi (светлая и тёмная тема) в один лист для ревью.

Использование:
  python3 tools/contact_sheet.py                 обычный лист -> /workspace/host-app/review/stage1-sheet.png
  python3 tools/contact_sheet.py --fontscale     лист крупного шрифта 1.5 -> /workspace/host-app/review/stage1-fontscale-sheet.png
Третьим и четвёртым аргументом можно задать папку и выходной файл.
Нужен Pillow. Порядок экранов задан в ORDER, остальные файлы добавляются по алфавиту.
"""
import os
import sys

from PIL import Image, ImageDraw, ImageFont

ARGS = [a for a in sys.argv[1:] if a != "--fontscale"]
FONTSCALE = "--fontscale" in sys.argv
SRC = ARGS[0] if len(ARGS) > 0 else "app/src/test/screenshots"
OUT = ARGS[1] if len(ARGS) > 1 else (
    "/workspace/host-app/review/stage1-fontscale-sheet.png" if FONTSCALE else "/workspace/host-app/review/stage1-sheet.png"
)
PREFIX = "fs15-"

ORDER = [
    "splash-loading", "splash-error",
    "login-default", "login-filled", "login-field-error", "login-wrong-password", "login-loading",
    "login-no-network", "login-429", "login-email-not-verified", "login-session-expired",
    "register-default", "register-field-error", "register-email-taken", "register-loading", "register-server-error",
    "verify-default", "verify-filled", "verify-field-error", "verify-error", "verify-loading", "verify-resend-cooldown",
    "change-password-default", "change-password-error", "change-password-loading", "change-password-no-network",
    "main-placeholder", "logout-dialog",
]

FS_ORDER = [
    "fs15-splash-loading", "fs15-splash-error",
    "fs15-login-default", "fs15-login-field-error", "fs15-login-429",
    "fs15-register-default", "fs15-register-field-error",
    "fs15-verify-default", "fs15-verify-field-error",
    "fs15-change-password-default", "fs15-change-password-error",
    "fs15-main-placeholder", "fs15-logout-dialog",
    "fs15-h640-register-field-error", "fs15-h640-register-field-error-scrolled",
    "fs15-h640-splash-error", "fs15-h640-splash-error-scrolled",
    "fs15-h640-main-placeholder", "fs15-h640-main-placeholder-scrolled",
]

TILE_W = 240
GAP = 12
PAIR_GAP = 28
COLS = 4
PAD = 32
LABEL_H = 34
BG = (222, 224, 226)


def font(size):
    for path in ("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", "/usr/share/fonts/dejavu/DejaVuSans.ttf"):
        if os.path.exists(path):
            return ImageFont.truetype(path, size)
    return ImageFont.load_default()


def tile(name, theme):
    path = os.path.join(SRC, f"{name}-{theme}.png")
    img = Image.open(path).convert("RGB")
    h = round(img.height * TILE_W / img.width)
    return img.resize((TILE_W, h), Image.LANCZOS)


def main():
    names = {f[:-10] for f in os.listdir(SRC) if f.endswith("-light.png")}
    if FONTSCALE:
        names = {n for n in names if n.startswith(PREFIX)}
        order = FS_ORDER
    else:
        names = {n for n in names if not n.startswith(PREFIX)}
        order = ORDER
    ordered = [n for n in order if n in names] + sorted(names - set(order))
    pair_w = TILE_W * 2 + GAP
    tile_h = tile(ordered[0], "light").height
    cell_h = tile_h + LABEL_H + PAIR_GAP
    rows = -(-len(ordered) // COLS)
    width = PAD * 2 + COLS * pair_w + (COLS - 1) * PAIR_GAP
    height = PAD * 2 + rows * cell_h
    sheet = Image.new("RGB", (width, height), BG)
    draw = ImageDraw.Draw(sheet)
    label_font = font(18)
    for i, name in enumerate(ordered):
        x = PAD + (i % COLS) * (pair_w + PAIR_GAP)
        y = PAD + (i // COLS) * cell_h
        draw.text((x, y), name, fill=(30, 40, 45), font=label_font)
        sheet.paste(tile(name, "light"), (x, y + LABEL_H))
        sheet.paste(tile(name, "dark"), (x + TILE_W + GAP, y + LABEL_H))
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    sheet.save(OUT, optimize=True)
    print(f"{OUT}: {width}x{height}, экранов: {len(ordered)}")


main()
