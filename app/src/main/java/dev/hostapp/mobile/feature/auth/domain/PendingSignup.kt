package dev.hostapp.mobile.feature.auth.domain

import javax.inject.Inject
import javax.inject.Singleton

/** Email и пароль незавершённой регистрации. Только в памяти; пароль не передаётся через аргументы навигации. */
@Singleton
class PendingSignup @Inject constructor() {
    @Volatile
    var current: Credentials? = null
        private set

    fun set(email: String, password: String) {
        current = Credentials(email, password)
    }

    fun clear() {
        current = null
    }

    data class Credentials(val email: String, val password: String) {
        override fun toString() = "Credentials(email=$email, password=***)"
    }
}
