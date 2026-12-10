package dev.hostapp.mobile.feature.auth.ui

import dev.hostapp.mobile.feature.auth.domain.AuthRepository
import dev.hostapp.mobile.feature.auth.domain.PendingSignup
import dev.hostapp.mobile.feature.auth.domain.RegistrationResult
import dev.hostapp.mobile.feature.auth.ui.verify.VerifyEmailViewModel
import dev.hostapp.mobile.testutil.MainDispatcherRule
import dev.hostapp.mobile.testutil.failure
import dev.hostapp.mobile.testutil.testUser
import dev.hostapp.mobile.core.network.AppError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Автоотправка кода на шестой цифре и фильтр цифр. */
class VerifyAutoSubmitTest {
    @get:Rule val main = MainDispatcherRule()
    private val repo = mockk<AuthRepository>()
    private val pending = PendingSignup().apply { set("ivan@example.com", "long-password-1") }
    private val ok = Result.success(RegistrationResult("ivan@example.com", verificationRequired = false))

    private fun vm(): VerifyEmailViewModel {
        coEvery { repo.verifyEmail(any(), any()) } returns ok
        coEvery { repo.login(any(), any()) } returns Result.success(testUser())
        return VerifyEmailViewModel(repo, pending)
    }

    @Test fun `шестая цифра отправляет код сама`() {
        val vm = vm()
        vm.onCodeChange("12345")
        coVerify(exactly = 0) { repo.verifyEmail(any(), any()) }
        vm.onCodeChange("123456")
        coVerify(exactly = 1) { repo.verifyEmail("ivan@example.com", "123456") }
    }

    @Test fun `повторное событие с тем же шестизначным кодом не отправляет второй раз`() {
        val vm = vm()
        vm.onCodeChange("123456")
        vm.onCodeChange("123456")
        vm.onCodeChange("1234567")
        coVerify(exactly = 1) { repo.verifyEmail(any(), any()) }
    }

    @Test fun `вставка кода с пробелами и буквами оставляет шесть цифр и отправляет один раз`() {
        val vm = vm()
        vm.onCodeChange("12 34-56")
        assertEquals("123456", vm.state.value.code)
        coVerify(exactly = 1) { repo.verifyEmail(any(), any()) }
    }

    @Test fun `после ошибки сервера тот же код повторно сам не уходит, но кнопка работает`() {
        coEvery { repo.verifyEmail(any(), any()) } returns failure(AppError.Validation("Неверный код подтверждения"))
        val vm = VerifyEmailViewModel(repo, pending)
        vm.onCodeChange("123456")
        vm.onCodeChange("123456")
        coVerify(exactly = 1) { repo.verifyEmail(any(), any()) }
        vm.submit()
        coVerify(exactly = 2) { repo.verifyEmail(any(), any()) }
    }

    @Test fun `после стирания и повторного ввода шести цифр код отправляется снова`() {
        coEvery { repo.verifyEmail(any(), any()) } returns failure(AppError.Validation("Неверный код подтверждения"))
        val vm = VerifyEmailViewModel(repo, pending)
        vm.onCodeChange("123456")
        vm.onCodeChange("12345")
        vm.onCodeChange("123457")
        coVerify(exactly = 2) { repo.verifyEmail(any(), any()) }
        coVerify { repo.verifyEmail("ivan@example.com", "123457") }
    }

    @Test fun `нецифровые символы отбрасываются`() {
        val vm = VerifyEmailViewModel(repo, pending)
        vm.onCodeChange("a1b2")
        assertEquals("12", vm.state.value.code)
    }
}
