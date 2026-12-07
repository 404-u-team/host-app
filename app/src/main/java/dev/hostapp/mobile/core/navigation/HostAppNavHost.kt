package dev.hostapp.mobile.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.hostapp.mobile.core.auth.SessionState
import dev.hostapp.mobile.core.ui.error.toBanner
import dev.hostapp.mobile.feature.auth.ui.password.ChangePasswordRoute
import dev.hostapp.mobile.feature.main.MainPlaceholderContent
import dev.hostapp.mobile.feature.session.SessionViewModel
import dev.hostapp.mobile.feature.session.SplashContent

/** Корень: выбирает экран по `SessionState`. */
@Composable
fun HostAppNavHost(viewModel: SessionViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (val current = state) {
        SessionState.Restoring -> SplashContent(error = null, onRetry = {}, onLogout = {})
        is SessionState.RestoreFailed -> SplashContent(
            error = current.error.toBanner(),
            onRetry = viewModel::restore,
            onLogout = viewModel::logout,
        )
        is SessionState.LoggedOut -> AuthNavHost(
            sessionExpired = current.expired,
            onExpiredShown = viewModel::consumeExpired,
        )
        is SessionState.Active ->
            if (current.user.mustChangePassword) {
                ChangePasswordRoute(onLogout = viewModel::logout)
            } else {
                MainPlaceholderContent(user = current.user, onLogout = viewModel::logout)
            }
    }
}

