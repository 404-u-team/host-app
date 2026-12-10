package dev.hostapp.mobile.feature.servers.ui.list

import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.feature.servers.domain.Server
import dev.hostapp.mobile.feature.servers.domain.ServersRepository
import dev.hostapp.mobile.feature.servers.ui.ServersListMode
import dev.hostapp.mobile.testutil.MainDispatcherRule
import dev.hostapp.mobile.testutil.failure
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ServersListViewModelTest {

    @get:Rule val main = MainDispatcherRule()

    private val repo = mockk<ServersRepository>()

    private fun server(
        id: String,
        hostname: String,
        os: String? = "Ubuntu 22.04",
        ipv4: List<String> = listOf("10.0.0.$id"),
    ) = Server(
        id = id,
        hostname = hostname,
        os = os,
        ipv4Addresses = ipv4,
        ipv6Addresses = emptyList(),
        cpuCores = 4,
        ramGb = 8,
        diskGb = 100,
        createdAt = "2026-01-01T00:00:00Z",
        updatedAt = "2026-01-01T00:00:00Z",
    )

    private val servers = listOf(
        server("1", "web-01", os = "Ubuntu 22.04", ipv4 = listOf("10.0.0.1")),
        server("2", "db-01", os = "Debian 12", ipv4 = listOf("10.0.0.2")),
        server("3", "cache-01", os = null, ipv4 = listOf("192.168.1.3")),
    )

    @Test fun `init загружает весь список без пагинации`() {
        coEvery { repo.list() } returns Result.success(servers)

        val state = ServersListViewModel(repo).state.value

        assertEquals(ServersListMode.NORMAL, state.mode)
        assertEquals(3, state.items.size)
        assertFalse(state.canLoadMore)
        assertFalse(state.refreshing)
        assertFalse(state.loadingMore)
    }

    @Test fun `пустой ответ даёт EMPTY`() {
        coEvery { repo.list() } returns Result.success(emptyList())

        val state = ServersListViewModel(repo).state.value

        assertEquals(ServersListMode.EMPTY, state.mode)
        assertTrue(state.items.isEmpty())
    }

    @Test fun `ошибка загрузки даёт ERROR с баннером и retry перезагружает`() {
        coEvery { repo.list() } returnsMany listOf(
            failure<List<Server>>(AppError.Network()),
            Result.success(servers),
        )

        val vm = ServersListViewModel(repo)
        assertEquals(ServersListMode.ERROR, vm.state.value.mode)
        assertNotNull(vm.state.value.banner)

        vm.retry()

        assertEquals(ServersListMode.NORMAL, vm.state.value.mode)
        assertEquals(3, vm.state.value.items.size)
        assertNull(vm.state.value.banner)
        coVerify(exactly = 2) { repo.list() }
    }

    @Test fun `refresh перезапрашивает список`() {
        coEvery { repo.list() } returns Result.success(servers)

        val vm = ServersListViewModel(repo)
        vm.refresh()

        coVerify(exactly = 2) { repo.list() }
    }

    @Test fun `поиск фильтрует по hostname ОС и ipv4`() {
        coEvery { repo.list() } returns Result.success(servers)

        val vm = ServersListViewModel(repo)

        vm.onQueryChange("db-0")
        assertEquals(listOf("2"), vm.state.value.items.map { it.id })

        vm.onQueryChange("192.168")
        assertEquals(listOf("3"), vm.state.value.items.map { it.id })

        vm.onQueryChange("debian")
        assertEquals(listOf("2"), vm.state.value.items.map { it.id })

        vm.onQueryChange("")
        assertEquals(3, vm.state.value.items.size)
        assertEquals(ServersListMode.NORMAL, vm.state.value.mode)
    }

    @Test fun `поиск без совпадений даёт EMPTY с сохранённым запросом`() {
        coEvery { repo.list() } returns Result.success(servers)

        val vm = ServersListViewModel(repo)
        vm.onQueryChange("nope")

        assertEquals(ServersListMode.EMPTY, vm.state.value.mode)
        assertEquals("nope", vm.state.value.query)
        assertTrue(vm.state.value.items.isEmpty())
    }

    @Test fun `поиск игнорирует пробелы по краям`() {
        coEvery { repo.list() } returns Result.success(servers)

        val vm = ServersListViewModel(repo)
        vm.onQueryChange("  DB-01  ")

        assertEquals(listOf("2"), vm.state.value.items.map { it.id })
    }

    @Test fun `поиск фильтрует локально и не ходит в сеть повторно`() {
        coEvery { repo.list() } returns Result.success(servers)

        val vm = ServersListViewModel(repo)
        vm.onQueryChange("db")
        vm.onQueryChange("cache")

        assertEquals(listOf("3"), vm.state.value.items.map { it.id })
        coVerify(exactly = 1) { repo.list() }
    }

    @Test fun `retry после ошибки обновления возвращает список`() {
        coEvery { repo.list() } returnsMany listOf(
            Result.success(servers),
            failure<List<Server>>(AppError.Network()),
            Result.success(servers),
        )

        val vm = ServersListViewModel(repo)
        vm.refresh()
        assertEquals(ServersListMode.ERROR, vm.state.value.mode)
        assertNotNull(vm.state.value.banner)

        vm.retry()

        assertEquals(ServersListMode.NORMAL, vm.state.value.mode)
        assertEquals(3, vm.state.value.items.size)
        assertNull(vm.state.value.banner)
        coVerify(exactly = 3) { repo.list() }
    }
}
