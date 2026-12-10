package dev.hostapp.mobile.feature.requests.ui.form

import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.feature.references.domain.OsReference
import dev.hostapp.mobile.feature.references.domain.ReferencesRepository
import dev.hostapp.mobile.feature.requests.domain.Priority
import dev.hostapp.mobile.feature.requests.domain.Request
import dev.hostapp.mobile.feature.requests.domain.RequestDraft
import dev.hostapp.mobile.feature.requests.domain.RequestStatus
import dev.hostapp.mobile.feature.requests.domain.RequestType
import dev.hostapp.mobile.feature.requests.domain.RequestsRepository
import dev.hostapp.mobile.testutil.MainDispatcherRule
import dev.hostapp.mobile.testutil.failure
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RequestFormViewModelTest {
    @get:Rule val main = MainDispatcherRule()

    private val requests = mockk<RequestsRepository>()
    private val references = mockk<ReferencesRepository>()

    private val os = listOf(
        OsReference("os-debian", "DEBIAN12", "Debian 12", enabled = true),
        OsReference("os-astra", "ASTRA", "Astra Linux", enabled = true),
    )

    private fun request(
        id: String = "req-1",
        externalId: String = "HST-0413",
        title: String = "Сервер для курсовой",
        description: String = "Нужен стенд",
        referenceId: String? = "os-debian",
        cpuCores: Int = 8,
        ramGb: Int = 32,
        diskGb: Int = 500,
        urgent: Boolean = false,
        tags: List<String> = listOf("coursework"),
        version: Long = 7,
    ) = Request(
        id = id,
        externalId = externalId,
        title = title,
        description = description,
        ownerId = "owner-1",
        referenceId = referenceId,
        referenceCode = "DEBIAN12",
        os = "Debian 12",
        serverId = null,
        cpuCores = cpuCores,
        ramGb = ramGb,
        diskGb = diskGb,
        status = RequestStatus.CREATED,
        type = RequestType.CREATE,
        urgent = urgent,
        priority = Priority.STANDARD,
        archived = false,
        tags = tags,
        createdAt = "2026-12-10T10:00:00Z",
        updatedAt = "2026-12-10T10:00:00Z",
        version = version,
    )

    private fun createVm() = RequestFormViewModel(requests, references)

    @Test
    fun `пустая форма не уходит на сервер и показывает ошибки полей`() = runTest {
        coEvery { references.list() } returns Result.success(os)
        val vm = createVm()
        vm.start(null)

        vm.submit()

        assertEquals("Введите название", vm.state.value.errors.title)
        assertEquals("Выберите ОС", vm.state.value.errors.referenceId)
        coVerify(exactly = 0) { requests.create(any()) }
    }

    @Test
    fun `создание отправляет нормализованный черновик и событие`() = runTest {
        coEvery { references.list() } returns Result.success(os)
        coEvery { requests.create(any()) } returns Result.success(request(version = 1))
        val vm = createVm()
        vm.start(null)

        vm.onTitleChange("  Сервер  ")
        vm.onDescriptionChange("   ")
        vm.onExternalIdChange("  HST-1  ")
        vm.onReferenceSelect("os-debian")
        vm.onCpuChange(4)
        vm.onRamChange(8)
        vm.onDiskChange(80)
        vm.onUrgentChange(true)
        vm.onAddTag("#DevOps")
        vm.submit()

        val draft = slot<RequestDraft>()
        coVerify { requests.create(capture(draft)) }
        assertEquals("Сервер", draft.captured.title)
        assertEquals("", draft.captured.description)
        assertEquals("HST-1", draft.captured.externalId)
        assertEquals("os-debian", draft.captured.referenceId)
        assertEquals(4, draft.captured.cpuCores)
        assertEquals(8, draft.captured.ramGb)
        assertEquals(80, draft.captured.diskGb)
        assertTrue(draft.captured.urgent)
        assertEquals(listOf("DevOps"), draft.captured.tags)

        val event = vm.events.first()
        assertTrue(event is RequestFormEvent.Saved)
        assertTrue((event as RequestFormEvent.Saved).created)
        assertEquals(1L, vm.state.value.version)
        assertFalse(vm.state.value.saving)
    }

    @Test
    fun `редактирование заполняет поля и отправляет версию`() = runTest {
        coEvery { references.list() } returns Result.success(os)
        coEvery { requests.get("req-1") } returns Result.success(request())
        coEvery { requests.update(eq("req-1"), any(), eq(7L)) } returns
            Result.success(request(title = "Новое название", version = 8))
        val vm = createVm()

        vm.start("req-1")

        assertEquals(RequestFormMode.EDIT, vm.state.value.mode)
        assertEquals("HST-0413", vm.state.value.externalId)
        assertEquals("Сервер для курсовой", vm.state.value.title)
        assertEquals("os-debian", vm.state.value.referenceId)
        assertEquals(8, vm.state.value.cpuCores)
        assertEquals(7L, vm.state.value.version)
        assertFalse(vm.state.value.initialLoading)

        vm.onTitleChange("Новое название")
        vm.submit()

        coVerify { requests.update("req-1", match { it.title == "Новое название" }, 7L) }
        val event = vm.events.first()
        assertTrue(event is RequestFormEvent.Saved)
        assertFalse((event as RequestFormEvent.Saved).created)
        assertEquals(8L, vm.state.value.version)
    }

    @Test
    fun `ошибки полей от сервера раскладываются по полям`() = runTest {
        coEvery { references.list() } returns Result.success(os)
        coEvery { requests.create(any()) } returns failure(
            AppError.Validation(
                "Проверьте поля",
                mapOf("data.title" to "Слишком длинное", "tags" to "Не больше 20"),
            ),
        )
        val vm = createVm()
        vm.start(null)
        vm.onTitleChange("Название")
        vm.onReferenceSelect("os-debian")
        vm.submit()

        assertEquals("Слишком длинное", vm.state.value.errors.title)
        assertEquals("Не больше 20", vm.state.value.errors.tags)
        assertNull(vm.state.value.banner)
        assertFalse(vm.state.value.saving)
    }

    @Test
    fun `409 с конфликтом версий поднимает диалог и перезагружает карточку`() = runTest {
        coEvery { references.list() } returns Result.success(os)
        coEvery { requests.get("req-1") } returnsMany listOf(
            Result.success(request(version = 7)),
            Result.success(request(title = "Чужая правка", version = 9)),
        )
        coEvery { requests.update(any(), any(), any()) } returns
            failure(AppError.Conflict("Конфликт версий", versionConflict = true))
        val vm = createVm()
        vm.start("req-1")

        vm.submit()
        assertTrue(vm.state.value.versionConflict)
        assertNull(vm.state.value.banner)

        vm.reloadAfterConflict()

        assertFalse(vm.state.value.versionConflict)
        assertEquals(9L, vm.state.value.version)
        assertEquals("Чужая правка", vm.state.value.title)
        coVerify(exactly = 2) { requests.get("req-1") }
    }

    @Test
    fun `403 показывает плашку недостаточно прав`() = runTest {
        coEvery { references.list() } returns Result.success(os)
        coEvery { requests.create(any()) } returns failure(AppError.Forbidden("nope"))
        val vm = createVm()
        vm.start(null)
        vm.onTitleChange("Название")
        vm.onReferenceSelect("os-debian")
        vm.submit()

        assertEquals("Недостаточно прав", vm.state.value.banner?.title)
        assertFalse(vm.state.value.saving)
    }

    @Test
    fun `404 при сохранении предлагает вернуться к списку`() = runTest {
        coEvery { references.list() } returns Result.success(os)
        coEvery { requests.create(any()) } returns failure(AppError.NotFound("нет"))
        val vm = createVm()
        vm.start(null)
        vm.onTitleChange("Название")
        vm.onReferenceSelect("os-debian")
        vm.submit()

        assertTrue(vm.state.value.notFound)
        assertEquals("Заявка не найдена", vm.state.value.banner?.title)
    }

    @Test
    fun `404 при загрузке редактирования показывает экран заявка не найдена`() = runTest {
        coEvery { references.list() } returns Result.success(os)
        coEvery { requests.get("req-1") } returns failure(AppError.NotFound("нет"))
        val vm = createVm()

        vm.start("req-1")

        assertTrue(vm.state.value.loadNotFound)
        assertNull(vm.state.value.loadError)
        assertFalse(vm.state.value.initialLoading)
    }

    @Test
    fun `сетевая ошибка загрузки показывает плашку с повтором`() = runTest {
        coEvery { references.list() } returns Result.success(os)
        coEvery { requests.get("req-1") } returns failure(AppError.Network())
        val vm = createVm()

        vm.start("req-1")

        assertEquals("Нет связи с сервером", vm.state.value.loadError?.title)
        assertFalse(vm.state.value.initialLoading)
    }

    @Test
    fun `список ОС загружается и сортируется`() = runTest {
        coEvery { references.list() } returns Result.success(
            listOf(
                OsReference("os-astra", "ASTRA", "Astra Linux", enabled = true),
                OsReference("os-debian", "DEBIAN12", "Debian 12", enabled = true),
            ),
        )
        val vm = createVm()
        vm.start(null)

        assertEquals(listOf("Astra Linux", "Debian 12"), vm.state.value.references.map { it.name })
        assertFalse(vm.state.value.referencesLoading)
        assertNull(vm.state.value.referencesError)
    }

    @Test
    fun `ошибка справочника ОС показывает повтор`() = runTest {
        coEvery { references.list() } returns failure(AppError.Network())
        val vm = createVm()
        vm.start(null)

        assertEquals("Не удалось загрузить список ОС", vm.state.value.referencesError)
        assertFalse(vm.state.value.referencesLoading)
    }

    @Test
    fun `теги нормализуются дубликаты и удаление`() = runTest {
        coEvery { references.list() } returns Result.success(os)
        val vm = createVm()
        vm.start(null)

        vm.onAddTag(" #DevOps ")
        assertEquals(listOf("DevOps"), vm.state.value.tags)
        assertEquals("", vm.state.value.tagInput)

        vm.onAddTag("devops")
        assertEquals("Такой тег уже есть", vm.state.value.errors.tags)
        assertEquals(listOf("DevOps"), vm.state.value.tags)

        vm.onRemoveTag("DevOps")
        assertTrue(vm.state.value.tags.isEmpty())
    }

    @Test
    fun `сеть при сохранении показывает плашку`() = runTest {
        coEvery { references.list() } returns Result.success(os)
        coEvery { requests.create(any()) } returns failure(AppError.Network())
        val vm = createVm()
        vm.start(null)
        vm.onTitleChange("Название")
        vm.onReferenceSelect("os-debian")
        vm.submit()

        assertEquals("Нет связи с сервером", vm.state.value.banner?.title)
        assertNotNull(vm.state.value.banner)
        assertFalse(vm.state.value.saving)
    }
}
