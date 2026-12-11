# Pearl: дизайн-пакет для Android (Host App, концепт A «Жемчужница»)

Пакет для разработчика мобильного клиента Host App (Kotlin, Jetpack Compose, Material 3, см. `ДИЗАЙН.md` в проекте).
Выбран концепт A «Жемчужница». К нему добавлены индикатор состояния API и плотный список для админа, а из концепта B взяты только
приёмы, которые улучшают читаемость: цветная полоса статуса, тип заявки цветом, минимальный размер текста 12 sp, моноширинные коды.

Вкладка «Аналитика» спроектирована отдельно в направлении A «Сводка» (раздел 9 стайлгайда): герой «Всего», четыре плитки,
три разбивки карточками. Задача — `BRIEF.md`, данные для макетов — `content.json`.

## В каком порядке читать

1. `../concept-a-zhemchuzhnitsa.png` — общий вид: главный экран, карточка заявки, серверы, тёмная тема.
2. `STYLEGUIDE.md` — принципы, компоненты (анатомия, размеры, токены, состояния), сетка, движение, доступность, иконки, тексты. Аналитика — раздел 9.
3. `components.png` / `components.figcraft` — лист компонентов со состояниями в светлой и тёмной теме, палитра, типографика, иконки.
4. `states.png` / `states.figcraft` — экраны состояний: скелетон, пустой список, ошибка сети, открытый FilterSheet, плотный админ-список в тёмной теме.
5. `concept/analytics-a-svodka.png` / `.figcraft` — выбранное направление аналитики: данные, прокрутка, тёмная тема, состояние 403.
   `concept/analytics-b-pult.png` и `concept/analytics-c-otchet.png` — отклонённые направления, оставлены для истории.
6. `analytics-components.png` / `.figcraft` — компоненты аналитики в светлой и тёмной теме: кнопка обновления, плитки, строки разбивок, снэкбар, нет прав.
7. `analytics-states.png` / `.figcraft` — состояния аналитики: скелетон, пусто, ошибка обновления, средний CPU без данных, шрифт 200 %.
8. `tokens.json` — все значения в формате W3C Design Tokens (DTCG 2025.10: `$value`, `$type`).
9. `contrast.md` — проверка контраста всех пар текст/фон (WCAG AA), 158 пар, все проходят.
10. `compose/` — готовые файлы темы. Скопируйте их в `core/ui/theme/`:
   - `Color.kt` — примитивы `PearlPalette`, `PearlLightColorScheme` и `PearlDarkColorScheme` (все роли M3), `PearlExtendedColors` (статусы, срочность, типы, API, ореол…);
   - `Type.kt` — `PearlTypography` (шкала M3 на Onest) и `PearlMono` (JetBrains Mono для кодов, IP и цифр, плюс overline);
   - `Shape.kt` — `PearlShapes` (M3) и `PearlShape` (card, tile, field, pill, sheet);
   - `Spacing.kt` — `PearlSpacing` и `PearlElevation` через CompositionLocal;
   - `Motion.kt` — длительности и easing;
   - `Theme.kt` — `PearlTheme { }` и аксессоры `PearlTheme.colors / spacing / elevation / mono`. Dynamic color отключён намеренно.
   
   Пакет в файлах — `dev.hostapp.mobile.core.ui.theme`. Замените его и импорт `dev.hostapp.mobile.R` в `Type.kt` на свои.
8. `source/` — генераторы: `palette.py` (единственный источник цветов), `gen_tokens.py` (собирает `tokens.json`, `contrast.md` и `compose/*.kt`), `contrast.py`, скрипты мокапов FigCraft.
   Чтобы поменять цвет: правка в `palette.py` → `python3 gen_tokens.py` → проверить `contrast.md` → пересобрать мокапы (`python3 handoff_figs.py`, `python3 concept_a.py`).
   Аналитика: `python3 analytics_concepts.py` (три направления, `concept/analytics-*.png`) и `python3 analytics_handoff.py` (компоненты и состояния, `analytics-components.png`, `analytics-states.png`). Оба скрипта читают `content.json` и запускаются из `design/source`.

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
- Аналитика: `averageCpu = null` показывается как «—», а не «0». Разбивки включают архивные заявки и в сумме дают «Всего».
- Спиннер и шиммер в макетах статичны; движение описано в `STYLEGUIDE.md`, раздел 9.5.

## Open questions (Открытые вопросы)

- **Права на аналитику.** ТЗ: ADMIN видит всё, остальные — только свои. OpenAPI: `/api/analytics/summary` помечен «только ADMIN». Дизайн покрывает оба случая (ADMIN-сводка и экран «Недостаточно прав», раздел 9.1). Нужно решение бэкенда: открывать эндпоинт остальным ролям с фильтром по владельцу или оставить 403.
- **Названия ОС.** Подписи берутся из `name` справочника (`/api/references`). Если справочник не загружен, показываем код (`DEBIAN12`); пустой ключ — «Без справочника». Нужно подтвердить, что `byReference` всегда отдаёт коды, а не готовые подписи.
- **Отметка времени.** «Обновлено в 10:42» — локальное время клиента на момент ответа. Если бэкенд вернёт `generatedAt`, показывать его.
- **Период.** Фильтра по датам нет, экран всегда «за всё время». Если появится — это отдельная задача, текущая сетка его не предусматривает.

## Ограничения

- `source/palette.py` — источник цветов, а не `palette.json`: пакет Pearl сложился раньше шаблона и использует tiers `color.primitive / light / dark`. Генератор `tokens.json`, `contrast.md` и `compose/*.kt` — один и тот же `gen_tokens.py`.
- `tokens.css` и `concepts.png` в корне не создавались: пакет только для Android, а обзорные макеты лежат в `concept/`. Общий линтер шаблона ждёт эти файлы и tiers `semantic / component` — расхождение осознанное, значения от этого не меняются.
- Шрифты в репозиторий не положены: ссылки и имена файлов — в разделе «Шрифты».
- Сгенерированный Kotlin не собирался в Android-проекте; проверен только синтаксис.
