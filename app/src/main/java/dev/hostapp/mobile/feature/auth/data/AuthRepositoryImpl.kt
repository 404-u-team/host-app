package dev.hostapp.mobile.feature.auth.data

import dev.hostapp.mobile.core.auth.RefreshOutcome
import dev.hostapp.mobile.core.auth.SessionManager
import dev.hostapp.mobile.core.auth.SessionState
import dev.hostapp.mobile.core.auth.TokenPair
import dev.hostapp.mobile.core.auth.TokenRefresher
import dev.hostapp.mobile.core.auth.TokenStore
import dev.hostapp.mobile.core.auth.UserProfile
import dev.hostapp.mobile.core.network.AppError
import dev.hostapp.mobile.core.network.AppException
import dev.hostapp.mobile.core.network.apiCall
import dev.hostapp.mobile.core.network.asAppError
import dev.hostapp.mobile.feature.auth.data.dto.ChangePasswordRequest
import dev.hostapp.mobile.feature.auth.data.dto.LoginRequest
import dev.hostapp.mobile.feature.auth.data.dto.RefreshRequest
import dev.hostapp.mobile.feature.auth.data.dto.RegisterRequest
import dev.hostapp.mobile.feature.auth.data.dto.ResendCodeRequest
import dev.hostapp.mobile.feature.auth.data.dto.VerifyEmailRequest
import dev.hostapp.mobile.feature.auth.domain.AuthRepository
import dev.hostapp.mobile.feature.auth.domain.RegistrationResult
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val accountApi: AccountApi,
    private val legacyApi: LegacyAuthApi,
    private val session: SessionManager,
    private val store: TokenStore,
    private val refresher: TokenRefresher,
) : AuthRepository {

    override suspend fun restoreSession() {
        session.markRestoring()
        when (val outcome = refresher.restore()) {
            RefreshOutcome.NoToken -> session.endSession(expired = false)
            RefreshOutcome.Rejected, RefreshOutcome.Stale -> Unit
            is RefreshOutcome.Unavailable -> session.markRestoreFailed(outcome.error)
            is RefreshOutcome.Success -> loadProfileAfterRestore(outcome.pair)
        }
    }

    private suspend fun loadProfileAfterRestore(pair: TokenPair) {
        val profile = apiCall { accountApi.me().toDomain() }
        val user = profile.getOrNull()
        if (user != null) {
            session.activate(user.copy(mustChangePassword = user.mustChangePassword || pair.mustChangePassword))
            return
        }
        val error = profile.exceptionOrNull()?.asAppError()
        if (error is AppError.Unauthorized) {
            store.clear()
            session.endSession(expired = true)
        } else {
            session.markRestoreFailed(error ?: AppError.Unknown())
        }
    }

    override suspend fun login(login: String, password: String): Result<UserProfile> {
        val pair = apiCall { authApi.login(LoginRequest(login, password)).toDomain() }
            .getOrElse { return Result.failure(it) }
        store.saveRefreshToken(pair.refreshToken)
        session.beginSession(pair.accessToken)
        val profile = apiCall { accountApi.me().toDomain() }
        val user = profile.getOrNull()
        if (user == null) {
            store.clear()
            session.endSession(expired = false)
            return Result.failure(profile.exceptionOrNull() ?: AppException(AppError.Unknown()))
        }
        val result = user.copy(mustChangePassword = user.mustChangePassword || pair.mustChangePassword)
        session.activate(result)
        return Result.success(result)
    }

    override suspend fun logout() {
        val token = refresher.exclusive {
            val saved = store.readRefreshToken()
            store.clear()
            session.endSession(expired = false)
            saved
        }
        if (token != null) {
            withContext(NonCancellable) { apiCall { authApi.logout(RefreshRequest(token)) } }
        }
    }

    override suspend fun changePassword(current: String, new: String): Result<UserProfile> {
        val pair = apiCall { accountApi.changePassword(ChangePasswordRequest(current, new)).toDomain() }
            .getOrElse { return Result.failure(it) }
        store.saveRefreshToken(pair.refreshToken)
        session.beginSession(pair.accessToken)
        val previous = (session.state.value as? SessionState.Active)?.user
        val updated = previous?.copy(mustChangePassword = pair.mustChangePassword)
            ?: accountApi.runCatching { me().toDomain() }.getOrNull()
            ?: return Result.failure(AppException(AppError.Unknown()))
        session.activate(updated)
        return Result.success(updated)
    }

    override suspend fun register(
        name: String,
        surname: String,
        email: String,
        password: String,
    ): Result<RegistrationResult> =
        apiCall { legacyApi.register(RegisterRequest(name, surname, email, password)).toDomain() }

    override suspend fun verifyEmail(email: String, code: String): Result<RegistrationResult> =
        apiCall { legacyApi.verifyEmail(VerifyEmailRequest(email, code)).toDomain() }

    override suspend fun resendCode(email: String, password: String): Result<RegistrationResult> =
        apiCall { legacyApi.resendCode(ResendCodeRequest(email, password)).toDomain() }
}
