package dev.hostapp.mobile.feature.auth.ui.login

import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import dev.hostapp.mobile.R
import dev.hostapp.mobile.core.ui.components.PearlErrorBanner
import dev.hostapp.mobile.core.ui.components.PearlOutlineButton
import dev.hostapp.mobile.core.ui.components.PearlPrimaryButton
import dev.hostapp.mobile.core.ui.components.PearlTextField
import dev.hostapp.mobile.feature.auth.ui.AuthScaffold
import dev.hostapp.mobile.feature.auth.ui.formatCountdown

/** Экран входа без Hilt: состояние и колбэки снаружи, поэтому его можно снимать скриншотами. */
@Composable
fun LoginContent(
    state: LoginUiState,
    onLoginChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onOpenRegister: () -> Unit,
    onVerifyEmail: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = SnackbarHostState(),
) {
    AuthScaffold(
        title = stringResource(R.string.login_title),
        subtitle = stringResource(R.string.login_subtitle),
        modifier = modifier,
        snackbarHostState = snackbarHostState,
    ) {
        PearlTextField(
            value = state.login,
            onValueChange = onLoginChange,
            label = stringResource(R.string.login_field_login),
            error = state.loginError,
            enabled = !state.loading,
            keyboardType = KeyboardType.Email,
        )
        PearlTextField(
            value = state.password,
            onValueChange = onPasswordChange,
            label = stringResource(R.string.login_field_password),
            error = state.passwordError,
            enabled = !state.loading,
            isPassword = true,
            imeAction = ImeAction.Done,
            onImeAction = onSubmit,
        )
        state.banner?.let { PearlErrorBanner(it) }
        PearlPrimaryButton(
            text = if (state.locked) {
                stringResource(R.string.login_locked, formatCountdown(state.lockSecondsLeft))
            } else {
                stringResource(R.string.login_submit)
            },
            onClick = onSubmit,
            enabled = !state.locked,
            loading = state.loading,
        )
        if (state.offerVerifyEmail) {
            PearlOutlineButton(text = stringResource(R.string.login_verify_email), onClick = onVerifyEmail)
        }
        TextButton(onClick = onOpenRegister, enabled = !state.loading) {
            Text(stringResource(R.string.login_to_register))
        }
    }
}
