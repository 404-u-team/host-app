package dev.hostapp.mobile.feature.requests.ui.form

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.hostapp.mobile.core.ui.components.FormGap
import dev.hostapp.mobile.core.ui.components.PearlConfigStepperRow
import dev.hostapp.mobile.core.ui.components.PearlDetailTopBar
import dev.hostapp.mobile.core.ui.components.PearlErrorBanner
import dev.hostapp.mobile.core.ui.components.PearlForm
import dev.hostapp.mobile.core.ui.components.PearlIcons
import dev.hostapp.mobile.core.ui.components.PearlSnackbarHost
import dev.hostapp.mobile.core.ui.components.PearlTagInputRow
import dev.hostapp.mobile.core.ui.components.PearlTextField
import dev.hostapp.mobile.core.ui.components.PearlBottomActionBar
import dev.hostapp.mobile.core.ui.components.list.PearlErrorState
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.core.ui.theme.PearlShape
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import dev.hostapp.mobile.feature.references.domain.OsReference

/**
 * Экран создания и редактирования заявки по макетам Pearl: поля сверху вниз,
 * плитки-степперы CPU/RAM/диск, чипы тегов и закреплённая нижняя панель действий.
 *
 * Состояние полностью поднято в [RequestFormUiState]; экран ничего не сохраняет сам.
 */
@Composable
fun RequestFormContent(
    state: RequestFormUiState,
    onBack: () -> Unit,
    onExternalIdChange: (String) -> Unit,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onReferenceSelect: (String) -> Unit,
    onCpuChange: (Int) -> Unit,
    onRamChange: (Int) -> Unit,
    onDiskChange: (Int) -> Unit,
    onUrgentChange: (Boolean) -> Unit,
    onTagInputChange: (String) -> Unit,
    onAddTag: (String) -> Unit,
    onRemoveTag: (String) -> Unit,
    onSubmit: () -> Unit,
    onRetryLoad: () -> Unit,
    onReloadAfterConflict: () -> Unit,
    onDismissConflict: () -> Unit,
    modifier: Modifier = Modifier,
    onRetryReferences: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    var showOsPicker by rememberSaveable { mutableStateOf(false) }
    val loadError = state.loadError
    val selectedReference = state.references.firstOrNull { it.id == state.referenceId }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { PearlSnackbarHost(snackbarHostState) },
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
                    .padding(horizontal = PearlTheme.spacing.sm),
            ) {
                PearlDetailTopBar(
                    title = if (state.editing) {
                        state.savedExternalId?.let { "Заявка $it" } ?: "Редактирование заявки"
                    } else {
                        "Новая заявка"
                    },
                    onBack = onBack,
                    isCode = false,
                )
            }
        },
        bottomBar = {
            if (!state.loadNotFound) {
                PearlBottomActionBar(
                    primaryLabel = if (state.editing) "Сохранить" else "Создать заявку",
                    onPrimaryClick = onSubmit,
                    secondaryLabel = "Отмена",
                    onSecondaryClick = onBack,
                    primaryEnabled = !state.initialLoading && !state.saving && loadError == null,
                    primaryLoading = state.saving,
                    primaryLoadingText = if (state.editing) "Сохраняем…" else "Создаём…",
                )
            }
        },
    ) { innerPadding ->
        when {
            state.loadNotFound -> PearlErrorState(
                banner = ErrorBanner(
                    title = "Заявка не найдена",
                    text = "Возможно, её удалили или перенесли в архив.",
                ),
                onRetry = onBack,
                retryLabel = "К списку",
                modifier = Modifier.padding(innerPadding),
            )
            loadError != null -> PearlErrorState(
                banner = loadError,
                onRetry = onRetryLoad,
                retryLabel = "Повторить",
                modifier = Modifier.padding(innerPadding),
            )
            state.initialLoading -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            else -> FormBody(
                state = state,
                selectedReference = selectedReference,
                onExternalIdChange = onExternalIdChange,
                onTitleChange = onTitleChange,
                onDescriptionChange = onDescriptionChange,
                onOpenReferencePicker = { showOsPicker = true },
                onCpuChange = onCpuChange,
                onRamChange = onRamChange,
                onDiskChange = onDiskChange,
                onUrgentChange = onUrgentChange,
                onTagInputChange = onTagInputChange,
                onAddTag = onAddTag,
                onRemoveTag = onRemoveTag,
                onBack = onBack,
                onRetryReferences = onRetryReferences,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }

    if (showOsPicker) {
        OsPickerDialog(
            references = state.references,
            selectedId = state.referenceId,
            onSelect = onReferenceSelect,
            onDismiss = { showOsPicker = false },
        )
    }

    if (state.versionConflict) {
        VersionConflictDialog(
            onReload = onReloadAfterConflict,
            onDismiss = onDismissConflict,
        )
    }
}

@Composable
private fun FormBody(
    state: RequestFormUiState,
    selectedReference: OsReference?,
    onExternalIdChange: (String) -> Unit,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onOpenReferencePicker: () -> Unit,
    onCpuChange: (Int) -> Unit,
    onRamChange: (Int) -> Unit,
    onDiskChange: (Int) -> Unit,
    onUrgentChange: (Boolean) -> Unit,
    onTagInputChange: (String) -> Unit,
    onAddTag: (String) -> Unit,
    onRemoveTag: (String) -> Unit,
    onBack: () -> Unit,
    onRetryReferences: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val enabled = !state.saving
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = PearlTheme.spacing.screenHorizontal),
    ) {
        Spacer(Modifier.height(PearlTheme.spacing.lg))
        PearlForm {
            item(FormGap.None) {
                PearlTextField(
                    value = state.externalId,
                    onValueChange = onExternalIdChange,
                    label = "Внешний ID",
                    helper = "Необязательно: сервер создаст ID сам",
                    error = state.errors.externalId,
                    enabled = enabled,
                    keyboardType = KeyboardType.Ascii,
                    capitalization = KeyboardCapitalization.None,
                    maxLength = RequestDraftValidator.EXTERNAL_ID_MAX,
                )
            }
            item {
                PearlTextField(
                    value = state.title,
                    onValueChange = onTitleChange,
                    label = "Название*",
                    error = state.errors.title,
                    enabled = enabled,
                    capitalization = KeyboardCapitalization.Sentences,
                    maxLength = RequestDraftValidator.TITLE_MAX,
                )
            }
            item {
                DescriptionField(
                    value = state.description,
                    onValueChange = onDescriptionChange,
                    error = state.errors.description,
                    enabled = enabled,
                )
            }
            item {
                ReferenceField(
                    selected = selectedReference,
                    error = state.errors.referenceId,
                    referencesLoading = state.referencesLoading,
                    referencesError = state.referencesError,
                    enabled = state.referencePickerEnabled,
                    onClick = onOpenReferencePicker,
                    onRetry = onRetryReferences,
                )
            }
            item(FormGap.Fields) {
                SectionLabel("Конфигурация")
            }
            item(FormGap.AfterHint) {
                PearlConfigStepperRow(
                    cpu = state.cpuCores,
                    ram = state.ramGb,
                    disk = state.diskGb,
                    onCpuChange = onCpuChange,
                    onRamChange = onRamChange,
                    onDiskChange = onDiskChange,
                    cpuError = state.errors.cpuCores,
                    ramError = state.errors.ramGb,
                    diskError = state.errors.diskGb,
                    enabled = enabled,
                )
            }
            item(FormGap.Fields) {
                UrgentSwitchRow(
                    checked = state.urgent,
                    onCheckedChange = onUrgentChange,
                    enabled = enabled,
                )
            }
            item {
                PearlTagInputRow(
                    tags = state.tags,
                    value = state.tagInput,
                    onValueChange = onTagInputChange,
                    onAddTag = onAddTag,
                    onRemoveTag = onRemoveTag,
                    label = "Теги",
                    placeholder = "Добавить тег",
                    error = state.errors.tags,
                    enabled = enabled,
                    maxTagLength = RequestDraftValidator.TAG_MAX,
                    maxTags = RequestDraftValidator.TAGS_MAX,
                )
            }
            state.banner?.let { banner ->
                item {
                    PearlErrorBanner(
                        banner = banner,
                        actionLabel = if (state.notFound) "К списку" else null,
                        onAction = if (state.notFound) onBack else null,
                    )
                }
            }
        }
        Spacer(Modifier.height(PearlTheme.spacing.xxl))
    }
}

@Composable
private fun DescriptionField(
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    enabled: Boolean,
) {
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = { text -> onValueChange(text.take(RequestDraftValidator.DESCRIPTION_MAX)) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 128.dp)
                .semantics { if (error != null) this.error(error) },
            enabled = enabled,
            label = { Text("Описание") },
            minLines = 3,
            maxLines = 6,
            isError = error != null,
            shape = PearlShape.field,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                autoCorrectEnabled = true,
                imeAction = ImeAction.Default,
            ),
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
        Text(
            text = error ?: "Необязательно, до 2 000 символов",
            style = MaterialTheme.typography.bodySmall,
            color = if (error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = PearlTheme.spacing.lg, top = PearlTheme.spacing.sm),
        )
    }
}

@Composable
private fun ReferenceField(
    selected: OsReference?,
    error: String?,
    referencesLoading: Boolean,
    referencesError: String?,
    enabled: Boolean,
    onClick: () -> Unit,
    onRetry: () -> Unit,
) {
    Column {
        SectionLabel("ОС*")
        Spacer(Modifier.height(PearlTheme.spacing.sm))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = PearlTheme.spacing.touchTarget)
                .clip(PearlShape.field)
                .background(PearlTheme.colors.card)
                .border(
                    width = if (error != null) 2.dp else 1.dp,
                    color = if (error != null) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.outline
                    },
                    shape = PearlShape.field,
                )
                .clickable(enabled = enabled, onClick = onClick)
                .semantics {
                    contentDescription = if (selected != null) "ОС: ${selected.name}" else "ОС не выбрана"
                    if (error != null) this.error(error)
                }
                .padding(horizontal = PearlTheme.spacing.lg, vertical = PearlTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = when {
                        referencesLoading -> "Загружаем список…"
                        selected != null -> selected.name
                        else -> "Выберите ОС"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (selected != null) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (selected != null) {
                    Text(
                        text = selected.code,
                        style = PearlTheme.mono.monoLabel,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(PearlTheme.spacing.sm))
            if (referencesLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.height(20.dp).width(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                )
            } else {
                Icon(
                    imageVector = PearlIcons.ChevronDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.height(22.dp).width(22.dp),
                )
            }
        }
        when {
            error != null -> Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = PearlTheme.spacing.lg, top = PearlTheme.spacing.sm),
            )
            referencesError != null -> Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = referencesError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f).padding(start = PearlTheme.spacing.lg, top = PearlTheme.spacing.sm),
                )
                TextButton(onClick = onRetry) { Text("Повторить") }
            }
        }
    }
}

@Composable
private fun UrgentSwitchRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = PearlTheme.spacing.touchTarget)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .padding(vertical = PearlTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "Срочная заявка",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Администратор увидит её первой",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(PearlTheme.spacing.lg))
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = PearlTheme.mono.overline,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun OsPickerDialog(
    references: List<OsReference>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Выберите ОС") },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                items(references, key = { it.id }) { reference ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = PearlTheme.spacing.touchTarget)
                            .clip(PearlShape.tile)
                            .clickable {
                                onSelect(reference.id)
                                onDismiss()
                            }
                            .padding(horizontal = PearlTheme.spacing.md, vertical = PearlTheme.spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = reference.name,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = reference.code,
                                style = PearlTheme.mono.monoLabel,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (reference.id == selectedId) {
                            Icon(
                                imageVector = PearlIcons.Check,
                                contentDescription = "Выбрано",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.height(22.dp).width(22.dp),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Закрыть") }
        },
        containerColor = PearlTheme.colors.card,
    )
}

@Composable
private fun VersionConflictDialog(
    onReload: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Данные изменились") },
        text = {
            Text(
                "Пока вы редактировали, заявку обновил другой пользователь. " +
                    "Загрузите актуальную версию — несохранённые изменения будут заменены.",
            )
        },
        confirmButton = {
            TextButton(onClick = onReload) { Text("Обновить карточку") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Продолжить редактирование") }
        },
        containerColor = PearlTheme.colors.card,
    )
}
