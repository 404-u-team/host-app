package dev.hostapp.mobile.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import dev.hostapp.mobile.core.ui.theme.PearlShape
import dev.hostapp.mobile.core.ui.theme.PearlTheme

/**
 * Общее поле ввода экранов вне STYLEGUIDE: M3 OutlinedTextField, радиус 14, высота не меньше 48 dp,
 * рамка outline, в фокусе primary, при ошибке error. Для пароля справа текстовая кнопка «Показать».
 */
@Composable
fun PearlTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    helper: String? = null,
    enabled: Boolean = true,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: (() -> Unit)? = null,
    maxLength: Int? = null,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    autofill: ContentType? = null,
    textStyle: TextStyle? = null,
) {
    var revealed by rememberSaveable { mutableStateOf(false) }
    val hidden = isPassword && !revealed
    val supporting = error ?: helper
    Column(modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = { text -> onValueChange(if (maxLength != null) text.take(maxLength) else text) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = PearlTheme.spacing.touchTarget)
                .semantics {
                    if (error != null) error(error)
                    if (autofill != null) contentType = autofill
                },
            enabled = enabled,
            label = { Text(label) },
            singleLine = true,
            isError = error != null,
            shape = PearlShape.field,
            visualTransformation = if (hidden) PasswordVisualTransformation() else VisualTransformation.None,
            textStyle = textStyle ?: LocalTextStyle.current,
            keyboardOptions = KeyboardOptions(
                capitalization = capitalization,
                autoCorrectEnabled = false,
                keyboardType = if (isPassword) KeyboardType.Password else keyboardType,
                imeAction = imeAction,
            ),
            keyboardActions = KeyboardActions(
                onNext = { onImeAction?.invoke() },
                onDone = { onImeAction?.invoke() },
                onGo = { onImeAction?.invoke() },
            ),
            trailingIcon = if (isPassword) {
                {
                    val label = if (revealed) "Скрыть" else "Показать"
                    val description = if (revealed) "Скрыть пароль" else "Показать пароль"
                    TextButton(
                        onClick = { revealed = !revealed },
                        enabled = enabled,
                        modifier = Modifier.semantics { contentDescription = description },
                    ) {
                        Text(label, style = MaterialTheme.typography.labelMedium)
                    }
                }
            } else {
                null
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PearlTheme.colors.card,
                unfocusedContainerColor = PearlTheme.colors.card,
                disabledContainerColor = PearlTheme.colors.card,
                errorContainerColor = PearlTheme.colors.card,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                errorBorderColor = MaterialTheme.colorScheme.error,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                errorLabelColor = MaterialTheme.colorScheme.error,
            ),
        )
        if (supporting != null) {
            Text(
                text = supporting,
                style = MaterialTheme.typography.bodySmall,
                color = if (error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = PearlTheme.spacing.lg, top = PearlTheme.spacing.sm),
            )
        }
    }
}
