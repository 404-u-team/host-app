package dev.hostapp.mobile.feature.auth.ui.login

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.hostapp.mobile.R

@Composable
fun LoginRoute(
    sessionExpired: Boolean,
    onExpiredShown: () -> Unit,
    onOpenRegister: () -> Unit,
    onOpenVerifyEmail: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val expiredText = stringResource(R.string.session_expired)

    LaunchedEffect(sessionExpired) {
        if (sessionExpired) {
            onExpiredShown()
            snackbar.showSnackbar(expiredText)
        }
    }
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                LoginEvent.OpenVerifyEmail -> onOpenVerifyEmail()
            }
        }
    }

    LoginContent(
        state = state,
        onLoginChange = viewModel::onLoginChange,
        onPasswordChange = viewModel::onPasswordChange,
        onSubmit = viewModel::submit,
        onOpenRegister = onOpenRegister,
        onVerifyEmail = viewModel::onVerifyEmailClick,
        snackbarHostState = snackbar,
    )
}
