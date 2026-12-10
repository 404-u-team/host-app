# Контраст цветовых пар (WCAG 2.2 AA)

Проверено скриптом `figsrc/contrast.py` по значениям из `tokens.json`. Порог: 4.5:1 для обычного текста, 3:1 для крупного текста (≥ 24 sp или ≥ 18.5 sp жирным) и UI-границ.
Всего пар: 152, не проходят: 0.

Изменения после проверки: `ink.40` (`onSurfaceVariant`, вторичный текст) `#566B72 → #4E6268`. На `surfaceVariant` / `segmentTrack` / ореоле было 4.26–4.39. Добавлен `outline` `#7E8A8C` (3.6:1 на белом) для границ полей и OutlineButton: прежняя линия `#E2DDD3` (1.3:1) осталась только декоративной (`outlineVariant`).

## Светлая тема

| Текст / элемент | Цвет | Фон | Цвет фона | Контраст | Порог | ОК |
|---|---|---|---|---:|---:|:-:|
| onPrimary | `#FFFFFF` | primary | `#1E6B73` | 6.17 | 4.5 | ✅ |
| onPrimaryContainer | `#0D3F46` | primaryContainer | `#DAEEF0` | 9.62 | 4.5 | ✅ |
| onSecondary | `#FFFFFF` | secondary | `#4E6268` | 6.42 | 4.5 | ✅ |
| onSecondaryContainer | `#14313A` | secondaryContainer | `#E8E3DA` | 10.74 | 4.5 | ✅ |
| onTertiary | `#FFFFFF` | tertiary | `#4B3FB0` | 7.96 | 4.5 | ✅ |
| onTertiaryContainer | `#4B3FB0` | tertiaryContainer | `#E9E4F7` | 6.41 | 4.5 | ✅ |
| onBackground | `#14313A` | background | `#F3F0EA` | 12.07 | 4.5 | ✅ |
| onSurface | `#14313A` | surface | `#F3F0EA` | 12.07 | 4.5 | ✅ |
| onSurfaceVariant | `#4E6268` | surfaceVariant | `#E8E3DA` | 5.02 | 4.5 | ✅ |
| onError | `#FFFFFF` | error | `#B73A27` | 5.76 | 4.5 | ✅ |
| onErrorContainer | `#A7342A` | errorContainer | `#F8E3DE` | 5.38 | 4.5 | ✅ |
| onSurface | `#14313A` | surfaceContainerLowest | `#FFFFFF` | 13.72 | 4.5 | ✅ |
| onSurface | `#14313A` | surfaceContainerLow | `#FFFFFF` | 13.72 | 4.5 | ✅ |
| onSurface | `#14313A` | surfaceContainer | `#F9F7F3` | 12.83 | 4.5 | ✅ |
| onSurface | `#14313A` | surfaceContainerHigh | `#EEEAE3` | 11.45 | 4.5 | ✅ |
| onSurface | `#14313A` | surfaceContainerHighest | `#E8E3DA` | 10.74 | 4.5 | ✅ |
| onSurface | `#14313A` | surfaceBright | `#F9F7F3` | 12.83 | 4.5 | ✅ |
| onSurface | `#14313A` | surfaceDim | `#E8E3DA` | 10.74 | 4.5 | ✅ |
| onSurface | `#14313A` | card | `#FFFFFF` | 13.72 | 4.5 | ✅ |
| onSurface | `#14313A` | segmentTrack | `#E8E3DA` | 10.74 | 4.5 | ✅ |
| onSurface | `#14313A` | haloStart | `#E4DDF3` | 10.41 | 4.5 | ✅ |
| onSurfaceVariant | `#4E6268` | surfaceContainerLowest | `#FFFFFF` | 6.42 | 4.5 | ✅ |
| onSurfaceVariant | `#4E6268` | surfaceContainerLow | `#FFFFFF` | 6.42 | 4.5 | ✅ |
| onSurfaceVariant | `#4E6268` | surfaceContainer | `#F9F7F3` | 6.00 | 4.5 | ✅ |
| onSurfaceVariant | `#4E6268` | surfaceContainerHigh | `#EEEAE3` | 5.35 | 4.5 | ✅ |
| onSurfaceVariant | `#4E6268` | surfaceContainerHighest | `#E8E3DA` | 5.02 | 4.5 | ✅ |
| onSurfaceVariant | `#4E6268` | surfaceBright | `#F9F7F3` | 6.00 | 4.5 | ✅ |
| onSurfaceVariant | `#4E6268` | surfaceDim | `#E8E3DA` | 5.02 | 4.5 | ✅ |
| onSurfaceVariant | `#4E6268` | card | `#FFFFFF` | 6.42 | 4.5 | ✅ |
| onSurfaceVariant | `#4E6268` | segmentTrack | `#E8E3DA` | 5.02 | 4.5 | ✅ |
| onSurfaceVariant | `#4E6268` | haloStart | `#E4DDF3` | 4.87 | 4.5 | ✅ |
| onSurface | `#14313A` | segmentSelected | `#FFFFFF` | 13.72 | 4.5 | ✅ |
| primary | `#1E6B73` | card | `#FFFFFF` | 6.17 | 4.5 | ✅ |
| primary | `#1E6B73` | navIndicator | `#DAEEF0` | 5.13 | 4.5 | ✅ |
| primary | `#1E6B73` | background | `#F3F0EA` | 5.42 | 4.5 | ✅ |
| error | `#B73A27` | card | `#FFFFFF` | 5.76 | 4.5 | ✅ |
| error | `#B73A27` | background | `#F3F0EA` | 5.06 | 4.5 | ✅ |
| tertiary | `#4B3FB0` | card | `#FFFFFF` | 7.96 | 4.5 | ✅ |
| accentNumber | `#4B3FB0` | card | `#FFFFFF` | 7.96 | 3.0 | ✅ |
| onPrimary | `#FFFFFF` | primaryPressed | `#0D3F46` | 11.56 | 4.5 | ✅ |
| outline | `#7E8A8C` | card | `#FFFFFF` | 3.56 | 3.0 | ✅ |
| outline | `#7E8A8C` | background | `#F3F0EA` | 3.13 | 3.0 | ✅ |
| primary(FAB) | `#1E6B73` | navBar | `#FFFFFF` | 6.17 | 3.0 | ✅ |
| inversePrimary | `#6CC6CD` | inverseSurface | `#12262D` | 7.90 | 4.5 | ✅ |
| statusNew | `#4B3FB0` | statusNewContainer | `#E9E4F7` | 6.41 | 4.5 | ✅ |
| statusNew | `#4B3FB0` | card | `#FFFFFF` | 7.96 | 4.5 | ✅ |
| statusInProgress | `#2E5FA8` | statusInProgressContainer | `#E0EAF8` | 5.21 | 4.5 | ✅ |
| statusInProgress | `#2E5FA8` | card | `#FFFFFF` | 6.33 | 4.5 | ✅ |
| statusDone | `#1F6B47` | statusDoneContainer | `#DDF0E6` | 5.44 | 4.5 | ✅ |
| statusDone | `#1F6B47` | card | `#FFFFFF` | 6.46 | 4.5 | ✅ |
| statusRejected | `#A7342A` | statusRejectedContainer | `#F8E3DE` | 5.38 | 4.5 | ✅ |
| statusRejected | `#A7342A` | card | `#FFFFFF` | 6.63 | 4.5 | ✅ |
| statusCancelled | `#5B686D` | statusCancelledContainer | `#E9E6E0` | 4.62 | 4.5 | ✅ |
| statusCancelled | `#5B686D` | card | `#FFFFFF` | 5.76 | 4.5 | ✅ |
| urgent | `#A7342A` | urgentContainer | `#F8E3DE` | 5.38 | 4.5 | ✅ |
| urgent | `#A7342A` | card | `#FFFFFF` | 6.63 | 4.5 | ✅ |
| priorityHigh | `#A7342A` | priorityHighContainer | `#F8E3DE` | 5.38 | 4.5 | ✅ |
| priorityHigh | `#A7342A` | card | `#FFFFFF` | 6.63 | 4.5 | ✅ |
| priorityStandard | `#5B686D` | priorityStandardContainer | `#E9E6E0` | 4.62 | 4.5 | ✅ |
| priorityStandard | `#5B686D` | card | `#FFFFFF` | 5.76 | 4.5 | ✅ |
| typeCreate | `#1E6B73` | typeCreateContainer | `#DAEEF0` | 5.13 | 4.5 | ✅ |
| typeCreate | `#1E6B73` | card | `#FFFFFF` | 6.17 | 4.5 | ✅ |
| typeChange | `#7D5300` | typeChangeContainer | `#FBEFD6` | 5.92 | 4.5 | ✅ |
| typeChange | `#7D5300` | card | `#FFFFFF` | 6.75 | 4.5 | ✅ |
| typeCancel | `#A7342A` | typeCancelContainer | `#F8E3DE` | 5.38 | 4.5 | ✅ |
| typeCancel | `#A7342A` | card | `#FFFFFF` | 6.63 | 4.5 | ✅ |
| apiOnline | `#1F6B47` | apiOnlineContainer | `#DDF0E6` | 5.44 | 4.5 | ✅ |
| apiOnline | `#1F6B47` | card | `#FFFFFF` | 6.46 | 4.5 | ✅ |
| apiDegraded | `#7D5300` | apiDegradedContainer | `#FBEFD6` | 5.92 | 4.5 | ✅ |
| apiDegraded | `#7D5300` | card | `#FFFFFF` | 6.75 | 4.5 | ✅ |
| apiOffline | `#A7342A` | apiOfflineContainer | `#F8E3DE` | 5.38 | 4.5 | ✅ |
| apiOffline | `#A7342A` | card | `#FFFFFF` | 6.63 | 4.5 | ✅ |
| apiChecking | `#4E6268` | apiCheckingContainer | `#E8E3DA` | 5.02 | 4.5 | ✅ |
| apiChecking | `#4E6268` | card | `#FFFFFF` | 6.42 | 4.5 | ✅ |
| tag | `#1F6B47` | tagContainer | `#DDF0E6` | 5.44 | 4.5 | ✅ |
| tag | `#1F6B47` | card | `#FFFFFF` | 6.46 | 4.5 | ✅ |

## Тёмная тема

| Текст / элемент | Цвет | Фон | Цвет фона | Контраст | Порог | ОК |
|---|---|---|---|---:|---:|:-:|
| onPrimary | `#062A2F` | primary | `#6CC6CD` | 7.68 | 4.5 | ✅ |
| onPrimaryContainer | `#BDE6E9` | primaryContainer | `#1D3C46` | 8.76 | 4.5 | ✅ |
| onSecondary | `#0B1A20` | secondary | `#93ABB0` | 7.35 | 4.5 | ✅ |
| onSecondaryContainer | `#E9F1EF` | secondaryContainer | `#1D3C46` | 10.24 | 4.5 | ✅ |
| onTertiary | `#2B2850` | tertiary | `#C3BAFF` | 7.74 | 4.5 | ✅ |
| onTertiaryContainer | `#C3BAFF` | tertiaryContainer | `#2B2850` | 7.74 | 4.5 | ✅ |
| onBackground | `#E9F1EF` | background | `#0B1A20` | 15.47 | 4.5 | ✅ |
| onSurface | `#E9F1EF` | surface | `#0B1A20` | 15.47 | 4.5 | ✅ |
| onSurfaceVariant | `#93ABB0` | surfaceVariant | `#173038` | 5.73 | 4.5 | ✅ |
| onError | `#401F1C` | error | `#FF8F78` | 6.61 | 4.5 | ✅ |
| onErrorContainer | `#FF9A8C` | errorContainer | `#401F1C` | 7.17 | 4.5 | ✅ |
| onSurface | `#E9F1EF` | surfaceContainerLowest | `#061115` | 16.65 | 4.5 | ✅ |
| onSurface | `#E9F1EF` | surfaceContainerLow | `#0F2128` | 14.42 | 4.5 | ✅ |
| onSurface | `#E9F1EF` | surfaceContainer | `#12262D` | 13.64 | 4.5 | ✅ |
| onSurface | `#E9F1EF` | surfaceContainerHigh | `#173038` | 12.06 | 4.5 | ✅ |
| onSurface | `#E9F1EF` | surfaceContainerHighest | `#1D3C46` | 10.24 | 4.5 | ✅ |
| onSurface | `#E9F1EF` | surfaceBright | `#1D3C46` | 10.24 | 4.5 | ✅ |
| onSurface | `#E9F1EF` | surfaceDim | `#0B1A20` | 15.47 | 4.5 | ✅ |
| onSurface | `#E9F1EF` | card | `#12262D` | 13.64 | 4.5 | ✅ |
| onSurface | `#E9F1EF` | segmentTrack | `#0F2128` | 14.42 | 4.5 | ✅ |
| onSurface | `#E9F1EF` | haloStart | `#1C2748` | 12.76 | 4.5 | ✅ |
| onSurfaceVariant | `#93ABB0` | surfaceContainerLowest | `#061115` | 7.91 | 4.5 | ✅ |
| onSurfaceVariant | `#93ABB0` | surfaceContainerLow | `#0F2128` | 6.85 | 4.5 | ✅ |
| onSurfaceVariant | `#93ABB0` | surfaceContainer | `#12262D` | 6.48 | 4.5 | ✅ |
| onSurfaceVariant | `#93ABB0` | surfaceContainerHigh | `#173038` | 5.73 | 4.5 | ✅ |
| onSurfaceVariant | `#93ABB0` | surfaceContainerHighest | `#1D3C46` | 4.86 | 4.5 | ✅ |
| onSurfaceVariant | `#93ABB0` | surfaceBright | `#1D3C46` | 4.86 | 4.5 | ✅ |
| onSurfaceVariant | `#93ABB0` | surfaceDim | `#0B1A20` | 7.35 | 4.5 | ✅ |
| onSurfaceVariant | `#93ABB0` | card | `#12262D` | 6.48 | 4.5 | ✅ |
| onSurfaceVariant | `#93ABB0` | segmentTrack | `#0F2128` | 6.85 | 4.5 | ✅ |
| onSurfaceVariant | `#93ABB0` | haloStart | `#1C2748` | 6.07 | 4.5 | ✅ |
| onSurface | `#E9F1EF` | segmentSelected | `#1D3C46` | 10.24 | 4.5 | ✅ |
| primary | `#6CC6CD` | card | `#12262D` | 7.90 | 4.5 | ✅ |
| primary | `#6CC6CD` | navIndicator | `#1D3C46` | 5.93 | 4.5 | ✅ |
| primary | `#6CC6CD` | background | `#0B1A20` | 8.96 | 4.5 | ✅ |
| error | `#FF8F78` | card | `#12262D` | 7.05 | 4.5 | ✅ |
| error | `#FF8F78` | background | `#0B1A20` | 7.99 | 4.5 | ✅ |
| tertiary | `#C3BAFF` | card | `#12262D` | 8.79 | 4.5 | ✅ |
| accentNumber | `#C3BAFF` | card | `#12262D` | 8.79 | 3.0 | ✅ |
| onPrimary | `#062A2F` | primaryPressed | `#4FAEB6` | 5.84 | 4.5 | ✅ |
| outline | `#5F7C83` | card | `#12262D` | 3.50 | 3.0 | ✅ |
| outline | `#5F7C83` | background | `#0B1A20` | 3.97 | 3.0 | ✅ |
| primary(FAB) | `#6CC6CD` | navBar | `#12262D` | 7.90 | 3.0 | ✅ |
| inversePrimary | `#1E6B73` | inverseSurface | `#E9F1EF` | 5.37 | 4.5 | ✅ |
| statusNew | `#C3BAFF` | statusNewContainer | `#2B2850` | 7.74 | 4.5 | ✅ |
| statusNew | `#C3BAFF` | card | `#12262D` | 8.79 | 4.5 | ✅ |
| statusInProgress | `#9DC0F5` | statusInProgressContainer | `#1A2B45` | 7.65 | 4.5 | ✅ |
| statusInProgress | `#9DC0F5` | card | `#12262D` | 8.42 | 4.5 | ✅ |
| statusDone | `#7FDDB0` | statusDoneContainer | `#143B2C` | 7.61 | 4.5 | ✅ |
| statusDone | `#7FDDB0` | card | `#12262D` | 9.60 | 4.5 | ✅ |
| statusRejected | `#FF9A8C` | statusRejectedContainer | `#401F1C` | 7.17 | 4.5 | ✅ |
| statusRejected | `#FF9A8C` | card | `#12262D` | 7.65 | 4.5 | ✅ |
| statusCancelled | `#A7B6BA` | statusCancelledContainer | `#22343A` | 6.20 | 4.5 | ✅ |
| statusCancelled | `#A7B6BA` | card | `#12262D` | 7.49 | 4.5 | ✅ |
| urgent | `#FF9A8C` | urgentContainer | `#401F1C` | 7.17 | 4.5 | ✅ |
| urgent | `#FF9A8C` | card | `#12262D` | 7.65 | 4.5 | ✅ |
| priorityHigh | `#FF9A8C` | priorityHighContainer | `#401F1C` | 7.17 | 4.5 | ✅ |
| priorityHigh | `#FF9A8C` | card | `#12262D` | 7.65 | 4.5 | ✅ |
| priorityStandard | `#A7B6BA` | priorityStandardContainer | `#22343A` | 6.20 | 4.5 | ✅ |
| priorityStandard | `#A7B6BA` | card | `#12262D` | 7.49 | 4.5 | ✅ |
| typeCreate | `#6CC6CD` | typeCreateContainer | `#1D3C46` | 5.93 | 4.5 | ✅ |
| typeCreate | `#6CC6CD` | card | `#12262D` | 7.90 | 4.5 | ✅ |
| typeChange | `#F2C46B` | typeChangeContainer | `#3A2C0E` | 8.33 | 4.5 | ✅ |
| typeChange | `#F2C46B` | card | `#12262D` | 9.61 | 4.5 | ✅ |
| typeCancel | `#FF9A8C` | typeCancelContainer | `#401F1C` | 7.17 | 4.5 | ✅ |
| typeCancel | `#FF9A8C` | card | `#12262D` | 7.65 | 4.5 | ✅ |
| apiOnline | `#7FDDB0` | apiOnlineContainer | `#143B2C` | 7.61 | 4.5 | ✅ |
| apiOnline | `#7FDDB0` | card | `#12262D` | 9.60 | 4.5 | ✅ |
| apiDegraded | `#F2C46B` | apiDegradedContainer | `#3A2C0E` | 8.33 | 4.5 | ✅ |
| apiDegraded | `#F2C46B` | card | `#12262D` | 9.61 | 4.5 | ✅ |
| apiOffline | `#FF9A8C` | apiOfflineContainer | `#401F1C` | 7.17 | 4.5 | ✅ |
| apiOffline | `#FF9A8C` | card | `#12262D` | 7.65 | 4.5 | ✅ |
| apiChecking | `#93ABB0` | apiCheckingContainer | `#173038` | 5.73 | 4.5 | ✅ |
| apiChecking | `#93ABB0` | card | `#12262D` | 6.48 | 4.5 | ✅ |
| tag | `#7FDDB0` | tagContainer | `#143B2C` | 7.61 | 4.5 | ✅ |
| tag | `#7FDDB0` | card | `#12262D` | 9.60 | 4.5 | ✅ |
