package dev.hostapp.mobile.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.hostapp.mobile.core.ui.theme.PearlTheme

private val DialogMinWidth = 280.dp
private val DialogMaxWidth = 560.dp
private val DialogScreenMargin = 24.dp

/**
 * Диалог подтверждения по M3: ширина 280..560 dp, поля по бокам экрана 24 dp, радиус 28 dp со всех сторон, по центру.
 * Подтверждение — заполненная кнопка primary (или error при [danger]), отмена — текстовая.
 * Окно диалога — отдельное окно, которое Robolectric снимает не по центру, поэтому тот же [PearlDialogSurface]
 * можно показать и без окна ([PearlDialogOverlay]) для честного скриншота.
 *
 * [danger] использует коралл только для необратимых действий: удаление, отклонение, очистка.
 */
@Composable
fun PearlConfirmDialog(
    title: String,
    text: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    danger: Boolean = false,
    confirmEnabled: Boolean = true,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = DialogScreenMargin),
            contentAlignment = Alignment.Center,
        ) {
            PearlDialogSurface(
                title = title,
                text = text,
                confirmLabel = confirmLabel,
                dismissLabel = dismissLabel,
                onConfirm = onConfirm,
                onDismiss = onDismiss,
                danger = danger,
                confirmEnabled = confirmEnabled,
            )
        }
    }
}

/** Карточка диалога без окна: одинаковая для настоящего диалога и для суррогата скриншотов. */
@Composable
fun PearlDialogSurface(
    title: String,
    text: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    danger: Boolean = false,
    confirmEnabled: Boolean = true,
) {
    val spacing = PearlTheme.spacing
    Surface(
        modifier = modifier
            .widthIn(min = DialogMinWidth, max = DialogMaxWidth)
            .fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(Modifier.padding(spacing.xxl)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(
                text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = spacing.lg),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = spacing.xxl),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onDismiss) { Text(dismissLabel) }
                Button(
                    onClick = onConfirm,
                    enabled = confirmEnabled,
                    colors = if (danger) {
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                        )
                    } else {
                        ButtonDefaults.buttonColors()
                    },
                ) {
                    Text(confirmLabel)
                }
            }
        }
    }
}

/**
 * Суррогат диалога для скриншотов и превью: затемнение scrim 32% и та же карточка по центру с теми же размерами.
 * Нажатие по затемнению закрывает диалог, как у настоящего.
 */
@Composable
fun PearlDialogOverlay(
    title: String,
    text: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    danger: Boolean = false,
    confirmEnabled: Boolean = true,
) {
    Box(modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = DialogScreenMargin),
            contentAlignment = Alignment.Center,
        ) {
            PearlDialogSurface(
                title = title,
                text = text,
                confirmLabel = confirmLabel,
                dismissLabel = dismissLabel,
                onConfirm = onConfirm,
                onDismiss = onDismiss,
                danger = danger,
                confirmEnabled = confirmEnabled,
            )
        }
    }
}
