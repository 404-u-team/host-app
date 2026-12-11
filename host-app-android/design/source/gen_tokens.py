"""Generate handoff/tokens.json, contrast.md, compose/*.kt and figsrc/pearl_theme.json from palette.py."""
import json, os, re
from palette import PRIM, M3, EXT, EXT1, P
import contrast

OUT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
os.makedirs(OUT + "/compose", exist_ok=True)

def col(h, alpha=None):
    h = h.lstrip("#"); comps = [round(int(h[i:i+2], 16) / 255, 4) for i in (0, 2, 4)]
    v = {"colorSpace": "srgb", "components": comps, "hex": "#" + h.upper()}
    if alpha is not None: v["alpha"] = alpha
    return v
def ref(r): g, s = r.split("."); return "{color.primitive." + g + "." + s + "}"
def dim(v): return {"value": v, "unit": "px"}
def tok(t, v, d=None):
    o = {"$type": t, "$value": v}
    if d: o["$description"] = d
    return o

# ---------- typography ----------
SANS, MONO = "Onest", "JetBrains Mono"
TYPE = {  # name: (family, weight, size, lineHeight, letterSpacing, note)
 "displayLarge": (SANS, 400, 57, 64, -0.25, ""), "displayMedium": (SANS, 400, 45, 52, 0, ""), "displaySmall": (SANS, 400, 36, 44, 0, ""),
 "headlineLarge": (SANS, 600, 32, 40, -0.8, "Заголовок экрана: «Заявки», «Серверы»"),
 "headlineMedium": (SANS, 600, 28, 36, -0.5, ""),
 "headlineSmall": (SANS, 600, 26, 32, -0.5, "Заголовок карточки заявки (до 2 строк)"),
 "titleLarge": (SANS, 600, 22, 28, 0, ""),
 "titleMedium": (SANS, 600, 16, 22, 0, "Название в RequestCard"),
 "titleSmall": (SANS, 600, 15, 20, 0, "Заголовки секций в карточках"),
 "bodyLarge": (SANS, 400, 16, 24, 0, ""),
 "bodyMedium": (SANS, 400, 14, 20, 0, "Описание, заметки, поле поиска"),
 "bodySmall": (SANS, 400, 13, 18, 0, "Мета-текст: ОС, дата"),
 "labelLarge": (SANS, 600, 15, 20, 0, "Кнопки"),
 "labelMedium": (SANS, 600, 13, 16, 0, "Чипы, бейджи, сегменты"),
 "labelSmall": (SANS, 500, 12, 16, 0.2, "Подписи BottomNav, StatsRow. Минимум для текста: 12 sp"),
}
MONO_T = {
 "monoDisplayLarge": (MONO, 500, 54, 60, -2.0, "Число «Всего» в герое аналитики"),
 "monoDisplay": (MONO, 500, 28, 32, -1.0, "Цифры в StatsRow и ConfigTiles"),
 "monoTitle": (MONO, 500, 16, 22, 0, "Hostname в ServerCard"),
 "monoBody": (MONO, 400, 13, 18, 0, "Ресурсы «8 CPU · 32 ГБ · 500 ГБ», IP"),
 "monoLabel": (MONO, 400, 12, 16, 0, "Код заявки HST-0412 в списке"),
 "monoLabelStrong": (MONO, 500, 14, 20, 0, "Код заявки в TopBar"),
}
OVERLINE = (SANS, 600, 13, 16, 0.4, "Подпись секции ВЕРХНИМ РЕГИСТРОМ: «ОПИСАНИЕ»")

SPACING = {"none": 0, "xxs": 2, "xs": 4, "sm": 8, "md": 12, "lg": 16, "xl": 20, "xxl": 24, "xxxl": 32, "huge": 48,
           "screenHorizontal": 16, "cardPadding": 16, "listGap": 12, "sectionGap": 24, "touchTarget": 48}
RADIUS = {"xs": 6, "sm": 10, "tile": 14, "md": 16, "lg": 18, "xl": 28, "full": 999}
RADIUS_NOTE = {"xs": "M3 extraSmall: чекбокс, мелкие метки", "sm": "M3 small: снэкбар, тултип", "tile": "плитки ConfigTiles, иконка ServerCard",
               "md": "M3 medium: поля ввода, FilterButton", "lg": "M3 large: карточки", "xl": "M3 extraLarge: bottom sheet (верхние углы)", "full": "капсулы: кнопки, чипы, сегменты, BottomNav, FAB"}
ELEV = {"level0": 0, "level1": 1, "level2": 3, "level3": 6, "level4": 8, "level5": 12}
SHADOWS = {
 "light": {"card": ("#14313A", 0.08, 0, 4, 12, 0), "nav": ("#14313A", 0.13, 0, 8, 24, 0), "fab": ("#1E6B73", 0.33, 0, 4, 10, 0), "sheet": ("#14313A", 0.16, 0, -4, 24, 0)},
 "dark": {"card": ("#000000", 0.40, 0, 4, 12, 0), "nav": ("#000000", 0.53, 0, 8, 24, 0), "fab": ("#6CC6CD", 0.20, 0, 4, 10, 0), "sheet": ("#000000", 0.55, 0, -4, 24, 0)},
}
DUR = {"short1": 50, "short2": 100, "short3": 150, "short4": 200, "medium1": 250, "medium2": 300, "medium3": 350, "medium4": 400, "long1": 450, "long2": 500}
EASE = {"standard": [0.2, 0, 0, 1], "standardDecelerate": [0, 0, 0, 1], "standardAccelerate": [0.3, 0, 1, 1],
        "emphasizedDecelerate": [0.05, 0.7, 0.1, 1], "emphasizedAccelerate": [0.3, 0, 0.8, 0.15]}

def typo(spec):
    fam, w, s, lh, ls, note = spec
    v = {"fontFamily": "{typography.fontFamily." + ("sans" if fam == SANS else "mono") + "}", "fontSize": dim(s), "fontWeight": w,
         "lineHeight": round(lh / s, 4), "letterSpacing": dim(ls)}
    o = tok("typography", v, note or None); o["$extensions"] = {"dev.pearl.android": {"lineHeightSp": lh, "fontSizeSp": s, "letterSpacingSp": ls}}
    return o

def build_tokens():
    t = {"$description": "Pearl (Host App, концепт A «Жемчужница»). Формат W3C DTCG 2025.10. 1 px = 1 dp/sp на Android."}
    t["color"] = {"primitive": {g: {s: tok("color", col(h)) for s, h in ramp.items()} for g, ramp in PRIM.items()}}
    for mode in ["light", "dark"]:
        m = {"m3": {k: tok("color", ref(v)) for k, v in M3[mode].items()}, "extended": {}}
        for k, (fg, bg) in EXT[mode].items():
            m["extended"][k] = {"content": tok("color", ref(fg)), "container": tok("color", ref(bg))}
        for k, v in EXT1[mode].items():
            m["extended"][k] = tok("color", ref(v))
        m["extended"]["halo"] = tok("gradient", [{"color": ref(EXT1[mode]["haloStart"]), "position": 0}, {"color": ref(EXT1[mode]["haloEnd"]), "position": 1}],
                                    "Перламутровый ореол: вертикальный градиент в верхних 320 dp экрана поверх background")
        t["color"][mode] = m
    t["typography"] = {"fontFamily": {"sans": tok("fontFamily", [SANS, "sans-serif"]), "mono": tok("fontFamily", [MONO, "monospace"])},
                       "m3": {k: typo(v) for k, v in TYPE.items()}, "mono": {k: typo(v) for k, v in MONO_T.items()}, "overline": typo(OVERLINE)}
    t["typography"]["overline"]["$extensions"]["dev.pearl.android"]["textCase"] = "upper"
    t["spacing"] = {k: tok("dimension", dim(v)) for k, v in SPACING.items()}
    t["radius"] = {k: tok("dimension", dim(v), RADIUS_NOTE[k]) for k, v in RADIUS.items()}
    t["elevation"] = {k: tok("dimension", dim(v)) for k, v in ELEV.items()}
    t["shadow"] = {mode: {k: tok("shadow", {"color": col(c, a), "offsetX": dim(x), "offsetY": dim(y), "blur": dim(b), "spread": dim(s)})
                          for k, (c, a, x, y, b, s) in d.items()} for mode, d in SHADOWS.items()}
    t["motion"] = {"duration": {k: tok("duration", {"value": v, "unit": "ms"}) for k, v in DUR.items()},
                   "easing": {k: tok("cubicBezier", v) for k, v in EASE.items()}}
    json.dump(t, open(OUT + "/tokens.json", "w"), ensure_ascii=False, indent=2)

def build_contrast():
    rows, fails = contrast.report()
    L = ["# Контраст цветовых пар (WCAG 2.2 AA)", "",
         "Проверено скриптом `source/contrast.py` по значениям из `tokens.json`. Порог: 4.5:1 для обычного текста, 3:1 для крупного текста (≥ 24 sp или ≥ 18.5 sp жирным) и UI-границ.",
         f"Всего пар: {len(rows)}, не проходят: {len(fails)}.", "",
         "Изменения после проверки: `ink.40` (`onSurfaceVariant`, вторичный текст) `#566B72 → #4E6268`. На `surfaceVariant` / `segmentTrack` / ореоле было 4.26–4.39. Добавлен `outline` `#7E8A8C` (3.6:1 на белом) для границ полей и OutlineButton: прежняя линия `#E2DDD3` (1.3:1) осталась только декоративной (`outlineVariant`).", ""]
    for mode in ["light", "dark"]:
        L += [f"## {'Светлая' if mode == 'light' else 'Тёмная'} тема", "", "| Текст / элемент | Цвет | Фон | Цвет фона | Контраст | Порог | ОК |", "|---|---|---|---|---:|---:|:-:|"]
        for r in rows:
            if r[0] != mode: continue
            L.append(f"| {r[1]} | `{P(r[2])}` | {r[3]} | `{P(r[4])}` | {r[6]:.2f} | {r[7]} | {'✅' if r[8] else '❌'} |")
        L.append("")
    open(OUT + "/contrast.md", "w").write("\n".join(L))
    return len(rows), len(fails)

def camel(g, s):
    s2 = {"wash": "Wash", "washDark": "WashDark"}.get(s, s)
    return g[0].upper() + g[1:] + s2
def kc(h, a="FF"): return f"Color(0x{a}{h.lstrip('#').upper()})"

def build_kotlin():
    pkg = "dev.hostapp.mobile.core.ui.theme"
    hdr = f"// Сгенерировано из tokens.json (source/gen_tokens.py). Не править вручную: меняйте токены.\npackage {pkg}\n\n"
    # Color.kt
    c = [hdr + "import androidx.compose.material3.darkColorScheme\nimport androidx.compose.material3.lightColorScheme\nimport androidx.compose.runtime.Immutable\nimport androidx.compose.runtime.staticCompositionLocalOf\nimport androidx.compose.ui.graphics.Color\n",
         "/** Примитивы палитры (color.primitive.*). */", "object PearlPalette {"]
    for g, ramp in PRIM.items():
        for s, h in ramp.items(): c.append(f"    val {camel(g, s)} = {kc(h)}")
    c.append("}\n")
    for mode, fn in [("light", "lightColorScheme"), ("dark", "darkColorScheme")]:
        c.append(f"val Pearl{mode.capitalize()}ColorScheme = {fn}(")
        for k, v in M3[mode].items(): c.append(f"    {k} = PearlPalette.{camel(*v.split('.'))},")
        c.append(")\n")
    c.append("/** Пара «контент / контейнер» для бейджей и индикаторов. */\n@Immutable\ndata class PearlPair(val content: Color, val container: Color)\n")
    c.append("@Immutable\ndata class PearlExtendedColors(")
    for k in EXT["light"]: c.append(f"    val {k}: PearlPair,")
    for k in EXT1["light"]: c.append(f"    val {k}: Color,")
    c.append(")\n")
    for mode in ["light", "dark"]:
        c.append(f"val Pearl{mode.capitalize()}Extended = PearlExtendedColors(")
        for k, (fg, bg) in EXT[mode].items(): c.append(f"    {k} = PearlPair(PearlPalette.{camel(*fg.split('.'))}, PearlPalette.{camel(*bg.split('.'))}),")
        for k, v in EXT1[mode].items(): c.append(f"    {k} = PearlPalette.{camel(*v.split('.'))},")
        c.append(")\n")
    c.append("val LocalPearlColors = staticCompositionLocalOf { PearlLightExtended }\n")
    open(OUT + "/compose/Color.kt", "w").write("\n".join(c))

    # Type.kt
    W = {400: "FontWeight.Normal", 500: "FontWeight.Medium", 600: "FontWeight.SemiBold", 700: "FontWeight.Bold"}
    def ts(spec, upper=False):
        fam, w, s, lh, ls, _ = spec
        f = "OnestFamily" if fam == SANS else "JetBrainsMonoFamily"
        return f"TextStyle(fontFamily = {f}, fontWeight = {W[w]}, fontSize = {s}.sp, lineHeight = {lh}.sp, letterSpacing = {ls}.sp)"
    ty = [hdr + "import androidx.compose.material3.Typography\nimport androidx.compose.runtime.Immutable\nimport androidx.compose.runtime.staticCompositionLocalOf\nimport androidx.compose.ui.text.TextStyle\nimport androidx.compose.ui.text.font.Font\nimport androidx.compose.ui.text.font.FontFamily\nimport androidx.compose.ui.text.font.FontWeight\nimport androidx.compose.ui.unit.sp\nimport dev.hostapp.mobile.R // замените на R вашего app-модуля\n",
          "// Файлы лежат в app/src/main/res/font/ (см. README.md, раздел «Шрифты»).",
          "val OnestFamily = FontFamily(\n    Font(R.font.onest_regular, FontWeight.Normal),\n    Font(R.font.onest_medium, FontWeight.Medium),\n    Font(R.font.onest_semibold, FontWeight.SemiBold),\n    Font(R.font.onest_bold, FontWeight.Bold),\n)\n",
          "val JetBrainsMonoFamily = FontFamily(\n    Font(R.font.jetbrains_mono_regular, FontWeight.Normal),\n    Font(R.font.jetbrains_mono_medium, FontWeight.Medium),\n)\n",
          "val PearlTypography = Typography("]
    for k, v in TYPE.items(): ty.append(f"    {k} = {ts(v)},")
    ty.append(")\n")
    ty.append("/** Моноширинные стили для кодов, IP и цифр + overline для подписей секций. */\n@Immutable\ndata class PearlMonoTypography(")
    for k in MONO_T: ty.append(f"    val {k}: TextStyle,")
    ty.append("    val overline: TextStyle,\n)\n")
    ty.append("val PearlMono = PearlMonoTypography(")
    for k, v in MONO_T.items(): ty.append(f"    {k} = {ts(v)},")
    ty.append(f"    overline = {ts(OVERLINE)}, // выводить через text.uppercase()\n)\n")
    ty.append("val LocalPearlMono = staticCompositionLocalOf { PearlMono }\n")
    open(OUT + "/compose/Type.kt", "w").write("\n".join(ty))

    # Shape.kt
    sh = hdr + "import androidx.compose.foundation.shape.CircleShape\nimport androidx.compose.foundation.shape.RoundedCornerShape\nimport androidx.compose.material3.Shapes\nimport androidx.compose.ui.unit.dp\n\n"
    sh += "object PearlRadius {\n" + "\n".join(f"    val {k} = {v}.dp // {RADIUS_NOTE[k]}" for k, v in RADIUS.items() if k != "full") + "\n}\n\n"
    sh += f"val PearlShapes = Shapes(\n    extraSmall = RoundedCornerShape(PearlRadius.xs),\n    small = RoundedCornerShape(PearlRadius.sm),\n    medium = RoundedCornerShape(PearlRadius.md),\n    large = RoundedCornerShape(PearlRadius.lg),\n    extraLarge = RoundedCornerShape(PearlRadius.xl),\n)\n\n"
    sh += "/** Готовые формы компонентов. */\nobject PearlShape {\n    val tile = RoundedCornerShape(PearlRadius.tile)\n    val card = RoundedCornerShape(PearlRadius.lg)\n    val field = RoundedCornerShape(PearlRadius.md)\n    val pill = CircleShape\n    val sheet = RoundedCornerShape(topStart = PearlRadius.xl, topEnd = PearlRadius.xl)\n}\n"
    open(OUT + "/compose/Shape.kt", "w").write(sh)

    # Spacing.kt
    sp = hdr + "import androidx.compose.runtime.Immutable\nimport androidx.compose.runtime.staticCompositionLocalOf\nimport androidx.compose.ui.unit.Dp\nimport androidx.compose.ui.unit.dp\n\n"
    sp += "/** Отступы по сетке 4/8 dp (spacing.* в tokens.json). */\n@Immutable\ndata class PearlSpacing(\n" + "\n".join(f"    val {k}: Dp = {v}.dp," for k, v in SPACING.items()) + "\n)\n\n"
    sp += "/** Уровни elevation (elevation.*). Тени в светлой теме рисуются цветом ink, см. PearlShadows. */\n@Immutable\ndata class PearlElevation(\n" + "\n".join(f"    val {k}: Dp = {v}.dp," for k, v in ELEV.items()) + "\n)\n\n"
    sp += "val LocalPearlSpacing = staticCompositionLocalOf { PearlSpacing() }\nval LocalPearlElevation = staticCompositionLocalOf { PearlElevation() }\n"
    open(OUT + "/compose/Spacing.kt", "w").write(sp)

    # Motion.kt (extra)
    mo = hdr + "import androidx.compose.animation.core.CubicBezierEasing\n\n/** motion.* из tokens.json. Длительности в мс. */\nobject PearlMotion {\n"
    mo += "\n".join(f"    const val {k} = {v}" for k, v in DUR.items()) + "\n\n"
    mo += "\n".join(f"    val {k} = CubicBezierEasing({a}f, {b}f, {c_}f, {d}f)" for k, (a, b, c_, d) in EASE.items()) + "\n}\n"
    open(OUT + "/compose/Motion.kt", "w").write(mo)

    # Theme.kt
    th = hdr + """import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/**
 * Тема Pearl («Жемчужница»). Dynamic color намеренно не используется: бренд должен
 * выглядеть одинаково на всех устройствах. Не подключайте dynamicLightColorScheme().
 */
@Composable
fun PearlTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) PearlDarkColorScheme else PearlLightColorScheme
    val extended = if (darkTheme) PearlDarkExtended else PearlLightExtended
    CompositionLocalProvider(
        LocalPearlColors provides extended,
        LocalPearlSpacing provides PearlSpacing(),
        LocalPearlElevation provides PearlElevation(),
        LocalPearlMono provides PearlMono,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PearlTypography,
            shapes = PearlShapes,
            content = content,
        )
    }
}

/** Доступ к расширенным токенам: PearlTheme.colors.statusNew, PearlTheme.spacing.lg, PearlTheme.mono.monoBody. */
object PearlTheme {
    val colors: PearlExtendedColors
        @Composable @ReadOnlyComposable get() = LocalPearlColors.current
    val spacing: PearlSpacing
        @Composable @ReadOnlyComposable get() = LocalPearlSpacing.current
    val elevation: PearlElevation
        @Composable @ReadOnlyComposable get() = LocalPearlElevation.current
    val mono: PearlMonoTypography
        @Composable @ReadOnlyComposable get() = LocalPearlMono.current
}
"""
    open(OUT + "/compose/Theme.kt", "w").write(th)

def build_fig_theme():
    def mk(mode):
        m = {k: P(v) for k, v in M3[mode].items()}; e = {k: (P(a), P(b)) for k, (a, b) in EXT[mode].items()}; x = {k: P(v) for k, v in EXT1[mode].items()}
        return dict(name=mode, bg=m["background"], wash=x["haloStart"], surf=x["card"], seg=x["segmentTrack"], sel=x["segmentSelected"], line=m["outlineVariant"],
                    outline=m["outline"], ink=m["onSurface"], muted=m["onSurfaceVariant"], primary=m["primary"], onprimary=m["onPrimary"], coral=m["error"],
                    ptint=x["navIndicator"], shadow="#14313A14" if mode == "light" else "#00000066", violet=x["accentNumber"], skel=x["skeleton"], skelhi=x["skeletonHighlight"],
                    inv=m["inverseSurface"], oninv=m["inverseOnSurface"], invprim=m["inversePrimary"], errc=m["errorContainer"], onerrc=m["onErrorContainer"],
                    st={"CREATED": e["statusNew"], "APPROVED": e["statusInProgress"], "COMPLETED": e["statusDone"], "REJECTED": e["statusRejected"], "CANCELLED": e["statusCancelled"]},
                    urgent=e["urgent"], tag=e["tag"], ext=e, m3=m, x=x)
    json.dump({"light": mk("light"), "dark": mk("dark")}, open(os.path.dirname(__file__) + "/pearl_theme.json", "w"), ensure_ascii=False, indent=1)

if __name__ == "__main__":
    build_tokens(); n, f = build_contrast(); build_kotlin(); build_fig_theme()
    print("pairs", n, "fails", f)
