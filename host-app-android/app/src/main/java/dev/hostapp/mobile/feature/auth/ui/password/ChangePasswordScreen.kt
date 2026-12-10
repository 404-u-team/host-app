package dev.hostapp.mobile.feature.auth.ui.password

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import dev.hostapp.mobile.R
import dev.hostapp.mobile.core.ui.components.FormGap
import dev.hostapp.mobile.core.ui.components.PearlErrorBanner
import dev.hostapp.mobile.core.ui.components.PearlPrimaryButton
import dev.hostapp.mobile.core.ui.components.PearlPromptLink
import dev.hostapp.mobile.core.ui.components.PearlTextField
import dev.hostapp.mobile.feature.auth.ui.AuthScaffold
import dev.hostapp.mobile.feature.auth.ui.register.gapAfter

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
        item(FormGap.None) {
            PearlTextField(
                value = state.current,
                onValueChange = onCurrentChange,
                label = stringResource(R.string.password_field_current),
                error = state.currentError,
                enabled = !state.loading,
                isPassword = true,
                autofill = ContentType.Password,
            )
        }
        item(gapAfter(state.currentError)) {
            PearlTextField(
                value = state.new,
                onValueChange = onNewChange,
                label = stringResource(R.string.password_field_new),
                error = state.newError,
                helper = stringResource(R.string.register_password_hint),
                enabled = !state.loading,
                isPassword = true,
                autofill = ContentType.NewPassword,
            )
        }
        // Под новым паролем всегда есть подсказка «От 12 символов» (или ошибка).
        item(FormGap.AfterHint) {
            PearlTextField(
                value = state.repeat,
                onValueChange = onRepeatChange,
                label = stringResource(R.string.password_field_repeat),
                error = state.repeatError,
                enabled = !state.loading,
                isPassword = true,
                imeAction = ImeAction.Done,
                onImeAction = onSubmit,
                autofill = ContentType.NewPassword,
            )
        }
        state.banner?.let { banner ->
            item(gapAfter(state.repeatError)) { PearlErrorBanner(banner) }
        }
        item(FormGap.BeforePrimary) {
            PearlPrimaryButton(
                text = stringResource(R.string.password_submit),
                onClick = onSubmit,
                loading = state.loading,
            )
        }
        item(FormGap.BeforeLink) {
            PearlPromptLink(
                link = stringResource(R.string.password_logout),
                onClick = onLogout,
                enabled = !state.loading,
            )
        }
    }
}
