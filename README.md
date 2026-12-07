# Host App (Android)

Мобильный клиент Host App для Android: Kotlin, Jetpack Compose, Material 3, тема «Жемчужница» (`PearlTheme`). Пакет `dev.hostapp.mobile`.

Сейчас в репозитории только этап 0: каркас, тема, шрифты и заглушка стартового экрана. Репозиторий локальный, remote нет.

## Сборка

На этом компьютере окружение уже стоит:

```sh
source /home/box/opt/android-env.sh
./gradlew assembleDebug testDebugUnitTest
```

Скриншоты заглушки (светлая и тёмная тема) пишутся в `app/src/test/screenshots/`. Чтобы перезаписать эталоны:

```sh
./gradlew recordRoborazziDebug
```

## Подключение к бэкенду

В debug `BASE_URL` равен `http://10.0.2.2:8080/` (локальный бэкенд с эмулятора). Cleartext разрешён только в debug и только для `10.0.2.2`, `localhost` и `127.0.0.1`.

## Шрифты

Onest и JetBrains Mono лежат в `app/src/main/res/font/`, лицензии SIL OFL 1.1 — в `licenses/`.

minSdk 26, targetSdk 35, compileSdk 37.2 (так требуют актуальные библиотеки Compose).
