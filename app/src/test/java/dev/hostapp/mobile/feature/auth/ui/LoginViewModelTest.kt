package dev.hostapp.mobile.feature.auth.ui

import app.cash.turbine.test
import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.feature.auth.domain.AuthRepository
import dev.hostapp.mobile.feature.auth.domain.PendingSignup
import dev.hostapp.mobile.feature.auth.ui.login.LoginEvent
import dev.hostapp.mobile.feature.auth.ui.login.LoginViewModel
import dev.hostapp.mobile.testutil.MainDispatcherRule
import dev.hostapp.mobile.testutil.failure
import dev.hostapp.mobile.testutil.runTestWithGate
import dev.hostapp.mobile.testutil.testUser
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val repo = mockk<AuthRepository>()
    private val pending = PendingSignup()
    private fun vm() = LoginViewModel(repo, pending)

    private fun LoginViewModel.fill(login: String = "ivan", password: String = "secret-password-1") {
        onLoginChange(login)
        onPasswordChange(password)
    }

    @Test fun `пустая форма даёт ошибки полей и не ходит в сеть`() {
        val vm = vm()
        vm.submit()
        assertEquals("Введите логин", vm.state.value.loginError)
        assertEquals("Введите пароль", vm.state.value.passwordError)
        coVerify(exactly = 0) { repo.login(any(), any()) }
    }

    @Test fun `правка поля сбрасывает его ошибку`() {
        val vm = vm()
        vm.submit()
        vm.onLoginChange("i")
        assertNull(vm.state.value.loginError)
        assertEquals("Введите пароль", vm.state.value.passwordError)
    }

    @Test fun `успешный вход отправляет логин без пробелов`() {
        coEvery { repo.login("ivan", "secret-password-1") } returns Result.success(testUser())
        val vm = vm().apply { fill(login = "  ivan ") }
        vm.submit()
        coVerify { repo.login("ivan", "secret-password-1") }
        assertFalse(vm.state.value.loading)
        assertNull(vm.state.value.banner)
    }

    @Test fun `во время запроса идёт загрузка и повторный submit игнорируется`() = runTestWithGate { gate ->
        coEvery { repo.login(any(), any()) } coAnswers { gate.await(); Result.success(testUser()) }
        val vm = vm().apply { fill() }
        vm.state.test {
            awaitItem()
            vm.submit()
            assertTrue(awaitItem().loading)
            vm.submit()
            gate.complete(Unit)
            assertFalse(awaitItem().loading)
            cancelAndIgnoreRemainingEvents()
        }
        coVerify(exactly = 1) { repo.login(any(), any()) }
    }

    @Test fun `неверный пароль показывает сообщение сервера`() {
        coEvery { repo.login(any(), any()) } returns failure(AppError.Unauthorized("Неверный логин или пароль", "c1"))
        val vm = vm().apply { fill() }
        vm.submit()
        assertEquals("Неверный логин или пароль", vm.state.value.banner?.text)
        assertEquals("c1", vm.state.value.banner?.correlationId)
        assertEquals("secret-password-1", vm.state.value.password)
    }

    @Test fun `нет сети показывает текст из styleguide`() {
        coEvery { repo.login(any(), any()) } returns failure(AppError.Network())
        val vm = vm().apply { fill() }
        vm.submit()
        assertEquals("Нет связи с сервером", vm.state.value.banner?.title)
        assertEquals("Проверьте интернет или VPN. Данные, которые вы уже видели, сохранятся.", vm.state.value.banner?.text)
    }

    @Test fun `ошибка 5xx показывает ID запроса`() {
        coEvery { repo.login(any(), any()) } returns failure(AppError.Server(500, "x", correlationId = "abc"))
        val vm = vm().apply { fill() }
        vm.submit()
        assertEquals("Что-то пошло не так", vm.state.value.banner?.title)
        assertEquals("abc", vm.state.value.banner?.correlationId)
    }

    @Test fun `429 блокирует кнопку и ведёт обратный отсчёт`() {
        coEvery { repo.login(any(), any()) } returns failure(AppError.RateLimited("x", retryAfterSeconds = 3))
        val vm = vm().apply { fill() }
        vm.submit()
        assertEquals(3, vm.state.value.lockSecondsLeft)
        assertTrue(vm.state.value.locked)
        main.dispatcher.scheduler.advanceTimeBy(1_000); main.dispatcher.scheduler.runCurrent()
        assertEquals(2, vm.state.value.lockSecondsLeft)
        vm.submit()
        coVerify(exactly = 1) { repo.login(any(), any()) }
        main.dispatcher.scheduler.advanceTimeBy(2_100); main.dispatcher.scheduler.runCurrent()
        assertEquals(0, vm.state.value.lockSecondsLeft)
        assertNull(vm.state.value.banner)
    }

    @Test fun `без Retry-After блокировка 15 минут`() {
        coEvery { repo.login(any(), any()) } returns failure(AppError.RateLimited("x", retryAfterSeconds = 900))
        val vm = vm().apply { fill() }
        vm.submit()
        assertEquals(900, vm.state.value.lockSecondsLeft)
    }

    @Test fun `неподтверждённый email предлагает подтверждение и сохраняет данные`() = runTestWithGate {
        coEvery { repo.login(any(), any()) } returns failure(
            AppError.Unauthorized("Подтвердите email. Откройте регистрацию с теми же email и паролем."),
        )
        val vm = vm().apply { fill(login = "ivan@example.com") }
        vm.submit()
        assertTrue(vm.state.value.offerVerifyEmail)
        vm.events.test {
            vm.onVerifyEmailClick()
            assertEquals(LoginEvent.OpenVerifyEmail, awaitItem())
        }
        assertEquals(PendingSignup.Credentials("ivan@example.com", "secret-password-1"), pending.current)
    }

    @Test fun `ошибки полей от сервера раскладываются по полям`() {
        coEvery { repo.login(any(), any()) } returns failure(
            AppError.Validation("Ошибка", mapOf("login" to "Слишком длинный логин")),
        )
        val vm = vm().apply { fill() }
        vm.submit()
        assertEquals("Слишком длинный логин", vm.state.value.loginError)
        assertNull(vm.state.value.banner)
    }
}
