package dev.hostapp.mobile.feature.session

import dev.hostapp.mobile.core.auth.SessionManager
import dev.hostapp.mobile.core.auth.SessionState
import dev.hostapp.mobile.feature.auth.domain.AuthRepository
import dev.hostapp.mobile.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SessionViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val repo = mockk<AuthRepository>(relaxed = true)
    private val session = SessionManager()

    @Test fun `при создании восстанавливает сессию`() {
        SessionViewModel(session, repo)
        coVerify(exactly = 1) { repo.restoreSession() }
    }

    @Test fun `повтор и выход идут в репозиторий`() {
        val vm = SessionViewModel(session, repo)
        vm.restore()
        vm.logout()
        coVerify(exactly = 2) { repo.restoreSession() }
        coVerify(exactly = 1) { repo.logout() }
    }

    @Test fun `состояние берётся из SessionManager`() {
        coEvery { repo.restoreSession() } returns Unit
        val vm = SessionViewModel(session, repo)
        assertEquals(SessionState.Restoring, vm.state.value)
        session.endSession(expired = true)
        assertEquals(SessionState.LoggedOut(true), vm.state.value)
    }

    @Test fun `сообщение об истёкшей сессии показывается один раз`() {
        val vm = SessionViewModel(session, repo)
        session.endSession(expired = true)
        vm.consumeExpired()
        assertEquals(SessionState.LoggedOut(false), vm.state.value)
    }
}
