package dev.hostapp.mobile.feature.auth.domain

/** Проверки полей форм. Каждая возвращает текст ошибки или `null`. Чистые функции без Android. */
object AuthValidators {
    const val PASSWORD_MIN_CHARS = 12
    const val PASSWORD_MAX_BYTES = 72
    const val CODE_LENGTH = 6

    private val emailRegex = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun login(value: String): String? = if (value.isBlank()) "Введите логин" else null

    fun currentPassword(value: String): String? = if (value.isEmpty()) "Введите пароль" else null

    fun name(value: String): String? = if (value.isBlank()) "Введите имя" else null

    fun surname(value: String): String? = if (value.isBlank()) "Введите фамилию" else null

    fun email(value: String): String? = when {
        value.isBlank() -> "Введите email"
        !emailRegex.matches(value.trim()) -> "Неверный email"
        else -> null
    }

    /** Правило бэкенда для нового пароля: от 12 символов, не больше 72 байт в UTF-8. */
    fun newPassword(value: String): String? = when {
        value.isEmpty() -> "Введите пароль"
        value.length < PASSWORD_MIN_CHARS -> "Минимум $PASSWORD_MIN_CHARS символов"
        value.toByteArray(Charsets.UTF_8).size > PASSWORD_MAX_BYTES -> "Слишком длинный пароль: не более $PASSWORD_MAX_BYTES байт"
        else -> null
    }

    fun repeat(password: String, repeated: String): String? = when {
        repeated.isEmpty() -> "Повторите пароль"
        repeated != password -> "Пароли не совпадают"
        else -> null
    }

    fun differsFromCurrent(current: String, new: String): String? =
        if (current.isNotEmpty() && current == new) "Новый пароль должен отличаться от текущего" else null

    fun code(value: String): String? =
        if (value.length != CODE_LENGTH || !value.all { it in '0'..'9' }) "Введите $CODE_LENGTH цифр" else null
}
