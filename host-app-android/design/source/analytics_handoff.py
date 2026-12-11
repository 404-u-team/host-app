"""Analytics handoff sheets: components with states + screen states.

Run: python3 analytics_handoff.py      (from design/source)
Out: design/analytics-components.png / .figcraft
     design/analytics-states.png / .figcraft
"""
import os

from common import *
import concept_a as A
from concept_a import UI, MONO, LIGHT, DARK, avatar, pearl
import analytics_concepts as AC

HERE = os.path.dirname(os.path.abspath(__file__))
DESIGN = os.path.dirname(HERE)
AN = AC.AN


# ---------------------------------------------------------------- small helpers

def cap(parent, s, x, y, T):
    txt(parent, s, x, y, 11.5, T["muted"], UI, "Regular")


def bone(parent, x, y, w, h, T, r=6):
    rect(parent, "bone", x, y, w, h, fills=[T["skel"]], cornerRadius=r)


def spinner(parent, x, y, s, color, sw=2.2):
    r = s / 2 - 1.2
    c = r * 0.5523
    cx, cy = x + s / 2, y + s / 2
    vec(parent, "spin", f"M{cx:.2f} {cy - r:.2f} C{cx + c:.2f} {cy - r:.2f} {cx + r:.2f} {cy - c:.2f} {cx + r:.2f} {cy:.2f}",
        fills=[], strokes=[color], strokeWeight=sw, strokeCap="round")


def icon_refresh(parent, x, y, T, state):
    if state == "focused":
        ellipse(parent, "focus ring", x - 4, y - 4, 48, 48, fills=[], strokes=[T["primary"]], strokeWeight=2)
    bg = {"default": T["surf"], "pressed": T["ptint"], "focused": T["surf"],
          "disabled": T["seg"], "loading": T["surf"]}[state]
    b = frame(parent, f"refresh {state}", x, y, 40, 40, fills=[bg], cornerRadius=20,
              strokes=[T["line"]], strokeWeight=1, strokeAlign="inside")
    if state == "loading":
        spinner(b, 10, 10, 20, T["primary"])
    elif state == "disabled":
        icon(b, "refresh", 9, 9, 22, T["muted"], 1.7)
        rect(parent, "dim", x, y, 40, 40, fills=[T["bg"]], cornerRadius=20, opacity=0.55)
    else:
        icon(b, "refresh", 9, 9, 22, T["ink"], 1.7)


def icon_cap(parent, s, x, y, T, extra=None):
    txt(parent, s, x, y, 11, T["muted"], MONO, "Regular", ls=0.2)
    if extra:
        txt(parent, extra, x, y, 11, T["muted"], MONO, "Regular", width=536 - x, align="right", ls=0.2)


def tile(parent, x, y, w, T, label, value, hint, tone="ink", urgent=False, empty=False, skel=False, h=76):
    t = frame(parent, f"tile {label}", x, y, w, h, fills=[T["surf"]], cornerRadius=16,
              strokes=[T["line"]], strokeWeight=1, strokeAlign="inside",
              effects=[SHADOW(T["shadow"], 3, 10)])
    if skel:
        bone(t, 14, 14, 62, 10, T); bone(t, 14, 32, 46, 24, T, 6); bone(t, 14, 62, 54, 8, T)
        return
    col = T["ink"] if tone == "ink" else T[tone]
    txt(t, label, 14, 12, 11.5, T["muted"], UI, "Medium")
    vx = 14
    if urgent:
        icon(t, "bolt", 14, 30, 15, col, 1.9); vx = 33
    txt(t, value, vx, 26, 28, T["muted"] if empty else col, MONO, "Medium", ls=-2 if not urgent else -1)
    txt(t, hint, 14, 60, 11, T["muted"], UI, "Regular")


def b_row(card, x, y, w, T, label, count, total, fg, skel=False):
    if skel:
        bone(card, x, y + 10, w * 0.38, 10, T)
        bone(card, x + w - 40, y + 10, 40, 10, T)
        bone(card, x, y + 30, w, 3, T, 2)
        return
    txt(card, label, x, y + 9, 13.5, T["ink"], UI, "Medium", width=w - 58)
    txt(card, AC.fmt_int(count), x + w - 48, y + 9, 13, T["ink"], MONO, "Medium", width=48, align="right")
    AC.share_bar(card, x, y + 30, w, count / total if total else 0, fg, T["seg"], 3)


def snackbar(parent, x, y, w, T, text, action, h=56):
    bar = frame(parent, "snackbar", x, y, w, h, fills=[T["inv"]], cornerRadius=10,
                effects=[SHADOW("#00000044", 6, 16)])
    txt(bar, text, 16, 10, 13, T["oninv"], UI, "Regular", width=w - 110, lh=18)
    txt(bar, action, w - 16 - 74, 0, 13, T["invprim"], UI, "SemiBold", width=74, align="right", cy=h / 2)


# ---------------------------------------------------------------- component panel

def comp_panel(board, x, y, T, title):
    H = 1600
    p = frame(board, f"panel {title}", x, y, 560, H, fills=[T["bg"]], cornerRadius=24,
              strokes=[T["line"]], strokeWeight=1, strokeAlign="inside")
    txt(p, title, 24, 20, 20, T["ink"], UI, "SemiBold")
    txt(p, "Все размеры в dp, значения — из tokens.json", 24, 48, 11.5, T["muted"], UI, "Regular")

    # refresh icon
    y0 = 88
    cap(p, "RefreshButton · иконка 40 dp", 24, y0, T)
    states = [("default", "default"), ("pressed", "pressed"), ("focus", "focused"), ("loading", "loading"), ("disabled", "disabled")]
    for i, (lab, st) in enumerate(states):
        xx = 24 + i * 64
        icon_refresh(p, xx, y0 + 24, T, st)
        txt(p, lab, xx - 4, y0 + 72, 10.5, T["muted"], UI, "Regular")

    # refresh pill
    y0 = 196
    cap(p, "RefreshButton · капсула 34 dp", 24, y0, T)
    for i, st in enumerate(("default", "pressed", "loading")):
        xx = 24 + i * 140
        b = frame(p, f"pill {st}", xx, y0 + 22, 128, 34,
                  fills=[T["surf"] if st != "pressed" else T["ptint"]], cornerRadius=17,
                  strokes=[T["line"]], strokeWeight=1, strokeAlign="inside")
        if st == "loading":
            spinner(b, 13, 8, 18, T["primary"], 2)
            txt(b, AN["refreshing"], 35, 0, 12.5, T["ink"], UI, "SemiBold", cy=17)
        else:
            icon(b, "refresh", 13, 9, 16, T["primary"], 1.9)
            txt(b, AN["refresh"], 35, 0, 12.5, T["ink"], UI, "SemiBold", cy=17)

    # metric tiles
    y0 = 290
    cap(p, "MetricTile · 76 dp", 24, y0, T)
    tw = (512 - 12) / 2
    tile(p, 24, y0 + 22, tw, T, "Активные", "14", "не в архиве", "violet")
    tile(p, 24 + tw + 12, y0 + 22, tw, T, "Срочные", "7", "включая архивные", "coral", urgent=True)
    tile(p, 24, y0 + 106, tw, T, "Средний CPU", "6,4", "CPU · на заявку", "primary")
    tile(p, 24 + tw + 12, y0 + 106, tw, T, "Средний CPU", "—", "нет данных", "primary", empty=True)
    cap(p, "loading", 24, y0 + 190, T)
    tile(p, 24, y0 + 208, tw, T, "", "", "", skel=True)
    tile(p, 24 + tw + 12, y0 + 208, tw, T, "Средний CPU", "", "", "primary", skel=True)

    # breakdown rows
    y0 = 600
    cap(p, "BreakdownRow · 40 dp + доля полосой", 24, y0, T)
    card = frame(p, "rows", 24, y0 + 22, 512, 4 * 40 + 16, fills=[T["surf"]], cornerRadius=16,
                 strokes=[T["line"]], strokeWeight=1, strokeAlign="inside")
    b_row(card, 16, 8, 480, T, "Выполнена", 41, 68, T["st"]["COMPLETED"][0])
    b_row(card, 16, 48, 480, T, "Отменена", 0, 68, T["st"]["CANCELLED"][0])
    b_row(card, 16, 88, 480, T, "Windows Server 2022 Datacenter", 5, 68, T["primary"])
    b_row(card, 16, 128, 480, T, "", 0, 68, T["primary"], skel=True)
    cap(p, "0 → число 0 и пустая полоса, без «—»: количество известно всегда", 24, y0 + 190, T)

    # section + note
    y0 = 850
    cap(p, "SectionLabel + NoteCard", 24, y0, T)
    icon_cap(p, "ПО СТАТУСУ", 24, y0 + 24, T, "68 заявок")
    note = frame(p, "note", 24, y0 + 46, 512, 84, fills=[T["ptint"]], cornerRadius=16)
    icon(note, "pulse", 14, 15, 18, T["primary"], 1.8)
    txt(note, "Как считаем", 40, 15, 13, T["ink"], UI, "SemiBold")
    txt(note, "Средний CPU — сумма CPU по всем заявкам, делённая на их число.",
        14, 40, 12, T["muted"], UI, "Regular", width=480)

    # snackbar
    y0 = 1000
    cap(p, "Snackbar · ошибка обновления при наличии данных", 24, y0, T)
    snackbar(p, 24, y0 + 22, 512, T, "Не удалось обновить · данные на 10:38", "Повторить")

    # permission
    y0 = 1104
    cap(p, "PermissionState · компактный вариант", 24, y0, T)
    box = frame(p, "permission", 24, y0 + 22, 512, 360, fills=[T["surf"]], cornerRadius=18,
                strokes=[T["line"]], strokeWeight=1, strokeAlign="inside")
    ellipse(box, "halo", 256 - 44, 32, 88, 88, fills=[T["errc"]])
    icon(box, "lock", 256 - 20, 32 + 24, 40, T["coral"], 1.8)
    txt(box, AN["permission"]["title"], 56, 138, 18, T["ink"], UI, "SemiBold", width=400, align="center")
    txt(box, "Сводка по всем заявкам доступна администратору.", 66, 168, 12.5, T["muted"], UI, "Regular", width=380, align="center", lh=18)
    txt(box, "Свои заявки смотрите во вкладке «Заявки».", 66, 204, 12.5, T["muted"], UI, "Regular", width=380, align="center", lh=18)
    b = frame(box, "cta", 256 - 80, 240, 160, 44, fills=[T["primary"]], cornerRadius=22)
    txt(b, AN["permission"]["action"], 0, 0, 14, T["onprimary"], UI, "SemiBold", cx=80, cy=22)

    txt(p, "Нажатие: state layer 8% onSurface. Focus: обводка 2 dp primary + 2 dp отступ. "
           "Disabled: контент onSurface 38%.", 24, H - 56, 11.5, T["muted"], UI, "Regular", width=512, lh=17)
    return p


def build_components():
    X = init(DESIGN)
    pg = X.c("page.list")[0]["id"]
    X.c("page.rename", {"id": pg, "name": "Аналитика — компоненты"})
    X.c("page.setBackground", {"id": pg, "color": "#D6D1C8"})
    b = frame(None, "Analytics components board", 0, 0, 1280, 1820, fills=["#E4DFD6"])
    txt(b, "Аналитика · компоненты и состояния", 60, 40, 40, LIGHT["ink"], UI, "SemiBold", ls=-1)
    txt(b, "Направление A «Сводка» · Pearl, значения из tokens.json · светлая и тёмная темы",
        60, 96, 17, LIGHT["muted"], UI, "Regular")
    comp_panel(b, 60, 150, LIGHT, "Светлая тема")
    comp_panel(b, 660, 150, DARK, "Тёмная тема")
    X.c("file.save", {"path": os.path.join(DESIGN, "analytics-components.figcraft"), "overwrite": True})
    export(b, os.path.join(DESIGN, "analytics-components.png"), 2)
    X.close()


# ---------------------------------------------------------------- screen states

def st_skeleton(p, T):
    AC.bg_wash(p, T)
    status_bar(p, T["ink"], UI)
    AC.brand_row(p, T)
    txt(p, AN["title"], 20, 104, 32, T["ink"], UI, "SemiBold", ls=-0.8)
    bone(p, 20, 152, 150, 10, T)
    AC.refresh_btn(p, T)
    hero = frame(p, "hero skeleton", 16, 186, 358, 128, fills=[T["surf"]], cornerRadius=18,
                 strokes=[T["line"]], strokeWeight=1, strokeAlign="inside")
    bone(hero, 18, 20, 70, 10, T); bone(hero, 18, 44, 110, 40, T, 8); bone(hero, 18, 100, 190, 8, T)
    tw = (358 - 8) / 2
    for i in range(4):
        x = 16 + (i % 2) * (tw + 8); y = 326 + (i // 2) * 84
        t = frame(p, "tile skeleton", x, y, tw, 76, fills=[T["surf"]], cornerRadius=16,
                  strokes=[T["line"]], strokeWeight=1, strokeAlign="inside")
        bone(t, 14, 14, 58, 9, T); bone(t, 14, 34, 42, 22, T, 6); bone(t, 14, 62, 52, 8, T)
    bone(p, 20, 502, 96, 10, T); bone(p, 300, 502, 58, 10, T)
    card = frame(p, "rows skeleton", 16, 524, 358, 216, fills=[T["surf"]], cornerRadius=18,
                 strokes=[T["line"]], strokeWeight=1, strokeAlign="inside")
    for i in range(4):
        b_row(card, 16, 8 + i * 40, 326, T, "", 0, 1, T["primary"], skel=True)
    AC.nav(p, "analytics", T)


def st_empty(p, T):
    AC.bg_wash(p, T)
    status_bar(p, T["ink"], UI)
    AC.brand_row(p, T)
    txt(p, AN["title"], 20, 104, 32, T["ink"], UI, "SemiBold", ls=-0.8)
    txt(p, AN["subtitle"], 20, 148, 13.5, T["muted"], UI, "Regular")
    AC.refresh_btn(p, T)
    ellipse(p, "halo big", 195 - 64, 258, 128, 128, fills=[T["primary"]], opacity=0.09)
    ellipse(p, "halo small", 195 - 48, 274, 96, 96, fills=[T["primary"]], opacity=0.15)
    pearl(p, 195 - 26, 296, 52)
    txt(p, AN["empty"]["title"], 45, 424, 22, T["ink"], UI, "SemiBold", width=300, align="center")
    txt(p, AN["empty"]["body"], 45, 462, 14, T["muted"], UI, "Regular", width=300, align="center", lh=20)
    AC.nav(p, "analytics", T)


def st_stale(p, T):
    AC.screen_a_top(p, T)
    # offline status replaces the brand name
    dot = frame(p, "api offline", 58, 55, 110, 28, fills=[T["errc"]], cornerRadius=14)
    ellipse(dot, "dot", 8, 11, 6, 6, fills=[T["coral"]])
    txt(dot, "Нет связи", 20, 0, 12, T["coral"], MONO, "Medium", cy=14)
    snackbar(p, 16, 678, 358, T, "Не удалось обновить · данные на 10:38", "Повторить", h=64)


def st_cpu_null(p, T):
    AC.screen_a_top(p, T, cpu="—")


def st_fontscale(p, T):
    AC.bg_wash(p, T)
    status_bar(p, T["ink"], UI)
    AC.brand_row(p, T)
    txt(p, AN["title"], 20, 96, 40, T["ink"], UI, "SemiBold", ls=-1)
    AC.refresh_btn(p, T, 318, 100, 56)
    hero = frame(p, "hero", 16, 178, 358, 150, fills=[T["primary"]], cornerRadius=18, clip=True)
    txt(hero, "ВСЕГО", 18, 18, 20, T["onprimary"], MONO, "Medium", ls=1)
    txt(hero, "68", 16, 40, 66, T["onprimary"], MONO, "Medium", ls=-2)
    txt(hero, "заявок за всё время", 18, 118, 17, T["onprimary"], UI, "Regular")
    tw = (358 - 8) / 2
    for i, (lab, val, hint, col) in enumerate([
            ("Активные", "14", "не в архиве", T["violet"]),
            ("В архиве", "54", "закрытые", T["ink"]),
            ("Срочные", "7", "включая архивные", T["coral"]),
            ("Средний CPU", "6,4", "CPU · на заявку", T["primary"])]):
        x = 16 + (i % 2) * (tw + 8); y = 344 + (i // 2) * 124
        t = frame(p, f"tile {lab}", x, y, tw, 116, fills=[T["surf"]], cornerRadius=16,
                  strokes=[T["line"]], strokeWeight=1, strokeAlign="inside")
        txt(t, lab, 14, 8, 20, T["muted"], UI, "Medium", width=tw - 24, lh=24)
        vx = 14
        if lab == "Срочные":
            icon(t, "bolt", 14, 48, 18, col, 2.0); vx = 36
        txt(t, val, vx, 42, 34, col, MONO, "Medium", ls=-2)
        txt(t, hint, 14, 90, 14, T["muted"], UI, "Regular")
    txt(p, "ПО СТАТУСУ", 20, 606, 18, T["muted"], MONO, "Medium", ls=0.6)
    card = frame(p, "rows", 16, 632, 358, 2 * 52 + 16, fills=[T["surf"]], cornerRadius=18,
                 strokes=[T["line"]], strokeWeight=1, strokeAlign="inside")
    for i, (lab, n, col) in enumerate([("Выполнена", 41, T["st"]["COMPLETED"][0]),
                                       ("Отклонена", 12, T["st"]["REJECTED"][0])]):
        yy = 8 + i * 52
        txt(card, lab, 16, yy + 8, 20, T["ink"], UI, "Medium")
        txt(card, AC.fmt_int(n), 16 + 310 - 48, yy + 12, 20, T["ink"], MONO, "Medium", width=48, align="right")
        AC.share_bar(card, 16, yy + 40, 310, n / 68, col, T["seg"], 4)
    AC.nav(p, "analytics", T)


def build_states():
    X = init(DESIGN)
    pg = X.c("page.list")[0]["id"]
    X.c("page.rename", {"id": pg, "name": "Аналитика — состояния"})
    X.c("page.setBackground", {"id": pg, "color": "#D6D1C8"})
    W, H, GAP, PAD, TOP = 390, 844, 56, 72, 208
    fns = [
        ("1 · Загрузка (скелетон)", st_skeleton, LIGHT),
        ("2 · Пусто", st_empty, LIGHT),
        ("3 · Ошибка обновления, данные сохранены", st_stale, LIGHT),
        ("4 · Средний CPU пуст", st_cpu_null, LIGHT),
        ("5 · Шрифт 200 %", st_fontscale, LIGHT),
    ]
    n = len(fns)
    b = frame(None, "Analytics states board", 0, 0, PAD * 2 + n * W + (n - 1) * GAP, TOP + H + PAD, fills=["#E9E5DD"])
    txt(b, "Аналитика · состояния экрана", PAD, 44, 40, LIGHT["ink"], UI, "SemiBold", ls=-1)
    txt(b, "Загрузка только при первой загрузке дольше 300 мс; при ошибке данные не стираются; "
           "при 200 % шапка сжимается, метрики остаются сеткой 2×2.",
        PAD, 96, 17, LIGHT["muted"], UI, "Regular", width=1780, lh=22)
    for i, (label, fn, T) in enumerate(fns):
        xx = PAD + i * (W + GAP)
        txt(b, label, xx, TOP - 36, 14, LIGHT["ink"], UI, "SemiBold")
        p = phone(b, label, xx, TOP, T["bg"])
        fn(p, T)
    X.c("file.save", {"path": os.path.join(DESIGN, "analytics-states.figcraft"), "overwrite": True})
    export(b, os.path.join(DESIGN, "analytics-states.png"), 2)
    X.close()


if __name__ == "__main__":
    build_components()
    build_states()
