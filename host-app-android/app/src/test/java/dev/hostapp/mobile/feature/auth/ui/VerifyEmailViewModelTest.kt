package dev.hostapp.mobile.feature.auth.ui

import app.cash.turbine.test
import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.feature.auth.domain.AuthRepository
import dev.hostapp.mobile.feature.auth.domain.PendingSignup
import dev.hostapp.mobile.feature.auth.domain.RegistrationResult
import dev.hostapp.mobile.feature.auth.ui.verify.VerifyEmailEvent
import dev.hostapp.mobile.feature.auth.ui.verify.VerifyEmailViewModel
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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VerifyEmailViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val repo = mockk<AuthRepository>(relaxUnitFun = true).also {
        // Шестая цифра теперь отправляет код сама, поэтому ответы по умолчанию нужны всем тестам.
        coEvery { it.verifyEmail(any(), any()) } returns Result.success(RegistrationResult("ivan@example.com", verificationRequired = false))
        coEvery { it.login(any(), any()) } returns Result.success(testUser())
    }
    private val pending = PendingSignup().apply { set("ivan@example.com", "long-password-1") }
    private fun vm() = VerifyEmailViewModel(repo, pending)
    private val ok = Result.success(RegistrationResult("ivan@example.com", verificationRequired = false))

    @Test fun `email берётся из данных регистрации`() {
        assertEquals("ivan@example.com", vm().state.value.email)
    }

    @Test fun `без данных регистрации возвращает ко входу`() = runTestWithGate {
        pending.clear()
        val vm = vm()
        vm.events.test { assertEquals(VerifyEmailEvent.BackToLogin, awaitItem()) }
    }

    @Test fun `код фильтруется до шести цифр`() {
        val vm = vm()
        vm.onCodeChange("12a3-456789")
        assertEquals("123456", vm.state.value.code)
    }

    @Test fun `неполный код не уходит на сервер`() {
        val vm = vm()
        vm.onCodeChange("123")
        vm.submit()
        assertEquals("Введите 6 цифр", vm.state.value.codeError)
        coVerify(exactly = 0) { repo.verifyEmail(any(), any()) }
    }

    @Test fun `успех подтверждает email и входит теми же данными`() {
        coEvery { repo.verifyEmail("ivan@example.com", "123456") } returns ok
        coEvery { repo.login("ivan@example.com", "long-password-1") } returns Result.success(testUser())
        val vm = vm()
        vm.onCodeChange("123456")
        vm.submit()
        coVerify { repo.login("ivan@example.com", "long-password-1") }
        assertNull(pending.current)
    }

    @Test fun `неверный код показывает сообщение сервера`() {
        coEvery { repo.verifyEmail(any(), any()) } returns failure(AppError.Validation("Неверный код подтверждения"))
        val vm = vm()
        vm.onCodeChange("123456")
        vm.submit()
        assertEquals("Неверный код подтверждения", vm.state.value.banner?.text)
        coVerify(exactly = 0) { repo.login(any(), any()) }
        assertEquals("ivan@example.com", pending.current?.email)
    }

    @Test fun `после подтверждения повторная попытка входа не повторяет verify`() {
        coEvery { repo.verifyEmail(any(), any()) } returns ok
        coEvery { repo.login(any(), any()) } returnsMany listOf(failure(AppError.Network()), Result.success(testUser()))
        val vm = vm()
        // Шестая цифра отправляет код сама.
        vm.onCodeChange("123456")
        assertEquals("Email подтверждён, но войти не удалось", vm.state.value.banner?.title)
        vm.submit()
        coVerify(exactly = 1) { repo.verifyEmail(any(), any()) }
        coVerify(exactly = 2) { repo.login(any(), any()) }
        assertNull(pending.current)
    }

    @Test fun `повторная отправка показывает сообщение и запускает таймер 60 секунд`() = runTestWithGate {
        coEvery { repo.resendCode("ivan@example.com", "long-password-1") } returns ok
        val vm = vm()
        vm.events.test {
            vm.resend()
            assertEquals(VerifyEmailEvent.ShowMessage("Код отправлен на ivan@example.com"), awaitItem())
        }
        assertEquals(60, vm.state.value.resendCooldown)
        assertFalse(vm.state.value.canResend)
        vm.resend()
        coVerify(exactly = 1) { repo.resendCode(any(), any()) }
        main.dispatcher.scheduler.advanceTimeBy(61_000); main.dispatcher.scheduler.runCurrent()
        assertEquals(0, vm.state.value.resendCooldown)
        assertTrue(vm.state.value.canResend)
    }

    @Test fun `лимит 60 секунд от сервера показывается плашкой и не включает таймер`() {
        coEvery { repo.resendCode(any(), any()) } returns
            failure(AppError.Validation("Повторная отправка доступна через 60 секунд после предыдущей"))
        val vm = vm()
        vm.resend()
        assertEquals("Повторная отправка доступна через 60 секунд после предыдущей", vm.state.value.banner?.text)
        assertEquals(0, vm.state.value.resendCooldown)
    }

    @Test fun `назад ко входу стирает данные регистрации`() {
        vm().onBackToLogin()
        assertNull(pending.current)
    }
}
