package dev.hostapp.mobile.feature.servers.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.hostapp.mobile.core.ui.components.PearlBottomActionBar
import dev.hostapp.mobile.core.ui.components.PearlConfigStepperRow
import dev.hostapp.mobile.core.ui.components.PearlConfigTiles
import dev.hostapp.mobile.core.ui.components.PearlConfirmDialog
import dev.hostapp.mobile.core.ui.components.PearlCopyableValueRow
import dev.hostapp.mobile.core.ui.components.PearlDetailTopBar
import dev.hostapp.mobile.core.ui.components.PearlErrorBanner
import dev.hostapp.mobile.core.ui.components.PearlSnackbarHost
import dev.hostapp.mobile.core.ui.components.PearlTextField
import dev.hostapp.mobile.core.ui.components.list.PearlErrorState
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.core.ui.theme.PearlShape
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import kotlinx.coroutines.launch

/**
 * Детальный экран сервера по паттернам Pearl: hostname моноширинным, плитки CPU/RAM/диск,
 * копируемые IP-адреса, даты, а для ADMIN — нижняя панель «Удалить / Редактировать».
 * В режиме правки те же данные становятся полями формы.
 */
@Composable
fun ServerDetailScreen(
    state: ServerDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onEdit: () -> Unit,
    onCancelEdit: () -> Unit,
    onHostnameChange: (String) -> Unit,
    onIpv4Change: (String) -> Unit,
    onIpv6Change: (String) -> Unit,
    onCpuChange: (Int) -> Unit,
    onRamChange: (Int) -> Unit,
    onDiskChange: (Int) -> Unit,
    onSave: () -> Unit,
    onDeleteClick: () -> Unit,
    onDeleteDismiss: () -> Unit,
    onDeleteConfirm: () -> Unit,
    onMessageShown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        onMessageShown()
    }

    val onCopied: () -> Unit = {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar("Скопировано")
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { PearlSnackbarHost(snackbarHostState) },
        topBar = {
            PearlDetailTopBar(
                title = if (state.mode == ServerDetailMode.EDIT) "Редактирование" else "Сервер",
                onBack = onBack,
                isCode = false,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = PearlTheme.spacing.screenHorizontal),
            )
        },
        bottomBar = {
            ServerDetailBottomBar(
                state = state,
                onEdit = onEdit,
                onCancelEdit = onCancelEdit,
                onSave = onSave,
                onDeleteClick = onDeleteClick,
            )
        },
    ) { padding ->
        when (state.mode) {
            ServerDetailMode.LOADING -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            ServerDetailMode.ERROR -> PearlErrorState(
                banner = state.banner ?: ErrorBanner(text = "Не удалось загрузить сервер"),
                onRetry = if (state.notFound) onBack else onRetry,
                retryLabel = if (state.notFound) "К списку" else "Повторить",
                modifier = Modifier.padding(padding),
            )
            ServerDetailMode.READ -> ServerReadContent(
                state = state,
                onRetry = onRetry,
                onCopied = onCopied,
                modifier = Modifier.padding(padding),
            )
            ServerDetailMode.EDIT -> ServerEditContent(
                state = state,
                onHostnameChange = onHostnameChange,
                onIpv4Change = onIpv4Change,
                onIpv6Change = onIpv6Change,
                onCpuChange = onCpuChange,
                onRamChange = onRamChange,
                onDiskChange = onDiskChange,
                modifier = Modifier.padding(padding),
            )
        }
    }

    if (state.deleteDialogVisible) {
        PearlConfirmDialog(
            title = "Удалить сервер?",
            text = buildString {
                append("Сервер ")
                append(state.server?.hostname.orEmpty())
                append(" и все связанные заявки будут удалены безвозвратно. Это действие нельзя отменить.")
            },
            confirmLabel = if (state.deleting) "Удаляем…" else "Удалить",
            dismissLabel = "Отмена",
            onConfirm = onDeleteConfirm,
            onDismiss = onDeleteDismiss,
            danger = true,
            confirmEnabled = !state.deleting,
        )
    }
}

@Composable
private fun ServerDetailBottomBar(
    state: ServerDetailUiState,
    onEdit: () -> Unit,
    onCancelEdit: () -> Unit,
    onSave: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    if (!state.canManage) return
    when (state.mode) {
        ServerDetailMode.READ -> PearlBottomActionBar(
            primaryLabel = "Редактировать",
            onPrimaryClick = onEdit,
            secondaryLabel = "Удалить",
            onSecondaryClick = onDeleteClick,
            primaryEnabled = !state.deleting,
            secondaryEnabled = !state.deleting,
            secondaryDanger = true,
        )
        ServerDetailMode.EDIT -> PearlBottomActionBar(
            primaryLabel = "Сохранить",
            onPrimaryClick = onSave,
            primaryLoading = state.saving,
            primaryLoadingText = "Сохраняем…",
            secondaryLabel = "Отмена",
            onSecondaryClick = onCancelEdit,
            secondaryEnabled = !state.saving,
        )
        ServerDetailMode.LOADING, ServerDetailMode.ERROR -> Unit
    }
}

@Composable
private fun ServerReadContent(
    state: ServerDetailUiState,
    onRetry: () -> Unit,
    onCopied: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val server = state.server ?: return
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = PearlTheme.spacing.screenHorizontal),
    ) {
        Spacer(Modifier.height(PearlTheme.spacing.lg))
        Text(
            text = server.hostname,
            style = PearlTheme.mono.monoDisplay,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = server.os ?: "ОС не указана",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = PearlTheme.spacing.xs),
        )

        state.banner?.let { banner ->
            Spacer(Modifier.height(PearlTheme.spacing.lg))
            PearlErrorBanner(
                banner = banner,
                actionLabel = state.bannerActionLabel,
                onAction = if (state.bannerActionLabel != null) onRetry else null,
            )
        }

        Spacer(Modifier.height(PearlTheme.spacing.xxl))
        PearlConfigTiles(
            cpu = server.cpuCores,
            ram = server.ramGb,
            disk = server.diskGb,
        )

        DetailSection(title = "IPv4") {
            AddressList(addresses = server.ipv4Addresses, onCopied = onCopied)
        }
        DetailSection(title = "IPv6") {
            AddressList(addresses = server.ipv6Addresses, onCopied = onCopied)
        }
        DetailSection(title = "Даты") {
            InfoRow(label = "Создан", value = formatDateTime(server.createdAt))
            Spacer(Modifier.height(PearlTheme.spacing.sm))
            InfoRow(label = "Обновлён", value = formatDateTime(server.updatedAt))
        }
        Spacer(Modifier.height(PearlTheme.spacing.xxxl))
    }
}

@Composable
private fun ServerEditContent(
    state: ServerDetailUiState,
    onHostnameChange: (String) -> Unit,
    onIpv4Change: (String) -> Unit,
    onIpv6Change: (String) -> Unit,
    onCpuChange: (Int) -> Unit,
    onRamChange: (Int) -> Unit,
    onDiskChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val form = state.form
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = PearlTheme.spacing.screenHorizontal),
    ) {
        Spacer(Modifier.height(PearlTheme.spacing.lg))
        Text(
            text = "Правка доступна администратору. ОС меняется через заявку.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        state.banner?.let { banner ->
            Spacer(Modifier.height(PearlTheme.spacing.lg))
            PearlErrorBanner(banner = banner)
        }

        Spacer(Modifier.height(PearlTheme.spacing.lg))
        PearlTextField(
            value = form.hostname,
            onValueChange = onHostnameChange,
            label = "Hostname",
            error = form.hostnameError,
            enabled = !state.saving,
            imeAction = ImeAction.Next,
            textStyle = PearlTheme.mono.monoBody,
        )

        Spacer(Modifier.height(PearlTheme.spacing.xxl))
        SectionTitle("Ресурсы")
        Spacer(Modifier.height(PearlTheme.spacing.sm))
        PearlConfigStepperRow(
            cpu = form.cpuCores,
            ram = form.ramGb,
            disk = form.diskGb,
            onCpuChange = onCpuChange,
            onRamChange = onRamChange,
            onDiskChange = onDiskChange,
            cpuRange = 1..128,
            ramRange = 1..1024,
            diskRange = 1..10_000,
            cpuError = form.cpuCoresError,
            ramError = form.ramGbError,
            diskError = form.diskGbError,
            enabled = !state.saving,
        )

        Spacer(Modifier.height(PearlTheme.spacing.xxl))
        AddressListField(
            title = "IPv4",
            value = form.ipv4Text,
            onValueChange = onIpv4Change,
            helper = "По одному адресу в строке",
            enabled = !state.saving,
        )
        Spacer(Modifier.height(PearlTheme.spacing.lg))
        AddressListField(
            title = "IPv6",
            value = form.ipv6Text,
            onValueChange = onIpv6Change,
            helper = "По одному адресу в строке",
            enabled = !state.saving,
        )
        Spacer(Modifier.height(PearlTheme.spacing.xxxl))
    }
}

@Composable
private fun DetailSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Spacer(Modifier.height(PearlTheme.spacing.xxl))
    SectionTitle(title)
    Spacer(Modifier.height(PearlTheme.spacing.sm))
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = PearlShape.card,
        color = PearlTheme.colors.card,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = PearlTheme.spacing.md, vertical = PearlTheme.spacing.sm),
        ) {
            content()
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text.uppercase(),
        style = PearlTheme.mono.overline,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun AddressList(addresses: List<String>, onCopied: () -> Unit) {
    if (addresses.isEmpty()) {
        Text(
            text = "Не указаны",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = PearlTheme.spacing.sm),
        )
        return
    }
    addresses.forEach { address ->
        PearlCopyableValueRow(
            value = address,
            onCopied = onCopied,
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 32.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = value,
            style = PearlTheme.mono.monoLabel,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Многострочное поле адресов: Enter добавляет новый адрес, пустые строки отбрасываются при сохранении. */
@Composable
private fun AddressListField(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    helper: String,
    enabled: Boolean,
) {
    SectionTitle(title)
    Spacer(Modifier.height(PearlTheme.spacing.sm))
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 112.dp),
        enabled = enabled,
        placeholder = { Text(if (title == "IPv4") "10.20.4.13" else "fe80::1") },
        minLines = 3,
        maxLines = 6,
        textStyle = PearlTheme.mono.monoBody,
        shape = PearlShape.field,
        keyboardOptions = KeyboardOptions(
            autoCorrectEnabled = false,
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Default,
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = PearlTheme.colors.card,
            unfocusedContainerColor = PearlTheme.colors.card,
            disabledContainerColor = PearlTheme.colors.card,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
        ),
    )
    Text(
        text = helper,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = PearlTheme.spacing.lg, top = PearlTheme.spacing.sm),
    )
}

private val RU_MONTHS = listOf(
    "янв", "фев", "мар", "апр", "мая", "июн",
    "июл", "авг", "сен", "окт", "ноя", "дек",
)

/** ISO-дата бэкенда → «5 дек, 14:20» в локальной зоне; неизвестный формат показываем как есть. */
private fun formatDateTime(raw: String): String {
    val zoned = runCatching { OffsetDateTime.parse(raw).atZoneSameInstant(ZoneId.systemDefault()) }
        .recoverCatching { Instant.parse(raw).atZone(ZoneId.systemDefault()) }
        .getOrNull() ?: return raw
    val hour = zoned.hour.toString().padStart(2, '0')
    val minute = zoned.minute.toString().padStart(2, '0')
    return "${zoned.dayOfMonth} ${RU_MONTHS[zoned.monthValue - 1]}, $hour:$minute"
}
