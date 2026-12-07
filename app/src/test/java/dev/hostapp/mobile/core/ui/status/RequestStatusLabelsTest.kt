package dev.hostapp.mobile.core.ui.status

import org.junit.Assert.assertEquals
import org.junit.Test

class RequestStatusLabelsTest {
    @Test
    fun approvedLabelMatchesWeb() {
        assertEquals("Одобрена", RequestStatusLabels.APPROVED)
        assertEquals("Одобрена", RequestStatusLabels.of("APPROVED"))
    }

    @Test
    fun remainingLabelsMatchStyleguide() {
        assertEquals("Новая", RequestStatusLabels.of("CREATED"))
        assertEquals("Выполнена", RequestStatusLabels.of("COMPLETED"))
        assertEquals("Отклонена", RequestStatusLabels.of("REJECTED"))
        assertEquals("Отменена", RequestStatusLabels.of("CANCELLED"))
    }
}
