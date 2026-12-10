package dev.hostapp.mobile.feature.requests.ui.list

import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.feature.requests.domain.ArchiveFilter
import dev.hostapp.mobile.feature.requests.domain.Paged
import dev.hostapp.mobile.feature.requests.domain.Priority
import dev.hostapp.mobile.feature.requests.domain.Request
import dev.hostapp.mobile.feature.requests.domain.RequestStatus
import dev.hostapp.mobile.feature.requests.domain.RequestType
import dev.hostapp.mobile.feature.requests.domain.RequestsRepository
import dev.hostapp.mobile.feature.requests.ui.RequestsListMode
import dev.hostapp.mobile.feature.requests.ui.RequestsSegment
import dev.hostapp.mobile.testutil.MainDispatcherRule
import dev.hostapp.mobile.testutil.failure
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RequestsListViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val repo = mockk<RequestsRepository>()

    private fun request(id: String, archived: Boolean = false) = Request(
        id = id,
        externalId = "REQ-$id",
        title = "Заявка $id",
        description = "",
        ownerId = "owner",
        referenceId = null,
        referenceCode = null,
        os = "Ubuntu 24.04",
        serverId = null,
        cpuCores = 4,
        ramGb = 8,
        diskGb = 100,
        status = RequestStatus.CREATED,
        type = RequestType.CREATE,
        urgent = false,
        priority = Priority.STANDARD,
        archived = archived,
        tags = emptyList(),
        createdAt = "2026-12-01T10:00:00Z",
        updatedAt = "2026-12-01T10:00:00Z",
        version = 1,
    )

    private fun page(
        items: List<Request>,
        page: Int = 0,
        totalPages: Int = 1,
        last: Boolean = true,
    ) = Paged(
        items = items,
        page = page,
        size = RequestsListViewModel.PAGE_SIZE,
        totalElements = items.size.toLong(),
        totalPages = totalPages,
        last = last,
    )

    @Test fun `первая страница грузится в init`() {
        coEvery { repo.list(any()) } returns Result.success(page(listOf(request("1"), request("2")), totalPages = 2, last = false))
        val vm = RequestsListViewModel(repo)

        val state = vm.state.value
        assertEquals(listOf("1", "2"), state.items.map { it.id })
        assertEquals(RequestsListMode.NORMAL, state.mode)
        assertTrue(state.canLoadMore)
        assertFalse(state.refreshing)
        coVerify { repo.list(match { it.archive == ArchiveFilter.ACTIVE && it.page == 0 && it.size == RequestsListViewModel.PAGE_SIZE }) }
    }

    @Test fun `пустая страница даёт режим EMPTY`() {
        coEvery { repo.list(any()) } returns Result.success(page(emptyList()))
        val vm = RequestsListViewModel(repo)
        assertEquals(RequestsListMode.EMPTY, vm.state.value.mode)
        assertFalse(vm.state.value.canLoadMore)
    }

    @Test fun `сегменты маппятся в archive-фильтр`() {
        coEvery { repo.list(any()) } returns Result.success(page(listOf(request("1"))))
        val vm = RequestsListViewModel(repo)

        vm.onSegmentChange(RequestsSegment.ARCHIVE)
        assertEquals(RequestsSegment.ARCHIVE, vm.state.value.segment)
        coVerify { repo.list(match { it.archive == ArchiveFilter.ARCHIVED }) }

        vm.onSegmentChange(RequestsSegment.ALL)
        coVerify { repo.list(match { it.archive == ArchiveFilter.ALL }) }
    }

    @Test fun `поиск дебаунсится на 300 мс и обрезает пробелы`() {
        coEvery { repo.list(any()) } returns Result.success(page(emptyList()))
        val vm = RequestsListViewModel(repo)

        vm.onQueryChange("  nginx ")
        assertEquals("  nginx ", vm.state.value.query)
        coVerify(exactly = 1) { repo.list(any()) }

        main.dispatcher.scheduler.advanceTimeBy(RequestsListViewModel.QUERY_DEBOUNCE_MS - 1)
        main.dispatcher.scheduler.runCurrent()
        coVerify(exactly = 1) { repo.list(any()) }

        main.dispatcher.scheduler.advanceTimeBy(2)
        main.dispatcher.scheduler.runCurrent()
        coVerify(exactly = 2) { repo.list(any()) }
        coVerify { repo.list(match { it.q == "nginx" }) }
    }

    @Test fun `loadMore добавляет следующую страницу`() {
        coEvery { repo.list(match { it.page == 0 }) } returns
            Result.success(page(listOf(request("1")), page = 0, totalPages = 2, last = false))
        coEvery { repo.list(match { it.page == 1 }) } returns
            Result.success(page(listOf(request("2")), page = 1, totalPages = 2, last = true))
        val vm = RequestsListViewModel(repo)

        assertTrue(vm.state.value.canLoadMore)
        vm.onLoadMore()

        assertEquals(listOf("1", "2"), vm.state.value.items.map { it.id })
        assertFalse(vm.state.value.loadingMore)
        assertFalse(vm.state.value.canLoadMore)
    }

    @Test fun `ошибка обновления сохраняет список и показывает плашку`() {
        coEvery { repo.list(any()) } returns Result.success(page(listOf(request("1"))))
        val vm = RequestsListViewModel(repo)

        coEvery { repo.list(any()) } returns failure(AppError.Network())
        vm.onRefresh()

        assertEquals(listOf("1"), vm.state.value.items.map { it.id })
        assertEquals(RequestsListMode.NORMAL, vm.state.value.mode)
        assertEquals("Нет связи с сервером", vm.state.value.banner?.title)
        assertFalse(vm.state.value.refreshing)
    }

    @Test fun `ошибка первой загрузки показывает экран ошибки и retry возвращает список`() {
        coEvery { repo.list(any()) } returns failure(AppError.Server(500, "x", correlationId = "c1"))
        val vm = RequestsListViewModel(repo)
        assertEquals(RequestsListMode.ERROR, vm.state.value.mode)
        assertEquals("c1", vm.state.value.banner?.correlationId)

        coEvery { repo.list(any()) } returns Result.success(page(listOf(request("1"))))
        vm.onRetry()

        assertEquals(RequestsListMode.NORMAL, vm.state.value.mode)
        assertEquals(listOf("1"), vm.state.value.items.map { it.id })
        assertNull(vm.state.value.banner)
    }

    @Test fun `неудачная догрузка сохраняет список и разрешает повтор`() {
        coEvery { repo.list(match { it.page == 0 }) } returns
            Result.success(page(listOf(request("1")), page = 0, totalPages = 2, last = false))
        coEvery { repo.list(match { it.page == 1 }) } returns failure(AppError.Network())
        val vm = RequestsListViewModel(repo)

        vm.onLoadMore()

        assertEquals(listOf("1"), vm.state.value.items.map { it.id })
        assertEquals("Нет связи с сервером", vm.state.value.banner?.title)
        assertFalse(vm.state.value.loadingMore)
        assertTrue(vm.state.value.canLoadMore)

        coEvery { repo.list(match { it.page == 1 }) } returns
            Result.success(page(listOf(request("2")), page = 1, totalPages = 2, last = true))
        vm.onLoadMore()

        assertEquals(listOf("1", "2"), vm.state.value.items.map { it.id })
        assertNull(vm.state.value.banner)
        assertFalse(vm.state.value.canLoadMore)
    }

    @Test fun `догрузка не дублирует уже показанные заявки`() {
        coEvery { repo.list(match { it.page == 0 }) } returns
            Result.success(page(listOf(request("1")), page = 0, totalPages = 2, last = false))
        coEvery { repo.list(match { it.page == 1 }) } returns
            Result.success(page(listOf(request("1"), request("2")), page = 1, totalPages = 2, last = true))
        val vm = RequestsListViewModel(repo)

        vm.onLoadMore()

        assertEquals(listOf("1", "2"), vm.state.value.items.map { it.id })
    }

    @Test fun `loadMore ничего не делает на последней странице`() {
        coEvery { repo.list(any()) } returns Result.success(page(listOf(request("1")), last = true))
        val vm = RequestsListViewModel(repo)

        assertFalse(vm.state.value.canLoadMore)
        vm.onLoadMore()

        coVerify(exactly = 1) { repo.list(any()) }
        assertFalse(vm.state.value.loadingMore)
    }

    @Test fun `повторный выбор того же сегмента не перезапрашивает список`() {
        coEvery { repo.list(any()) } returns Result.success(page(listOf(request("1"))))
        val vm = RequestsListViewModel(repo)

        vm.onSegmentChange(RequestsSegment.ACTIVE)

        coVerify(exactly = 1) { repo.list(any()) }
    }

    @Test fun `409 при обновлении показывается в плашке и сохраняет список`() {
        coEvery { repo.list(any()) } returns Result.success(page(listOf(request("1"))))
        val vm = RequestsListViewModel(repo)

        coEvery { repo.list(any()) } returns
            failure(AppError.Conflict("Заявка уже изменена", versionConflict = true))
        vm.onRefresh()

        assertEquals(listOf("1"), vm.state.value.items.map { it.id })
        assertEquals(RequestsListMode.NORMAL, vm.state.value.mode)
        assertEquals("Заявка уже изменена", vm.state.value.banner?.text)
        assertFalse(vm.state.value.refreshing)
    }
}
