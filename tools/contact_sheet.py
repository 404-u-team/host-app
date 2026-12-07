#!/usr/bin/env python3
"""Собирает скриншоты Roborazzi (светлая и тёмная тема) в один лист для ревью.

Использование: python3 tools/contact_sheet.py [папка со скриншотами] [выходной PNG]
По умолчанию: app/src/test/screenshots -> /workspace/host-app/review/stage1-sheet.png
Нужен Pillow. Порядок экранов задан в ORDER, остальные файлы добавляются по алфавиту.
"""
import os
import sys

from PIL import Image, ImageDraw, ImageFont

SRC = sys.argv[1] if len(sys.argv) > 1 else "app/src/test/screenshots"
OUT = sys.argv[2] if len(sys.argv) > 2 else "/workspace/host-app/review/stage1-sheet.png"

ORDER = [
    "splash-loading", "splash-error",
    "login-default", "login-filled", "login-field-error", "login-wrong-password", "login-loading",
    "login-no-network", "login-429", "login-email-not-verified", "login-session-expired",
    "register-default", "register-field-error", "register-email-taken", "register-loading", "register-server-error",
    "verify-default", "verify-filled", "verify-field-error", "verify-error", "verify-loading", "verify-resend-cooldown",
    "change-password-default", "change-password-error", "change-password-loading", "change-password-no-network",
    "main-placeholder", "logout-dialog",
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
    ordered = [n for n in ORDER if n in names] + sorted(names - set(ORDER))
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
