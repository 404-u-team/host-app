// Сгенерировано из tokens.json (figsrc/gen_tokens.py). Не править вручную: меняйте токены.
package dev.hostapp.mobile.core.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Примитивы палитры (color.primitive.*). */
object PearlPalette {
    val Teal10 = Color(0xFF062A2F)
    val Teal20 = Color(0xFF0D3F46)
    val Teal30 = Color(0xFF155A62)
    val Teal40 = Color(0xFF1E6B73)
    val Teal70 = Color(0xFF4FAEB6)
    val Teal80 = Color(0xFF6CC6CD)
    val Teal90 = Color(0xFFBDE6E9)
    val Teal95 = Color(0xFFDAEEF0)
    val Pearl100 = Color(0xFFFFFFFF)
    val Pearl98 = Color(0xFFF9F7F3)
    val Pearl96 = Color(0xFFF3F0EA)
    val Pearl94 = Color(0xFFEEEAE3)
    val Pearl92 = Color(0xFFE8E3DA)
    val Pearl90 = Color(0xFFE2DDD3)
    val Pearl60 = Color(0xFF7E8A8C)
    val Ink10 = Color(0xFF14313A)
    val Ink30 = Color(0xFF3B5259)
    val Ink40 = Color(0xFF4E6268)
    val Deep4 = Color(0xFF061115)
    val Deep8 = Color(0xFF0B1A20)
    val Deep12 = Color(0xFF0F2128)
    val Deep15 = Color(0xFF12262D)
    val Deep18 = Color(0xFF173038)
    val Deep22 = Color(0xFF1D3C46)
    val Deep28 = Color(0xFF25414A)
    val Deep45 = Color(0xFF5F7C83)
    val Deep70 = Color(0xFF93ABB0)
    val Deep95 = Color(0xFFE9F1EF)
    val Lilac35 = Color(0xFF4B3FB0)
    val Lilac80 = Color(0xFFC3BAFF)
    val Lilac90 = Color(0xFFE9E4F7)
    val Lilac20 = Color(0xFF2B2850)
    val LilacWash = Color(0xFFE4DDF3)
    val LilacWashDark = Color(0xFF1C2748)
    val Coral35 = Color(0xFFA7342A)
    val Coral40 = Color(0xFFB73A27)
    val Coral80 = Color(0xFFFF8F78)
    val Coral85 = Color(0xFFFF9A8C)
    val Coral90 = Color(0xFFF8E3DE)
    val Coral20 = Color(0xFF401F1C)
    val Green35 = Color(0xFF1F6B47)
    val Green80 = Color(0xFF7FDDB0)
    val Green90 = Color(0xFFDDF0E6)
    val Green20 = Color(0xFF143B2C)
    val Amber35 = Color(0xFF7D5300)
    val Amber80 = Color(0xFFF2C46B)
    val Amber90 = Color(0xFFFBEFD6)
    val Amber20 = Color(0xFF3A2C0E)
    val Blue35 = Color(0xFF2E5FA8)
    val Blue80 = Color(0xFF9DC0F5)
    val Blue90 = Color(0xFFE0EAF8)
    val Blue20 = Color(0xFF1A2B45)
    val Stone40 = Color(0xFF5B686D)
    val Stone75 = Color(0xFFA7B6BA)
    val Stone91 = Color(0xFFE9E6E0)
    val Stone22 = Color(0xFF22343A)
}

val PearlLightColorScheme = lightColorScheme(
    primary = PearlPalette.Teal40,
    onPrimary = PearlPalette.Pearl100,
    primaryContainer = PearlPalette.Teal95,
    onPrimaryContainer = PearlPalette.Teal20,
    inversePrimary = PearlPalette.Teal80,
    secondary = PearlPalette.Ink40,
    onSecondary = PearlPalette.Pearl100,
    secondaryContainer = PearlPalette.Pearl92,
    onSecondaryContainer = PearlPalette.Ink10,
    tertiary = PearlPalette.Lilac35,
    onTertiary = PearlPalette.Pearl100,
    tertiaryContainer = PearlPalette.Lilac90,
    onTertiaryContainer = PearlPalette.Lilac35,
    background = PearlPalette.Pearl96,
    onBackground = PearlPalette.Ink10,
    surface = PearlPalette.Pearl96,
    onSurface = PearlPalette.Ink10,
    surfaceVariant = PearlPalette.Pearl92,
    onSurfaceVariant = PearlPalette.Ink40,
    surfaceTint = PearlPalette.Teal40,
    inverseSurface = PearlPalette.Deep15,
    inverseOnSurface = PearlPalette.Deep95,
    error = PearlPalette.Coral40,
    onError = PearlPalette.Pearl100,
    errorContainer = PearlPalette.Coral90,
    onErrorContainer = PearlPalette.Coral35,
    outline = PearlPalette.Pearl60,
    outlineVariant = PearlPalette.Pearl90,
    scrim = PearlPalette.Deep4,
    surfaceBright = PearlPalette.Pearl98,
    surfaceDim = PearlPalette.Pearl92,
    surfaceContainerLowest = PearlPalette.Pearl100,
    surfaceContainerLow = PearlPalette.Pearl100,
    surfaceContainer = PearlPalette.Pearl98,
    surfaceContainerHigh = PearlPalette.Pearl94,
    surfaceContainerHighest = PearlPalette.Pearl92,
)

val PearlDarkColorScheme = darkColorScheme(
    primary = PearlPalette.Teal80,
    onPrimary = PearlPalette.Teal10,
    primaryContainer = PearlPalette.Deep22,
    onPrimaryContainer = PearlPalette.Teal90,
    inversePrimary = PearlPalette.Teal40,
    secondary = PearlPalette.Deep70,
    onSecondary = PearlPalette.Deep8,
    secondaryContainer = PearlPalette.Deep22,
    onSecondaryContainer = PearlPalette.Deep95,
    tertiary = PearlPalette.Lilac80,
    onTertiary = PearlPalette.Lilac20,
    tertiaryContainer = PearlPalette.Lilac20,
    onTertiaryContainer = PearlPalette.Lilac80,
    background = PearlPalette.Deep8,
    onBackground = PearlPalette.Deep95,
    surface = PearlPalette.Deep8,
    onSurface = PearlPalette.Deep95,
    surfaceVariant = PearlPalette.Deep18,
    onSurfaceVariant = PearlPalette.Deep70,
    surfaceTint = PearlPalette.Teal80,
    inverseSurface = PearlPalette.Deep95,
    inverseOnSurface = PearlPalette.Deep15,
    error = PearlPalette.Coral80,
    onError = PearlPalette.Coral20,
    errorContainer = PearlPalette.Coral20,
    onErrorContainer = PearlPalette.Coral85,
    outline = PearlPalette.Deep45,
    outlineVariant = PearlPalette.Deep28,
    scrim = PearlPalette.Deep4,
    surfaceBright = PearlPalette.Deep22,
    surfaceDim = PearlPalette.Deep8,
    surfaceContainerLowest = PearlPalette.Deep4,
    surfaceContainerLow = PearlPalette.Deep12,
    surfaceContainer = PearlPalette.Deep15,
    surfaceContainerHigh = PearlPalette.Deep18,
    surfaceContainerHighest = PearlPalette.Deep22,
)

/** Пара «контент / контейнер» для бейджей и индикаторов. */
@Immutable
data class PearlPair(val content: Color, val container: Color)

@Immutable
data class PearlExtendedColors(
    val statusNew: PearlPair,
    val statusInProgress: PearlPair,
    val statusDone: PearlPair,
    val statusRejected: PearlPair,
    val statusCancelled: PearlPair,
    val urgent: PearlPair,
    val priorityHigh: PearlPair,
    val priorityStandard: PearlPair,
    val typeCreate: PearlPair,
    val typeChange: PearlPair,
    val typeCancel: PearlPair,
    val apiOnline: PearlPair,
    val apiDegraded: PearlPair,
    val apiOffline: PearlPair,
    val apiChecking: PearlPair,
    val tag: PearlPair,
    val card: Color,
    val segmentTrack: Color,
    val segmentSelected: Color,
    val navBar: Color,
    val navIndicator: Color,
    val haloStart: Color,
    val haloEnd: Color,
    val skeleton: Color,
    val skeletonHighlight: Color,
    val divider: Color,
    val accentNumber: Color,
    val primaryPressed: Color,
)

val PearlLightExtended = PearlExtendedColors(
    statusNew = PearlPair(PearlPalette.Lilac35, PearlPalette.Lilac90),
    statusInProgress = PearlPair(PearlPalette.Blue35, PearlPalette.Blue90),
    statusDone = PearlPair(PearlPalette.Green35, PearlPalette.Green90),
    statusRejected = PearlPair(PearlPalette.Coral35, PearlPalette.Coral90),
    statusCancelled = PearlPair(PearlPalette.Stone40, PearlPalette.Stone91),
    urgent = PearlPair(PearlPalette.Coral35, PearlPalette.Coral90),
    priorityHigh = PearlPair(PearlPalette.Coral35, PearlPalette.Coral90),
    priorityStandard = PearlPair(PearlPalette.Stone40, PearlPalette.Stone91),
    typeCreate = PearlPair(PearlPalette.Teal40, PearlPalette.Teal95),
    typeChange = PearlPair(PearlPalette.Amber35, PearlPalette.Amber90),
    typeCancel = PearlPair(PearlPalette.Coral35, PearlPalette.Coral90),
    apiOnline = PearlPair(PearlPalette.Green35, PearlPalette.Green90),
    apiDegraded = PearlPair(PearlPalette.Amber35, PearlPalette.Amber90),
    apiOffline = PearlPair(PearlPalette.Coral35, PearlPalette.Coral90),
    apiChecking = PearlPair(PearlPalette.Ink40, PearlPalette.Pearl92),
    tag = PearlPair(PearlPalette.Green35, PearlPalette.Green90),
    card = PearlPalette.Pearl100,
    segmentTrack = PearlPalette.Pearl92,
    segmentSelected = PearlPalette.Pearl100,
    navBar = PearlPalette.Pearl100,
    navIndicator = PearlPalette.Teal95,
    haloStart = PearlPalette.LilacWash,
    haloEnd = PearlPalette.Pearl96,
    skeleton = PearlPalette.Pearl92,
    skeletonHighlight = PearlPalette.Pearl98,
    divider = PearlPalette.Pearl90,
    accentNumber = PearlPalette.Lilac35,
    primaryPressed = PearlPalette.Teal20,
)

val PearlDarkExtended = PearlExtendedColors(
    statusNew = PearlPair(PearlPalette.Lilac80, PearlPalette.Lilac20),
    statusInProgress = PearlPair(PearlPalette.Blue80, PearlPalette.Blue20),
    statusDone = PearlPair(PearlPalette.Green80, PearlPalette.Green20),
    statusRejected = PearlPair(PearlPalette.Coral85, PearlPalette.Coral20),
    statusCancelled = PearlPair(PearlPalette.Stone75, PearlPalette.Stone22),
    urgent = PearlPair(PearlPalette.Coral85, PearlPalette.Coral20),
    priorityHigh = PearlPair(PearlPalette.Coral85, PearlPalette.Coral20),
    priorityStandard = PearlPair(PearlPalette.Stone75, PearlPalette.Stone22),
    typeCreate = PearlPair(PearlPalette.Teal80, PearlPalette.Deep22),
    typeChange = PearlPair(PearlPalette.Amber80, PearlPalette.Amber20),
    typeCancel = PearlPair(PearlPalette.Coral85, PearlPalette.Coral20),
    apiOnline = PearlPair(PearlPalette.Green80, PearlPalette.Green20),
    apiDegraded = PearlPair(PearlPalette.Amber80, PearlPalette.Amber20),
    apiOffline = PearlPair(PearlPalette.Coral85, PearlPalette.Coral20),
    apiChecking = PearlPair(PearlPalette.Deep70, PearlPalette.Deep18),
    tag = PearlPair(PearlPalette.Green80, PearlPalette.Green20),
    card = PearlPalette.Deep15,
    segmentTrack = PearlPalette.Deep12,
    segmentSelected = PearlPalette.Deep22,
    navBar = PearlPalette.Deep15,
    navIndicator = PearlPalette.Deep22,
    haloStart = PearlPalette.LilacWashDark,
    haloEnd = PearlPalette.Deep8,
    skeleton = PearlPalette.Deep18,
    skeletonHighlight = PearlPalette.Deep22,
    divider = PearlPalette.Deep28,
    accentNumber = PearlPalette.Lilac80,
    primaryPressed = PearlPalette.Teal70,
)

val LocalPearlColors = staticCompositionLocalOf { PearlLightExtended }
