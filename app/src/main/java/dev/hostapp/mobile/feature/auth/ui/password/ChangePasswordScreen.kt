package dev.hostapp.mobile.feature.auth.ui.password

import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import dev.hostapp.mobile.R
import dev.hostapp.mobile.core.ui.components.PearlErrorBanner
import dev.hostapp.mobile.core.ui.components.PearlPrimaryButton
import dev.hostapp.mobile.core.ui.components.PearlTextField
import dev.hostapp.mobile.feature.auth.ui.AuthScaffold

/** Блокирующий экран: пока пароль не сменён, кроме выхода никуда не уйти. */
@Composable
fun ChangePasswordContent(
    state: ChangePasswordUiState,
    onCurrentChange: (String) -> Unit,
    onNewChange: (String) -> Unit,
    onRepeatChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = SnackbarHostState(),
) {
    AuthScaffold(
        title = stringResource(R.string.password_title),
        subtitle = stringResource(R.string.password_subtitle),
        modifier = modifier,
        snackbarHostState = snackbarHostState,
    ) {
        PearlTextField(
            value = state.current,
            onValueChange = onCurrentChange,
            label = stringResource(R.string.password_field_current),
            error = state.currentError,
            enabled = !state.loading,
            isPassword = true,
        )
        PearlTextField(
            value = state.new,
            onValueChange = onNewChange,
            label = stringResource(R.string.password_field_new),
            error = state.newError,
            helper = stringResource(R.string.register_password_hint),
            enabled = !state.loading,
            isPassword = true,
        )
        PearlTextField(
            value = state.repeat,
            onValueChange = onRepeatChange,
            label = stringResource(R.string.password_field_repeat),
            error = state.repeatError,
            enabled = !state.loading,
            isPassword = true,
            imeAction = ImeAction.Done,
            onImeAction = onSubmit,
        )
        state.banner?.let { PearlErrorBanner(it) }
        PearlPrimaryButton(
            text = stringResource(R.string.password_submit),
            onClick = onSubmit,
            loading = state.loading,
        )
        TextButton(onClick = onLogout, enabled = !state.loading) {
            Text(stringResource(R.string.password_logout))
        }
    }
}
