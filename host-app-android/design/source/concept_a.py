"""Concept A — «Жемчужница» (nacre, light-first, soft)."""
import common as C
from common import *

UI, MONO = "Onest", "JetBrains Mono"

import json, os
_TH = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "pearl_theme.json")))
LIGHT, DARK = _TH["light"], _TH["dark"]
STATUS = {"CREATED": "Новая", "APPROVED": "В работе", "COMPLETED": "Выполнена", "REJECTED": "Отклонена", "CANCELLED": "Отменена"}

def pearl(parent, x, y, s):
    f = ellipse(parent, "pearl", x, y, s, s, fills=[{"type": "linearGradient", "stops": ["#F7E7F1", "#D6E8F4", "#E3F4E8", "#F1DDF3"], "from": [0, 0], "to": [1, 1]}],
                strokes=["#FFFFFF"], strokeWeight=1.5, effects=[SHADOW("#6F5BA855", 3, 8)])
    ellipse(parent, "pearl-hl", x + s * 0.22, y + s * 0.16, s * 0.34, s * 0.22, fills=["#FFFFFFD0"])
    return f

def avatar(parent, x, y, s, T, initials="АВ"):
    ellipse(parent, "avatar", x, y, s, s, fills=[T["ptint"]], strokes=[T["line"]], strokeWeight=1)
    txt(parent, initials, x, y, 14, T["primary"], UI, "SemiBold", cx=x + s / 2, cy=y + s / 2)

def icon_btn(parent, name, x, y, s, T, dot=False):
    ellipse(parent, "btn", x, y, s, s, fills=[T["surf"]], strokes=[T["line"]], strokeWeight=1)
    icon(parent, name, x + (s - 22) / 2, y + (s - 22) / 2, 22, T["ink"], 1.7)
    if dot: ellipse(parent, "badge", x + s - 13, y + 8, 8, 8, fills=[T["coral"]], strokes=[T["surf"]], strokeWeight=2)

def card_frame(parent, name, x, y, w, h, T, r=18, shadow=True):
    return frame(parent, name, x, y, w, h, fills=[T["surf"]], cornerRadius=r, strokes=[T["line"]], strokeWeight=1, strokeAlign="inside",
                 effects=[SHADOW(T["shadow"], 4, 12)] if shadow else [])

def bg_wash(phone_id, T):
    rect(phone_id, "wash", 0, 0, 390, 320, fills=[{"type": "linearGradient", "stops": [T["wash"], T["bg"]], "from": [0, 0], "to": [0, 1]}])

def nav(parent, active, T):
    bar = frame(parent, "nav", 16, 756, 358, 64, fills=[T["surf"]], cornerRadius=32, strokes=[T["line"]], strokeWeight=1, strokeAlign="inside",
                effects=[SHADOW("#14313A22" if T["name"] == "light" else "#00000088", 8, 24)])
    items = [("requests", "Заявки"), ("servers", "Серверы"), (None, ""), ("analytics", "Аналитика"), ("profile", "Профиль")]
    sw = 358 / 5
    for i, (ic, lab) in enumerate(items):
        cx = sw * i + sw / 2
        if ic is None:
            ellipse(bar, "fab", cx - 26, 6, 52, 52, fills=[T["primary"]], effects=[SHADOW("#1E6B7355" if T["name"] == "light" else "#6CC6CD33", 4, 10)])
            icon(bar, "plus", cx - 12, 20, 24, T["onprimary"], 2.2)
            continue
        on = ic == active
        if on: rect(bar, "pill", cx - 27, 7, 54, 28, fills=[T["ptint"]], cornerRadius=14)
        icon(bar, ic, cx - 12, 9, 24, T["primary"] if on else T["muted"], 1.8 if on else 1.6)
        txt(bar, lab, 0, 0, 11, T["primary"] if on else T["muted"], UI, "SemiBold" if on else "Medium", cx=cx, cy=49)
    rect(parent, "home", 390 / 2 - 67, 830, 134, 5, fills=[T["ink"]], cornerRadius=3, opacity=0.35)

def metric_row(parent, T, y):
    card = card_frame(parent, "metrics", 16, y, 358, 80, T)
    data = [("Активные", "14", T["ink"]), ("Новые", "5", T["violet"]), ("Срочные", "2", T["coral"]), ("В архиве", "38", T["muted"])]
    cw = 358 / 4
    for i, (l, v, col) in enumerate(data):
        x0 = cw * i
        if i: rect(card, "div", x0, 16, 1, 48, fills=[T["line"]])
        txt(card, l, x0 + 14, 14, 12, T["muted"], UI, "Medium")
        txt(card, v, x0 + 14, 34, 28, col, MONO, "Medium", ls=-1)

def req_card(parent, y, r, T):
    card = card_frame(parent, f"req {r['id']}", 16, y, 358, 108, T)
    txt(card, r["id"] + "  ·  " + r["type"], 16, 15, 12, T["muted"], MONO, "Regular")
    if r.get("urgent"):
        chip(card, "Срочно", 358 - 16 - 78, 12, 22, T["urgent"][0], T["urgent"][1], UI, 12, "SemiBold", padx=9, icon_name="bolt")
    txt(card, r["title"], 16, 36, 16, T["ink"], UI, "SemiBold", width=326)
    txt(card, r["res"], 16, 63, 13, T["ink"], MONO, "Regular")
    txt(card, r["os"], 358 - 16 - 130, 63, 13, T["muted"], UI, "Regular", width=130, align="right")
    fg, bg = T["st"][r["st"]]
    chip(card, STATUS[r["st"]], 16, 80, 24, fg, bg, UI, 12.5, "SemiBold", padx=10, dot=fg)
    txt(card, r["date"], 358 - 16 - 24 - 90, 80, 12, T["muted"], UI, "Regular", width=90, align="right", cy=92)
    icon(card, "chev-r", 358 - 16 - 16, 84, 16, T["muted"], 1.8)

REQS = [
    dict(id="HST-0412", type="Создание", title="Прод-кластер PostgreSQL для CRM", res="8 CPU · 32 ГБ · 500 ГБ", os="Ubuntu 24.04", st="CREATED", date="5 дек", urgent=True),
    dict(id="HST-0409", type="Изменение", title="Увеличить диск на srv-web-03", res="4 CPU · 8 ГБ · 250 ГБ", os="Ubuntu 22.04", st="CREATED", date="4 дек"),
    dict(id="HST-0405", type="Создание", title="Стенд для нагрузочных тестов", res="4 CPU · 16 ГБ · 200 ГБ", os="Debian 12", st="COMPLETED", date="2 дек"),
]

def screen_requests(root, x, y, T):
    p = phone(root, f"A1 Заявки ({T['name']})", x, y, T["bg"])
    bg_wash(p, T); status_bar(p, T["ink"], UI)
    pearl(p, 20, 54, 30)
    txt(p, "Host App", 58, 0, 15, T["ink"], UI, "SemiBold", cy=69)
    icon_btn(p, "bell", 282, 50, 40, T, dot=True); avatar(p, 330, 50, 40, T)
    txt(p, "Заявки", 20, 104, 32, T["ink"], UI, "SemiBold", ls=-0.8)
    txt(p, "5 новых ждут решения", 20, 148, 14, T["muted"], UI, "Regular")
    metric_row(p, T, 182)
    # segmented
    seg = frame(p, "seg", 16, 276, 358, 40, fills=[T["seg"]], cornerRadius=20)
    sw = (358 - 6) / 3
    pill = rect(seg, "sel", 3, 3, sw, 34, fills=[T["sel"]], cornerRadius=17, effects=[SHADOW(T["shadow"], 2, 6)])
    for i, l in enumerate(["Активные", "Архив", "Все"]):
        txt(seg, l, 0, 0, 14, T["ink"] if i == 0 else T["muted"], UI, "SemiBold" if i == 0 else "Medium", cx=3 + sw * i + sw / 2, cy=20)
    # search
    f = frame(p, "search", 16, 330, 304, 46, fills=[T["surf"]], cornerRadius=16, strokes=[T["outline"]], strokeWeight=1, strokeAlign="inside")
    icon(f, "search", 14, 12, 22, T["muted"], 1.7)
    txt(f, "Название, код, тег", 44, 0, 14, T["muted"], UI, "Regular", cy=23)
    b = frame(p, "filter", 328, 330, 46, 46, fills=[T["surf"]], cornerRadius=16, strokes=[T["outline"]], strokeWeight=1, strokeAlign="inside")
    icon(b, "filter", 12, 12, 22, T["ink"], 1.7)
    ellipse(b, "dot", 32, 8, 8, 8, fills=[T["violet"]], strokes=[T["surf"]], strokeWeight=2)
    for i, r in enumerate(REQS):
        req_card(p, 392 + i * 118, r, T)
    nav(p, "requests", T)
    return p

def topbar(parent, T, title, right_icon="more"):
    icon_btn(parent, "back", 16, 50, 40, T)
    txt(parent, title, 0, 0, 14, T["ink"], MONO, "Medium", cx=195, cy=70)
    icon_btn(parent, right_icon, 334, 50, 40, T)

def section_title(parent, s, x, y, T):
    txt(parent, s, x, y, 13, T["muted"], UI, "SemiBold", ls=0.3, textCase="upper")

def kv(parent, k, v, y, T, mono=False, w=326, last=False):
    txt(parent, k, 0, 0, 14, T["muted"], UI, "Regular", cy=y + 18)
    txt(parent, v, w - 220, 0, 14, T["ink"], MONO if mono else UI, "Medium", width=220, align="right", cy=y + 18)
    if not last: rect(parent, "div", 0, y + 36, w, 1, fills=[T["line"]])

def screen_detail(root, x, y, T):
    p = phone(root, "A2 Карточка заявки", x, y, T["bg"])
    bg_wash(p, T); status_bar(p, T["ink"], UI)
    topbar(p, T, "HST-0412")
    txt(p, "Прод-кластер PostgreSQL для CRM", 20, 104, 26, T["ink"], UI, "SemiBold", width=350, lh=32, ls=-0.5)
    x0 = 20
    w = chip(p, "Новая", x0, 176, 28, T["st"]["CREATED"][0], T["st"]["CREATED"][1], UI, 13, "SemiBold", padx=12, dot=T["st"]["CREATED"][0]); x0 += w + 8
    w = chip(p, "Срочно", x0, 176, 28, T["urgent"][0], T["urgent"][1], UI, 13, "SemiBold", padx=12, icon_name="bolt"); x0 += w + 8
    chip(p, "Создание", x0, 176, 28, T["muted"], None, UI, 13, "Medium", padx=12, stroke=T["line"])
    # config card
    c = card_frame(p, "config", 16, 222, 358, 214, T)
    txt(c, "Конфигурация", 16, 14, 15, T["ink"], UI, "SemiBold")
    tw = (358 - 32 - 16) / 3
    for i, (v, u) in enumerate([("8", "ядер CPU"), ("32", "ГБ памяти"), ("500", "ГБ диск")]):
        t = frame(c, "tile", 16 + i * (tw + 8), 44, tw, 70, fills=[T["bg"]], cornerRadius=14)
        txt(t, v, 12, 9, 28, T["primary"], MONO, "Medium", ls=-1)
        txt(t, u, 12, 46, 12, T["muted"], UI, "Regular")
    inner = frame(c, "kv", 16, 122, 326, 80, fills=[])
    kv(inner, "Операционная система", "Ubuntu 24.04 LTS", 0, T)
    kv(inner, "Приоритет", "Высокий", 40, T, last=True)
    # description
    section_title(p, "Описание", 20, 454, T)
    txt(p, "Кластер Postgres 16 с репликой для нового CRM. Пик нагрузки около 1 200 TPS, резервные копии каждые 6 часов.", 20, 476, 14.5, T["ink"], UI, "Regular", width=350, lh=21)
    x0 = 20
    for tg in ["crm", "postgres", "прод"]:
        w = chip(p, "#" + tg, x0, 548, 26, T["tag"][0], T["tag"][1], UI, 12.5, "Medium", padx=10); x0 += w + 6
    # note
    n = card_frame(p, "note", 16, 592, 358, 104, T, r=16)
    icon(n, "pin", 14, 14, 16, T["violet"], 1.8)
    txt(n, "Анна Волкова", 36, 0, 13, T["ink"], UI, "SemiBold", cy=22)
    txt(n, "5 дек, 14:20", 358 - 16 - 100, 0, 12, T["muted"], UI, "Regular", width=100, align="right", cy=22)
    txt(n, "Согласовано с безопасностью. Для кластера нужен отдельный VLAN и закрытый доступ по SSH.", 16, 40, 14, T["ink"], UI, "Regular", width=326, lh=20)
    # action bar
    bar = frame(p, "actions", 0, 744, 390, 100, fills=[T["surf"]], strokes=[T["line"]], strokeWeight=1, strokeSides=[1, 0, 0, 0], effects=[SHADOW(T["shadow"], -4, 14)])
    b1 = frame(bar, "reject", 16, 14, 112, 50, fills=[], cornerRadius=25, strokes=[T["coral"]], strokeWeight=1.5, strokeAlign="inside")
    txt(b1, "Отклонить", 0, 0, 15, T["coral"], UI, "SemiBold", cx=56, cy=25)
    b2 = frame(bar, "complete", 136, 14, 238, 50, fills=[T["primary"]], cornerRadius=25, effects=[SHADOW("#1E6B7344", 4, 10)])
    icon(b2, "check", 38, 14, 22, T["onprimary"], 2.2)
    txt(b2, "Выполнить заявку", 68, 0, 15, T["onprimary"], UI, "SemiBold", cy=25)
    rect(bar, "home", 390 / 2 - 67, 86, 134, 5, fills=[T["ink"]], cornerRadius=3, opacity=0.35)
    return p

SERVERS = [
    dict(h="srv-web-03", os="Ubuntu 22.04 LTS", res="4 CPU · 8 ГБ · 250 ГБ", ip="10.20.4.13", more="+2", date="28 ноя"),
    dict(h="srv-db-01", os="Ubuntu 24.04 LTS", res="16 CPU · 64 ГБ · 1 ТБ", ip="10.20.2.5", more="+1", date="19 ноя"),
    dict(h="srv-ci-02", os="Debian 12", res="8 CPU · 16 ГБ · 400 ГБ", ip="10.20.7.22", more="", date="11 ноя"),
    dict(h="srv-qa-07", os="Debian 12", res="2 CPU · 4 ГБ · 80 ГБ", ip="10.20.9.41", more="+1", date="2 ноя"),
]

def screen_servers(root, x, y, T):
    p = phone(root, "A3 Серверы", x, y, T["bg"])
    bg_wash(p, T); status_bar(p, T["ink"], UI)
    pearl(p, 20, 54, 30)
    txt(p, "Host App", 58, 0, 15, T["ink"], UI, "SemiBold", cy=69)
    icon_btn(p, "bell", 282, 50, 40, T); avatar(p, 330, 50, 40, T)
    txt(p, "Серверы", 20, 104, 32, T["ink"], UI, "SemiBold", ls=-0.8)
    txt(p, "24 сервера в реестре", 20, 148, 14, T["muted"], UI, "Regular")
    f = frame(p, "search", 16, 184, 358, 46, fills=[T["surf"]], cornerRadius=16, strokes=[T["outline"]], strokeWeight=1, strokeAlign="inside")
    icon(f, "search", 14, 12, 22, T["muted"], 1.7)
    txt(f, "Имя, ОС или IP-адрес", 44, 0, 14, T["muted"], UI, "Regular", cy=23)
    x0 = 16
    for i, l in enumerate(["Все", "Ubuntu", "Debian", "Windows"]):
        on = i == 0
        w = chip(p, l, x0, 244, 34, T["onprimary"] if on else T["ink"], T["primary"] if on else T["surf"], UI, 13.5, "SemiBold" if on else "Medium", padx=14,
                 stroke=None if on else T["line"]); x0 += w + 8
    for i, s in enumerate(SERVERS):
        cy0 = 296 + i * 114
        c = card_frame(p, f"srv {s['h']}", 16, cy0, 358, 102, T)
        t = frame(c, "tile", 14, 14, 48, 48, fills=[{"type": "linearGradient", "stops": [T["ptint"], T["bg"]], "from": [0, 0], "to": [1, 1]}], cornerRadius=14, strokes=[T["line"]], strokeWeight=1, strokeAlign="inside")
        icon(t, "servers", 12, 12, 24, T["primary"], 1.7)
        txt(c, s["h"], 74, 14, 16, T["ink"], MONO, "Medium")
        txt(c, s["os"], 74, 38, 13, T["muted"], UI, "Regular")
        txt(c, s["date"], 358 - 16 - 80 - 18, 16, 12, T["muted"], UI, "Regular", width=80, align="right")
        icon(c, "chev-r", 358 - 16 - 16, 14, 16, T["muted"], 1.8)
        txt(c, s["res"], 16, 0, 13, T["ink"], MONO, "Regular", cy=82)
        more_w = 0
        if s["more"]:
            more_w = chip(c, s["more"], 0, 70, 24, T["primary"], T["ptint"], UI, 12, "SemiBold", padx=8)
            setp(chip.last, x=358 - 16 - more_w)
            more_w += 6
        w = chip(c, s["ip"], 0, 70, 24, T["muted"], T["bg"], MONO, 12, "Regular", padx=9)
        setp(chip.last, x=358 - 16 - more_w - w)
    nav(p, "servers", T)
    return p

T_MUTED = LIGHT["muted"]

def build(root, out_png, out_fig):
    X = init(root)
    pg = X.c("page.list")[0]["id"]
    X.c("page.rename", {"id": pg, "name": "Концепт A — Жемчужница"})
    X.c("page.setBackground", {"id": pg, "color": "#DCD7CF"})
    W, H, GAP, PAD, TOP = 390, 844, 56, 72, 170
    CW = PAD * 2 + 4 * W + 3 * GAP; CH = TOP + H + PAD
    board = frame(None, "Concept A board", 0, 0, CW, CH, fills=["#E9E5DD"])
    txt(board, "A · Жемчужница", PAD, 44, 40, "#14313A", UI, "SemiBold", ls=-1)
    txt(board, "Светлая «перламутровая» тема, мягкие карточки, плавающая навигация. Onest + JetBrains Mono · радиусы 18 / 16 / 999 · сетка 4/8 px", PAD, 100, 17, T_MUTED, UI, "Regular", width=1500)
    labels = ["1 · Заявки (главный экран)", "2 · Карточка заявки (админ)", "3 · Серверы", "4 · Заявки, тёмная тема"]
    scr = [screen_requests, screen_detail, screen_servers, screen_requests]
    thm = [LIGHT, LIGHT, LIGHT, DARK]
    for i in range(4):
        xx = PAD + i * (W + GAP)
        txt(board, labels[i], xx, TOP - 30, 15, "#14313A", UI, "SemiBold")
        scr[i](board, xx, TOP, thm[i])
    X.c("file.save", {"path": out_fig, "overwrite": True})
    export(board, out_png, 2)
    X.close()

if __name__ == "__main__":
    build("/workspace/pearlside-design", "/workspace/pearlside-design/concept-a-zhemchuzhnitsa.png", "/workspace/pearlside-design/concept-a-zhemchuzhnitsa.figcraft")
