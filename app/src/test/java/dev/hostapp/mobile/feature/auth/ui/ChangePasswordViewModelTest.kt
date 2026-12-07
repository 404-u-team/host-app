package dev.hostapp.mobile.feature.auth.ui

import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.feature.auth.domain.AuthRepository
import dev.hostapp.mobile.feature.auth.ui.password.ChangePasswordViewModel
import dev.hostapp.mobile.testutil.MainDispatcherRule
import dev.hostapp.mobile.testutil.failure
import dev.hostapp.mobile.testutil.testUser
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class ChangePasswordViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val repo = mockk<AuthRepository>()
    private fun vm() = ChangePasswordViewModel(repo)

    private fun ChangePasswordViewModel.fill(cur: String = "temp-password-1", new: String = "brand-new-password-1", rep: String = new) {
        onCurrentChange(cur); onNewChange(new); onRepeatChange(rep)
    }

    @Test fun `пустая форма`() {
        val vm = vm()
        vm.submit()
        assertEquals("Введите пароль", vm.state.value.currentError)
        assertEquals("Введите пароль", vm.state.value.newError)
        assertEquals("Повторите пароль", vm.state.value.repeatError)
        coVerify(exactly = 0) { repo.changePassword(any(), any()) }
    }

    @Test fun `новый пароль короче 12 символов`() {
        val vm = vm().apply { fill(new = "short") }
        vm.submit()
        assertEquals("Минимум 12 символов", vm.state.value.newError)
    }

    @Test fun `новый пароль совпадает с текущим`() {
        val vm = vm().apply { fill(cur = "same-password-1", new = "same-password-1") }
        vm.submit()
        assertEquals("Новый пароль должен отличаться от текущего", vm.state.value.newError)
    }

    @Test fun `повтор не совпадает`() {
        val vm = vm().apply { fill(rep = "different-password") }
        vm.submit()
        assertEquals("Пароли не совпадают", vm.state.value.repeatError)
    }

    @Test fun `успех вызывает репозиторий с текущим и новым паролем`() {
        coEvery { repo.changePassword("temp-password-1", "brand-new-password-1") } returns Result.success(testUser())
        val vm = vm().apply { fill() }
        vm.submit()
        coVerify { repo.changePassword("temp-password-1", "brand-new-password-1") }
        assertNull(vm.state.value.banner)
        assertEquals(false, vm.state.value.loading)
    }

    @Test fun `ошибки полей от сервера`() {
        coEvery { repo.changePassword(any(), any()) } returns failure(
            AppError.Validation("Ошибка", mapOf("currentPassword" to "Неверный текущий пароль")),
        )
        val vm = vm().apply { fill() }
        vm.submit()
        assertEquals("Неверный текущий пароль", vm.state.value.currentError)
    }

    @Test fun `ошибка без полей идёт в поле текущего пароля`() {
        coEvery { repo.changePassword(any(), any()) } returns failure(AppError.Validation("Неверный пароль"))
        val vm = vm().apply { fill() }
        vm.submit()
        assertEquals("Неверный пароль", vm.state.value.currentError)
    }

    @Test fun `нет сети показывает плашку`() {
        coEvery { repo.changePassword(any(), any()) } returns failure(AppError.Network())
        val vm = vm().apply { fill() }
        vm.submit()
        assertEquals("Нет связи с сервером", vm.state.value.banner?.title)
    }
}
