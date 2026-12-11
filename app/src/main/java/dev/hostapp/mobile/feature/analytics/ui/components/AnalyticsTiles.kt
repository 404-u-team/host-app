package dev.hostapp.mobile.feature.analytics.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.hostapp.mobile.core.ui.components.PearlIcons
import dev.hostapp.mobile.core.ui.theme.PearlShape
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import dev.hostapp.mobile.feature.analytics.domain.AnalyticsSummary
import dev.hostapp.mobile.feature.analytics.ui.formatCount
import dev.hostapp.mobile.feature.analytics.ui.formatCpu

/** Четыре плитки 2×2: Активные, В архиве, Срочные и Средний CPU. */
@Composable
fun AnalyticsTiles(summary: AnalyticsSummary, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MetricTile(
                label = "Активные",
                value = formatCount(summary.active),
                hint = "не в архиве",
                valueColor = PearlTheme.colors.accentNumber,
                description = "Активные: ${formatCount(summary.active)}, не в архиве",
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            MetricTile(
                label = "В архиве",
                value = formatCount(summary.archived),
                hint = "закрытые",
                valueColor = MaterialTheme.colorScheme.onSurface,
                description = "В архиве: ${formatCount(summary.archived)}, закрытые",
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val urgent = formatCount(summary.urgent)
            MetricTile(
                label = "Срочные",
                value = urgent,
                hint = "включая архивные",
                valueColor = MaterialTheme.colorScheme.error,
                urgent = true,
                description = "Срочные: $urgent, включая архивные",
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            val cpu = summary.averageCpu
            MetricTile(
                label = "Средний CPU",
                value = formatCpu(cpu),
                hint = if (cpu == null) "нет данных" else "CPU · на заявку",
                valueColor = if (cpu == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                description = if (cpu == null) {
                    "Средний CPU: нет данных"
                } else {
                    "Средний CPU: ${formatCpu(cpu)} CPU на заявку"
                },
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    hint: String,
    valueColor: Color,
    description: String,
    modifier: Modifier = Modifier,
    urgent: Boolean = false,
) {
    val fontScale = LocalDensity.current.fontScale
    Surface(
        modifier = modifier
            .heightIn(min = 76.dp)
            .clearAndSetSemantics { contentDescription = description },
        shape = PearlShape.field,
        color = PearlTheme.colors.card,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = PearlTheme.elevation.level2,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (urgent) {
                    Icon(
                        imageVector = PearlIcons.Zap,
                        contentDescription = null,
                        tint = valueColor,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = value,
                    style = analyticsNumberStyle(PearlTheme.mono.monoDisplay, maxEffectiveScale = 1.2f),
                    color = valueColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                )
            }
            // Пояснение живёт только до 160 %: дальше место нужно подпись и числу.
            if (fontScale < 1.6f) {
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Моноширинный стиль с ограниченным ростом: при системном масштабе 200 %
 * число увеличивается умеренно, чтобы не обрезаться в половине экрана.
 */
@Composable
internal fun analyticsNumberStyle(base: TextStyle, maxEffectiveScale: Float): TextStyle {
    val fontScale = LocalDensity.current.fontScale
    if (fontScale <= maxEffectiveScale) return base
    val shrink = maxEffectiveScale / fontScale
    return base.copy(
        fontSize = (base.fontSize.value * shrink).sp,
        lineHeight = (base.lineHeight.value * shrink).sp,
    )
}
