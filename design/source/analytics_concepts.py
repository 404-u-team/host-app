"""Analytics tab — three layout directions inside the Pearl visual language.

Run:  python3 analytics_concepts.py            (from design/source)
Out:  design/concept/analytics-{a,b,c}.png + .figcraft
"""
import json, os

import common as C
from common import *
import concept_a as A
from concept_a import UI, MONO, LIGHT, DARK, card_frame, icon_btn, avatar, pearl, bg_wash, nav

HERE = os.path.dirname(os.path.abspath(__file__))
DESIGN = os.path.dirname(HERE)
CONTENT = json.load(open(os.path.join(DESIGN, "content.json"), encoding="utf-8"))
AN = CONTENT["analytics"]

# extra icons used only here
C.ICONS.update({
    "refresh": dict(p=[
        "M12 4 C16.42 4 20 7.58 20 12 C20 16.42 16.42 20 12 20 C7.58 20 4 16.42 4 12 C4 8.9 5.8 6.2 8.5 4.9",
        "M9.6 2.2 L8.6 5.2 L11.6 6.2",
    ]),
})

NBSP = "\u00a0"


def fmt_int(n):
    return f"{n:,}".replace(",", NBSP)


def pct(n, total):
    v = n * 100.0 / total if total else 0
    s = f"{v:.1f}"
    if s.endswith(".0"):
        s = s[:-2]
    return s.replace(".", ",") + NBSP + "%"


def metric(key):
    for m in AN["metrics"]:
        if m["key"] == key:
            return m
    raise KeyError(key)


def flat_card(parent, name, x, y, w, h, T, r=14):
    return frame(parent, name, x, y, w, h, fills=[T["surf"]], cornerRadius=r,
                 strokes=[T["line"]], strokeWeight=1, strokeAlign="inside")


def brand_row(p, T, y=50):
    pearl(p, 20, y + 4, 30)
    txt(p, "Host App", 58, 0, 15, T["ink"], UI, "SemiBold", cy=y + 19)
    avatar(p, 330, y, 40, T)


def refresh_btn(parent, T, x=334, y=104, s=40):
    b = frame(parent, "refresh", x, y, s, s, fills=[T["surf"]], cornerRadius=s / 2,
              strokes=[T["line"]], strokeWeight=1, strokeAlign="inside")
    icon(b, "refresh", (s - 22) / 2, (s - 22) / 2, 22, T["ink"], 1.7)


def refresh_pill(parent, T, x, y, w=108, h=34):
    b = frame(parent, "refresh pill", x, y, w, h, fills=[T["surf"]], cornerRadius=h / 2,
              strokes=[T["line"]], strokeWeight=1, strokeAlign="inside")
    icon(b, "refresh", 13, (h - 16) / 2, 16, T["primary"], 1.9)
    txt(b, AN["refresh"], 35, 0, 12.5, T["ink"], UI, "SemiBold", cy=h / 2)


def section_label(parent, s, x, y, T, extra=None):
    txt(parent, s.upper(), x, y, 11, T["muted"], MONO, "Medium", ls=0.6)
    if extra:
        txt(parent, extra, 0, y, 11, T["muted"], MONO, "Regular", width=370, align="right", ls=0.2)


def share_bar(parent, x, y, w, frac, fg, track, h=3):
    rect(parent, "track", x, y, w, h, fills=[track], cornerRadius=h / 2)
    if frac > 0:
        rect(parent, "fill", x, y, max(h, w * frac), h, fills=[fg], cornerRadius=h / 2)


# ---------------------------------------------------------------- A · Сводка

def a_hero(p, T, value=None):
    hero = frame(p, "hero total", 16, 186, 358, 128, fills=[T["primary"]], cornerRadius=18,
                 effects=[SHADOW("#1E6B7355" if T["name"] == "light" else "#00000066", 6, 18)], clip=True)
    ellipse(hero, "halo1", 286, -60, 190, 190, fills=[T["onprimary"]], opacity=0.09)
    ellipse(hero, "halo2", 216, 58, 150, 150, fills=[T["onprimary"]], opacity=0.07)
    txt(hero, "ВСЕГО", 18, 18, 11.5, T["onprimary"], MONO, "Medium", ls=1)
    txt(hero, AN["metrics"][0]["value"] if value is None else value, 16, 34, 54, T["onprimary"], MONO, "Medium", ls=-2)
    txt(hero, "заявок за всё время · с архивом", 18, 98, 12.5, T["onprimary"], UI, "Regular")


def a_tiles(p, T, cpu=None):
    w = (358 - 8) / 2
    for i, m in enumerate(AN["metrics"][1:5]):
        x = 16 + (i % 2) * (w + 8)
        y = 326 + (i // 2) * 84
        t = frame(p, f"metric {m['label']}", x, y, w, 76, fills=[T["surf"]], cornerRadius=16,
                  strokes=[T["line"]], strokeWeight=1, strokeAlign="inside",
                  effects=[SHADOW(T["shadow"], 3, 10)])
        col = {"accent": T["violet"], "danger": T["coral"], "primary": T["primary"]}.get(m["tone"], T["ink"])
        txt(t, m["label"], 14, 12, 11.5, T["muted"], UI, "Medium")
        value = m["value"]
        if m.get("unit") and cpu is not None:
            value = cpu
        if m.get("tone") == "danger":
            icon(t, "bolt", 14, 30, 15, col, 1.9)
            txt(t, value, 33, 26, 28, col, MONO, "Medium", ls=-1)
        else:
            txt(t, value, 14, 26, 28, T["muted"] if value == "—" else col, MONO, "Medium", ls=-2 if m.get("unit") else -1)
        txt(t, "нет данных" if value == "—" else (f"{m['unit']} · {m['hint']}" if m.get("unit") else m["hint"]), 14, 60, 11, T["muted"], UI, "Regular")


def a_row(card, x, y, w, r, total, T, fg):
    txt(card, r["label"], x, y + 9, 13.5, T["ink"], UI, "Medium", width=w - 58)
    txt(card, fmt_int(r["count"]), x + w - 48, y + 9, 13, T["ink"], MONO, "Medium", width=48, align="right")
    share_bar(card, x, y + 30, w, r["count"] / total if total else 0, fg, T["seg"], 3)


def screen_a_top(p, T, cpu=None):
    bg_wash(p, T)
    status_bar(p, T["ink"], UI)
    brand_row(p, T)
    txt(p, AN["title"], 20, 104, 32, T["ink"], UI, "SemiBold", ls=-0.8)
    txt(p, AN["subtitle"], 20, 148, 13.5, T["muted"], UI, "Regular")
    refresh_btn(p, T)
    a_hero(p, T)
    a_tiles(p, T, cpu=cpu)
    st = AN["byStatus"]
    section_label(p, st["title"], 20, 502, T, extra=f"{st['total']}{NBSP}заявок")
    card = card_frame(p, st["title"], 16, 524, 358, 216, T, r=18)
    for i, r in enumerate(st["rows"]):
        a_row(card, 16, 8 + i * 40, 326, r, st["total"], T, T["st"][r["key"]][0])
    nav(p, "analytics", T)
    return p


def screen_a_scroll(p, T):
    status_bar(p, T["ink"], UI)
    txt(p, AN["title"], 20, 48, 22, T["ink"], UI, "SemiBold", ls=-0.5)
    refresh_pill(p, T, 266, 42)
    txt(p, AN["updatedAt"], 20, 80, 12, T["muted"], UI, "Regular")
    y = 108
    os_ = AN["byReference"]
    os_cols = [T["primary"], T["violet"], T["st"]["APPROVED"][0], T["st"]["COMPLETED"][0], T["muted"]]
    section_label(p, os_["title"], 20, y, T, extra=f"{os_['total']}{NBSP}заявок")
    card = card_frame(p, os_["title"], 16, y + 22, 358, len(os_["rows"]) * 40 + 16, T, r=18)
    for i, r in enumerate(os_["rows"]):
        a_row(card, 16, 8 + i * 40, 326, r, os_["total"], T, os_cols[i])
    y += 22 + len(os_["rows"]) * 40 + 16 + 22
    pr = AN["byPriority"]
    section_label(p, pr["title"], 20, y, T, extra=f"{pr['total']}{NBSP}заявок")
    card = card_frame(p, pr["title"], 16, y + 22, 358, len(pr["rows"]) * 40 + 16, T, r=18)
    for i, r in enumerate(pr["rows"]):
        a_row(card, 16, 8 + i * 40, 326, r, pr["total"], T, T["coral"] if r["key"] == "HIGH" else T["primary"])
    y += 22 + len(pr["rows"]) * 40 + 16 + 22
    note = frame(p, "note", 16, y, 358, 92, fills=[T["ptint"]], cornerRadius=16)
    icon(note, "pulse", 14, 14, 18, T["primary"], 1.8)
    txt(note, "Как считаем", 40, 14, 13, T["ink"], UI, "SemiBold")
    txt(note, "Средний CPU — сумма CPU по всем заявкам, делённая на их число. "
             "Разбивки включают архивные заявки и в сумме дают «Всего».",
        14, 38, 12.5, T["muted"], UI, "Regular", width=330, lh=18)
    txt(p, "Сводка загружается при открытии раздела и обновляется только по кнопке.",
        20, y + 108, 11.5, T["muted"], UI, "Regular", width=350, lh=17)
    nav(p, "analytics", T)
    return p


# ---------------------------------------------------------------- B · Пульт

def b_header(p, T):
    status_bar(p, T["ink"], UI)
    txt(p, AN["title"], 16, 96, 26, T["ink"], UI, "SemiBold", ls=-0.6)
    refresh_pill(p, T, 258, 92, 116)
    txt(p, f"{AN['subtitle']} · {AN['metrics'][0]['value']}", 16, 136, 12.5, T["muted"], UI, "Regular")
    txt(p, "10:42", 0, 136, 11.5, T["muted"], MONO, "Regular", width=374, align="right")


def b_metric_cell(card, x, y, w, m, T):
    col = {"accent": T["violet"], "danger": T["coral"], "primary": T["primary"]}.get(m["tone"], T["ink"])
    txt(card, m["label"], x + 12, y + 8, 11, T["muted"], UI, "Medium")
    txt(card, m["value"], x + 12, y + 20, 23, col, MONO, "Medium", ls=-1)
    txt(card, m["hint"], x + 12, y + 47, 10.5, T["muted"], UI, "Regular")


def b_metrics(p, T):
    card = flat_card(p, "metrics", 16, 168, 358, 196, T, r=18)
    w = 358 / 2
    ms = AN["metrics"]
    for cx, cy, m in [(0, 0, ms[0]), (1, 0, ms[1]), (0, 1, ms[2]), (1, 1, ms[3])]:
        b_metric_cell(card, cx * w, cy * 62, w, m, T)
    rect(card, "vdiv", w, 0, 1, 124, fills=[T["line"]])
    rect(card, "hdiv", 0, 62, 358, 1, fills=[T["line"]])
    rect(card, "hdiv2", 0, 124, 358, 1, fills=[T["line"]])
    m = ms[4]
    txt(card, m["label"], 12, 136, 11, T["muted"], UI, "Medium")
    txt(card, m["value"], 12, 150, 28, T["primary"], MONO, "Medium", ls=-2)
    txt(card, m["unit"], 66, 162, 11.5, T["muted"], UI, "Regular")
    txt(card, "среднее число CPU на заявку", 0, 137, 11, T["muted"], UI, "Regular", width=334, align="right")


def b_breakdown(p, T, title, rows, y, total, colors, x=16, w=358):
    section_label(p, title, x + 4, y, T, extra=f"{total}{NBSP}заявок")
    card = flat_card(p, title, x, y + 20, w, len(rows) * 32 + 12, T, r=14)
    for i, r in enumerate(rows):
        yy = 6 + i * 32
        if i:
            rect(card, "div", 12, yy, w - 24, 1, fills=[T["line"]])
        col = colors(r, i)
        txt(card, r["label"], 12, yy + 9, 12.5, T["ink"], UI, "Medium", width=w - 116)
        txt(card, pct(r["count"], total), w - 96, yy + 10, 10.5, T["muted"], MONO, "Regular", width=44, align="right")
        txt(card, fmt_int(r["count"]), w - 46, yy + 9, 12.5, T["ink"], MONO, "Medium", width=34, align="right")
        share_bar(card, 12, yy + 26, w - 24, r["count"] / total if total else 0, col, T["seg"], 2)
    return y + 20 + len(rows) * 32 + 12


def screen_b_top(p, T):
    bg_wash(p, T)
    b_header(p, T)
    b_metrics(p, T)
    st = AN["byStatus"]
    b_breakdown(p, T, st["title"], st["rows"], 386, st["total"], lambda r, i: T["st"][r["key"]][0])
    pr = AN["byPriority"]
    y = b_breakdown(p, T, pr["title"], pr["rows"], 586, pr["total"],
                    lambda r, i: T["coral"] if r["key"] == "HIGH" else T["primary"])
    txt(p, "В разбивках учтены архивные заявки.", 20, y + 10, 11.5, T["muted"], UI, "Regular")
    nav(p, "analytics", T)
    return p


def screen_b_scroll(p, T):
    status_bar(p, T["ink"], UI)
    txt(p, AN["title"], 16, 50, 20, T["ink"], UI, "SemiBold", ls=-0.4)
    refresh_pill(p, T, 270, 46, 104, 32)
    txt(p, AN["updatedAt"], 16, 80, 11.5, T["muted"], UI, "Regular")
    os_ = AN["byReference"]
    cols = [T["primary"], T["violet"], T["st"]["APPROVED"][0], T["st"]["COMPLETED"][0], T["muted"]]
    y = b_breakdown(p, T, os_["title"], os_["rows"], 108, os_["total"], lambda r, i: cols[i])
    note = flat_card(p, "note", 16, y + 18, 358, 84, T, r=14)
    icon(note, "pulse", 12, 14, 18, T["primary"], 1.8)
    txt(note, "Средний CPU", 36, 14, 12.5, T["ink"], UI, "SemiBold")
    txt(note, "6,4 CPU на заявку", 0, 14, 12.5, T["primary"], MONO, "Medium", width=332, align="right")
    txt(note, "Сумма CPU по всем заявкам, делённая на их число.", 12, 44, 11.5, T["muted"], UI, "Regular", width=330)
    txt(note, "Разбивки включают архивные заявки.", 12, 62, 11.5, T["muted"], UI, "Regular", width=330)
    txt(p, "Без автоопроса: сводка обновляется только по кнопке «Обновить».",
        20, y + 18 + 84 + 14, 11.5, T["muted"], UI, "Regular", width=350, lh=17)
    nav(p, "analytics", T)
    return p


# ---------------------------------------------------------------- C · Отчёт

def c_header(p, T):
    status_bar(p, T["ink"], UI)
    brand_row(p, T, 46)
    txt(p, AN["title"], 20, 100, 30, T["ink"], UI, "SemiBold", ls=-0.8)
    refresh_btn(p, T, 334, 92, 40)
    txt(p, AN["subtitle"], 20, 142, 13, T["muted"], UI, "Regular")


def c_lead(p, T):
    met = AN["metrics"]
    txt(p, met[0]["value"], 18, 168, 68, T["ink"], MONO, "Medium", ls=-3)
    txt(p, "заявок", 24, 240, 13, T["muted"], UI, "Regular")
    x = 176
    items = [(met[1], T["violet"]), (met[2], T["ink"]), (met[3], T["coral"])]
    for i, (m, col) in enumerate(items):
        yy = 176 + i * 26
        txt(p, m["label"], x, yy, 12, T["muted"], UI, "Regular")
        txt(p, m["value"], x + 90, yy - 1, 13, col, MONO, "Medium", width=104, align="right")
        if i:
            rect(p, "div", x, yy - 5, 194, 1, fills=[T["line"]])
    rect(p, "div", 20, 268, 350, 1, fills=[T["line"]])
    m = met[4]
    txt(p, m["label"], 20, 282, 13, T["muted"], UI, "Regular")
    txt(p, m["value"], 200, 274, 24, T["primary"], MONO, "Medium", width=170, align="right", ls=-2)
    txt(p, m["unit"], 0, 306, 11, T["muted"], UI, "Regular", width=370, align="right")
    txt(p, "сумма CPU / число заявок", 20, 306, 11, T["muted"], UI, "Regular")


def c_status(p, T, y):
    st = AN["byStatus"]
    section_label(p, st["title"], 20, y, T, extra=f"{st['total']}{NBSP}заявок")
    bx, bw, bh = 20, 350, 14
    yb = y + 26
    rect(p, "stack track", bx, yb, bw, bh, fills=[T["seg"]], cornerRadius=7)
    x = bx
    for i, r in enumerate(st["rows"]):
        w = bw * r["count"] / st["total"]
        if i == len(st["rows"]) - 1:
            w = bx + bw - x
        gap = 2 if i else 0
        rect(p, "seg " + r["key"], x + gap, yb, max(0, w - gap), bh, fills=[T["st"][r["key"]][0]])
        x += w
    yl = yb + 24
    half = 175
    for i, r in enumerate(st["rows"]):
        cx = 20 + (i % 2) * half
        cy = yl + (i // 2) * 44
        ellipse(p, "dot", cx, cy + 5, 8, 8, fills=[T["st"][r["key"]][0]])
        txt(p, r["label"], cx + 16, cy, 13, T["ink"], UI, "Medium")
        txt(p, fmt_int(r["count"]), cx + half - 72, cy - 1, 13, T["ink"], MONO, "Medium", width=48, align="right")
        txt(p, pct(r["count"], st["total"]), cx + half - 72, cy + 17, 10.5, T["muted"], MONO, "Regular", width=48, align="right")
    return yl + 3 * 44


def c_os(p, T, y):
    os_ = AN["byReference"]
    section_label(p, os_["title"], 20, y, T, extra=f"{os_['total']}{NBSP}заявок")
    cols = [T["primary"], T["violet"], T["st"]["APPROVED"][0], T["st"]["COMPLETED"][0], T["muted"]]
    for i, r in enumerate(os_["rows"]):
        yy = y + 24 + i * 38
        if i:
            rect(p, "div", 20, yy, 350, 1, fills=[T["line"]])
        ellipse(p, "dot", 22, yy + 15, 8, 8, fills=[cols[i]])
        txt(p, r["label"], 40, yy + 8, 13.5, T["ink"], UI, "Medium", width=210)
        txt(p, pct(r["count"], os_["total"]), 268, yy + 10, 10.5, T["muted"], MONO, "Regular", width=48, align="right")
        txt(p, fmt_int(r["count"]), 322, yy + 8, 14, T["ink"], MONO, "Medium", width=48, align="right")
    return y + 24 + len(os_["rows"]) * 38


def screen_c_top(p, T):
    bg_wash(p, T)
    c_header(p, T)
    c_lead(p, T)
    y = c_status(p, T, 336)
    c_os(p, T, y + 12)
    nav(p, "analytics", T)
    return p


def screen_c_scroll(p, T):
    status_bar(p, T["ink"], UI)
    txt(p, AN["title"], 20, 48, 20, T["ink"], UI, "SemiBold", ls=-0.4)
    refresh_pill(p, T, 270, 44, 104, 32)
    txt(p, AN["updatedAt"], 20, 78, 11.5, T["muted"], UI, "Regular")
    y = c_status(p, T, 112)
    y = c_os(p, T, y + 10)
    pr = AN["byPriority"]
    section_label(p, pr["title"], 20, y + 18, T, extra=f"{pr['total']}{NBSP}заявок")
    for i, r in enumerate(pr["rows"]):
        cx = 20 + i * 176
        col = T["coral"] if r["key"] == "HIGH" else T["primary"]
        txt(p, r["label"], cx, y + 42, 12.5, T["muted"], UI, "Medium")
        txt(p, fmt_int(r["count"]), cx, y + 58, 40, col, MONO, "Medium", ls=-1.5)
        txt(p, pct(r["count"], pr["total"]), cx, y + 102, 11, T["muted"], MONO, "Regular")
        if i:
            rect(p, "vdiv", cx - 12, y + 42, 1, 74, fills=[T["line"]])
    y += 130
    txt(p, "Средний CPU по всем заявкам — 6,4 CPU. В разбивках учтены архивные заявки.",
        20, y, 11.5, T["muted"], UI, "Regular", width=350, lh=17)
    nav(p, "analytics", T)
    return p


# ---------------------------------------------------------------- states

def screen_permission(p, T):
    bg_wash(p, T)
    status_bar(p, T["ink"], UI)
    brand_row(p, T)
    ell = 120
    circle = frame(p, "lock halo", 195 - ell / 2, 268, ell, ell, fills=[T["errc"]], cornerRadius=ell / 2)
    icon(circle, "lock", 36, 36, 48, T["coral"], 1.8)
    txt(p, AN["permission"]["title"], 0, 420, 22, T["ink"], UI, "SemiBold", width=342, align="center", cx=195)
    txt(p, AN["permission"]["body"], 0, 458, 13.5, T["muted"], UI, "Regular", width=300, align="center", cx=195, lh=20)
    b = frame(p, "cta", 95, 552, 200, 50, fills=[T["primary"]], cornerRadius=25,
              effects=[SHADOW("#1E6B7344", 4, 10)])
    txt(b, AN["permission"]["action"], 0, 0, 15, T["onprimary"], UI, "SemiBold", cx=100, cy=25)
    nav(p, "analytics", T)
    return p


# ---------------------------------------------------------------- boards

def board(direction, screens, title, pitch, subtitle, out_png, out_fig):
    X = init(DESIGN)
    pg = X.c("page.list")[0]["id"]
    X.c("page.rename", {"id": pg, "name": title})
    X.c("page.setBackground", {"id": pg, "color": "#DCD7CF"})
    W, H, GAP, PAD, TOP = 390, 844, 56, 72, 208
    CW = PAD * 2 + len(screens) * W + (len(screens) - 1) * GAP
    CH = TOP + H + PAD
    b = frame(None, f"{direction} board", 0, 0, CW, CH, fills=["#E9E5DD"])
    txt(b, f"{direction} · {title}", PAD, 44, 38, "#14313A", UI, "SemiBold", ls=-1)
    txt(b, pitch, PAD, 96, 16, "#4E6268", UI, "Regular", width=CW - 2 * PAD, lh=22)
    txt(b, subtitle, PAD, 132, 13, "#5B686D", UI, "Regular", width=CW - 2 * PAD)
    for i, (label, scr, thm) in enumerate(screens):
        xx = PAD + i * (W + GAP)
        txt(b, label, xx, TOP - 36, 14, "#14313A", UI, "SemiBold")
        p = phone(b, label, xx, TOP, thm["bg"])
        scr(p, thm)
    X.c("file.save", {"path": out_fig, "overwrite": True})
    export(b, out_png, 2)
    X.close()


def build_all(out_dir):
    os.makedirs(out_dir, exist_ok=True)

    board("A", [
        ("1 · Светлая тема · сводка", screen_a_top, LIGHT),
        ("2 · Светлая тема · прокрутка", screen_a_scroll, LIGHT),
        ("3 · Тёмная тема", screen_a_top, DARK),
        ("4 · Нет прав (403)", screen_permission, LIGHT),
    ], "Сводка",
        "Продолжение дашборда Pearl: бирюзовый герой «Всего», четыре плитки и разбивки с полосами. "
        "Спокойно и знакомо, но данных на экран меньше.",
        "Onest + JetBrains Mono · карточки 16–18 · мягкая тень · бирюза / коралл",
        os.path.join(out_dir, "analytics-a-svodka.png"),
        os.path.join(out_dir, "analytics-a-svodka.figcraft"))

    board("B", [
        ("1 · Светлая тема · пульт", screen_b_top, LIGHT),
        ("2 · Светлая тема · прокрутка", screen_b_scroll, LIGHT),
        ("3 · Тёмная тема", screen_b_top, DARK),
        ("4 · Нет прав (403)", screen_permission, LIGHT),
    ], "Пульт",
        "Плотный админский режим: метрики в одной сетке без декора, разбивки — компактные таблицы с долей и полосой. "
        "Максимум данных на экран для ежедневной работы; новичку плотнее и суше, чем «Сводка».",
        "Onest + JetBrains Mono · сетка 2 колонки · радиус 14 · без теней у таблиц",
        os.path.join(out_dir, "analytics-b-pult.png"),
        os.path.join(out_dir, "analytics-b-pult.figcraft"))

    board("C", [
        ("1 · Светлая тема · отчёт", screen_c_top, LIGHT),
        ("2 · Светлая тема · прокрутка", screen_c_scroll, LIGHT),
        ("3 · Тёмная тема", screen_c_top, DARK),
        ("4 · Нет прав (403)", screen_permission, LIGHT),
    ], "Отчёт",
        "Редакторская подача: крупное «68», одна составная полоса статусов и ранжированные списки без карточек. "
        "Читается как отчёт и хорошо смотрится на скриншоте; точные числа приходится искать чуть дольше.",
        "Onest + JetBrains Mono · без карточек, hairline-разделители · составная полоса · воздух",
        os.path.join(out_dir, "analytics-c-otchet.png"),
        os.path.join(out_dir, "analytics-c-otchet.figcraft"))


if __name__ == "__main__":
    build_all(os.path.join(DESIGN, "concept"))
