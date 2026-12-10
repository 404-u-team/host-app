package dev.hostapp.mobile.feature.requests.ui.detail

import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.feature.requests.domain.Priority
import dev.hostapp.mobile.feature.requests.domain.Request
import dev.hostapp.mobile.feature.requests.domain.RequestStatus
import dev.hostapp.mobile.feature.requests.domain.RequestType
import dev.hostapp.mobile.feature.requests.domain.RequestsRepository
import dev.hostapp.mobile.testutil.MainDispatcherRule
import dev.hostapp.mobile.testutil.failure
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RequestDetailViewModelTest {

    @get:Rule val main = MainDispatcherRule()

    private val repo = mockk<RequestsRepository>()

    private fun request(
        id: String = "req-1",
        status: RequestStatus = RequestStatus.CREATED,
        archived: Boolean = false,
        version: Long = 7,
    ) = Request(
        id = id,
        externalId = "HST-0413",
        title = "Сервер для курсовой",
        description = "Нужен стенд",
        ownerId = "owner-1",
        referenceId = "os-debian",
        referenceCode = "DEBIAN12",
        os = "Debian 12",
        serverId = null,
        cpuCores = 8,
        ramGb = 32,
        diskGb = 500,
        status = status,
        type = RequestType.CREATE,
        urgent = false,
        priority = Priority.STANDARD,
        archived = archived,
        tags = listOf("coursework"),
        createdAt = "2026-12-10T10:00:00Z",
        updatedAt = "2026-12-10T10:00:00Z",
        version = version,
    )

    private fun viewModel(
        admin: Boolean = true,
        status: RequestStatus = RequestStatus.CREATED,
    ): RequestDetailViewModel {
        coEvery { repo.get("req-1") } returns Result.success(request(status = status))
        val vm = RequestDetailViewModel(repo)
        vm.setCanManageStatus(admin)
        vm.load("req-1")
        return vm
    }

    @Test fun `админ видит смену статуса, текущий статус не предлагается`() {
        val vm = viewModel(admin = true, status = RequestStatus.APPROVED)

        val state = vm.state.value
        assertTrue(state.canChangeStatus)
        assertFalse(RequestStatus.APPROVED in state.statusOptions)
        assertEquals(RequestStatus.entries.size - 1, state.statusOptions.size)
    }

    @Test fun `VIEWER не может открыть выбор статуса`() {
        val vm = viewModel(admin = false)

        assertFalse(vm.state.value.canChangeStatus)
        vm.onStatusChangeRequested()

        assertFalse(vm.state.value.statusPickerVisible)
        coVerify(exactly = 0) { repo.setStatus(any(), any()) }
    }

    @Test fun `смена статуса уходит в репозиторий и обновляет карточку`() = runTest {
        val vm = viewModel()
        coEvery { repo.setStatus("req-1", RequestStatus.APPROVED) } returns
            Result.success(request(status = RequestStatus.APPROVED, version = 8))

        vm.onStatusChangeRequested()
        assertTrue(vm.state.value.statusPickerVisible)
        vm.onStatusSelected(RequestStatus.APPROVED)
        assertTrue(vm.state.value.canConfirmStatus)

        vm.confirmStatusChange()

        val state = vm.state.value
        assertFalse(state.statusPickerVisible)
        assertNull(state.selectedStatus)
        assertNull(state.runningAction)
        assertEquals(RequestStatus.APPROVED, state.request?.status)
        assertEquals(8L, state.request?.version)
        coVerify(exactly = 1) { repo.setStatus("req-1", RequestStatus.APPROVED) }

        val event = vm.events.first()
        assertEquals(
            "Статус изменён: «Одобрена»",
            (event as RequestDetailEvent.ShowMessage).message,
        )
    }

    @Test fun `текущий статус выбрать нельзя`() {
        val vm = viewModel()

        vm.onStatusChangeRequested()
        vm.onStatusSelected(RequestStatus.CREATED)

        assertNull(vm.state.value.selectedStatus)
        assertFalse(vm.state.value.canConfirmStatus)
        coVerify(exactly = 0) { repo.setStatus(any(), any()) }
    }

    @Test fun `ошибка bulk показывает плашку и не меняет карточку`() {
        val vm = viewModel()
        coEvery { repo.setStatus(any(), any()) } returns
            failure(AppError.Conflict("Заявку в архиве нельзя изменить"))

        vm.onStatusChangeRequested()
        vm.onStatusSelected(RequestStatus.COMPLETED)
        vm.confirmStatusChange()

        val state = vm.state.value
        assertEquals(RequestStatus.CREATED, state.request?.status)
        assertEquals("Заявку в архиве нельзя изменить", state.banner?.text)
        assertNull(state.runningAction)
        assertFalse(state.versionConflict)
    }

    @Test fun `403 при смене статуса показывает недостаточно прав`() {
        val vm = viewModel()
        coEvery { repo.setStatus(any(), any()) } returns failure(AppError.Forbidden("Forbidden"))

        vm.onStatusChangeRequested()
        vm.onStatusSelected(RequestStatus.APPROVED)
        vm.confirmStatusChange()

        val state = vm.state.value
        assertEquals("Недостаточно прав", state.banner?.title)
        assertNull(state.runningAction)
        assertEquals(RequestStatus.CREATED, state.request?.status)
    }
}
