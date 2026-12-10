package dev.hostapp.mobile.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.hostapp.mobile.core.ui.components.list.PearlTagChip
import dev.hostapp.mobile.core.ui.theme.PearlTheme

/**
 * Read-only ряд тегов: использует существующий [PearlTagChip] («#crm», капсула 24–26 dp).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PearlTagChips(
    tags: List<String>,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(PearlTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(PearlTheme.spacing.sm),
    ) {
        tags.forEach { tag -> PearlTagChip(text = tag) }
    }
}

/**
 * Тег в форме: капсула «#crm» с «×». Вся капсула — одна зона касания не меньше 48 dp,
 * нажатие удаляет тег.
 */
@Composable
fun PearlEditableTagChip(
    text: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    removeContentDescription: String = "Удалить тег $text",
) {
    val pair = PearlTheme.colors.tag
    Box(
        modifier = modifier
            .heightIn(min = PearlTheme.spacing.touchTarget)
            .widthIn(min = PearlTheme.spacing.touchTarget)
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                onClickLabel = removeContentDescription,
                onClick = onRemove,
            )
            .semantics(mergeDescendants = true) {
                contentDescription = "#$text, $removeContentDescription"
            },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(pair.container)
                .padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "#$text",
                style = MaterialTheme.typography.labelSmall,
                color = if (enabled) pair.content else pair.content.copy(alpha = 0.38f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = PearlIcons.X,
                contentDescription = null,
                tint = if (enabled) pair.content else pair.content.copy(alpha = 0.38f),
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

/**
 * Поле тегов для формы: чипы с удалением, поле «Добавить тег» и кнопка «+» (48 dp).
 * Состояние полностью поднято наверх: [value], [onValueChange], [onAddTag], [onRemoveTag].
 * После успешного добавления компонент очищает [value] через [onValueChange].
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PearlTagInputRow(
    tags: List<String>,
    value: String,
    onValueChange: (String) -> Unit,
    onAddTag: (String) -> Unit,
    onRemoveTag: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Теги",
    placeholder: String = "Добавить тег",
    error: String? = null,
    enabled: Boolean = true,
    maxTagLength: Int = 32,
    maxTags: Int = Int.MAX_VALUE,
    addContentDescription: String = "Добавить тег",
) {
    val submit = {
        val tag = value.trim().trimStart('#').trim()
        if (
            enabled &&
            tag.isNotEmpty() &&
            tag.length <= maxTagLength &&
            tags.size < maxTags &&
            tags.none { it.equals(tag, ignoreCase = true) }
        ) {
            onAddTag(tag)
            onValueChange("")
        }
    }
    Column(modifier.fillMaxWidth()) {
        Text(
            text = label.uppercase(),
            style = PearlTheme.mono.overline,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (tags.isNotEmpty()) {
            Spacer(Modifier.size(PearlTheme.spacing.sm))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(PearlTheme.spacing.sm),
                verticalArrangement = Arrangement.spacedBy(PearlTheme.spacing.xs),
            ) {
                tags.forEach { tag ->
                    PearlEditableTagChip(
                        text = tag,
                        onRemove = { onRemoveTag(tag) },
                        enabled = enabled,
                    )
                }
            }
        }
        Spacer(Modifier.size(PearlTheme.spacing.sm))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(PearlTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PearlTextField(
                value = value,
                onValueChange = onValueChange,
                label = placeholder,
                modifier = Modifier.weight(1f),
                error = error,
                enabled = enabled,
                imeAction = ImeAction.Done,
                onImeAction = submit,
                maxLength = maxTagLength,
            )
            AddTagButton(
                enabled = enabled && value.isNotBlank(),
                contentDescription = addContentDescription,
                onClick = submit,
            )
        }
    }
}

@Composable
private fun AddTagButton(
    enabled: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(PearlTheme.spacing.touchTarget)
            .clip(CircleShape)
            .background(
                if (enabled) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                },
            )
            .clickable(enabled = enabled, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = PearlIcons.Plus,
            contentDescription = null,
            tint = if (enabled) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            },
            modifier = Modifier.size(22.dp),
        )
    }
}
