package dev.hostapp.mobile.feature.analytics.ui

import dev.hostapp.mobile.core.ui.status.RequestStatusLabels
import dev.hostapp.mobile.feature.analytics.domain.AnalyticsSummary
import kotlin.math.abs
import kotlin.math.roundToLong

/**
 * Строка разбивки, готовая к показу: подпись, число и цветовая пара.
 *
 * [key] — сырой ключ API (нужен для отладки и стабильных ключей списка),
 * [tone] выбирает цвет полосы и ничего не говорит о смысле: число и подпись всегда рядом.
 */
data class AnalyticsRowUi(
    val key: String?,
    val label: String,
    val count: Long,
    val tone: AnalyticsRowTone,
)

/** Цветовой тон строки разбивки; смысл строки всегда дублируется подписью и числом. */
enum class AnalyticsRowTone {
    CREATED,
    APPROVED,
    COMPLETED,
    REJECTED,
    CANCELLED,
    STANDARD,
    HIGH,
    OS_A,
    OS_B,
    OS_C,
    OS_D,
    NEUTRAL,
}

/** Секция разбивки: заголовок и строки в порядке ответа API. */
data class AnalyticsSectionData(
    val title: String,
    val rows: List<AnalyticsRowUi>,
)

private const val STATUS_TITLE = "По статусу"
private const val REFERENCE_TITLE = "По операционной системе"
private const val PRIORITY_TITLE = "По приоритету"
private const val NO_REFERENCE = "Без справочника"

/** Разбивка по статусам. Порядок строк не меняем: API уже отдал его по убыванию. */
fun AnalyticsSummary.toStatusSection(): AnalyticsSectionData = AnalyticsSectionData(
    title = STATUS_TITLE,
    rows = byStatus.map { bucket ->
        AnalyticsRowUi(
            key = bucket.key,
            label = bucket.key?.let(RequestStatusLabels::of) ?: "Без статуса",
            count = bucket.count,
            tone = statusTone(bucket.key),
        )
    },
)

/**
 * Разбивка по операционным системам. Подпись берём из справочника, а если его нет —
 * показываем код как есть. Пустой ключ означает заявку без справочника.
 */
fun AnalyticsSummary.toReferenceSection(referenceNames: Map<String, String>): AnalyticsSectionData =
    AnalyticsSectionData(
        title = REFERENCE_TITLE,
        rows = byReference.mapIndexed { index, bucket ->
            val key = bucket.key
            AnalyticsRowUi(
                key = key,
                label = if (key == null) NO_REFERENCE else referenceNames[key] ?: key,
                count = bucket.count,
                tone = if (key == null) AnalyticsRowTone.NEUTRAL else osTone(index),
            )
        },
    )

/** Разбивка по приоритетам: STANDARD → «Обычный», HIGH → «Высокий». */
fun AnalyticsSummary.toPrioritySection(): AnalyticsSectionData = AnalyticsSectionData(
    title = PRIORITY_TITLE,
    rows = byPriority.map { bucket ->
        AnalyticsRowUi(
            key = bucket.key,
            label = when (bucket.key) {
                "STANDARD" -> "Обычный"
                "HIGH" -> "Высокий"
                null -> "Без приоритета"
                else -> bucket.key
            },
            count = bucket.count,
            tone = when (bucket.key) {
                "STANDARD" -> AnalyticsRowTone.STANDARD
                "HIGH" -> AnalyticsRowTone.HIGH
                else -> AnalyticsRowTone.NEUTRAL
            },
        )
    },
)

/** Средний CPU: всегда один знак, запятая; `null` → «—». «6,4», «2,0», «—». */
fun formatCpu(value: Double?): String {
    if (value == null || value.isNaN() || value.isInfinite()) return "—"
    val tenths = (value * 10).roundToLong()
    val whole = tenths / 10
    val fraction = abs(tenths % 10).toInt()
    return "$whole,$fraction"
}

/** Тысячи — неразрывным пробелом: 10000 → «10 000» (STYLEGUIDE §7). */
fun formatCount(value: Long): String {
    val digits = value.toString().removePrefix("-")
    val grouped = buildString {
        digits.forEachIndexed { index, char ->
            if (index > 0 && (digits.length - index) % 3 == 0) append('\u00A0')
            append(char)
        }
    }
    return if (value < 0) "−$grouped" else grouped
}

/** Доля строки: 41 из 68 → «60,3 %», 5 из 68 → «7,4 %», 68 из 68 → «100 %». */
fun formatPercent(count: Long, total: Long): String {
    if (total <= 0L) return "0\u00A0%"
    val tenths = (count.toDouble() * 1000.0 / total).roundToLong().coerceAtLeast(0)
    val whole = tenths / 10
    val fraction = tenths % 10
    return if (fraction == 0L) "$whole\u00A0%" else "$whole,$fraction\u00A0%"
}

/** Фраза для TalkBack: «60,3 процента», «7,4 процента», «100 процентов». */
fun formatPercentPhrase(count: Long, total: Long): String {
    val digits = formatPercent(count, total).substringBefore('\u00A0')
    val word = when {
        ',' in digits -> "процента"
        digits.takeLast(2).toIntOrNull()?.let { it in 11..14 } == true -> "процентов"
        digits.last() == '1' -> "процент"
        digits.last() in '2'..'4' -> "процента"
        else -> "процентов"
    }
    return "$digits $word"
}

/** Слово «заявка» в нужной форме: 1 заявка, 2 заявки, 68 заявок. */
fun requestWord(count: Long): String {
    val lastTwo = (count % 100).toInt()
    val last = (count % 10).toInt()
    return when {
        lastTwo in 11..14 -> "заявок"
        last == 1 -> "заявка"
        last in 2..4 -> "заявки"
        else -> "заявок"
    }
}

/** «68 заявок» — для подписи секции и TalkBack. */
fun formatRequests(count: Long): String = "${formatCount(count)} ${requestWord(count)}"

private fun statusTone(key: String?): AnalyticsRowTone = when (key) {
    "CREATED" -> AnalyticsRowTone.CREATED
    "APPROVED" -> AnalyticsRowTone.APPROVED
    "COMPLETED" -> AnalyticsRowTone.COMPLETED
    "REJECTED" -> AnalyticsRowTone.REJECTED
    "CANCELLED" -> AnalyticsRowTone.CANCELLED
    else -> AnalyticsRowTone.NEUTRAL
}

private fun osTone(index: Int): AnalyticsRowTone = when (index) {
    0 -> AnalyticsRowTone.OS_A
    1 -> AnalyticsRowTone.OS_B
    2 -> AnalyticsRowTone.OS_C
    3 -> AnalyticsRowTone.OS_D
    else -> AnalyticsRowTone.NEUTRAL
}
