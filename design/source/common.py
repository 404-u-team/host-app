from fclib import FC, nid, scale_path
import fclib

class Ctx:
    def __init__(self, root):
        self.fc = FC(root); self.root = root
    def c(self, command, params=None): return self.fc.cmd(command, params or {})
    def close(self): self.fc.close()

X: Ctx = None   # set by builders

def init(root):
    global X
    X = Ctx(root); return X

def frame(parent, name, x, y, w, h, **pr):
    p = {"x": x, "y": y, "width": w, "height": h, "name": name, "props": pr, "select": False}
    if parent is not None: p["parent"] = parent
    return nid(X.c("frame.create", p))

def rect(parent, name, x, y, w, h, **pr):
    return nid(X.c("shape.rectangle", {"x": x, "y": y, "width": w, "height": h, "name": name, "parent": parent, "props": pr, "select": False}))

def ellipse(parent, name, x, y, w, h, **pr):
    return nid(X.c("shape.ellipse", {"x": x, "y": y, "width": w, "height": h, "name": name, "parent": parent, "props": pr, "select": False}))

def vec(parent, name, path, x=0, y=0, **pr):
    return nid(X.c("vector.create", {"path": path, "name": name, "parent": parent, "props": pr, "select": False, "x": x, "y": y}))

def setp(i, **pr):
    return X.c("node.set", {"ids": [i] if not isinstance(i, list) else i, **pr})

def dims(i):
    r = X.c("node.get", {"id": i, "fields": ["width", "height"]})
    return r["width"], r["height"]

def txt(parent, s, x, y, size, color, family, weight="Regular", width=None, align="left", lh=None, ls=None, cy=None, cx=None, name=None, **pr):
    """Create text. cy/cx: center the text on that coordinate. Returns (id, w, h)."""
    props = {"fontFamily": family, "fontStyle": weight, "fontSize": size, "fills": [color], "textAlign": align, **pr}
    if lh: props["lineHeight"] = lh
    if ls is not None: props["letterSpacing"] = ls
    p = {"text": s, "x": x, "y": y, "parent": parent, "props": props, "select": False}
    if name: p["name"] = name
    if width is not None: p["width"] = width
    i = nid(X.c("text.create", p))
    w, h = dims(i)
    nx, ny = x, y
    if cy is not None: ny = cy - h / 2
    if cx is not None: nx = cx - w / 2
    if (nx, ny) != (x, y): setp(i, x=nx, y=ny)
    return i, w, h

# ---- icons ----
ICONS = {
    "requests": dict(p=["M6 3 H14 L19 8 V21 H6 Z", "M14 3 V8 H19", "M9.5 13 H15.5", "M9.5 17 H13.5"]),
    "servers": dict(p=["M4 4 H20 V10 H4 Z", "M4 14 H20 V20 H4 Z", "M7.5 7 H8", "M7.5 17 H8"]),
    "analytics": dict(p=["M5 20 V11", "M12 20 V4", "M19 20 V8"]),
    "profile": dict(c=[(12, 8, 3.8)], p=["M5 20.5 C5 16 8.5 14.2 12 14.2 C15.5 14.2 19 16 19 20.5"]),
    "search": dict(c=[(11, 11, 6.5)], p=["M16 16 L20.5 20.5"]),
    "plus": dict(p=["M12 5 V19", "M5 12 H19"]),
    "filter": dict(p=["M4 7 H20", "M7 12 H17", "M10 17 H14"]),
    "chev-r": dict(p=["M9 5 L16 12 L9 19"]),
    "chev-l": dict(p=["M15 5 L8 12 L15 19"]),
    "chev-d": dict(p=["M5 9 L12 16 L19 9"]),
    "bell": dict(p=["M12 3.4 C8.6 3.4 6.4 6.2 6.4 9.6 V13.6 L4 16.6 H20 L17.6 13.6 V9.6 C17.6 6.2 15.4 3.4 12 3.4 Z", "M10 18.6 C10 19.8 10.9 20.6 12 20.6 C13.1 20.6 14 19.8 14 18.6"]),
    "more": dict(p=["M5 12 H5.1", "M12 12 H12.1", "M19 12 H19.1"], thick=True),
    "close": dict(p=["M6 6 L18 18", "M18 6 L6 18"]),
    "copy": dict(p=["M9 9 H19 V19 H9 Z", "M5 15 V5 H15"]),
    "check": dict(p=["M5 12.5 L10 17.5 L19 7"]),
    "bolt": dict(p=["M13 3 L5 13.5 H11.5 L10.5 21 L19 10 H12.5 Z"]),
    "archive": dict(p=["M4 5 H20 V9 H4 Z", "M5.5 9 V19 H18.5 V9", "M10 13 H14"]),
    "clock": dict(c=[(12, 12, 8.5)], p=["M12 7.5 V12 L15 14"]),
    "pulse": dict(p=["M3 12 H7 L9.5 6 L14.5 18 L17 12 H21"]),
    "download": dict(p=["M12 4 V15", "M7 10.5 L12 15.5 L17 10.5", "M5 20 H19"]),
    "edit": dict(p=["M5 19 L5.8 15.2 L16 5 L19 8 L8.8 18.2 Z", "M14 7 L17 10"]),
    "trash": dict(p=["M5 7 H19", "M9 7 V4 H15 V7", "M7 7 L8 20 H16 L17 7"]),
    "cpu": dict(p=["M7 7 H17 V17 H7 Z", "M10 4 V7", "M14 4 V7", "M10 17 V20", "M14 17 V20", "M4 10 H7", "M4 14 H7", "M17 10 H20", "M17 14 H20"]),
    "tag": dict(p=["M4 4 H12 L20 12 L12 20 L4 12 Z", "M8 8 H8.1"]),
    "pin": dict(p=["M9 4 H15 L14 10 L17 13 H7 L10 10 Z", "M12 13 V20"]),
    "lock": dict(p=["M6 11 H18 V20 H6 Z", "M8.5 11 V8 C8.5 5.5 10 4 12 4 C14 4 15.5 5.5 15.5 8 V11"]),
    "back": dict(p=["M15 5 L8 12 L15 19"]),
    "sparkle": dict(p=["M12 3 L13.8 9.8 L21 12 L13.8 14.2 L12 21 L10.2 14.2 L3 12 L10.2 9.8 Z"]),
    "minus": dict(p=["M5 12 H19"]),
}

def icon(parent, name, x, y, size, color, sw=1.7):
    spec = ICONS[name]; k = size / 24.0
    box = frame(parent, f"ico-{name}", x, y, size, size, fills=[])
    st = dict(fills=[], strokes=[color], strokeWeight=(sw * 1.5 if spec.get("thick") else sw), strokeCap="round", strokeJoin="round")
    for d in spec.get("p", []):
        vec(box, "p", scale_path(d, k), **st)
    for (cx, cy, r) in spec.get("c", []):
        ellipse(box, "c", (cx - r) * k, (cy - r) * k, 2 * r * k, 2 * r * k, **st)
    return box

SHADOW = lambda color, y=6, r=16, s=0: {"type": "dropShadow", "color": color, "offset": [0, y], "radius": r, "spread": s}

def status_bar(parent, color, family, w=390):
    txt(parent, "9:41", 28, 14, 15, color, family, "SemiBold")
    # signal
    x0 = w - 28 - 22 - 8 - 18 - 8 - 26 + 4
    for i, h in enumerate([4, 6, 8, 10]):
        rect(parent, "sig", x0 + i * 4.5, 28 - h, 3, h, fills=[color], cornerRadius=1)
    # wifi
    wx = x0 + 24
    for r, wgt in [(7, 1.7), (4.2, 1.7)]:
        vec(parent, "wifi", f"M{wx+8-r:.2f} {26-r*0.62:.2f} Q{wx+8:.2f} {26-r*1.55:.2f} {wx+8+r:.2f} {26-r*0.62:.2f}", fills=[], strokes=[color], strokeWeight=wgt, strokeCap="round")
    ellipse(parent, "wifi-dot", wx + 8 - 1.6, 24.4, 3.2, 3.2, fills=[color])
    # battery
    bx = w - 28 - 25
    rect(parent, "bat", bx, 17, 22, 11, fills=[], strokes=[color], strokeWeight=1, cornerRadius=3.2, opacity=0.9)
    rect(parent, "bat-lvl", bx + 2, 19, 15, 7, fills=[color], cornerRadius=1.8)
    rect(parent, "bat-nub", bx + 23, 20.5, 1.6, 4, fills=[color], cornerRadius=0.8)

def phone(root, name, x, y, bg, w=390, h=844, radius=38, stroke=None):
    pr = dict(fills=[bg] if not isinstance(bg, dict) else [bg], cornerRadius=radius, clip=True,
              effects=[SHADOW("#0000003a", 18, 40)])
    if stroke: pr.update(strokes=[stroke], strokeWeight=1, strokeAlign="inside")
    return frame(root, name, x, y, w, h, **pr)

def chip(parent, s, x, y, h, fg, bg, family, size=12, weight="Medium", padx=10, dot=None, stroke=None, radius=None, icon_name=None):
    pr = dict(fills=[bg] if bg else [], cornerRadius=h / 2 if radius is None else radius, clip=False)
    if stroke: pr.update(strokes=[stroke], strokeWeight=1, strokeAlign="inside")
    f = frame(parent, f"chip {s}", x, y, 40, h, **pr)
    cx = padx
    if dot:
        ellipse(f, "dot", cx, h / 2 - 3, 6, 6, fills=[dot]); cx += 6 + 6
    if icon_name:
        icon(f, icon_name, cx, h / 2 - 7, 14, fg, 1.8); cx += 14 + 5
    _, tw, th = txt(f, s, cx, 0, size, fg, family, weight, cy=h / 2)
    w = cx + tw + padx
    setp(f, width=w)
    chip.last = f
    return w

def export(fid, path, scale=2):
    return X.c("file.export", {"ids": [fid], "format": "png", "scale": scale, "path": path, "contentsOnly": True})
