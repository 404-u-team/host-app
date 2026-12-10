package dev.hostapp.mobile.feature.auth

import dev.hostapp.mobile.feature.auth.domain.AuthValidators as V
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthValidatorsTest {
    @Test fun `пустые поля обязательны`() {
        assertEquals("Введите логин", V.login("  "))
        assertEquals("Введите пароль", V.currentPassword(""))
        assertEquals("Введите имя", V.name(" "))
        assertEquals("Введите фамилию", V.surname(""))
        assertNull(V.login("ivan"))
    }

    @Test fun `email проверяется по формату`() {
        assertEquals("Введите email", V.email(""))
        assertEquals("Неверный email", V.email("ivan"))
        assertEquals("Неверный email", V.email("ivan@host"))
        assertNull(V.email(" ivan@example.com "))
    }

    @Test fun `новый пароль от 12 символов`() {
        assertEquals("Минимум 12 символов", V.newPassword("a".repeat(11)))
        assertNull(V.newPassword("a".repeat(12)))
    }

    @Test fun `новый пароль не длиннее 72 байт в UTF-8`() {
        assertNull(V.newPassword("a".repeat(72)))
        assertEquals("Слишком длинный пароль: не более 72 байт", V.newPassword("a".repeat(73)))
        // 40 кириллических символов = 80 байт
        assertEquals("Слишком длинный пароль: не более 72 байт", V.newPassword("я".repeat(40)))
        assertNull(V.newPassword("я".repeat(36)))
    }

    @Test fun `повтор пароля`() {
        assertEquals("Повторите пароль", V.repeat("abc", ""))
        assertEquals("Пароли не совпадают", V.repeat("abc", "abd"))
        assertNull(V.repeat("abc", "abc"))
    }

    @Test fun `новый пароль должен отличаться от текущего`() {
        assertEquals("Новый пароль должен отличаться от текущего", V.differsFromCurrent("same-password-1", "same-password-1"))
        assertNull(V.differsFromCurrent("old-password-12", "new-password-12"))
    }

    @Test fun `код это ровно шесть цифр`() {
        assertEquals("Введите 6 цифр", V.code("12345"))
        assertEquals("Введите 6 цифр", V.code("12345a"))
        assertEquals("Введите 6 цифр", V.code("1234567"))
        assertNull(V.code("123456"))
    }
}
