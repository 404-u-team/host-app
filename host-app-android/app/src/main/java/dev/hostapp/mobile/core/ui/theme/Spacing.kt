// Сгенерировано из tokens.json (figsrc/gen_tokens.py). Не править вручную: меняйте токены.
package dev.hostapp.mobile.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Отступы по сетке 4/8 dp (spacing.* в tokens.json). */
@Immutable
data class PearlSpacing(
    val none: Dp = 0.dp,
    val xxs: Dp = 2.dp,
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 20.dp,
    val xxl: Dp = 24.dp,
    val xxxl: Dp = 32.dp,
    val huge: Dp = 48.dp,
    val screenHorizontal: Dp = 16.dp,
    val cardPadding: Dp = 16.dp,
    /** Вертикальный зазор между полями формы: 16 dp от рамки до рамки с учётом верхнего отступа OutlinedTextField (~8 dp). */
    val fieldGap: Dp = 8.dp,
    val listGap: Dp = 12.dp,
    val sectionGap: Dp = 24.dp,
    val touchTarget: Dp = 48.dp,
)

/** Уровни elevation (elevation.*). Тени в светлой теме рисуются цветом ink, см. PearlShadows. */
@Immutable
data class PearlElevation(
    val level0: Dp = 0.dp,
    val level1: Dp = 1.dp,
    val level2: Dp = 3.dp,
    val level3: Dp = 6.dp,
    val level4: Dp = 8.dp,
    val level5: Dp = 12.dp,
)

val LocalPearlSpacing = staticCompositionLocalOf { PearlSpacing() }
val LocalPearlElevation = staticCompositionLocalOf { PearlElevation() }
