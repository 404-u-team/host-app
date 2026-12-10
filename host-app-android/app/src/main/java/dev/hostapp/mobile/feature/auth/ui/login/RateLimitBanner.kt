package dev.hostapp.mobile.feature.auth.ui.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.core.ui.theme.PearlShape
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import dev.hostapp.mobile.feature.auth.ui.formatCountdown

const val RATE_LIMIT_VISIBLE_TAG = "rate-limit-visible"
const val RATE_LIMIT_ANNOUNCEMENT_TAG = "rate-limit-announcement"

/**
 * Плашка 429: «Слишком много попыток. Повторить можно через 14:59», время моноширинным, цвет текста плашки.
 * Видимый текст с секундами не объявляется; отдельный невидимый текст в liveRegion polite объявляет
 * остаток с точностью до минуты, то есть примерно раз в минуту, а не каждую секунду.
 */
@Composable
fun RateLimitBanner(
    banner: ErrorBanner,
    secondsLeft: Int,
    modifier: Modifier = Modifier,
) {
    val color = MaterialTheme.colorScheme.onErrorContainer
    val bodyStyle = MaterialTheme.typography.bodyMedium
    val monoStyle = PearlTheme.mono.monoBody
    val time = formatCountdown(secondsLeft)

    val measurer = rememberTextMeasurer()
    val density = androidx.compose.ui.platform.LocalDensity.current
    val timeWidth = with(density) { measurer.measure(time, monoStyle).size.width.toDp() + 2.dp }
    val timeHeight = with(density) { measurer.measure(time, monoStyle).size.height.toDp() }

    val visible = buildAnnotatedString {
        append("Слишком много попыток.\nПовторить можно через\u00A0")
        appendInlineContent(TIME_ID, time)
    }
    val inline = mapOf(
        TIME_ID to InlineTextContent(
            Placeholder(
                width = with(density) { timeWidth.toSp() },
                height = with(density) { timeHeight.toSp() },
                placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter,
            ),
        ) {
            Text(time, style = monoStyle, color = color)
        },
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(PearlShape.tile)
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(PearlTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(PearlTheme.spacing.xs),
    ) {
        Text(
            text = visible,
            inlineContent = inline,
            style = bodyStyle,
            color = color,
            modifier = Modifier
                .testTag(RATE_LIMIT_VISIBLE_TAG)
                .clearAndSetSemantics { },
        )
        if (banner.correlationId != null) {
            Text("ID запроса: ${banner.correlationId}", style = PearlTheme.mono.monoLabel, color = color)
        }
        // Невидимый текст для TalkBack: меняется раз в минуту.
        Text(
            text = rateLimitAnnouncement(secondsLeft),
            modifier = Modifier
                .size(0.dp)
                .alpha(0f)
                .testTag(RATE_LIMIT_ANNOUNCEMENT_TAG)
                .clearAndSetSemantics {
                    liveRegion = LiveRegionMode.Polite
                    contentDescription = rateLimitAnnouncement(secondsLeft)
                },
        )
    }
}

private const val TIME_ID = "rate-limit-time"

/** Остаток в целых минутах, округление вверх: 899 с → 15 минут. */
fun rateLimitAnnouncement(secondsLeft: Int): String {
    val minutes = (secondsLeft + 59) / 60
    return "Слишком много попыток. Повторить можно через $minutes ${minuteWord(minutes)}"
}

internal fun minuteWord(n: Int): String {
    val mod100 = n % 100
    val mod10 = n % 10
    return when {
        mod100 in 11..14 -> "минут"
        mod10 == 1 -> "минуту"
        mod10 in 2..4 -> "минуты"
        else -> "минут"
    }
}
