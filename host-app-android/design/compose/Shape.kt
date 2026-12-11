// Сгенерировано из tokens.json (source/gen_tokens.py). Не править вручную: меняйте токены.
package dev.hostapp.mobile.core.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object PearlRadius {
    val xs = 6.dp // M3 extraSmall: чекбокс, мелкие метки
    val sm = 10.dp // M3 small: снэкбар, тултип
    val tile = 14.dp // плитки ConfigTiles, иконка ServerCard
    val md = 16.dp // M3 medium: поля ввода, FilterButton
    val lg = 18.dp // M3 large: карточки
    val xl = 28.dp // M3 extraLarge: bottom sheet (верхние углы)
}

val PearlShapes = Shapes(
    extraSmall = RoundedCornerShape(PearlRadius.xs),
    small = RoundedCornerShape(PearlRadius.sm),
    medium = RoundedCornerShape(PearlRadius.md),
    large = RoundedCornerShape(PearlRadius.lg),
    extraLarge = RoundedCornerShape(PearlRadius.xl),
)

/** Готовые формы компонентов. */
object PearlShape {
    val tile = RoundedCornerShape(PearlRadius.tile)
    val card = RoundedCornerShape(PearlRadius.lg)
    val field = RoundedCornerShape(PearlRadius.md)
    val pill = CircleShape
    val sheet = RoundedCornerShape(topStart = PearlRadius.xl, topEnd = PearlRadius.xl)
}
