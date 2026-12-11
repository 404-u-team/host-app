package dev.hostapp.mobile.feature.analytics.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.hostapp.mobile.core.ui.theme.PearlShape
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import dev.hostapp.mobile.feature.analytics.ui.AnalyticsRowTone
import dev.hostapp.mobile.feature.analytics.ui.AnalyticsRowUi
import dev.hostapp.mobile.feature.analytics.ui.formatCount
import dev.hostapp.mobile.feature.analytics.ui.formatPercentPhrase
import dev.hostapp.mobile.feature.analytics.ui.formatRequests

/** Подпись секции: «ПО СТАТУСУ» слева, «68 заявок» справа. */
@Composable
fun AnalyticsSectionHeader(
    title: String,
    total: Long,
    modifier: Modifier = Modifier,
) {
    val style = PearlTheme.mono.monoLabel.copy(letterSpacing = 0.6.sp)
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                heading()
                contentDescription = "$title, ${formatRequests(total)}"
            },
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = title.uppercase(),
            style = style,
            color = color,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        Text(
            text = formatRequests(total),
            style = style,
            color = color,
        )
    }
}

/**
 * Карточка разбивки. Строки идут в порядке API, без сортировки; пустую карточку
 * не рисуем вовсе — секция без строк не показывается.
 */
@Composable
fun AnalyticsBreakdownCard(
    title: String,
    total: Long,
    rows: List<AnalyticsRowUi>,
    modifier: Modifier = Modifier,
) {
    if (rows.isEmpty()) return
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = PearlShape.card,
        color = PearlTheme.colors.card,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = PearlTheme.elevation.level3,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            rows.forEach { row ->
                BreakdownRow(row = row, total = total)
            }
        }
    }
}

@Composable
private fun BreakdownRow(row: AnalyticsRowUi, total: Long) {
    val fontScale = LocalDensity.current.fontScale
    val fraction = if (total > 0L) (row.count.toFloat() / total).coerceIn(0f, 1f) else 0f
    val barColor = toneColor(row.tone)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = if (fontScale >= 1.6f) 52.dp else 40.dp)
            .padding(vertical = 8.dp)
            .clearAndSetSemantics {
                contentDescription = "${row.label}: ${formatCount(row.count)} из ${formatCount(total)}, " +
                    formatPercentPhrase(row.count, total)
            },
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = row.label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
            Text(
                text = formatCount(row.count),
                style = PearlTheme.mono.monoBody.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            if (fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(barColor),
                )
            }
        }
    }
}

/** Цвет полосы: пара статуса, primary/accent/info/success для ОС, error для HIGH. */
@Composable
private fun toneColor(tone: AnalyticsRowTone): Color {
    val colors = PearlTheme.colors
    return when (tone) {
        AnalyticsRowTone.CREATED -> colors.statusNew.content
        AnalyticsRowTone.APPROVED -> colors.statusInProgress.content
        AnalyticsRowTone.COMPLETED -> colors.statusDone.content
        AnalyticsRowTone.REJECTED -> colors.statusRejected.content
        AnalyticsRowTone.CANCELLED -> colors.statusCancelled.content
        AnalyticsRowTone.STANDARD -> MaterialTheme.colorScheme.primary
        AnalyticsRowTone.HIGH -> MaterialTheme.colorScheme.error
        AnalyticsRowTone.OS_A -> MaterialTheme.colorScheme.primary
        AnalyticsRowTone.OS_B -> colors.accentNumber
        AnalyticsRowTone.OS_C -> colors.statusInProgress.content
        AnalyticsRowTone.OS_D -> colors.statusDone.content
        AnalyticsRowTone.NEUTRAL -> MaterialTheme.colorScheme.onSurfaceVariant
    }
}
