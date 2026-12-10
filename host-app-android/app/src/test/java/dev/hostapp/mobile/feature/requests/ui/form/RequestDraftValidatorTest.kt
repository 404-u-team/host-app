package dev.hostapp.mobile.feature.requests.ui.form

import dev.hostapp.mobile.feature.requests.domain.RequestDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RequestDraftValidatorTest {

    private fun draft(
        externalId: String? = null,
        title: String = "Сервер для курсовой",
        description: String = "",
        referenceId: String = "os-debian",
        cpuCores: Int = 2,
        ramGb: Int = 4,
        diskGb: Int = 40,
        urgent: Boolean = false,
        tags: List<String> = emptyList(),
    ) = RequestDraft(
        externalId = externalId,
        title = title,
        description = description,
        referenceId = referenceId,
        cpuCores = cpuCores,
        ramGb = ramGb,
        diskGb = diskGb,
        urgent = urgent,
        tags = tags,
    )

    @Test
    fun `корректный черновик без ошибок`() {
        val errors = RequestDraftValidator.validate(draft(externalId = "HST-101", tags = listOf("crm")))
        assertFalse(errors.hasAny)
    }

    @Test
    fun `пустое описание допустимо`() {
        assertNull(RequestDraftValidator.validate(draft(description = "")).description)
    }

    @Test
    fun `название обязательно`() {
        assertEquals("Введите название", RequestDraftValidator.validate(draft(title = "   ")).title)
    }

    @Test
    fun `название не длиннее 160 символов`() {
        val error = RequestDraftValidator.validate(draft(title = "а".repeat(161))).title
        assertEquals("Не больше 160 символов", error)
    }

    @Test
    fun `описание не длиннее 2000 символов`() {
        val error = RequestDraftValidator.validate(draft(description = "а".repeat(2001))).description
        assertEquals("Не больше 2 000 символов", error)
    }

    @Test
    fun `ОС обязательна`() {
        assertEquals("Выберите ОС", RequestDraftValidator.validate(draft(referenceId = " ")).referenceId)
    }

    @Test
    fun `внешний ID допускает латиницу цифры дефис и подчёркивание`() {
        val errors = RequestDraftValidator.validate(draft(externalId = "HST_101-test"))
        assertNull(errors.externalId)
    }

    @Test
    fun `внешний ID с пробелом не проходит`() {
        val error = RequestDraftValidator.validate(draft(externalId = "HST 101")).externalId
        assertEquals("Только латиница, цифры, «-» и «_»", error)
    }

    @Test
    fun `внешний ID не длиннее 80 символов`() {
        val error = RequestDraftValidator.validate(draft(externalId = "a".repeat(81))).externalId
        assertEquals("Не больше 80 символов", error)
    }

    @Test
    fun `ресурсы должны быть положительными`() {
        val errors = RequestDraftValidator.validate(draft(cpuCores = 0, ramGb = -1, diskGb = 0))
        assertNotNull(errors.cpuCores)
        assertNotNull(errors.ramGb)
        assertNotNull(errors.diskGb)
    }

    @Test
    fun `больше 20 тегов не проходит`() {
        val error = RequestDraftValidator.validate(draft(tags = (1..21).map { "tag$it" })).tags
        assertEquals("Не больше 20 тегов", error)
    }

    @Test
    fun `тег с пробелом не проходит`() {
        val error = RequestDraftValidator.validate(draft(tags = listOf("два слова"))).tags
        assertNotNull(error)
    }

    @Test
    fun `нормализация тегов снимает решётку и дубликаты`() {
        val normalized = RequestDraftValidator.normalizeTags(listOf(" #CRM ", "crm", "DevOps", "devops"))
        assertEquals(listOf("CRM", "DevOps"), normalized)
    }

    @Test
    fun `пустой тег после нормализации отбрасывается`() {
        assertNull(RequestDraftValidator.normalizeTag("   "))
        assertEquals(listOf("crm"), RequestDraftValidator.normalizeTags(listOf(" # ", "#crm")))
    }

    @Test
    fun `ошибка добавления тега`() {
        assertEquals("Такой тег уже есть", RequestDraftValidator.tagError("#CRM", listOf("crm")))
        assertEquals("Только буквы, цифры, «-» и «_»", RequestDraftValidator.tagError("a b", emptyList()))
        assertNull(RequestDraftValidator.tagError("#new-tag", listOf("crm")))
    }

    @Test
    fun `внешний ID из пробелов отправляется как null`() {
        assertNull(RequestDraftValidator.normalizeExternalId("   "))
        assertEquals("HST-1", RequestDraftValidator.normalizeExternalId(" HST-1 "))
    }

    @Test
    fun `черновик из состояния формы нормализует поля`() {
        val state = RequestFormUiState(
            externalId = "  ",
            title = "  Название  ",
            description = "  Описание  ",
            referenceId = "os-debian",
            tags = listOf("#CRM", "crm"),
        )
        val draft = state.toDraft()
        assertNull(draft.externalId)
        assertEquals("Название", draft.title)
        assertEquals("Описание", draft.description)
        assertEquals(listOf("CRM"), draft.tags)
    }

    @Test
    fun `состояние по умолчанию помечает необязательные поля пустыми`() {
        val draft = RequestFormUiState().toDraft()
        assertEquals("", draft.description)
        assertEquals(RequestDraftDefaults.CPU_CORES, draft.cpuCores)
        assertTrue(draft.tags.isEmpty())
    }
}
