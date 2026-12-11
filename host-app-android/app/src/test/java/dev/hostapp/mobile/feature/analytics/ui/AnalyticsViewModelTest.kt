package dev.hostapp.mobile.feature.analytics.ui

import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.feature.analytics.domain.AnalyticsRepository
import dev.hostapp.mobile.feature.analytics.domain.AnalyticsSummary
import dev.hostapp.mobile.feature.references.domain.OsReference
import dev.hostapp.mobile.feature.references.domain.ReferencesRepository
import dev.hostapp.mobile.testutil.MainDispatcherRule
import dev.hostapp.mobile.testutil.failure
import dev.hostapp.mobile.testutil.runTestWithGate
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AnalyticsViewModelTest {

    @get:Rule val main = MainDispatcherRule()

    private val repo = mockk<AnalyticsRepository>()
    private val references = mockk<ReferencesRepository>()

    @Before
    fun setUp() {
        coEvery { references.list(any()) } returns Result.success(emptyList())
    }

    private fun vm() = AnalyticsViewModel(repo, references)

    private fun summary(total: Long = 5, averageCpu: Double? = 4.5) = AnalyticsSummary(
        total = total,
        active = total,
        archived = 0,
        urgent = 0,
        averageCpu = averageCpu,
        byReference = emptyList(),
        byStatus = emptyList(),
        byPriority = emptyList(),
    )

    private fun reference(code: String, name: String) = OsReference(
        id = "ref-$code",
        code = code,
        name = name,
        enabled = true,
    )

    @Test fun `до ensureLoaded репозиторий не вызывается`() {
        vm()

        coVerify(exactly = 0) { repo.summary() }
        coVerify(exactly = 0) { references.list(any()) }
    }

    @Test fun `повторный ensureLoaded не ходит в сеть второй раз`() {
        coEvery { repo.summary() } returns Result.success(summary(total = 3))

        val vm = vm()
        vm.ensureLoaded()
        vm.ensureLoaded()

        coVerify(exactly = 1) { repo.summary() }
        assertEquals(AnalyticsMode.CONTENT, vm.state.value.mode)
    }

    @Test fun `успешная загрузка даёт CONTENT и подписи справочника`() {
        coEvery { repo.summary() } returns Result.success(summary(total = 12))
        coEvery { references.list(any()) } returns Result.success(
            listOf(reference("DEBIAN12", "Debian 12"), reference("UBUNTU22", "Ubuntu 22.04")),
        )

        val vm = vm()
        vm.ensureLoaded()

        val state = vm.state.value
        assertEquals(AnalyticsMode.CONTENT, state.mode)
        assertEquals(12L, state.summary?.total)
        assertNull(state.firstLoadError)
        assertNull(state.refreshError)
        assertFalse(state.refreshing)
        assertEquals(
            mapOf("DEBIAN12" to "Debian 12", "UBUNTU22" to "Ubuntu 22.04"),
            state.referenceNames,
        )
    }

    @Test fun `total = 0 даёт EMPTY`() {
        coEvery { repo.summary() } returns Result.success(summary(total = 0))

        val vm = vm()
        vm.ensureLoaded()

        assertEquals(AnalyticsMode.EMPTY, vm.state.value.mode)
        assertEquals(0L, vm.state.value.summary?.total)
    }

    @Test fun `403 даёт FORBIDDEN без баннера первой загрузки`() {
        coEvery { repo.summary() } returns failure(AppError.Forbidden("Нет доступа к аналитике"))

        val vm = vm()
        vm.ensureLoaded()

        assertEquals(AnalyticsMode.FORBIDDEN, vm.state.value.mode)
        assertNull(vm.state.value.firstLoadError)
        assertNull(vm.state.value.summary)
    }

    @Test fun `прочая ошибка первой загрузки даёт ERROR с баннером`() {
        coEvery { repo.summary() } returns failure(AppError.Network())

        val vm = vm()
        vm.ensureLoaded()

        assertEquals(AnalyticsMode.ERROR, vm.state.value.mode)
        assertNotNull(vm.state.value.firstLoadError)
        assertNull(vm.state.value.summary)
    }

    @Test fun `retry после ошибки загружает сводку`() {
        coEvery { repo.summary() } returnsMany listOf(
            failure(AppError.Network()),
            Result.success(summary(total = 4)),
        )

        val vm = vm()
        vm.ensureLoaded()
        assertEquals(AnalyticsMode.ERROR, vm.state.value.mode)

        vm.retry()

        assertEquals(AnalyticsMode.CONTENT, vm.state.value.mode)
        assertEquals(4L, vm.state.value.summary?.total)
        assertNull(vm.state.value.firstLoadError)
        coVerify(exactly = 2) { repo.summary() }
    }

    @Test fun `refresh показывает refreshing и не стирает старые данные до ответа`() = runTestWithGate { gate ->
        var calls = 0
        coEvery { repo.summary() } coAnswers {
            calls++
            if (calls == 1) {
                Result.success(summary(total = 5))
            } else {
                gate.await()
                Result.success(summary(total = 9))
            }
        }

        val vm = vm()
        vm.ensureLoaded()
        assertEquals(5L, vm.state.value.summary?.total)

        vm.refresh()

        assertTrue(vm.state.value.refreshing)
        assertEquals(5L, vm.state.value.summary?.total)
        assertNull(vm.state.value.refreshError)

        gate.complete(Unit)

        assertFalse(vm.state.value.refreshing)
        assertEquals(9L, vm.state.value.summary?.total)
        assertTrue(vm.state.value.refreshSucceeded)
        coVerify(exactly = 2) { repo.summary() }
    }

    @Test fun `повторный refresh во время запроса игнорируется`() = runTestWithGate { gate ->
        var calls = 0
        coEvery { repo.summary() } coAnswers {
            calls++
            if (calls == 1) {
                Result.success(summary(total = 5))
            } else {
                gate.await()
                Result.success(summary(total = 6))
            }
        }

        val vm = vm()
        vm.ensureLoaded()
        vm.refresh()
        vm.refresh()

        coVerify(exactly = 2) { repo.summary() }
        gate.complete(Unit)
        assertEquals(6L, vm.state.value.summary?.total)
    }

    @Test fun `ошибка refresh не стирает summary и ставит refreshError`() {
        coEvery { repo.summary() } returnsMany listOf(
            Result.success(summary(total = 5)),
            failure(AppError.Timeout()),
        )

        val vm = vm()
        vm.ensureLoaded()
        vm.refresh()

        val state = vm.state.value
        assertEquals(5L, state.summary?.total)
        assertEquals(AnalyticsMode.CONTENT, state.mode)
        assertFalse(state.refreshing)
        assertNotNull(state.refreshError)
        assertFalse(state.refreshSucceeded)
    }

    @Test fun `ошибка справочника не мешает сводке`() {
        coEvery { repo.summary() } returns Result.success(summary(total = 7))
        coEvery { references.list(any()) } returns failure(AppError.Network())

        val vm = vm()
        vm.ensureLoaded()

        assertEquals(AnalyticsMode.CONTENT, vm.state.value.mode)
        assertEquals(7L, vm.state.value.summary?.total)
        assertTrue(vm.state.value.referenceNames.isEmpty())
        assertNull(vm.state.value.firstLoadError)
    }

    @Test fun `средний CPU null сохраняется в состоянии`() {
        coEvery { repo.summary() } returns Result.success(summary(total = 2, averageCpu = null))

        val vm = vm()
        vm.ensureLoaded()

        assertNotNull(vm.state.value.summary)
        assertNull(vm.state.value.summary?.averageCpu)
    }

    @Test fun `updatedAtLabel — локальное время в формате HH mm`() {
        coEvery { repo.summary() } returns Result.success(summary(total = 1))

        val vm = vm()
        vm.ensureLoaded()

        val label = vm.state.value.updatedAtLabel
        assertNotNull(label)
        assertTrue(label!!.matches(Regex("\\d{2}:\\d{2}")))
    }

    @Test fun `onRefreshErrorShown очищает ошибку обновления`() {
        coEvery { repo.summary() } returnsMany listOf(
            Result.success(summary(total = 5)),
            failure(AppError.Network()),
        )

        val vm = vm()
        vm.ensureLoaded()
        vm.refresh()
        assertNotNull(vm.state.value.refreshError)

        vm.onRefreshErrorShown()

        assertNull(vm.state.value.refreshError)
        assertEquals(5L, vm.state.value.summary?.total)
    }

    @Test fun `onRefreshSuccessShown сбрасывает флаг успеха`() {
        coEvery { repo.summary() } returns Result.success(summary(total = 5))

        val vm = vm()
        vm.ensureLoaded()
        vm.refresh()
        assertTrue(vm.state.value.refreshSucceeded)

        vm.onRefreshSuccessShown()

        assertFalse(vm.state.value.refreshSucceeded)
    }

    @Test fun `refresh при 403 переводит экран в FORBIDDEN`() {
        coEvery { repo.summary() } returnsMany listOf(
            Result.success(summary(total = 5)),
            failure(AppError.Forbidden("Права отозваны")),
        )

        val vm = vm()
        vm.ensureLoaded()
        vm.refresh()

        assertEquals(AnalyticsMode.FORBIDDEN, vm.state.value.mode)
        assertNull(vm.state.value.refreshError)
        assertFalse(vm.state.value.refreshing)
    }
}
