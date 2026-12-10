package dev.hostapp.mobile.feature.requests.ui.list

import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.feature.references.domain.OsReference
import dev.hostapp.mobile.feature.references.domain.ReferencesRepository
import dev.hostapp.mobile.feature.requests.domain.ArchiveFilter
import dev.hostapp.mobile.feature.requests.domain.CpuOp
import dev.hostapp.mobile.feature.requests.domain.Paged
import dev.hostapp.mobile.feature.requests.domain.Priority
import dev.hostapp.mobile.feature.requests.domain.Request
import dev.hostapp.mobile.feature.requests.domain.RequestSort
import dev.hostapp.mobile.feature.requests.domain.RequestStatus
import dev.hostapp.mobile.feature.requests.domain.RequestType
import dev.hostapp.mobile.feature.requests.domain.RequestsRepository
import dev.hostapp.mobile.feature.requests.domain.SortDirection
import dev.hostapp.mobile.feature.requests.ui.RequestsFilterDraft
import dev.hostapp.mobile.feature.requests.ui.RequestsFilterEvent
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RequestsListViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val repo = mockk<RequestsRepository>()
    private val references = mockk<ReferencesRepository>()

    init {
        coEvery { references.list(any()) } returns Result.success(emptyList())
    }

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
        val vm = RequestsListViewModel(repo, references)

        val state = vm.state.value
        assertEquals(listOf("1", "2"), state.items.map { it.id })
        assertEquals(RequestsListMode.NORMAL, state.mode)
        assertTrue(state.canLoadMore)
        assertFalse(state.refreshing)
        coVerify { repo.list(match { it.archive == ArchiveFilter.ACTIVE && it.page == 0 && it.size == RequestsListViewModel.PAGE_SIZE }) }
    }

    @Test fun `пустая страница даёт режим EMPTY`() {
        coEvery { repo.list(any()) } returns Result.success(page(emptyList()))
        val vm = RequestsListViewModel(repo, references)
        assertEquals(RequestsListMode.EMPTY, vm.state.value.mode)
        assertFalse(vm.state.value.canLoadMore)
    }

    @Test fun `сегменты маппятся в archive-фильтр`() {
        coEvery { repo.list(any()) } returns Result.success(page(listOf(request("1"))))
        val vm = RequestsListViewModel(repo, references)

        vm.onSegmentChange(RequestsSegment.ARCHIVE)
        assertEquals(RequestsSegment.ARCHIVE, vm.state.value.segment)
        coVerify { repo.list(match { it.archive == ArchiveFilter.ARCHIVED }) }

        vm.onSegmentChange(RequestsSegment.ALL)
        coVerify { repo.list(match { it.archive == ArchiveFilter.ALL }) }
    }

    @Test fun `поиск дебаунсится на 300 мс и обрезает пробелы`() {
        coEvery { repo.list(any()) } returns Result.success(page(emptyList()))
        val vm = RequestsListViewModel(repo, references)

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
        val vm = RequestsListViewModel(repo, references)

        assertTrue(vm.state.value.canLoadMore)
        vm.onLoadMore()

        assertEquals(listOf("1", "2"), vm.state.value.items.map { it.id })
        assertFalse(vm.state.value.loadingMore)
        assertFalse(vm.state.value.canLoadMore)
    }

    @Test fun `ошибка обновления сохраняет список и показывает плашку`() {
        coEvery { repo.list(any()) } returns Result.success(page(listOf(request("1"))))
        val vm = RequestsListViewModel(repo, references)

        coEvery { repo.list(any()) } returns failure(AppError.Network())
        vm.onRefresh()

        assertEquals(listOf("1"), vm.state.value.items.map { it.id })
        assertEquals(RequestsListMode.NORMAL, vm.state.value.mode)
        assertEquals("Нет связи с сервером", vm.state.value.banner?.title)
        assertFalse(vm.state.value.refreshing)
    }

    @Test fun `ошибка первой загрузки показывает экран ошибки и retry возвращает список`() {
        coEvery { repo.list(any()) } returns failure(AppError.Server(500, "x", correlationId = "c1"))
        val vm = RequestsListViewModel(repo, references)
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
        val vm = RequestsListViewModel(repo, references)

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
        val vm = RequestsListViewModel(repo, references)

        vm.onLoadMore()

        assertEquals(listOf("1", "2"), vm.state.value.items.map { it.id })
    }

    @Test fun `loadMore ничего не делает на последней странице`() {
        coEvery { repo.list(any()) } returns Result.success(page(listOf(request("1")), last = true))
        val vm = RequestsListViewModel(repo, references)

        assertFalse(vm.state.value.canLoadMore)
        vm.onLoadMore()

        coVerify(exactly = 1) { repo.list(any()) }
        assertFalse(vm.state.value.loadingMore)
    }

    @Test fun `повторный выбор того же сегмента не перезапрашивает список`() {
        coEvery { repo.list(any()) } returns Result.success(page(listOf(request("1"))))
        val vm = RequestsListViewModel(repo, references)

        vm.onSegmentChange(RequestsSegment.ACTIVE)

        coVerify(exactly = 1) { repo.list(any()) }
    }

    @Test fun `409 при обновлении показывается в плашке и сохраняет список`() {
        coEvery { repo.list(any()) } returns Result.success(page(listOf(request("1"))))
        val vm = RequestsListViewModel(repo, references)

        coEvery { repo.list(any()) } returns
            failure(AppError.Conflict("Заявка уже изменена", versionConflict = true))
        vm.onRefresh()

        assertEquals(listOf("1"), vm.state.value.items.map { it.id })
        assertEquals(RequestsListMode.NORMAL, vm.state.value.mode)
        assertEquals("Заявка уже изменена", vm.state.value.banner?.text)
        assertFalse(vm.state.value.refreshing)
    }

    @Test fun `открытие фильтров загружает справочник ОС`() {
        coEvery { repo.list(any()) } returns Result.success(page(emptyList()))
        coEvery { references.list(any()) } returns
            Result.success(listOf(OsReference("r1", "ubuntu-24.04", "Ubuntu 24.04", true)))
        val vm = RequestsListViewModel(repo, references)

        vm.onFilterEvent(RequestsFilterEvent.Open)

        val sheet = vm.state.value.filterSheet
        assertTrue(sheet.open)
        assertFalse(sheet.referencesLoading)
        assertNull(sheet.referencesError)
        assertEquals(listOf("Ubuntu 24.04"), sheet.references.map { it.name })
    }

    @Test fun `apply применяет фильтры, закрывает лист и грузит с нулевой страницы`() {
        coEvery { repo.list(any()) } returns Result.success(page(listOf(request("1"))))
        val vm = RequestsListViewModel(repo, references)

        vm.onFilterEvent(RequestsFilterEvent.Open)
        vm.onFilterEvent(
            RequestsFilterEvent.Update(
                RequestsFilterDraft(
                    status = RequestStatus.CREATED,
                    priority = Priority.HIGH,
                    referenceId = "r1",
                    urgentOnly = true,
                    tag = " crm ",
                    cpuText = "8",
                    cpuOp = CpuOp.GTE,
                    sort = RequestSort.CPU,
                    direction = SortDirection.ASC,
                ),
            ),
        )
        vm.onFilterEvent(RequestsFilterEvent.Apply)

        assertFalse(vm.state.value.filterSheet.open)
        assertEquals(6, vm.state.value.filters.activeCount)
        coVerify {
            repo.list(
                match {
                    it.page == 0 &&
                        it.status == RequestStatus.CREATED &&
                        it.priority == Priority.HIGH &&
                        it.referenceId == "r1" &&
                        it.urgent == true &&
                        it.tag == "crm" &&
                        it.cpu == 8 &&
                        it.cpuOp == CpuOp.GTE &&
                        it.sort == RequestSort.CPU &&
                        it.direction == SortDirection.ASC
                },
            )
        }
    }

    @Test fun `reset очищает поиск и фильтры и грузит список заново`() {
        coEvery { repo.list(any()) } returns Result.success(page(listOf(request("1"))))
        val vm = RequestsListViewModel(repo, references)

        vm.onQueryChange("nginx")
        vm.onFilterEvent(RequestsFilterEvent.Open)
        vm.onFilterEvent(RequestsFilterEvent.Update(RequestsFilterDraft(tag = "crm", urgentOnly = true)))
        vm.onFilterEvent(RequestsFilterEvent.Apply)

        vm.onFilterEvent(RequestsFilterEvent.Reset)

        assertEquals("", vm.state.value.query)
        assertEquals(0, vm.state.value.filters.activeCount)
        assertFalse(vm.state.value.filterSheet.open)
        coVerify {
            repo.list(
                match {
                    it.page == 0 &&
                        it.q == null &&
                        it.tag == null &&
                        it.urgent == null &&
                        it.sort == RequestSort.CREATED_AT &&
                        it.direction == SortDirection.DESC
                },
            )
        }
    }

    @Test fun `невалидный CPU не применяется и не перезапрашивает список`() {
        coEvery { repo.list(any()) } returns Result.success(page(listOf(request("1"))))
        val vm = RequestsListViewModel(repo, references)

        vm.onFilterEvent(RequestsFilterEvent.Open)
        vm.onFilterEvent(RequestsFilterEvent.Update(RequestsFilterDraft(cpuText = "999")))
        vm.onFilterEvent(RequestsFilterEvent.Apply)

        assertTrue(vm.state.value.filterSheet.open)
        assertNotNull(vm.state.value.filterSheet.draft.cpuError)
        assertEquals(0, vm.state.value.filters.activeCount)
        coVerify(exactly = 1) { repo.list(any()) }
    }

    @Test fun `ошибка справочника не блокирует фильтры, повтор загружает ОС`() {
        coEvery { repo.list(any()) } returns Result.success(page(emptyList()))
        coEvery { references.list(any()) } returns failure(AppError.Network())
        val vm = RequestsListViewModel(repo, references)

        vm.onFilterEvent(RequestsFilterEvent.Open)

        assertTrue(vm.state.value.filterSheet.open)
        assertEquals(RequestsListViewModel.REFERENCES_ERROR, vm.state.value.filterSheet.referencesError)
        assertFalse(vm.state.value.filterSheet.referencesLoading)

        coEvery { references.list(any()) } returns
            Result.success(listOf(OsReference("r1", "ubuntu-24.04", "Ubuntu 24.04", true)))
        vm.onFilterEvent(RequestsFilterEvent.RetryReferences)

        assertEquals(listOf("Ubuntu 24.04"), vm.state.value.filterSheet.references.map { it.name })
        assertNull(vm.state.value.filterSheet.referencesError)
    }

    @Test fun `применённые фильтры сохраняются при смене поиска и сегмента`() {
        coEvery { repo.list(any()) } returns Result.success(page(listOf(request("1"))))
        val vm = RequestsListViewModel(repo, references)

        vm.onFilterEvent(RequestsFilterEvent.Open)
        vm.onFilterEvent(RequestsFilterEvent.Update(RequestsFilterDraft(status = RequestStatus.CREATED)))
        vm.onFilterEvent(RequestsFilterEvent.Apply)

        vm.onQueryChange("nginx")
        main.dispatcher.scheduler.advanceTimeBy(RequestsListViewModel.QUERY_DEBOUNCE_MS)
        main.dispatcher.scheduler.runCurrent()
        vm.onSegmentChange(RequestsSegment.ARCHIVE)

        coVerify {
            repo.list(
                match {
                    it.q == "nginx" &&
                        it.status == RequestStatus.CREATED &&
                        it.archive == ArchiveFilter.ARCHIVED
                },
            )
        }
    }
}
