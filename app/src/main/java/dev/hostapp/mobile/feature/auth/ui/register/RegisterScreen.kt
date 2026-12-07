package dev.hostapp.mobile.feature.auth.ui.register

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
import dev.hostapp.mobile.core.ui.components.PearlPrimaryButton
import dev.hostapp.mobile.core.ui.components.PearlPromptLink
import dev.hostapp.mobile.core.ui.components.PearlTextField
import dev.hostapp.mobile.feature.auth.ui.AuthScaffold

private const val FIELD_MAX = 255

@Composable
fun RegisterContent(
    state: RegisterUiState,
    onNameChange: (String) -> Unit,
    onSurnameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRepeatChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onOpenLogin: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = SnackbarHostState(),
) {
    AuthScaffold(
        title = stringResource(R.string.register_title),
        subtitle = stringResource(R.string.register_subtitle),
        modifier = modifier,
        snackbarHostState = snackbarHostState,
    ) {
        item(FormGap.None) {
            PearlTextField(
                value = state.name,
                onValueChange = onNameChange,
                label = stringResource(R.string.register_field_name),
                error = state.nameError,
                enabled = !state.loading,
                maxLength = FIELD_MAX,
            )
        }
        item(gapAfter(state.nameError)) {
            PearlTextField(
                value = state.surname,
                onValueChange = onSurnameChange,
                label = stringResource(R.string.register_field_surname),
                error = state.surnameError,
                enabled = !state.loading,
                maxLength = FIELD_MAX,
            )
        }
        item(gapAfter(state.surnameError)) {
            PearlTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = stringResource(R.string.register_field_email),
                error = state.emailError,
                enabled = !state.loading,
                keyboardType = KeyboardType.Email,
                autofill = ContentType.NewUsername + ContentType.EmailAddress,
                maxLength = FIELD_MAX,
            )
        }
        item(gapAfter(state.emailError)) {
            PearlTextField(
                value = state.password,
                onValueChange = onPasswordChange,
                label = stringResource(R.string.register_field_password),
                error = state.passwordError,
                helper = stringResource(R.string.register_password_hint),
                enabled = !state.loading,
                isPassword = true,
                autofill = ContentType.NewPassword,
                maxLength = FIELD_MAX,
            )
        }
        // Под полем пароля всегда есть подсказка «От 12 символов» (или ошибка).
        item(FormGap.AfterHint) {
            PearlTextField(
                value = state.repeat,
                onValueChange = onRepeatChange,
                label = stringResource(R.string.register_field_repeat),
                error = state.repeatError,
                enabled = !state.loading,
                isPassword = true,
                imeAction = ImeAction.Done,
                onImeAction = onSubmit,
                autofill = ContentType.NewPassword,
                maxLength = FIELD_MAX,
            )
        }
        state.banner?.let { banner ->
            item(gapAfter(state.repeatError)) { PearlErrorBanner(banner) }
        }
        item(FormGap.BeforePrimary) {
            PearlPrimaryButton(
                text = stringResource(R.string.register_submit),
                onClick = onSubmit,
                loading = state.loading,
            )
        }
        item(FormGap.BeforeLink) {
            PearlPromptLink(
                prompt = stringResource(R.string.register_has_account),
                link = stringResource(R.string.register_login_link),
                onClick = onOpenLogin,
                enabled = !state.loading,
            )
        }
    }
}

/** Промежуток перед следующим элементом: 8 dp, если у предыдущего поля есть подсказка или ошибка, иначе 16 dp. */
internal fun gapAfter(supporting: String?): FormGap = if (supporting != null) FormGap.AfterHint else FormGap.Fields
