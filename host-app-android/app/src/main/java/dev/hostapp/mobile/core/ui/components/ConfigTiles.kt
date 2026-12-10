package dev.hostapp.mobile.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.hostapp.mobile.core.ui.theme.PearlShape
import dev.hostapp.mobile.core.ui.theme.PearlTheme

private val ConfigTileMinHeight = 70.dp
private val StepperButtonTouch = 48.dp
private val StepperButtonVisual = 30.dp
private val StepperRowBreakpoint = 600.dp

/**
 * Три равные плитки CPU / RAM / диск по STYLEGUIDE: фон `background`, рамка `outlineVariant`,
 * значение `mono.monoDisplay` цветом `primary`, подпись `labelSmall`.
 * `null` показывается как «—».
 */
@Composable
fun PearlConfigTiles(
    cpu: Int?,
    ram: Int?,
    disk: Int?,
    modifier: Modifier = Modifier,
    cpuLabel: String = "ядер CPU",
    ramLabel: String = "ГБ памяти",
    diskLabel: String = "ГБ диск",
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(PearlTheme.spacing.sm),
        verticalAlignment = Alignment.Top,
    ) {
        PearlConfigTile(value = cpu, label = cpuLabel, modifier = Modifier.weight(1f))
        PearlConfigTile(value = ram, label = ramLabel, modifier = Modifier.weight(1f))
        PearlConfigTile(value = disk, label = diskLabel, modifier = Modifier.weight(1f))
    }
}

/** Одна read-only плитка конфигурации. */
@Composable
fun PearlConfigTile(
    value: Int?,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .heightIn(min = ConfigTileMinHeight)
            .clip(PearlShape.tile)
            .background(MaterialTheme.colorScheme.background)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, PearlShape.tile)
            .padding(horizontal = PearlTheme.spacing.md, vertical = PearlTheme.spacing.sm),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = value?.let(::formatConfigValue) ?: "—",
            style = PearlTheme.mono.monoDisplay,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Плитка-степпер для формы: «−» и «+» с зоной касания 48 dp, значение моноширинным шрифтом.
 * На границе диапазона кнопка disabled, при [error] рамка окрашивается в `error`, под плиткой
 * появляется подсказка.
 */
@Composable
fun PearlResourceStepper(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    range: IntRange = 1..128,
    error: String? = null,
    enabled: Boolean = true,
    decreaseContentDescription: String = "Уменьшить: $label",
    increaseContentDescription: String = "Увеличить: $label",
) {
    val canDecrease = enabled && value > range.first
    val canIncrease = enabled && value < range.last
    Column(
        modifier = modifier.semantics { if (error != null) error(error) },
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = ConfigTileMinHeight)
                .clip(PearlShape.tile)
                .background(MaterialTheme.colorScheme.background)
                .border(
                    width = if (error != null) 2.dp else 1.dp,
                    color = if (error != null) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    },
                    shape = PearlShape.tile,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StepperButton(
                icon = PearlIcons.Minus,
                contentDescription = decreaseContentDescription,
                enabled = canDecrease,
                onClick = { onValueChange((value - 1).coerceIn(range)) },
            )
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = formatConfigValue(value),
                    style = PearlTheme.mono.monoDisplay,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            StepperButton(
                icon = PearlIcons.Plus,
                contentDescription = increaseContentDescription,
                enabled = canIncrease,
                onClick = { onValueChange((value + 1).coerceIn(range)) },
            )
        }
        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = PearlTheme.spacing.md, top = PearlTheme.spacing.xs),
            )
        }
    }
}

/** Ряд из трёх степперов CPU / RAM / диск для формы заявки. */
@Composable
fun PearlConfigStepperRow(
    cpu: Int,
    ram: Int,
    disk: Int,
    onCpuChange: (Int) -> Unit,
    onRamChange: (Int) -> Unit,
    onDiskChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    cpuRange: IntRange = 1..128,
    ramRange: IntRange = 1..1024,
    diskRange: IntRange = 10..10_000,
    cpuError: String? = null,
    ramError: String? = null,
    diskError: String? = null,
    enabled: Boolean = true,
) {
    BoxWithConstraints(modifier) {
        val steppers: @Composable (Modifier) -> Unit = { tileModifier ->
            PearlResourceStepper(
                label = "ядер CPU",
                value = cpu,
                onValueChange = onCpuChange,
                modifier = tileModifier,
                range = cpuRange,
                error = cpuError,
                enabled = enabled,
            )
            PearlResourceStepper(
                label = "ГБ памяти",
                value = ram,
                onValueChange = onRamChange,
                modifier = tileModifier,
                range = ramRange,
                error = ramError,
                enabled = enabled,
            )
            PearlResourceStepper(
                label = "ГБ диск",
                value = disk,
                onValueChange = onDiskChange,
                modifier = tileModifier,
                range = diskRange,
                error = diskError,
                enabled = enabled,
            )
        }
        if (maxWidth >= StepperRowBreakpoint) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(PearlTheme.spacing.sm),
                verticalAlignment = Alignment.Top,
            ) {
                steppers(Modifier.weight(1f))
            }
        } else {
            // На телефоне три плитки в ряд оставляют под значение меньше 30 dp, поэтому
            // степперы идут друг под другом во всю ширину.
            Column(verticalArrangement = Arrangement.spacedBy(PearlTheme.spacing.sm)) {
                steppers(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun StepperButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(StepperButtonTouch)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .semantics {
                this.contentDescription = contentDescription
                if (!enabled) disabled()
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(StepperButtonVisual)
                .clip(CircleShape)
                .background(
                    if (enabled) {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                },
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

/** Группирует тысячи неразрывным пробелом: 1200 → «1 200» (STYLEGUIDE §7). */
private fun formatConfigValue(value: Int): String {
    val negative = value < 0
    val digits = value.toString().removePrefix("-")
    val grouped = buildString {
        digits.forEachIndexed { index, char ->
            if (index > 0 && (digits.length - index) % 3 == 0) append('\u00A0')
            append(char)
        }
    }
    return if (negative) "−$grouped" else grouped
}
