package dev.hostapp.mobile.core.ui.components.list

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.hostapp.mobile.core.ui.theme.PearlShape
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import kotlin.math.min

/** Значение колонки метрик. null рисуется как «—». */
data class PearlStat(
    val label: String,
    val value: Int?,
    val color: Color? = null,
)

/** Карточка метрик 80 dp: четыре равные колонки с разделителями. */
@Composable
fun PearlStatsRow(
    stats: List<PearlStat>,
    modifier: Modifier = Modifier,
    selectedIndex: Int? = null,
    onSelect: (Int) -> Unit = {},
) {
    // Подписи колонок короткие: при системном масштабе 1.5 разрешаем им вырасти
    // лишь немного, иначе «Активные» ломается посреди слова.
    val labelScale = min(1f, 1.2f / LocalDensity.current.fontScale)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = PearlShape.card,
        color = PearlTheme.colors.card,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            stats.forEachIndexed { index, stat ->
                if (index > 0) {
                    Box(
                        Modifier
                            .width(1.dp)
                            .height(48.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant),
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 80.dp)
                        .clickable { onSelect(index) }
                        .background(if (selectedIndex == index) PearlTheme.colors.navIndicator else Color.Transparent)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = stat.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = (12f * labelScale).sp,
                            lineHeight = (16f * labelScale).sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stat.value?.toString() ?: "—",
                        style = PearlTheme.mono.monoDisplay,
                        color = stat.color ?: MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

/** Скелетон карточки метрик: полосы 52×10 и 36×24. */
@Composable
fun PearlStatsSkeleton(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = PearlShape.card,
        color = PearlTheme.colors.card,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(Modifier.fillMaxWidth().height(80.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(4) { index ->
                if (index > 0) {
                    Box(
                        Modifier
                            .width(1.dp)
                            .height(48.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f).padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PearlSkeletonLine(Modifier.width(52.dp), 10.dp)
                    PearlSkeletonLine(Modifier.width(36.dp), 24.dp)
                }
            }
        }
    }
}

/** Кружок-индикатор выбранного фильтра в шапке списка. */
@Composable
fun PearlCountDot(count: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .width(20.dp)
            .height(20.dp)
            .background(MaterialTheme.colorScheme.primary, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary,
        )
    }
}
