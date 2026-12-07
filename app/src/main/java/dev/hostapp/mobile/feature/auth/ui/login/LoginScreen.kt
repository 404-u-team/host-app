package dev.hostapp.mobile.feature.auth.ui.login

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import dev.hostapp.mobile.R
import dev.hostapp.mobile.core.ui.components.FormGap
import dev.hostapp.mobile.core.ui.components.PearlErrorBanner
import dev.hostapp.mobile.core.ui.components.PearlOutlineButton
import dev.hostapp.mobile.core.ui.components.PearlPrimaryButton
import dev.hostapp.mobile.core.ui.components.PearlPromptLink
import dev.hostapp.mobile.core.ui.components.PearlTextField
import dev.hostapp.mobile.feature.auth.ui.AuthScaffold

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
        item(FormGap.None) {
            PearlTextField(
                value = state.login,
                onValueChange = onLoginChange,
                label = stringResource(R.string.login_field_login),
                error = state.loginError,
                enabled = !state.loading,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
                autofill = ContentType.Username,
            )
        }
        item(if (state.loginError != null) FormGap.AfterHint else FormGap.Fields) {
            PearlTextField(
                value = state.password,
                onValueChange = onPasswordChange,
                label = stringResource(R.string.login_field_password),
                error = state.passwordError,
                enabled = !state.loading,
                isPassword = true,
                imeAction = ImeAction.Done,
                onImeAction = onSubmit,
                autofill = ContentType.Password,
            )
        }
        state.banner?.let { banner ->
            item(if (state.passwordError != null) FormGap.AfterHint else FormGap.Fields) {
                if (state.locked) {
                    RateLimitBanner(banner = banner, secondsLeft = state.lockSecondsLeft)
                } else {
                    PearlErrorBanner(banner)
                }
            }
        }
        item(FormGap.BeforePrimary) {
            // При 429 кнопка просто выключена (M3: onSurface 12% / 38%), подпись остаётся «Войти»; таймер — в плашке.
            PearlPrimaryButton(
                text = stringResource(R.string.login_submit),
                onClick = onSubmit,
                enabled = !state.locked,
                loading = state.loading,
            )
        }
        if (state.offerVerifyEmail) {
            item(FormGap.BetweenButtons) {
                PearlOutlineButton(text = stringResource(R.string.login_verify_email), onClick = onVerifyEmail)
            }
        }
        item(FormGap.BeforeLink) {
            PearlPromptLink(
                prompt = stringResource(R.string.login_no_account),
                link = stringResource(R.string.login_register_link),
                onClick = onOpenRegister,
                enabled = !state.loading,
            )
        }
    }
}
