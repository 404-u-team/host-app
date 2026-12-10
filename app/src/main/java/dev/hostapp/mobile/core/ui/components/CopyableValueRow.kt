package dev.hostapp.mobile.core.ui.components

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.hostapp.mobile.core.ui.theme.PearlShape
import dev.hostapp.mobile.core.ui.theme.PearlTheme

/**
 * Строка значения моноширинным шрифтом: долгое нажатие (и обычное нажатие) копирует [value]
 * в буфер обмена и вызывает [onCopied] — экран показывает Snackbar «Скопировано».
 *
 * [label] необязателен, например «IPv4». [contentDescription] по умолчанию собирается как
 * «IPv4: 10.20.4.13, Копировать».
 */
@Composable
fun PearlCopyableValueRow(
    value: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    onCopied: () -> Unit = {},
    copyLabel: String = "Копировать",
    contentDescription: String? = null,
    showCopyIcon: Boolean = true,
    enabled: Boolean = true,
) {
    val clipboard = LocalClipboardManager.current
    val description = contentDescription ?: buildString {
        if (label != null) {
            append(label)
            append(": ")
        }
        append(value)
        append(", ")
        append(copyLabel)
    }
    val copy = {
        clipboard.setText(AnnotatedString(value))
        onCopied()
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = PearlTheme.spacing.touchTarget)
            .clip(PearlShape.tile)
            .combinedClickable(
                enabled = enabled,
                onClickLabel = copyLabel,
                onLongClickLabel = copyLabel,
                onClick = copy,
                onLongClick = copy,
            )
            .semantics(mergeDescendants = true) {
                this.contentDescription = description
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Spacer(Modifier.width(PearlTheme.spacing.md))
        }
        Text(
            text = value,
            style = PearlTheme.mono.monoBody,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (showCopyIcon) {
            Spacer(Modifier.width(PearlTheme.spacing.sm))
            Icon(
                imageVector = PearlIcons.Copy,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
