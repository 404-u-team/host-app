package dev.hostapp.mobile.feature.analytics.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.hostapp.mobile.core.ui.theme.PearlShape
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import dev.hostapp.mobile.feature.analytics.ui.formatCount
import dev.hostapp.mobile.feature.analytics.ui.requestWord

/**
 * Бирюзовый герой сводки: «ВСЕГО», число и пояснение на декоративных кругах.
 *
 * Число всегда целое и не анимируется: при обновлении цифры не должны «прыгать».
 */
@Composable
fun AnalyticsHero(total: Long, modifier: Modifier = Modifier) {
    val fontScale = LocalDensity.current.fontScale
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val onPrimaryMuted = onPrimary.copy(alpha = 0.9f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 128.dp)
            .shadow(PearlTheme.elevation.level3, PearlShape.card)
            .clip(PearlShape.card)
            .background(MaterialTheme.colorScheme.primary)
            .clearAndSetSemantics {
                contentDescription = "Всего ${formatCount(total)} ${requestWord(total)} за всё время, включая архив"
            },
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(
                color = onPrimary.copy(alpha = 0.09f),
                radius = 95.dp.toPx(),
                center = Offset(size.width * 1.06f, size.height * 0.27f),
            )
            drawCircle(
                color = onPrimary.copy(alpha = 0.07f),
                radius = 75.dp.toPx(),
                center = Offset(size.width * 0.81f, size.height * 1.04f),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Text(
                text = "ВСЕГО",
                style = PearlTheme.mono.monoLabel.copy(letterSpacing = 1.sp),
                color = onPrimaryMuted,
                maxLines = 1,
            )
            Text(
                text = formatCount(total),
                style = analyticsNumberStyle(PearlTheme.mono.monoDisplayLarge, maxEffectiveScale = 1.25f),
                color = onPrimary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
            )
            Spacer(Modifier.weight(1f))
            // При 200 % пояснение скрывается, чтобы не отнимать высоту у числа.
            if (fontScale < 1.9f) {
                Text(
                    text = "заявок за всё время · с архивом",
                    style = MaterialTheme.typography.bodySmall,
                    color = onPrimaryMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
