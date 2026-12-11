from palette import *
def L(h):
    h = h.lstrip('#'); r, g, b = [int(h[i:i+2], 16) / 255 for i in (0, 2, 4)]
    f = lambda c: c / 12.92 if c <= 0.03928 else ((c + 0.055) / 1.055) ** 2.4
    return 0.2126 * f(r) + 0.7152 * f(g) + 0.0722 * f(b)
def cr(a, b):
    la, lb = sorted([L(a), L(b)], reverse=True); return (la + 0.05) / (lb + 0.05)

def pairs(mode):
    m = M3[mode]; e = EXT[mode]; x = EXT1[mode]
    R = lambda k: m[k]
    out = []  # (fg_name, fg_ref, bg_name, bg_ref, kind) kind: text|large|ui
    for k in list(m):
        if k.startswith("on") and k[2].isupper():
            base = k[2].lower() + k[3:]
            if base in m: out.append((k, m[k], base, m[base], "text"))
    for t in ["onSurface", "onSurfaceVariant"]:
        for bg in ["surfaceContainerLowest", "surfaceContainerLow", "surfaceContainer", "surfaceContainerHigh", "surfaceContainerHighest", "surfaceBright", "surfaceDim"]:
            out.append((t, m[t], bg, m[bg], "text"))
        out.append((t, m[t], "card", x["card"], "text"))
        out.append((t, m[t], "segmentTrack", x["segmentTrack"], "text"))
        out.append((t, m[t], "haloStart", x["haloStart"], "text"))
    out.append(("onSurface", m["onSurface"], "segmentSelected", x["segmentSelected"], "text"))
    out.append(("primary", m["primary"], "card", x["card"], "text"))
    out.append(("primary", m["primary"], "navIndicator", x["navIndicator"], "text"))
    out.append(("primary", m["primary"], "primaryContainer", m["primaryContainer"], "text"))
    out.append(("onSurfaceVariant", m["onSurfaceVariant"], "primaryContainer", m["primaryContainer"], "text"))
    out.append(("error", m["error"], "errorContainer", m["errorContainer"], "text"))
    out.append(("primary", m["primary"], "background", m["background"], "text"))
    out.append(("error", m["error"], "card", x["card"], "text"))
    out.append(("error", m["error"], "background", m["background"], "text"))
    out.append(("tertiary", m["tertiary"], "card", x["card"], "text"))
    out.append(("accentNumber", x["accentNumber"], "card", x["card"], "large"))
    out.append(("onPrimary", m["onPrimary"], "primaryPressed", x["primaryPressed"], "text"))
    out.append(("outline", m["outline"], "card", x["card"], "ui"))
    out.append(("outline", m["outline"], "background", m["background"], "ui"))
    out.append(("primary(FAB)", m["primary"], "navBar", x["navBar"], "ui"))
    out.append(("inversePrimary", m["inversePrimary"], "inverseSurface", m["inverseSurface"], "text"))
    for k, (fg, bg) in e.items():
        out.append((k, fg, k + "Container", bg, "text"))
        out.append((k, fg, "card", x["card"], "text"))
    return out

def report():
    rows = []; fails = []
    for mode in ["light", "dark"]:
        for fn, fr, bn, br, kind in pairs(mode):
            need = 4.5 if kind == "text" else 3.0
            v = cr(P(fr), P(br)); ok = v >= need
            rows.append((mode, fn, fr, bn, br, kind, v, need, ok))
            if not ok: fails.append(rows[-1])
    return rows, fails

if __name__ == "__main__":
    rows, fails = report()
    print(len(rows), "pairs,", len(fails), "fail")
    for r in fails: print(r[0], r[1], r[2], P(r[2]), "on", r[3], r[4], P(r[4]), f"{r[6]:.2f} < {r[7]}")
