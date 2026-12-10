package dev.hostapp.mobile.feature.requests.ui.detail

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.hostapp.mobile.core.ui.components.PearlConfirmDialog
import dev.hostapp.mobile.core.ui.components.PearlConfigTiles
import dev.hostapp.mobile.core.ui.components.PearlCopyableValueRow
import dev.hostapp.mobile.core.ui.components.PearlDetailTopBar
import dev.hostapp.mobile.core.ui.components.PearlErrorBanner
import dev.hostapp.mobile.core.ui.components.PearlIcons
import dev.hostapp.mobile.core.ui.components.PearlOutlineButton
import dev.hostapp.mobile.core.ui.components.PearlPrimaryButton
import dev.hostapp.mobile.core.ui.components.PearlSnackbarHost
import dev.hostapp.mobile.core.ui.components.PearlTagChips
import dev.hostapp.mobile.core.ui.components.list.PearlErrorState
import dev.hostapp.mobile.core.ui.components.list.PearlSkeletonLine
import dev.hostapp.mobile.core.ui.components.list.StatusBadge
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.core.ui.status.RequestStatusLabels
import dev.hostapp.mobile.core.ui.theme.PearlShape
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import dev.hostapp.mobile.feature.requests.domain.Priority
import dev.hostapp.mobile.feature.requests.domain.Request
import dev.hostapp.mobile.feature.requests.domain.RequestStatus
import dev.hostapp.mobile.feature.requests.domain.RequestType
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId

/**
 * Экран заявки целиком: верхний ряд с кодом, контент по состояниям и нижняя панель действий.
 * Загрузка, ошибки и мутации приходят из [RequestDetailViewModel]; экран только рисует состояние
 * и зовёт колбэки, поэтому его можно использовать в превью и скриншот-тестах.
 */
@Composable
fun RequestDetailScreen(
    state: RequestDetailUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
    onRestore: () -> Unit,
    onPermanentDelete: () -> Unit,
    onConfirmAction: () -> Unit,
    onDismissConfirmation: () -> Unit,
    onCopied: () -> Unit,
    onChangeStatus: () -> Unit,
    onStatusSelected: (RequestStatus) -> Unit,
    onConfirmStatus: () -> Unit,
    onDismissStatus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val request = state.request
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding(),
            ) {
                PearlDetailTopBar(
                    title = request?.externalId ?: "Заявка",
                    onBack = onBack,
                    isCode = request != null,
                )
            }
        },
        bottomBar = {
            if (state.showActionPanel && request != null) {
                RequestDetailActionPanel(
                    state = state,
                    request = request,
                    onEdit = onEdit,
                    onArchive = onArchive,
                    onRestore = onRestore,
                    onPermanentDelete = onPermanentDelete,
                    onChangeStatus = onChangeStatus,
                )
            }
        },
        snackbarHost = { PearlSnackbarHost(snackbarHostState) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (state.status) {
                RequestDetailStatus.LOADING -> RequestDetailLoading()

                RequestDetailStatus.ERROR -> PearlErrorState(
                    banner = state.banner ?: ErrorBanner("Не удалось загрузить заявку"),
                    onRetry = onRetry,
                    retryLabel = "Повторить",
                )

                RequestDetailStatus.NOT_FOUND -> RequestNotFoundState(onBack = onBack)

                RequestDetailStatus.CONTENT -> {
                    if (request == null) {
                        RequestDetailLoading()
                    } else {
                        RequestDetailContent(
                            request = request,
                            banner = state.banner,
                            versionConflict = state.versionConflict,
                            onReload = onRetry,
                            onCopied = onCopied,
                        )
                    }
                }
            }
        }
    }

    RequestDetailDialogs(
        request = request,
        confirmation = state.pendingConfirmation,
        onConfirm = onConfirmAction,
        onDismiss = onDismissConfirmation,
    )

    if (state.statusPickerVisible && request != null) {
        RequestStatusPickerDialog(
            state = state,
            request = request,
            onSelect = onStatusSelected,
            onConfirm = onConfirmStatus,
            onDismiss = onDismissStatus,
        )
    }
}

@Composable
private fun RequestDetailActionPanel(
    state: RequestDetailUiState,
    request: Request,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
    onRestore: () -> Unit,
    onPermanentDelete: () -> Unit,
    onChangeStatus: () -> Unit,
) {
    val spacing = PearlTheme.spacing
    Surface(modifier = Modifier.fillMaxWidth(), color = PearlTheme.colors.card) {
        Column(Modifier.navigationBarsPadding()) {
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            if (state.canManageStatus) {
                // Статус меняет только ADMIN; кнопка отдельным рядом, чтобы не теснить основные действия.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = spacing.lg, end = spacing.lg, top = spacing.md),
                ) {
                    PearlOutlineButton(
                        text = if (state.runningAction == RequestDetailAction.CHANGE_STATUS) {
                            "Меняем статус…"
                        } else {
                            "Изменить статус"
                        },
                        onClick = onChangeStatus,
                        modifier = Modifier.weight(1f),
                        enabled = state.canChangeStatus,
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.lg, vertical = spacing.md),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when {
                    request.archived -> {
                        PearlOutlineButton(
                            text = "Удалить навсегда",
                            onClick = onPermanentDelete,
                            modifier = Modifier.weight(1f),
                            enabled = !state.busy,
                            danger = true,
                        )
                        PearlPrimaryButton(
                            text = "Восстановить",
                            onClick = onRestore,
                            modifier = Modifier.weight(1f),
                            enabled = !state.busy,
                            loading = state.runningAction == RequestDetailAction.RESTORE,
                            loadingText = "Восстанавливаем…",
                        )
                    }

                    request.isEditable() -> {
                        PearlOutlineButton(
                            text = "В архив",
                            onClick = onArchive,
                            modifier = Modifier.weight(1f),
                            enabled = !state.busy,
                            danger = true,
                        )
                        PearlPrimaryButton(
                            text = "Изменить",
                            onClick = onEdit,
                            modifier = Modifier.weight(1f),
                            enabled = !state.busy,
                        )
                    }

                    else -> {
                        PearlOutlineButton(
                            text = "В архив",
                            onClick = onArchive,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !state.busy,
                            danger = true,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RequestDetailContent(
    request: Request,
    banner: ErrorBanner?,
    versionConflict: Boolean,
    onReload: () -> Unit,
    onCopied: () -> Unit,
) {
    val spacing = PearlTheme.spacing
    val referenceCode = request.referenceCode?.takeIf { it.isNotBlank() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenHorizontal)
            .padding(top = spacing.lg, bottom = spacing.xxl),
    ) {
        if (banner != null) {
            PearlErrorBanner(
                banner = banner,
                actionLabel = if (versionConflict) "Обновить карточку" else "Повторить",
                onAction = onReload,
            )
            Spacer(Modifier.height(spacing.lg))
        }

        Text(
            text = request.title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            StatusBadge(status = request.status)
            RequestTypeChip(type = request.type)
            RequestPriorityBadge(priority = request.priority)
            if (request.urgent) {
                RequestUrgentBadge()
            }
            if (request.archived) {
                RequestArchivedBadge()
            }
        }

        Spacer(Modifier.height(spacing.lg))
        PearlConfigTiles(
            cpu = request.cpuCores,
            ram = request.ramGb,
            disk = request.diskGb,
        )

        Spacer(Modifier.height(18.dp))
        DetailSection(title = "Описание") {
            Text(
                text = request.description.ifBlank { "Без описания" },
                style = MaterialTheme.typography.bodyMedium,
                color = if (request.description.isBlank()) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
        }

        Spacer(Modifier.height(spacing.lg))
        DetailSection(title = "Параметры") {
            DetailMetaRow(label = "ОС", value = request.os, showDivider = false)
            DetailMetaRow(
                label = "Код",
                value = referenceCode ?: "—",
                mono = true,
                copyable = referenceCode != null,
                onCopied = onCopied,
            )
            DetailMetaRow(label = "Владелец", value = request.ownerId, mono = true)
            DetailMetaRow(
                label = "Сервер",
                value = request.serverId ?: "—",
                mono = request.serverId != null,
            )
            DetailMetaRow(label = "Создана", value = formatDetailDate(request.createdAt))
            DetailMetaRow(label = "Обновлена", value = formatDetailDate(request.updatedAt))
        }

        if (request.tags.isNotEmpty()) {
            Spacer(Modifier.height(spacing.lg))
            DetailSection(title = "Теги") {
                PearlTagChips(tags = request.tags)
            }
        }
    }
}

@Composable
private fun DetailSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            text = title.uppercase(),
            style = PearlTheme.mono.overline,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = PearlShape.card,
            color = PearlTheme.colors.card,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(PearlTheme.spacing.cardPadding),
                content = content,
            )
        }
    }
}

@Composable
private fun DetailMetaRow(
    label: String,
    value: String,
    showDivider: Boolean = true,
    mono: Boolean = false,
    copyable: Boolean = false,
    onCopied: () -> Unit = {},
) {
    if (showDivider) {
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 2.dp),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
        )
    }
    if (copyable) {
        PearlCopyableValueRow(
            value = value,
            label = label,
            onCopied = onCopied,
        )
        return
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            modifier = Modifier.weight(0.42f),
        )
        Text(
            text = value,
            style = if (mono) PearlTheme.mono.monoBody else MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.58f),
        )
    }
}

@Composable
private fun RequestTypeChip(type: RequestType) {
    val (label, pair) = when (type) {
        RequestType.CREATE -> "Создание" to PearlTheme.colors.typeCreate
        RequestType.CHANGE -> "Изменение" to PearlTheme.colors.typeChange
        RequestType.CANCEL -> "Отмена" to PearlTheme.colors.typeCancel
    }
    BadgeCapsule(text = label, contentColor = pair.content, containerColor = pair.container)
}

@Composable
private fun RequestPriorityBadge(priority: Priority) {
    val pair = when (priority) {
        Priority.HIGH -> PearlTheme.colors.priorityHigh
        Priority.STANDARD -> PearlTheme.colors.priorityStandard
    }
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .border(1.dp, pair.content, CircleShape)
            .heightIn(min = 24.dp)
            .padding(horizontal = 10.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (priority == Priority.HIGH) "Высокий" else "Обычный",
            style = MaterialTheme.typography.labelMedium,
            color = pair.content,
            maxLines = 1,
        )
    }
}

@Composable
private fun RequestUrgentBadge() {
    val pair = PearlTheme.colors.urgent
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(pair.container)
            .heightIn(min = 24.dp)
            .padding(start = 8.dp, end = 10.dp, top = 3.dp, bottom = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = PearlIcons.Zap,
            contentDescription = null,
            tint = pair.content,
            modifier = Modifier.size(14.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = "Срочно",
            style = MaterialTheme.typography.labelMedium,
            color = pair.content,
            maxLines = 1,
        )
    }
}

@Composable
private fun RequestArchivedBadge() {
    val pair = PearlTheme.colors.statusCancelled
    BadgeCapsule(text = "В архиве", contentColor = pair.content, containerColor = pair.container)
}

@Composable
private fun BadgeCapsule(
    text: String,
    contentColor: Color,
    containerColor: Color,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = contentColor,
        maxLines = 1,
        modifier = Modifier
            .clip(CircleShape)
            .background(containerColor)
            .heightIn(min = 24.dp)
            .padding(horizontal = 10.dp, vertical = 3.dp),
    )
}

@Composable
private fun RequestDetailLoading() {
    val spacing = PearlTheme.spacing
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenHorizontal)
            .padding(top = spacing.lg, bottom = spacing.xxl),
    ) {
        PearlSkeletonLine(Modifier.fillMaxWidth(0.72f), 26.dp)
        Spacer(Modifier.height(spacing.md))
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
            PearlSkeletonLine(Modifier.width(82.dp), 24.dp)
            PearlSkeletonLine(Modifier.width(70.dp), 24.dp)
            PearlSkeletonLine(Modifier.width(96.dp), 24.dp)
        }
        Spacer(Modifier.height(spacing.xxl))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            repeat(3) {
                PearlSkeletonLine(Modifier.weight(1f).height(70.dp), 70.dp)
            }
        }
        Spacer(Modifier.height(spacing.lg))
        DetailSkeletonSection(lines = 4)
        Spacer(Modifier.height(spacing.lg))
        DetailSkeletonSection(lines = 3)
    }
}

@Composable
private fun DetailSkeletonSection(lines: Int) {
    val spacing = PearlTheme.spacing
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = PearlShape.card,
        color = PearlTheme.colors.card,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 96.dp)
                .padding(spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            PearlSkeletonLine(Modifier.width(88.dp), 12.dp)
            repeat(lines) { index ->
                PearlSkeletonLine(
                    modifier = if (index == 0) Modifier.fillMaxWidth(0.66f) else Modifier.fillMaxWidth(),
                    height = 14.dp,
                )
            }
        }
    }
}

@Composable
private fun RequestNotFoundState(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Заявка не найдена",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Возможно, её удалили или перенесли в архив.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        PearlPrimaryButton(
            text = "К списку",
            onClick = onBack,
            modifier = Modifier.widthIn(max = 200.dp),
        )
    }
}

@Composable
private fun RequestDetailDialogs(
    request: Request?,
    confirmation: RequestDetailConfirmation?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val code = request?.externalId
    when (confirmation) {
        RequestDetailConfirmation.ARCHIVE -> PearlConfirmDialog(
            title = "Перенести в архив?",
            text = buildString {
                append("Заявка")
                if (code != null) append(" $code")
                append(" перестанет быть активной. Позже её можно восстановить из архива.")
            },
            confirmLabel = "В архив",
            dismissLabel = "Отмена",
            onConfirm = onConfirm,
            onDismiss = onDismiss,
            danger = true,
        )

        RequestDetailConfirmation.DELETE_PERMANENT -> PearlConfirmDialog(
            title = "Удалить навсегда?",
            text = buildString {
                append("Заявка")
                if (code != null) append(" $code")
                append(" и связанные данные будут удалены без возможности восстановления.")
            },
            confirmLabel = "Удалить",
            dismissLabel = "Отмена",
            onConfirm = onConfirm,
            onDismiss = onDismiss,
            danger = true,
        )

        null -> Unit
    }
}

/**
 * Выбор нового статуса: текущий статус не предлагается, применение — только после подтверждения.
 * `COMPLETED` имеет побочный эффект (выполнение заявки), поэтому предупреждаем отдельно.
 */
@Composable
private fun RequestStatusPickerDialog(
    state: RequestDetailUiState,
    request: Request,
    onSelect: (RequestStatus) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { if (!state.busy) onDismiss() },
        title = { Text("Изменить статус") },
        text = {
            Column {
                Text(
                    text = "Сейчас: «${RequestStatusLabels.of(request.status.name)}». " +
                        "Выберите новый статус — он применится после подтверждения.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(PearlTheme.spacing.sm))
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(state.statusOptions, key = { it.name }) { status ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = PearlTheme.spacing.touchTarget)
                                .clip(PearlShape.tile)
                                .clickable(enabled = !state.busy) { onSelect(status) }
                                .padding(
                                    horizontal = PearlTheme.spacing.md,
                                    vertical = PearlTheme.spacing.sm,
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatusBadge(status = status)
                            Spacer(Modifier.weight(1f))
                            if (status == state.selectedStatus) {
                                Icon(
                                    imageVector = PearlIcons.Check,
                                    contentDescription = "Выбрано",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
                if (state.selectedStatus == RequestStatus.COMPLETED) {
                    Spacer(Modifier.height(PearlTheme.spacing.sm))
                    Text(
                        text = "«Выполнена» запустит выполнение заявки: сервер будет создан, " +
                            "изменён или удалён по её типу.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = state.canConfirmStatus) {
                Text("Применить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !state.busy) { Text("Отмена") }
        },
        containerColor = PearlTheme.colors.card,
    )
}

private val DETAIL_MONTHS = listOf(
    "янв", "фев", "мар", "апр", "мая", "июн",
    "июл", "авг", "сен", "окт", "ноя", "дек",
)

/** «5 дек, 14:20» для ISO-строк из API; при неразборчивом формате возвращаем исходную строку. */
private fun formatDetailDate(raw: String): String {
    if (raw.isBlank()) return "—"
    val instant = runCatching { OffsetDateTime.parse(raw).toInstant() }.getOrNull()
        ?: runCatching { Instant.parse(raw) }.getOrNull()
    val local = instant
        ?.atZone(ZoneId.systemDefault())
        ?.toLocalDateTime()
        ?: runCatching { LocalDateTime.parse(raw) }.getOrNull()
    if (local != null) {
        return "${local.dayOfMonth} ${DETAIL_MONTHS[local.monthValue - 1]}, " +
            "${local.hour.toString().padStart(2, '0')}:${local.minute.toString().padStart(2, '0')}"
    }
    val date = runCatching { LocalDate.parse(raw) }.getOrNull()
    return date?.let { "${it.dayOfMonth} ${DETAIL_MONTHS[it.monthValue - 1]}" } ?: raw
}
