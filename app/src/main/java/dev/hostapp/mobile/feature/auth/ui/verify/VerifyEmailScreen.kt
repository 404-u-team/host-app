package dev.hostapp.mobile.feature.auth.ui.verify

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
import dev.hostapp.mobile.feature.auth.domain.AuthValidators
import dev.hostapp.mobile.feature.auth.ui.AuthScaffold
import dev.hostapp.mobile.feature.auth.ui.formatCountdown

@Composable
fun VerifyEmailContent(
    state: VerifyEmailUiState,
    onCodeChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onResend: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = SnackbarHostState(),
) {
    AuthScaffold(
        title = stringResource(R.string.verify_title),
        subtitle = stringResource(R.string.verify_subtitle, state.email),
        modifier = modifier,
        snackbarHostState = snackbarHostState,
    ) {
        PearlTextField(
            value = state.code,
            onValueChange = onCodeChange,
            label = stringResource(R.string.verify_field_code),
            error = state.codeError,
            helper = stringResource(R.string.verify_code_hint),
            enabled = !state.loading,
            keyboardType = KeyboardType.NumberPassword,
            imeAction = ImeAction.Done,
            onImeAction = onSubmit,
            maxLength = AuthValidators.CODE_LENGTH,
        )
        state.banner?.let { PearlErrorBanner(it) }
        PearlPrimaryButton(
            text = stringResource(R.string.verify_submit),
            onClick = onSubmit,
            loading = state.loading,
        )
        PearlOutlineButton(
            text = if (state.resendCooldown > 0) {
                stringResource(R.string.verify_resend_wait, formatCountdown(state.resendCooldown))
            } else {
                stringResource(R.string.verify_resend)
            },
            onClick = onResend,
            enabled = state.canResend,
        )
        TextButton(onClick = onBack, enabled = !state.loading) {
            Text(stringResource(R.string.verify_back))
        }
    }
}
