package dev.hostapp.mobile.core.ui

import dev.hostapp.mobile.core.auth.Role

/** Русские названия ролей. Формулировки предложены разработкой, дизайном не утверждены. */
fun Role.label(): String = when (this) {
    Role.ADMIN -> "Администратор"
    Role.EDITOR -> "Редактор"
    Role.VIEWER -> "Наблюдатель"
}
