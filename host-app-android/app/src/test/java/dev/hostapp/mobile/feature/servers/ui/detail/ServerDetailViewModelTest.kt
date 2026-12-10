package dev.hostapp.mobile.feature.servers.ui.detail

import androidx.lifecycle.SavedStateHandle
import dev.hostapp.mobile.core.auth.Role
import dev.hostapp.mobile.core.auth.SessionManager
import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.feature.servers.domain.Server
import dev.hostapp.mobile.feature.servers.domain.ServersRepository
import dev.hostapp.mobile.testutil.MainDispatcherRule
import dev.hostapp.mobile.testutil.failure
import dev.hostapp.mobile.testutil.testUser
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

class ServerDetailViewModelTest {

    @get:Rule val main = MainDispatcherRule()

    private val repo = mockk<ServersRepository>()
    private val session = SessionManager()

    private fun server(
        id: String = "srv-1",
        hostname: String = "web-01",
        ipv4: List<String> = listOf("10.20.4.13"),
        ipv6: List<String> = listOf("fe80::1"),
    ) = Server(
        id = id,
        hostname = hostname,
        os = "Ubuntu 22.04",
        ipv4Addresses = ipv4,
        ipv6Addresses = ipv6,
        cpuCores = 8,
        ramGb = 32,
        diskGb = 500,
        createdAt = "2026-01-12T08:00:00Z",
        updatedAt = "2026-01-13T09:30:00Z",
    )

    private fun viewModel(
        id: String = "srv-1",
        admin: Boolean = true,
    ): ServerDetailViewModel {
        session.activate(testUser(roles = if (admin) setOf(Role.ADMIN) else setOf(Role.VIEWER)))
        return ServerDetailViewModel(
            savedStateHandle = SavedStateHandle(mapOf(SERVER_DETAIL_ID_ARG to id)),
            repository = repo,
            session = session,
        )
    }

    @Test fun `init загружает сервер и открывает режим чтения`() {
        coEvery { repo.get("srv-1") } returns Result.success(server())

        val state = viewModel().state.value

        assertEquals(ServerDetailMode.READ, state.mode)
        assertEquals("web-01", state.server?.hostname)
        assertEquals("web-01", state.form.hostname)
        assertTrue(state.canManage)
        assertNull(state.banner)
    }

    @Test fun `404 переводит экран в ошибку с действием к списку`() {
        coEvery { repo.get("srv-1") } returns failure(AppError.NotFound("Server not found"))

        val state = viewModel().state.value

        assertEquals(ServerDetailMode.ERROR, state.mode)
        assertTrue(state.notFound)
        assertEquals("Сервер не найден", state.banner?.title)
    }

    @Test fun `403 при загрузке показывает баннер недостаточно прав`() {
        coEvery { repo.get("srv-1") } returns failure(AppError.Forbidden("Forbidden"))

        val state = viewModel().state.value

        assertEquals(ServerDetailMode.ERROR, state.mode)
        assertFalse(state.notFound)
        assertEquals("Недостаточно прав", state.banner?.title)
    }

    @Test fun `VIEWER не может открыть правку или удаление`() {
        coEvery { repo.get("srv-1") } returns Result.success(server())

        val vm = viewModel(admin = false)
        assertFalse(vm.state.value.canManage)

        vm.onEdit()
        assertEquals(ServerDetailMode.READ, vm.state.value.mode)

        vm.requestDelete()
        assertFalse(vm.state.value.deleteDialogVisible)
    }

    @Test fun `пустой hostname не уходит в сеть`() {
        coEvery { repo.get("srv-1") } returns Result.success(server())
        val vm = viewModel()

        vm.onEdit()
        vm.onHostnameChange("   ")
        vm.save()

        assertEquals("Укажите hostname", vm.state.value.form.hostnameError)
        assertEquals(ServerDetailMode.EDIT, vm.state.value.mode)
        coVerify(exactly = 0) { repo.update(any(), any()) }
    }

    @Test fun `неположительные ресурсы не уходят в сеть`() {
        coEvery { repo.get("srv-1") } returns Result.success(server())
        val vm = viewModel()

        vm.onEdit()
        vm.onCpuChange(0)
        vm.onRamChange(-1)
        vm.onDiskChange(0)
        vm.save()

        assertEquals("Введите целое число больше нуля", vm.state.value.form.cpuCoresError)
        assertEquals("Введите целое число больше нуля", vm.state.value.form.ramGbError)
        assertEquals("Введите целое число больше нуля", vm.state.value.form.diskGbError)
        coVerify(exactly = 0) { repo.update(any(), any()) }
    }

    @Test fun `сохранение отправляет черновик и эмитит Updated`() = runTest {
        coEvery { repo.get("srv-1") } returns Result.success(server())
        coEvery { repo.update("srv-1", any()) } returns Result.success(server(hostname = "web-02"))
        val vm = viewModel()

        vm.onEdit()
        vm.onHostnameChange(" web-02 ")
        vm.onIpv4Change("10.0.0.1\n10.0.0.2, 10.0.0.3")
        vm.onIpv6Change("fe80::1\nfe80::1")
        vm.onCpuChange(16)
        vm.save()

        val state = vm.state.value
        assertEquals(ServerDetailMode.READ, state.mode)
        assertEquals("web-02", state.server?.hostname)
        assertEquals("Изменения сохранены", state.message)
        assertFalse(state.saving)
        coVerify {
            repo.update("srv-1", match {
                it.hostname == "web-02" &&
                    it.ipv4Addresses == listOf("10.0.0.1", "10.0.0.2", "10.0.0.3") &&
                    it.ipv6Addresses == listOf("fe80::1") &&
                    it.cpuCores == 16
            })
        }

        val event = vm.events.first()
        assertTrue(event is ServerDetailEvent.Updated)
        assertEquals("web-02", (event as ServerDetailEvent.Updated).server.hostname)
    }

    @Test fun `конфликт версий возвращает чтение с предложением обновить`() {
        coEvery { repo.get("srv-1") } returns Result.success(server())
        coEvery { repo.update("srv-1", any()) } returns
            failure(AppError.Conflict("Conflict", versionConflict = true, correlationId = "c-1"))
        val vm = viewModel()

        vm.onEdit()
        vm.save()

        val state = vm.state.value
        assertEquals(ServerDetailMode.READ, state.mode)
        assertEquals("Данные изменились", state.banner?.title)
        assertEquals("Обновить", state.bannerActionLabel)
        assertEquals("c-1", state.banner?.correlationId)
        assertFalse(state.saving)
    }

    @Test fun `ошибка валидации с полями раскладывается по полям формы`() {
        coEvery { repo.get("srv-1") } returns Result.success(server())
        coEvery { repo.update("srv-1", any()) } returns
            failure(AppError.Validation("Проверьте поля", fields = mapOf("hostname" to "Слишком длинный")))
        val vm = viewModel()

        vm.onEdit()
        vm.save()

        assertEquals("Слишком длинный", vm.state.value.form.hostnameError)
        assertNull(vm.state.value.banner)
        assertEquals(ServerDetailMode.EDIT, vm.state.value.mode)
    }

    @Test fun `удаление успешно эмитит Deleted и закрывает диалог`() = runTest {
        coEvery { repo.get("srv-1") } returns Result.success(server())
        coEvery { repo.delete("srv-1") } returns Result.success(Unit)
        val vm = viewModel()

        vm.requestDelete()
        assertTrue(vm.state.value.deleteDialogVisible)
        vm.confirmDelete()

        assertFalse(vm.state.value.deleteDialogVisible)
        assertFalse(vm.state.value.deleting)
        assertEquals(ServerDetailEvent.Deleted, vm.events.first())
        coVerify(exactly = 1) { repo.delete("srv-1") }
    }

    @Test fun `403 при удалении оставляет карточку и показывает баннер`() {
        coEvery { repo.get("srv-1") } returns Result.success(server())
        coEvery { repo.delete("srv-1") } returns failure(AppError.Forbidden("Forbidden"))
        val vm = viewModel()

        vm.requestDelete()
        vm.confirmDelete()

        val state = vm.state.value
        assertEquals(ServerDetailMode.READ, state.mode)
        assertFalse(state.deleteDialogVisible)
        assertEquals("Недостаточно прав", state.banner?.title)
        assertEquals("Удалять серверы может только администратор.", state.banner?.text)
    }

    @Test fun `отмена правки возвращает данные сервера`() {
        coEvery { repo.get("srv-1") } returns Result.success(server())
        val vm = viewModel()

        vm.onEdit()
        vm.onHostnameChange("broken")
        vm.onCancelEdit()

        assertEquals(ServerDetailMode.READ, vm.state.value.mode)
        assertEquals("web-01", vm.state.value.form.hostname)
    }

    @Test fun `обновление после конфликта перезапрашивает сервер`() {
        coEvery { repo.get("srv-1") } returns Result.success(server())
        val vm = viewModel()
        vm.retry()

        assertEquals(ServerDetailMode.READ, vm.state.value.mode)
        coVerify(exactly = 2) { repo.get("srv-1") }
    }
}
