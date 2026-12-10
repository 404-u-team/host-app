"""Handoff FigCraft sheets: components.figcraft/png and states.figcraft/png."""
import sys
import common as C
from common import *
import concept_a as A
from concept_a import UI, MONO, LIGHT, DARK, STATUS, card_frame, icon_btn, avatar, pearl, bg_wash, nav, metric_row, req_card, REQS

HO = "/workspace/pearlside-design/handoff"

def T_(T, k): return T[k]

# ---------- new components ----------
API = {"online": ("apiOnline", "API онлайн · 38 мс"), "degraded": ("apiDegraded", "Медленно · 1,2 с"), "offline": ("apiOffline", "Нет связи"), "checking": ("apiChecking", "Проверка…")}
def api_dot(parent, x, y, kind, T):
    key, label = API[kind]; fg, bg = T["ext"][key]
    f = frame(parent, f"ApiStatusDot {kind}", x, y, 40, 28, fills=[bg], cornerRadius=14)
    ellipse(f, "halo", 8, 7, 14, 14, fills=[fg + "40"])
    ellipse(f, "dot", 11, 10, 8, 8, fills=[fg])
    _, tw, _ = txt(f, label, 28, 0, 12, fg, MONO, "Medium", cy=14)
    setp(f, width=28 + tw + 12)
    return 28 + tw + 12

def checkbox(parent, x, y, T, checked=False):
    if checked:
        b = frame(parent, "checkbox on", x, y, 22, 22, fills=[T["primary"]], cornerRadius=6)
        icon(b, "check", 3, 3, 16, T["onprimary"], 2.4)
    else:
        frame(parent, "checkbox off", x, y, 22, 22, fills=[T["surf"]], cornerRadius=6, strokes=[T["outline"]], strokeWeight=1.5, strokeAlign="inside")

DENSE = [
    dict(id="HST-0412", type="Создание", title="Прод-кластер PostgreSQL для CRM", res="8 CPU · 32 ГБ · 500 ГБ", os="Ubuntu 24.04", st="CREATED", date="5 дек", urgent=True, owner="Волкова"),
    dict(id="HST-0411", type="Изменение", title="Добавить RAM на srv-db-01", res="16 CPU · 96 ГБ · 1 ТБ", os="Ubuntu 24.04", st="CREATED", date="5 дек", owner="Ким"),
    dict(id="HST-0410", type="Создание", title="Сервер мониторинга Grafana", res="4 CPU · 8 ГБ · 120 ГБ", os="Debian 12", st="APPROVED", date="4 дек", owner="Орлов"),
    dict(id="HST-0409", type="Изменение", title="Увеличить диск на srv-web-03", res="4 CPU · 8 ГБ · 250 ГБ", os="Ubuntu 22.04", st="CREATED", date="4 дек", owner="Волкова"),
    dict(id="HST-0407", type="Отмена", title="Снять тестовый srv-qa-07", res="2 CPU · 4 ГБ · 80 ГБ", os="Debian 12", st="REJECTED", date="3 дек", owner="Ким"),
    dict(id="HST-0405", type="Создание", title="Стенд для нагрузочных тестов", res="4 CPU · 16 ГБ · 200 ГБ", os="Debian 12", st="COMPLETED", date="2 дек", owner="Орлов"),
]
TYPEK = {"Создание": "typeCreate", "Изменение": "typeChange", "Отмена": "typeCancel"}

def dense_row(parent, x, y, w, r, T, selected=False, first=False):
    h = 76
    row = frame(parent, f"RequestRow {r['id']}", x, y, w, h, fills=[T["ptint"]] if selected else [])
    if not first: rect(row, "div", 0, 0, w, 1, fills=[T["line"]])
    rect(row, "stripe", 0, 0, 3, h, fills=[T["st"][r["st"]][0]])
    checkbox(row, 14, 27, T, selected)
    x0 = 50
    _, cw, _ = txt(row, r["id"], x0, 10, 12, T["muted"], MONO, "Regular")
    tf, tb = T["ext"][TYPEK[r["type"]]]
    txt(row, r["type"], x0 + cw + 8, 10, 12, tf, UI, "SemiBold")
    if r.get("urgent"):
        icon(row, "bolt", w - 14 - 50 - 20, 9, 15, T["urgent"][0], 2)
    txt(row, r["date"], w - 14 - 50, 10, 12, T["muted"], UI, "Regular", width=50, align="right")
    txt(row, r["title"], x0, 28, 15, T["ink"], UI, "SemiBold", width=w - x0 - 14)
    txt(row, r["res"], x0, 52, 12, T["muted"], MONO, "Regular")
    fg, bg = T["st"][r["st"]]
    cw2 = chip(row, STATUS[r["st"]], 0, 49, 22, fg, bg, UI, 12, "SemiBold", padx=8, dot=fg)
    setp(chip.last, x=w - 14 - cw2)
    return h

def prim_btn(parent, x, y, w, label, T, state="default", icon_name=None, h=50):
    fills = {"default": T["primary"], "pressed": T["x"]["primaryPressed"],
             "disabled": T["ink"] + "1F", "loading": T["primary"]}[state]
    col = T["onprimary"] if state != "disabled" else T["ink"] + "61"
    f = frame(parent, f"PrimaryButton {state}", x, y, w, h, fills=[fills], cornerRadius=h / 2)
    if state == "loading":
        ti, tw, th = txt(f, "Сохраняем…", 0, 0, 15, col, UI, "SemiBold")
        sx = (w - tw - 28) / 2; setp(ti, x=sx + 28, y=h / 2 - th / 2)
        cx_, cy_, r_ = sx + 9, h / 2, 8; k_ = 4.418
        ellipse(f, "spin-track", cx_ - r_, cy_ - r_, 2 * r_, 2 * r_, fills=[], strokes=[col + "55"], strokeWeight=2.2)
        vec(f, "spin", f"M{cx_:.2f} {cy_-r_:.2f} C{cx_+k_:.2f} {cy_-r_:.2f} {cx_+r_:.2f} {cy_-k_:.2f} {cx_+r_:.2f} {cy_:.2f} C{cx_+r_:.2f} {cy_+k_:.2f} {cx_+k_:.2f} {cy_+r_:.2f} {cx_:.2f} {cy_+r_:.2f}",
            fills=[], strokes=[col], strokeWeight=2.2, strokeCap="round")
        return
    extra = 30 if icon_name else 0
    ti, tw, th = txt(f, label, 0, 0, 15, col, UI, "SemiBold")
    sx = (w - tw - extra) / 2
    if icon_name: icon(f, icon_name, sx, h / 2 - 11, 22, col, 2.2)
    setp(ti, x=sx + extra, y=h / 2 - th / 2)

def outline_btn(parent, x, y, w, label, T, state="default", danger=False, h=50):
    c = T["coral"] if danger else T["primary"]
    if state == "disabled": c2, bg = T["ink"] + "61", []
    elif state == "pressed": c2, bg = c, [T["errc"] if danger else T["ptint"]]
    else: c2, bg = c, []
    f = frame(parent, f"OutlineButton {state}", x, y, w, h, fills=bg, cornerRadius=h / 2, strokes=[c2 if state != "disabled" else T["ink"] + "1F"], strokeWeight=1.5, strokeAlign="inside")
    txt(f, label, 0, 0, 15, c2, UI, "SemiBold", cx=w / 2, cy=h / 2)

def search_field(parent, x, y, w, T, state="default"):
    stroke = {"default": T["outline"], "focused": T["primary"], "error": T["coral"]}[state]
    f = frame(parent, f"SearchField {state}", x, y, w, 46, fills=[T["surf"]], cornerRadius=16, strokes=[stroke], strokeWeight=2 if state != "default" else 1, strokeAlign="inside")
    icon(f, "search", 14, 12, 22, T["muted"] if state == "default" else stroke, 1.7)
    if state == "default": txt(f, "Название, код, тег", 44, 0, 14, T["muted"], UI, "Regular", cy=23)
    elif state == "focused":
        _, tw, _ = txt(f, "postgres", 44, 0, 14, T["ink"], UI, "Regular", cy=23)
        rect(f, "caret", 44 + tw + 2, 13, 1.5, 20, fills=[T["primary"]])
        icon(f, "close", w - 34, 13, 20, T["muted"], 1.8)
    else:
        txt(f, "CPU: >= 256", 44, 0, 14, T["ink"], MONO, "Regular", cy=23)
        txt(parent, "Значение CPU: от 1 до 128 ядер", x + 16, y + 52, 12, T["coral"], UI, "Medium")

def filter_btn(parent, x, y, T, active=False):
    b = frame(parent, "FilterButton " + ("active" if active else "default"), x, y, 46, 46, fills=[T["ptint"] if active else T["surf"]], cornerRadius=16,
              strokes=[T["primary"] if active else T["outline"]], strokeWeight=1, strokeAlign="inside")
    icon(b, "filter", 12, 12, 22, T["primary"] if active else T["ink"], 1.7)
    if active:
        f = frame(b, "badge", 28, -4, 20, 20, fills=[T["primary"]], cornerRadius=10, strokes=[T["surf"]], strokeWeight=2)
        txt(f, "3", 0, 0, 11, T["onprimary"], UI, "Bold", cx=10, cy=10)

def segmented(parent, x, y, w, T, sel=0, labels=("Активные", "Архив", "Все")):
    seg = frame(parent, "SegmentedTabs", x, y, w, 40, fills=[T["seg"]], cornerRadius=20)
    sw = (w - 6) / len(labels)
    rect(seg, "sel", 3 + sw * sel, 3, sw, 34, fills=[T["sel"]], cornerRadius=17, effects=[SHADOW(T["shadow"], 2, 6)])
    for i, l in enumerate(labels):
        txt(seg, l, 0, 0, 14, T["ink"] if i == sel else T["muted"], UI, "SemiBold" if i == sel else "Medium", cx=3 + sw * i + sw / 2, cy=20)

def filter_chip(parent, x, y, label, T, state="default"):
    if state == "selected":
        return chip(parent, label, x, y, 34, T["onprimary"], T["primary"], UI, 13.5, "SemiBold", padx=14, icon_name="check")
    if state == "disabled":
        return chip(parent, label, x, y, 34, T["ink"] + "61", T["surf"], UI, 13.5, "Medium", padx=14, stroke=T["ink"] + "1F")
    return chip(parent, label, x, y, 34, T["ink"], T["surf"], UI, 13.5, "Medium", padx=14, stroke=T["line"])

def server_card(parent, x, y, w, T):
    c = card_frame(parent, "ServerCard", x, y, w, 102, T)
    t = frame(c, "tile", 14, 14, 48, 48, fills=[{"type": "linearGradient", "stops": [T["ptint"], T["bg"]], "from": [0, 0], "to": [1, 1]}], cornerRadius=14, strokes=[T["line"]], strokeWeight=1, strokeAlign="inside")
    icon(t, "servers", 12, 12, 24, T["primary"], 1.7)
    txt(c, "srv-web-03", 74, 14, 16, T["ink"], MONO, "Medium")
    txt(c, "Ubuntu 22.04 LTS", 74, 38, 13, T["muted"], UI, "Regular")
    txt(c, "28 ноя", w - 16 - 80 - 18, 16, 12, T["muted"], UI, "Regular", width=80, align="right")
    icon(c, "chev-r", w - 32, 14, 16, T["muted"], 1.8)
    txt(c, "4 CPU · 8 ГБ · 250 ГБ", 16, 0, 13, T["ink"], MONO, "Regular", cy=82)
    mw = chip(c, "+2", 0, 70, 24, T["primary"], T["ptint"], UI, 12, "SemiBold", padx=8); setp(chip.last, x=w - 16 - mw)
    iw = chip(c, "10.20.4.13", 0, 70, 24, T["muted"], T["bg"], MONO, 12, "Regular", padx=9); setp(chip.last, x=w - 16 - mw - 6 - iw)

def config_tiles(parent, x, y, w, T):
    tw = (w - 16) / 3
    for i, (v, u) in enumerate([("8", "ядер CPU"), ("32", "ГБ памяти"), ("500", "ГБ диск")]):
        t = frame(parent, "ConfigTile", x + i * (tw + 8), y, tw, 70, fills=[T["bg"]], cornerRadius=14, strokes=[T["line"]], strokeWeight=1, strokeAlign="inside")
        txt(t, v, 12, 9, 28, T["primary"], MONO, "Medium", ls=-1)
        txt(t, u, 12, 46, 12, T["muted"], UI, "Regular")

def snackbar(parent, x, y, w, T, text="Нет связи. Заявка сохранена в черновик", action="Повторить"):
    f = frame(parent, "Snackbar", x, y, w, 52, fills=[T["inv"]], cornerRadius=10, effects=[SHADOW("#00000040", 4, 12)])
    txt(f, text, 16, 0, 14, T["oninv"], UI, "Regular", cy=26, width=w - 130)
    txt(f, action, w - 16 - 100, 0, 14, T["invprim"], UI, "SemiBold", width=100, align="right", cy=26)

def skel_card(parent, x, y, w, T):
    c = card_frame(parent, "Skeleton RequestCard", x, y, w, 108, T, shadow=False)
    g = lambda xx, yy, ww, hh, r=6: rect(c, "sk", xx, yy, ww, hh, fills=[{"type": "linearGradient", "stops": [T["skel"], T["skelhi"], T["skel"]], "from": [0, 0], "to": [1, 0]}], cornerRadius=r)
    g(16, 16, 110, 12); g(16, 38, 240, 16); g(16, 64, 170, 12); g(16, 82, 84, 18, 9); g(w - 16 - 60, 84, 60, 12)

def empty_state(parent, cx, y, T, title, sub, btn=None, w=300):
    # pearl in shell rings
    for r, a in [(64, "18"), (48, "26")]:
        ellipse(parent, "ring", cx - r, y + 64 - r, 2 * r, 2 * r, fills=[T["primary"] + a])
    pearl(parent, cx - 26, y + 38, 52)
    txt(parent, title, cx - w / 2, y + 148, 20, T["ink"], UI, "SemiBold", width=w, align="center")
    _, _, sh = txt(parent, sub, cx - w / 2, y + 180, 14, T["muted"], UI, "Regular", width=w, align="center", lh=20)
    if btn: prim_btn(parent, cx - 100, y + 196 + sh, 200, btn, T, icon_name="plus" if "Новая" in btn else None)

def section(parent, s, x, y, T):
    txt(parent, s, x, y, 13, T["muted"], UI, "SemiBold", ls=0.4, textCase="upper")

def state_caption(parent, s, x, y, T):
    txt(parent, s, x, y, 11.5, T["muted"], MONO, "Regular")

# ---------- components sheet ----------
def comp_panel(board, x, y, T, title):
    W = 1180
    p = frame(board, f"Компоненты — {title}", x, y, W, 2160, fills=[T["bg"]], cornerRadius=28)
    txt(p, title, 40, 32, 28, T["ink"], UI, "SemiBold", ls=-0.5)
    # palette
    section(p, "Палитра (роли M3 и расширенные)", 40, 84, T)
    sw = [("primary", T["primary"]), ("onPrimary", T["onprimary"]), ("primaryCont.", T["m3"]["primaryContainer"]), ("tertiary", T["m3"]["tertiary"]),
          ("background", T["bg"]), ("card", T["surf"]), ("onSurface", T["ink"]), ("onSurfaceVar.", T["muted"]), ("outline", T["outline"]),
          ("outlineVariant", T["line"]), ("error", T["coral"]), ("inverseSurface", T["inv"])]
    for i, (n, h) in enumerate(sw):
        xx = 40 + i * 92
        frame(p, "sw " + n, xx, 110, 80, 56, fills=[h], cornerRadius=12, strokes=[T["line"]], strokeWeight=1, strokeAlign="inside")
        txt(p, n, xx, 172, 11.5, T["ink"], UI, "Medium", width=86)
        txt(p, h.upper(), xx, 188, 11.5, T["muted"], MONO, "Regular")
    # buttons
    yy = 230
    section(p, "PrimaryButton / OutlineButton", 40, yy, T)
    for i, st in enumerate(["default", "pressed", "disabled", "loading"]):
        prim_btn(p, 40 + i * 230, yy + 26, 210, "Выполнить заявку", T, st, icon_name="check")
        state_caption(p, st, 40 + i * 230, yy + 84, T)
    for i, st in enumerate(["default", "pressed", "disabled"]):
        outline_btn(p, 40 + i * 230, yy + 108, 210, "Отклонить", T, st, danger=True)
        state_caption(p, st, 40 + i * 230, yy + 166, T)
    outline_btn(p, 40 + 3 * 230, yy + 108, 210, "Сбросить", T, "default")
    state_caption(p, "default · нейтральная", 40 + 3 * 230, yy + 166, T)
    # badges
    yy = 430
    section(p, "StatusBadge · PriorityBadge · Срочно · тип заявки", 40, yy, T)
    x0 = 40
    for k in ["CREATED", "APPROVED", "COMPLETED", "REJECTED", "CANCELLED"]:
        fg, bg = T["st"][k]; x0 += chip(p, STATUS[k], x0, yy + 28, 24, fg, bg, UI, 12.5, "SemiBold", padx=10, dot=fg) + 10
    x0 += chip(p, "Срочно", x0, yy + 28, 24, T["urgent"][0], T["urgent"][1], UI, 12.5, "SemiBold", padx=9, icon_name="bolt") + 10
    fg, bg = T["ext"]["priorityHigh"]; x0 += chip(p, "Высокий", x0, yy + 28, 24, fg, None, UI, 12.5, "SemiBold", padx=10, stroke=fg) + 10
    fg, bg = T["ext"]["priorityStandard"]; x0 += chip(p, "Обычный", x0, yy + 28, 24, fg, None, UI, 12.5, "Medium", padx=10, stroke=T["line"]) + 10
    x0 = 40
    for t_ in ["Создание", "Изменение", "Отмена"]:
        fg, bg = T["ext"][TYPEK[t_]]; x0 += chip(p, t_, x0, yy + 64, 24, fg, bg, UI, 12.5, "SemiBold", padx=10) + 10
    fg, bg = T["tag"]; x0 += 20
    for tg in ["#crm", "#postgres"]: x0 += chip(p, tg, x0, yy + 64, 24, fg, bg, UI, 12.5, "Medium", padx=10) + 8
    # api
    yy = 540
    section(p, "ApiStatusDot", 40, yy, T)
    x0 = 40
    for k in ["online", "degraded", "offline", "checking"]:
        x0 += api_dot(p, x0, yy + 26, k, T) + 12
    # inputs
    yy = 620
    section(p, "SearchField · FilterButton · SegmentedTabs", 40, yy, T)
    for i, st in enumerate(["default", "focused", "error"]):
        search_field(p, 40 + i * 300, yy + 26, 280, T, st); state_caption(p, st, 40 + i * 300, yy + 102, T)
    filter_btn(p, 940, yy + 26, T); state_caption(p, "default", 940, yy + 102, T)
    filter_btn(p, 1010, yy + 26, T, active=True); state_caption(p, "active", 1010, yy + 102, T)
    segmented(p, 40, yy + 126, 358, T, 0); state_caption(p, "selected = «Активные»", 40, yy + 172, T)
    segmented(p, 440, yy + 126, 358, T, 2); state_caption(p, "selected = «Все»", 440, yy + 172, T)
    # chips
    yy = 820
    section(p, "FilterChip · TagChip", 40, yy, T)
    x0 = 40
    for lab, st in [("Ubuntu 24.04", "selected"), ("Debian 12", "default"), ("Windows", "disabled")]:
        w = filter_chip(p, x0, yy + 26, lab, T, st); state_caption(p, st, x0, yy + 68, T); x0 += max(w, 90) + 14
    # cards
    yy = 910
    section(p, "RequestCard (обычный список) · RequestRow (плотный, админ)", 40, yy, T)
    h1 = frame(p, "hold", 24, yy + 26, 390, 120, fills=[])
    req_card(h1, 0, REQS[0], T); state_caption(p, "default", 40, yy + 142, T)
    h2 = frame(p, "hold", 434, yy + 26, 390, 120, fills=[])
    req_card(h2, 0, REQS[1], T)
    # pressed overlay
    rect(h2, "pressed", 16, 0, 358, 108, fills=[T["ink"] + "14"], cornerRadius=18)
    state_caption(p, "pressed (state layer onSurface 8%)", 450, yy + 142, T)
    grp = card_frame(p, "RequestRow group", 40, yy + 170, 560, 152, T)
    dense_row(grp, 0, 0, 560, DENSE[0], T, first=True); dense_row(grp, 0, 76, 560, DENSE[2], T, selected=True)
    state_caption(p, "default / selected (режим выбора)", 40, yy + 330, T)
    # stats, config, server
    yy = 1280
    section(p, "StatsRow · ConfigTiles · ServerCard", 40, yy, T)
    h3 = frame(p, "hold", 24, yy + 26, 390, 90, fills=[]); metric_row(h3, T, 0)
    config_tiles(p, 434 + 16, yy + 30, 358, T)
    h4 = frame(p, "hold", 24, yy + 130, 390, 110, fills=[]); server_card(h4, 16, 0, 358, T)
    # skeleton, snackbar, error state mini
    section(p, "Skeleton · Snackbar", 434 + 16, yy + 116, T)
    skel_card(p, 434 + 16, yy + 140, 358, T)
    snackbar(p, 40, yy + 270, 358, T)
    snackbar(p, 434 + 16, yy + 270, 358, T, "Заявка HST-0412 выполнена", "Открыть")
    # nav
    yy = 1650
    section(p, "BottomNav + FAB (плавающая капсула)", 40, yy, T)
    h5 = frame(p, "hold", 24, yy + 26 - 756 + 0, 390, 844, fills=[])
    nav(h5, "requests", T)
    h6 = frame(p, "hold", 434, yy + 26 - 756, 390, 844, fills=[])
    nav(h6, "servers", T)
    state_caption(p, "selected = Заявки", 40, yy + 120, T); state_caption(p, "selected = Серверы", 450, yy + 120, T)
    # icon set
    section(p, "Иконки · обводка 1.75 dp, сетка 24 dp", 860, yy, T)
    names = ["requests", "servers", "analytics", "profile", "search", "filter", "plus", "bell", "bolt", "copy", "archive", "chev-r", "close", "check", "pin", "edit", "trash", "clock"]
    for i, n in enumerate(names):
        icon(p, n, 860 + (i % 6) * 48, yy + 30 + (i // 6) * 44, 24, T["ink"], 1.75)
    # typography (only once per panel, small)
    yy = 1860
    section(p, "Типографика (Onest / JetBrains Mono)", 40, yy, T)
    specs = [("headlineLarge 32/40", 32, "SemiBold", UI, "Заявки"), ("headlineSmall 26/32", 26, "SemiBold", UI, "Прод-кластер"), ("titleMedium 16/22", 16, "SemiBold", UI, "Увеличить диск на srv-web-03"),
             ("bodyMedium 14/20", 14, "Regular", UI, "Кластер Postgres 16 с репликой"), ("labelMedium 13/16", 13, "SemiBold", UI, "Новая · Срочно"), ("labelSmall 12/16", 12, "Medium", UI, "Аналитика"),
             ("monoDisplay 28/32", 28, "Medium", MONO, "14 · 500"), ("monoBody 13/18", 13, "Regular", MONO, "8 CPU · 32 ГБ · 10.20.4.13"), ("monoLabel 12/16", 12, "Regular", MONO, "HST-0412")]
    for i, (n, s, wgt, fam, sample) in enumerate(specs):
        col_, row_ = i % 3, i // 3
        xx, y2 = 40 + col_ * 380, yy + 30 + row_ * 80
        state_caption(p, n, xx, y2, T)
        txt(p, sample, xx, y2 + 18, s, T["ink"], fam, wgt, ls=-0.8 if s >= 28 else 0)
    return p

def build_components():
    X = init("/workspace/pearlside-design")
    pg = X.c("page.list")[0]["id"]; X.c("page.rename", {"id": pg, "name": "Pearl — компоненты"}); X.c("page.setBackground", {"id": pg, "color": "#D6D1C8"})
    board = frame(None, "Components board", 0, 0, 2520, 2380, fills=["#E4DFD6"])
    txt(board, "Pearl · компоненты и состояния", 60, 40, 40, LIGHT["ink"], UI, "SemiBold", ls=-1)
    txt(board, "Концепт A «Жемчужница» · значения = handoff/tokens.json · размеры в dp", 60, 96, 17, LIGHT["muted"], UI, "Regular")
    comp_panel(board, 60, 160, LIGHT, "Светлая тема")
    comp_panel(board, 1280, 160, DARK, "Тёмная тема")
    X.c("file.save", {"path": HO + "/components.figcraft", "overwrite": True}); export(board, HO + "/components.png", 2); X.close()

# ---------- states sheet ----------
def header(p, T, title, sub=None, api=None):
    bg_wash(p, T); status_bar(p, T["ink"], UI)
    pearl(p, 20, 54, 30)
    if api: api_dot(p, 58, 55, api, T)
    else: txt(p, "Host App", 58, 0, 15, T["ink"], UI, "SemiBold", cy=69)
    icon_btn(p, "bell", 282, 50, 40, T, dot=True); avatar(p, 330, 50, 40, T)
    txt(p, title, 20, 104, 32, T["ink"], UI, "SemiBold", ls=-0.8)
    if sub: txt(p, sub, 20, 148, 14, T["muted"], UI, "Regular")

def search_row(p, T, y, active=False):
    search_field(p, 16, y, 304, T); filter_btn(p, 328, y, T, active)

def st_skeleton(board, x, y, T):
    p = phone(board, "S1 Загрузка (скелетон)", x, y, T["bg"]); header(p, T, "Заявки")
    rect(p, "sk-sub", 20, 152, 170, 12, fills=[T["skel"]], cornerRadius=6)
    m = card_frame(p, "metrics skeleton", 16, 182, 358, 80, T, shadow=False)
    for i in range(4):
        rect(m, "sk", 14 + i * 89.5, 16, 52, 10, fills=[T["skel"]], cornerRadius=5)
        rect(m, "sk", 14 + i * 89.5, 38, 36, 24, fills=[T["skel"]], cornerRadius=6)
    segmented(p, 16, 276, 358, T)
    search_row(p, T, 330)
    for i in range(3): skel_card(p, 16, 392 + i * 118, 358, T)
    nav(p, "requests", T); return p

def st_empty(board, x, y, T):
    p = phone(board, "S2 Пустой список", x, y, T["bg"]); header(p, T, "Заявки", "Активных заявок пока нет")
    m = card_frame(p, "metrics", 16, 182, 358, 80, T)
    for i, (l, v) in enumerate([("Активные", "0"), ("Новые", "0"), ("Срочные", "0"), ("В архиве", "12")]):
        if i: rect(m, "div", i * 89.5, 16, 1, 48, fills=[T["line"]])
        txt(m, l, i * 89.5 + 14, 14, 12, T["muted"], UI, "Medium"); txt(m, v, i * 89.5 + 14, 34, 28, T["ink"] if v != "0" else T["muted"], MONO, "Medium", ls=-1)
    segmented(p, 16, 276, 358, T); search_row(p, T, 330)
    empty_state(p, 195, 410, T, "Здесь появятся заявки", "Создайте заявку на сервер: укажите ОС, CPU, память и диск. Администратор получит её сразу.", "Новая заявка")
    nav(p, "requests", T); return p

def st_error(board, x, y, T):
    p = phone(board, "S3 Ошибка сети", x, y, T["bg"]); header(p, T, "Заявки", api="offline")
    segmented(p, 16, 182, 358, T); search_row(p, T, 236)
    cx = 195; y0 = 360
    ellipse(p, "ring", cx - 60, y0, 120, 120, fills=[T["errc"]])
    f = frame(p, "ico", cx - 24, y0 + 36, 48, 48, fills=[])
    # cloud with slash
    k = 2
    vec(f, "cloud", scale_path("M7 18 H17.5 C19.9 18 21.5 16.3 21.5 14.2 C21.5 12.2 20 10.6 18 10.4 C17.3 7.6 14.9 5.6 12 5.6 C8.7 5.6 6 8.2 5.8 11.4 C4 11.9 2.6 13.5 2.6 15.3 C2.6 16.8 4.3 18 7 18 Z", k),
        fills=[], strokes=[T["coral"]], strokeWeight=3.2, strokeCap="round", strokeJoin="round")
    vec(f, "slash", scale_path("M3 3 L21 21", k), fills=[], strokes=[T["coral"]], strokeWeight=3.2, strokeCap="round")
    txt(p, "Нет связи с сервером", 45, y0 + 140, 20, T["ink"], UI, "SemiBold", width=300, align="center")
    txt(p, "Проверьте интернет или VPN. Данные, которые вы уже видели, сохранятся.", 45, y0 + 172, 14, T["muted"], UI, "Regular", width=300, align="center", lh=20)
    prim_btn(p, cx - 100, y0 + 236, 200, "Повторить", T)
    txt(p, "ID запроса 7f3c2a91-…-e04b", 45, y0 + 300, 12, T["muted"], MONO, "Regular", width=300, align="center")
    snackbar(p, 16, 688, 358, T, "Не удалось обновить список", "Повторить")
    nav(p, "requests", T); return p

def st_filters(board, x, y, T):
    p = phone(board, "S4 FilterSheet", x, y, T["bg"]); header(p, T, "Заявки", "5 новых ждут решения")
    metric_row(p, T, 182); segmented(p, 16, 276, 358, T); search_row(p, T, 330, active=True)
    for i, r in enumerate(REQS[:2]): req_card(p, 392 + i * 118, r, T)
    rect(p, "scrim", 0, 0, 390, 844, fills=[T["m3"]["scrim"] + "66"])
    s = frame(p, "FilterSheet", 0, 214, 390, 630, fills=[T["surf"]], cornerRadius=[28, 28, 0, 0], effects=[SHADOW("#00000033", -4, 24)])
    rect(s, "handle", 195 - 18, 10, 36, 4, fills=[T["muted"] + "66"], cornerRadius=2)
    txt(s, "Фильтры", 20, 30, 22, T["ink"], UI, "SemiBold")
    icon_btn(s, "close", 390 - 16 - 40, 25, 40, T)
    section(s, "Статус", 20, 76, T)
    x0, yy = 20, 100
    for lab, sel in [("Новая", True), ("В работе", False), ("Выполнена", False), ("Отклонена", False), ("Отменена", False)]:
        w = filter_chip(s, 0, 0, lab, T, "selected" if sel else "default")
        if x0 + w > 370: x0, yy = 20, yy + 44
        setp(chip.last, x=x0, y=yy); x0 += w + 8
    section(s, "Операционная система", 20, yy + 54, T)
    x0 = 20; y2 = yy + 78
    for lab, sel in [("Ubuntu 24.04", True), ("Ubuntu 22.04", False), ("Debian 12", False)]:
        x0 += filter_chip(s, x0, y2, lab, T, "selected" if sel else "default") + 8
    section(s, "CPU, ядер", 20, y2 + 54, T)
    segmented(s, 20, y2 + 78, 214, T, 0, ("≥", ">", "=", "≤"))
    vf = frame(s, "cpu value", 246, y2 + 75, 124, 46, fills=[T["surf"]], cornerRadius=16, strokes=[T["outline"]], strokeWeight=1, strokeAlign="inside")
    txt(vf, "8", 16, 0, 16, T["ink"], MONO, "Medium", cy=23)
    rw = frame(s, "urgent", 20, y2 + 136, 350, 48, fills=[])
    txt(rw, "Только срочные", 0, 0, 15, T["ink"], UI, "Medium", cy=24)
    sw_ = frame(rw, "switch on", 350 - 52, 8, 52, 32, fills=[T["primary"]], cornerRadius=16)
    ellipse(sw_, "knob", 24, 4, 24, 24, fills=[T["onprimary"]])
    section(s, "Сортировка", 20, y2 + 196, T)
    sf = frame(s, "sort", 20, y2 + 220, 350, 46, fills=[T["surf"]], cornerRadius=16, strokes=[T["outline"]], strokeWeight=1, strokeAlign="inside")
    txt(sf, "Дата создания · сначала новые", 16, 0, 14, T["ink"], UI, "Medium", cy=23); icon(sf, "chev-d", 350 - 36, 13, 20, T["muted"], 1.8)
    outline_btn(s, 16, 630 - 96, 120, "Сбросить", T)
    prim_btn(s, 144, 630 - 96, 230, "Показать 6 заявок", T)
    rect(s, "home", 195 - 67, 616, 134, 5, fills=[T["ink"]], cornerRadius=3, opacity=0.35)
    return p

def st_admin(board, x, y, T):
    p = phone(board, "S5 Плотный админ-список", x, y, T["bg"]); header(p, T, "Заявки", "Режим администратора · все пользователи", api="online")
    segmented(p, 16, 182, 358, T); search_row(p, T, 236)
    sb = frame(p, "selection bar", 16, 294, 358, 44, fills=[T["ptint"]], cornerRadius=14)
    icon(sb, "close", 12, 12, 20, T["primary"], 2)
    txt(sb, "1 выбрана", 42, 0, 14, T["primary"], UI, "SemiBold", cy=22)
    txt(sb, "Статус", 358 - 14 - 140, 0, 14, T["primary"], UI, "SemiBold", width=60, align="right", cy=22)
    txt(sb, "В архив", 358 - 14 - 70, 0, 14, T["primary"], UI, "SemiBold", width=70, align="right", cy=22)
    grp = card_frame(p, "RequestRow list", 16, 350, 358, 76 * 5, T)
    for i, r in enumerate(DENSE[:5]): dense_row(grp, 0, i * 76, 358, r, T, selected=(i == 2), first=(i == 0))
    nav(p, "requests", T); return p

def build_states():
    X = init("/workspace/pearlside-design")
    pg = X.c("page.list")[0]["id"]; X.c("page.rename", {"id": pg, "name": "Pearl — состояния экранов"}); X.c("page.setBackground", {"id": pg, "color": "#D6D1C8"})
    W, H, GAP, PAD, TOP = 390, 844, 56, 72, 170
    n = 5
    board = frame(None, "States board", 0, 0, PAD * 2 + n * W + (n - 1) * GAP, TOP + H + PAD, fills=["#E9E5DD"])
    txt(board, "Pearl · состояния экранов", PAD, 44, 40, LIGHT["ink"], UI, "SemiBold", ls=-1)
    txt(board, "Скелетон, пустой список, ошибка сети с «Повторить», открытый FilterSheet, плотный админ-список с индикатором API", PAD, 100, 17, LIGHT["muted"], UI, "Regular", width=1800)
    labels = ["1 · Загрузка (скелетон)", "2 · Пустой список", "3 · Ошибка сети", "4 · FilterSheet", "5 · Админ: плотный список · тёмная"]
    fns = [st_skeleton, st_empty, st_error, st_filters, st_admin]
    thm = [LIGHT, LIGHT, LIGHT, LIGHT, DARK]
    for i in range(n):
        xx = PAD + i * (W + GAP)
        txt(board, labels[i], xx, TOP - 30, 15, LIGHT["ink"], UI, "SemiBold")
        fns[i](board, xx, TOP, thm[i])
    X.c("file.save", {"path": HO + "/states.figcraft", "overwrite": True}); export(board, HO + "/states.png", 2); X.close()

if __name__ == "__main__":
    which = sys.argv[1] if len(sys.argv) > 1 else "all"
    if which in ("all", "components"): build_components()
    if which in ("all", "states"): build_states()
