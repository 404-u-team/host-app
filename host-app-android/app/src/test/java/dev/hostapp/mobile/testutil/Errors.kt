package dev.hostapp.mobile.testutil

import dev.hostapp.mobile.core.auth.Role
import dev.hostapp.mobile.core.auth.UserProfile
import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.core.network.AppException
import java.util.UUID

fun <T> failure(error: AppError): Result<T> = Result.failure(AppException(error))

fun testUser(mustChange: Boolean = false, roles: Set<Role> = setOf(Role.VIEWER)) = UserProfile(
    id = UUID.fromString(Fixtures.USER_ID),
    name = "Иван",
    surname = "Петров",
    login = "ivan",
    roles = roles,
    active = true,
    mustChangePassword = mustChange,
)

/** Обёртка для тестов, которым нужен ручной «замок» на suspend-вызове. */
fun runTestWithGate(block: suspend kotlinx.coroutines.test.TestScope.(kotlinx.coroutines.CompletableDeferred<Unit>) -> Unit) =
    kotlinx.coroutines.test.runTest { block(kotlinx.coroutines.CompletableDeferred()) }
