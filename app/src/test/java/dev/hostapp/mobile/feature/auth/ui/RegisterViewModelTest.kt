package dev.hostapp.mobile.feature.auth.ui

import app.cash.turbine.test
import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.feature.auth.domain.AuthRepository
import dev.hostapp.mobile.feature.auth.domain.PendingSignup
import dev.hostapp.mobile.feature.auth.domain.RegistrationResult
import dev.hostapp.mobile.feature.auth.ui.register.RegisterEvent
import dev.hostapp.mobile.feature.auth.ui.register.RegisterViewModel
import dev.hostapp.mobile.testutil.MainDispatcherRule
import dev.hostapp.mobile.testutil.failure
import dev.hostapp.mobile.testutil.runTestWithGate
import dev.hostapp.mobile.testutil.testUser
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RegisterViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val repo = mockk<AuthRepository>()
    private val pending = PendingSignup()
    private fun vm() = RegisterViewModel(repo, pending)

    private fun RegisterViewModel.fill(
        name: String = " Иван ", surname: String = "Петров", email: String = " ivan@example.com ",
        password: String = "long-password-1", repeat: String = password,
    ) {
        onNameChange(name); onSurnameChange(surname); onEmailChange(email)
        onPasswordChange(password); onRepeatChange(repeat)
    }

    @Test fun `пустая форма подсвечивает все поля`() {
        val vm = vm()
        vm.submit()
        val s = vm.state.value
        assertEquals("Введите имя", s.nameError)
        assertEquals("Введите фамилию", s.surnameError)
        assertEquals("Введите email", s.emailError)
        assertEquals("Введите пароль", s.passwordError)
        assertEquals("Повторите пароль", s.repeatError)
        coVerify(exactly = 0) { repo.register(any(), any(), any(), any()) }
    }

    @Test fun `короткий пароль и несовпадение`() {
        val vm = vm().apply { fill(password = "short", repeat = "other") }
        vm.submit()
        assertEquals("Минимум 12 символов", vm.state.value.passwordError)
        assertEquals("Пароли не совпадают", vm.state.value.repeatError)
    }

    @Test fun `успех с подтверждением сохраняет данные и открывает подтверждение`() = runTestWithGate {
        coEvery { repo.register("Иван", "Петров", "ivan@example.com", "long-password-1") } returns
            Result.success(RegistrationResult("ivan@example.com", verificationRequired = true))
        val vm = vm().apply { fill() }
        vm.events.test {
            vm.submit()
            assertEquals(RegisterEvent.OpenVerifyEmail, awaitItem())
        }
        assertEquals(PendingSignup.Credentials("ivan@example.com", "long-password-1"), pending.current)
        assertEquals(false, vm.state.value.loading)
    }

    @Test fun `без подтверждения почты сразу выполняется вход`() {
        coEvery { repo.register(any(), any(), any(), any()) } returns
            Result.success(RegistrationResult("ivan@example.com", verificationRequired = false))
        coEvery { repo.login("ivan@example.com", "long-password-1") } returns Result.success(testUser())
        val vm = vm().apply { fill() }
        vm.submit()
        coVerify { repo.login("ivan@example.com", "long-password-1") }
        assertNull(pending.current)
        assertNull(vm.state.value.banner)
    }

    @Test fun `если автоматический вход не удался, показываем подсказку`() {
        coEvery { repo.register(any(), any(), any(), any()) } returns
            Result.success(RegistrationResult("ivan@example.com", verificationRequired = false))
        coEvery { repo.login(any(), any()) } returns failure(AppError.Network())
        val vm = vm().apply { fill() }
        vm.submit()
        assertEquals("Аккаунт создан. Войдите с вашим email и паролем.", vm.state.value.banner?.text)
    }

    @Test fun `409 ставит ошибку на email`() {
        coEvery { repo.register(any(), any(), any(), any()) } returns failure(AppError.Conflict("User already exists"))
        val vm = vm().apply { fill() }
        vm.submit()
        assertEquals("Пользователь с таким email уже зарегистрирован", vm.state.value.emailError)
    }

    @Test fun `400 про email ставит ошибку на email`() {
        coEvery { repo.register(any(), any(), any(), any()) } returns failure(AppError.Validation("Неверный email"))
        val vm = vm().apply { fill() }
        vm.submit()
        assertEquals("Неверный email", vm.state.value.emailError)
    }

    @Test fun `нет сети показывает плашку`() {
        coEvery { repo.register(any(), any(), any(), any()) } returns failure(AppError.Network())
        val vm = vm().apply { fill() }
        vm.submit()
        assertEquals("Нет связи с сервером", vm.state.value.banner?.title)
        assertTrue(!vm.state.value.loading)
    }

    @Test fun `ошибка отправки письма 503 показывает сообщение сервера`() {
        coEvery { repo.register(any(), any(), any(), any()) } returns
            failure(AppError.Server(503, "Не удалось отправить письмо", "EMAIL_DELIVERY_FAILED", "id-5"))
        val vm = vm().apply { fill() }
        vm.submit()
        assertEquals("Не удалось отправить письмо", vm.state.value.banner?.text)
        assertEquals("id-5", vm.state.value.banner?.correlationId)
    }
}
