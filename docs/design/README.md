# Pearl: дизайн-пакет для Android (Host App, концепт A «Жемчужница»)

Пакет для разработчика мобильного клиента Host App (Kotlin, Jetpack Compose, Material 3, см. `ДИЗАЙН.md` в проекте).
Выбран концепт A «Жемчужница». К нему добавлены индикатор состояния API и плотный список для админа, а из концепта B взяты только
приёмы, которые улучшают читаемость: цветная полоса статуса, тип заявки цветом, минимальный размер текста 12 sp, моноширинные коды.

## В каком порядке читать

1. `../concept-a-zhemchuzhnitsa.png` — общий вид: главный экран, карточка заявки, серверы, тёмная тема.
2. `STYLEGUIDE.md` — принципы, компоненты (анатомия, размеры, токены, состояния), сетка, движение, доступность, иконки, тексты.
3. `components.png` / `components.figcraft` — лист компонентов со состояниями в светлой и тёмной теме, палитра, типографика, иконки.
4. `states.png` / `states.figcraft` — экраны состояний: скелетон, пустой список, ошибка сети, открытый FilterSheet, плотный админ-список в тёмной теме.
5. `tokens.json` — все значения в формате W3C Design Tokens (DTCG 2025.10: `$value`, `$type`).
6. `contrast.md` — проверка контраста всех пар текст/фон (WCAG AA), 152 пары, все проходят.
7. `compose/` — готовые файлы темы. Скопируйте их в `core/ui/theme/`:
   - `Color.kt` — примитивы `PearlPalette`, `PearlLightColorScheme` и `PearlDarkColorScheme` (все роли M3), `PearlExtendedColors` (статусы, срочность, типы, API, ореол…);
   - `Type.kt` — `PearlTypography` (шкала M3 на Onest) и `PearlMono` (JetBrains Mono для кодов, IP и цифр, плюс overline);
   - `Shape.kt` — `PearlShapes` (M3) и `PearlShape` (card, tile, field, pill, sheet);
   - `Spacing.kt` — `PearlSpacing` и `PearlElevation` через CompositionLocal;
   - `Motion.kt` — длительности и easing;
   - `Theme.kt` — `PearlTheme { }` и аксессоры `PearlTheme.colors / spacing / elevation / mono`. Dynamic color отключён намеренно.
   
   Пакет в файлах — `dev.hostapp.mobile.core.ui.theme`. Замените его и импорт `dev.hostapp.mobile.R` в `Type.kt` на свои.
8. `source/` — генераторы: `palette.py` (единственный источник цветов), `gen_tokens.py` (собирает `tokens.json`, `contrast.md` и `compose/*.kt`), `contrast.py`, скрипты мокапов FigCraft.
   Чтобы поменять цвет: правка в `palette.py` → `python3 gen_tokens.py` → проверить `contrast.md` → пересобрать мокапы (`python3 handoff_figs.py`, `python3 concept_a.py`).

## Шрифты (res/font)

Оба шрифта распространяются под SIL Open Font License 1.1 и поддерживают кириллицу. Имена файлов в `app/src/main/res/font/`:

| Файл | Откуда |
|---|---|
| `onest_regular.ttf`, `onest_medium.ttf`, `onest_semibold.ttf`, `onest_bold.ttf` | Onest: https://fonts.google.com/specimen/Onest (Download family → `static/Onest-Regular.ttf` и т. д.) или https://github.com/simpals/onest |
| `jetbrains_mono_regular.ttf`, `jetbrains_mono_medium.ttf` | JetBrains Mono: https://github.com/JetBrains/JetBrainsMono/releases (`fonts/ttf/JetBrainsMono-Regular.ttf`, `-Medium.ttf`) или https://fonts.google.com/specimen/JetBrains+Mono |

Переименуйте файлы в нижний регистр с подчёркиваниями, как в таблице. Можно использовать и Downloadable Fonts (`GoogleFont("Onest")`), но тогда первый запуск пройдёт с системным шрифтом.

## Подключение

```kotlin
setContent {
    PearlTheme {            // светлая или тёмная по системе
        HostAppNavHost()
    }
}

// в компонентах
Text("HST-0412", style = PearlTheme.mono.monoLabel, color = MaterialTheme.colorScheme.onSurfaceVariant)
val st = PearlTheme.colors.statusNew   // st.content / st.container
Spacer(Modifier.height(PearlTheme.spacing.listGap))
```

## Примечания

- `APPROVED` подписан «Одобрена», как в вебе (`statusInProgress`, решение от 2026-12-07). Бэкенд в этот статус пока не переводит.
- Размеры в `tokens.json` записаны в `px` (так требует DTCG) и означают dp/sp: 1 px = 1 dp.
- Синтаксис Kotlin проверен `kotlinc` 2.1 без зависимостей Compose: синтаксических ошибок нет, остались только неразрешённые ссылки на androidx. Полная сборка в Android-проекте не проводилась.
