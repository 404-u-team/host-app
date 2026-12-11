package dev.hostapp.mobile.feature.analytics.ui

import dev.hostapp.mobile.feature.analytics.domain.AnalyticsBucket
import dev.hostapp.mobile.feature.analytics.sampleAnalyticsLongOsNames
import dev.hostapp.mobile.feature.analytics.sampleAnalyticsReferenceNames
import dev.hostapp.mobile.feature.analytics.sampleAnalyticsSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AnalyticsPresentationTest {

    private val summary = sampleAnalyticsSummary()

    @Test
    fun `статусная разбивка сохраняет порядок API и подписи`() {
        val section = summary.toStatusSection()

        assertEquals("По статусу", section.title)
        assertEquals(
            listOf("Новая", "Одобрена", "Выполнена", "Отклонена", "Отменена"),
            section.rows.map { it.label },
        )
        assertEquals(listOf(5L, 4L, 41L, 12L, 6L), section.rows.map { it.count })
        assertEquals(
            listOf(
                AnalyticsRowTone.CREATED,
                AnalyticsRowTone.APPROVED,
                AnalyticsRowTone.COMPLETED,
                AnalyticsRowTone.REJECTED,
                AnalyticsRowTone.CANCELLED,
            ),
            section.rows.map { it.tone },
        )
    }

    @Test
    fun `разбивка по ОС подставляет имена и отдельно помечает null-ключ`() {
        val section = summary.toReferenceSection(sampleAnalyticsReferenceNames())

        assertEquals("По операционной системе", section.title)
        assertEquals(
            listOf(
                "Ubuntu 24.04 LTS",
                "Debian 12",
                "Ubuntu 22.04 LTS",
                "Windows Server 2022",
                "Без справочника",
            ),
            section.rows.map { it.label },
        )
        assertEquals(
            listOf(
                AnalyticsRowTone.OS_A,
                AnalyticsRowTone.OS_B,
                AnalyticsRowTone.OS_C,
                AnalyticsRowTone.OS_D,
                AnalyticsRowTone.NEUTRAL,
            ),
            section.rows.map { it.tone },
        )
        assertNull(section.rows.last().key)
        assertEquals(6L, section.rows.last().count)
    }

    @Test
    fun `без справочника используется код как есть`() {
        val section = summary.toReferenceSection(emptyMap())

        assertEquals("UBUNTU2404", section.rows.first().label)
        assertEquals("DEBIAN12", section.rows[1].label)
    }

    @Test
    fun `длинное имя ОС не обрезается на уровне presentation`() {
        val section = summary.toReferenceSection(sampleAnalyticsLongOsNames())
        val windows = section.rows.first { it.key == "WINDOWS2022" }

        assertEquals("Windows Server 2022 Datacenter Evaluation", windows.label)
    }

    @Test
    fun `разбивка по приоритету переводит STANDARD и HIGH`() {
        val section = summary.toPrioritySection()

        assertEquals("По приоритету", section.title)
        assertEquals(listOf("Обычный", "Высокий"), section.rows.map { it.label })
        assertEquals(listOf(59L, 9L), section.rows.map { it.count })
        assertEquals(
            listOf(AnalyticsRowTone.STANDARD, AnalyticsRowTone.HIGH),
            section.rows.map { it.tone },
        )
    }

    @Test
    fun `неизвестный статус показывается как есть`() {
        val unknown = summary.copy(byStatus = listOf(AnalyticsBucket(key = "PENDING", count = 2)))

        val row = unknown.toStatusSection().rows.single()

        assertEquals("PENDING", row.label)
        assertEquals(AnalyticsRowTone.NEUTRAL, row.tone)
    }

    @Test
    fun `formatCpu печатает один знак с запятой и прочерк для null`() {
        assertEquals("6,4", formatCpu(6.4))
        assertEquals("1,0", formatCpu(1.0))
        assertEquals("—", formatCpu(null))
    }

    @Test
    fun `formatCount группирует тысячи неразрывным пробелом`() {
        assertEquals("10\u00A0000", formatCount(10_000))
        assertEquals("68", formatCount(68))
        assertEquals("0", formatCount(0))
        assertEquals("1\u00A0248", formatCount(1_248))
    }

    @Test
    fun `formatPercent округляет до одного знака без хвостового нуля`() {
        assertEquals("60,3\u00A0%", formatPercent(41, 68))
        assertEquals("7,4\u00A0%", formatPercent(5, 68))
        assertEquals("100\u00A0%", formatPercent(68, 68))
        assertEquals("0\u00A0%", formatPercent(0, 0))
    }

    @Test
    fun `форма заявок согласуется с числом`() {
        assertEquals("1 заявка", formatRequests(1))
        assertEquals("2 заявки", formatRequests(2))
        assertEquals("68 заявок", formatRequests(68))
        assertEquals("11 заявок", formatRequests(11))
        assertEquals("21 заявка", formatRequests(21))
    }
}
