package dev.hostapp.mobile.feature.requests.ui.list

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.hostapp.mobile.core.ui.components.PearlIcons
import dev.hostapp.mobile.core.ui.components.PearlOutlineButton
import dev.hostapp.mobile.core.ui.components.PearlPrimaryButton
import dev.hostapp.mobile.core.ui.components.PearlSegmentedTabs
import dev.hostapp.mobile.core.ui.components.PearlTextField
import dev.hostapp.mobile.core.ui.components.list.PearlFilterChip
import dev.hostapp.mobile.core.ui.theme.PearlShape
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import dev.hostapp.mobile.feature.requests.domain.CpuOp
import dev.hostapp.mobile.feature.requests.domain.Priority
import dev.hostapp.mobile.feature.requests.domain.RequestSort
import dev.hostapp.mobile.feature.requests.domain.RequestStatus
import dev.hostapp.mobile.feature.requests.domain.SortDirection
import dev.hostapp.mobile.feature.requests.ui.CpuOpFilterOrder
import dev.hostapp.mobile.feature.requests.ui.RequestsFilterDraft
import dev.hostapp.mobile.feature.requests.ui.RequestsFilterSheetState
import dev.hostapp.mobile.feature.requests.ui.filterLabel

/**
 * Лист фильтров по STYLEGUIDE: статус, ОС из справочника, приоритет, срочность,
 * тег, CPU с оператором и сортировка. Изменения копятся в черновике и попадают
 * в запрос только по кнопке «Показать заявки»; «Сбросить» возвращает всё к defaults.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RequestsFilterSheet(
    state: RequestsFilterSheetState,
    onDismiss: () -> Unit,
    onDraftChange: (RequestsFilterDraft) -> Unit,
    onApply: () -> Unit,
    onReset: () -> Unit,
    onRetryReferences: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val draft = state.draft

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = PearlShape.sheet,
        containerColor = PearlTheme.colors.card,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(horizontal = PearlTheme.spacing.xl),
        ) {
            SheetHeader(onDismiss = onDismiss)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
                FilterSection(title = "Статус") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        RequestStatus.entries.forEach { status ->
                            PearlFilterChip(
                                label = status.filterLabel,
                                selected = draft.status == status,
                                onClick = {
                                    onDraftChange(draft.copy(status = status.takeUnless { draft.status == it }))
                                },
                            )
                        }
                    }
                }

                FilterSection(title = "ОС") {
                    when {
                        state.referencesLoading -> Text(
                            text = "Загружаем список ОС…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        state.referencesError != null -> Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = state.referencesError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = onRetryReferences) {
                                Text("Повторить", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        state.references.isEmpty() -> Text(
                            text = "Список ОС пуст",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        else -> FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            state.references.forEach { reference ->
                                PearlFilterChip(
                                    label = reference.name,
                                    selected = draft.referenceId == reference.id,
                                    onClick = {
                                        onDraftChange(
                                            draft.copy(
                                                referenceId = reference.id.takeUnless { draft.referenceId == it },
                                            ),
                                        )
                                    },
                                )
                            }
                        }
                    }
                }

                FilterSection(title = "Приоритет") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Priority.entries.forEach { priority ->
                            PearlFilterChip(
                                label = priority.filterLabel,
                                selected = draft.priority == priority,
                                onClick = {
                                    onDraftChange(draft.copy(priority = priority.takeUnless { draft.priority == it }))
                                },
                            )
                        }
                    }
                }

                FilterSection(title = "Срочность") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = PearlTheme.spacing.touchTarget)
                            .toggleable(
                                value = draft.urgentOnly,
                                role = Role.Switch,
                                onValueChange = { onDraftChange(draft.copy(urgentOnly = it)) },
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Только срочные",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(checked = draft.urgentOnly, onCheckedChange = null)
                    }
                }

                FilterSection(title = "Тег") {
                    PearlTextField(
                        value = draft.tag,
                        onValueChange = { onDraftChange(draft.copy(tag = it)) },
                        label = "Тег",
                    )
                }

                FilterSection(title = "CPU") {
                    PearlSegmentedTabs(
                        labels = CpuOpFilterOrder.map { it.filterLabel },
                        selectedIndex = CpuOpFilterOrder.indexOf(draft.cpuOp).coerceAtLeast(0),
                        onSelect = { index -> onDraftChange(draft.copy(cpuOp = CpuOpFilterOrder[index])) },
                    )
                    Spacer(Modifier.height(PearlTheme.spacing.sm))
                    PearlTextField(
                        value = draft.cpuText,
                        onValueChange = { value ->
                            onDraftChange(draft.copy(cpuText = value.filter { it.isDigit() }.take(3)))
                        },
                        label = "Ядер CPU",
                        error = draft.cpuError,
                        keyboardType = KeyboardType.Number,
                    )
                }

                FilterSection(title = "Сортировка") {
                    SortDropdown(draft = draft, onDraftChange = onDraftChange)
                }
            }

            Spacer(Modifier.height(PearlTheme.spacing.sm))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = PearlTheme.spacing.md),
                horizontalArrangement = Arrangement.spacedBy(PearlTheme.spacing.sm),
            ) {
                PearlOutlineButton(
                    text = "Сбросить",
                    onClick = onReset,
                    modifier = Modifier.width(120.dp),
                )
                PearlPrimaryButton(
                    text = "Показать заявки",
                    onClick = onApply,
                    enabled = draft.isValid,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SheetHeader(onDismiss: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = PearlTheme.spacing.xs, bottom = PearlTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Фильтры",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onDismiss)
                .semantics { contentDescription = "Закрыть" },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PearlTheme.colors.card)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = PearlIcons.X,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun FilterSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Text(
        text = title.uppercase(),
        style = PearlTheme.mono.overline,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(PearlTheme.spacing.sm))
    Column(content = content)
    Spacer(Modifier.height(PearlTheme.spacing.xl))
}

@Composable
private fun SortDropdown(
    draft: RequestsFilterDraft,
    onDraftChange: (RequestsFilterDraft) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth()) {
        Surface(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = PearlShape.field,
            color = PearlTheme.colors.card,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${draft.sort.filterLabel} · ${draft.direction.filterLabel}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = PearlIcons.ChevronDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            RequestSort.entries.forEach { sort ->
                SortDirection.entries.forEach { direction ->
                    val selected = draft.sort == sort && draft.direction == direction
                    DropdownMenuItem(
                        text = { Text("${sort.filterLabel} · ${direction.filterLabel}") },
                        onClick = {
                            onDraftChange(draft.copy(sort = sort, direction = direction))
                            expanded = false
                        },
                        trailingIcon = if (selected) {
                            {
                                Icon(
                                    imageVector = PearlIcons.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        } else {
                            null
                        },
                    )
                }
            }
        }
    }
}
