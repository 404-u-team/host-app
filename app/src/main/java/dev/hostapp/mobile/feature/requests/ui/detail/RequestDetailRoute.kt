package dev.hostapp.mobile.feature.requests.ui.detail

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.hostapp.mobile.feature.requests.domain.Request
import dev.hostapp.mobile.feature.requests.domain.RequestStatus
import kotlinx.coroutines.launch

/**
 * Точка входа экрана детали. Навигатор (I1) передаёт id заявки, колбэки «Назад», «Изменить»
 * и «Удалено навсегда». Снэкбары и переходы приходят одноразовыми событиями из ViewModel.
 *
 * [refreshKey] увеличивается навигатором после сохранения формы редактирования: карточка
 * возвращается из back stack и должна показать свежие данные. [onChanged] сообщает списку,
 * что архивация, восстановление или смена статуса изменили заявку (удаление приходит через
 * [onDeleted]). [canManageStatus] включает админскую смену статуса; его передаёт навигатор.
 */
@Composable
fun RequestDetailRoute(
    requestId: String,
    onBack: () -> Unit,
    onEdit: (Request) -> Unit,
    onDeleted: (String) -> Unit,
    modifier: Modifier = Modifier,
    /** ADMIN (`Role.ADMIN` в `UserProfile`): показывает смену статуса на детальном экране. */
    canManageStatus: Boolean = false,
    refreshKey: Long = 0L,
    onChanged: () -> Unit = {},
    viewModel: RequestDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(canManageStatus) { viewModel.setCanManageStatus(canManageStatus) }
    LaunchedEffect(requestId) { viewModel.load(requestId) }
    LaunchedEffect(refreshKey) { if (refreshKey > 0) viewModel.reload() }

    // Архив/восстановление меняют флаг `archived` в уже загруженной карточке: список
    // должен узнать об этом, но первичная загрузка и обычные сохранения его не трогают.
    var archivedBefore by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(state.request?.archived) {
        val archived = state.request?.archived
        val previous = archivedBefore
        if (archived != null) {
            if (previous != null && previous != archived) onChanged()
            archivedBefore = archived
        }
    }

    // Смена статуса тоже меняет пункт списка, хотя archived не трогает.
    var statusBefore by remember { mutableStateOf<RequestStatus?>(null) }
    LaunchedEffect(state.request?.status) {
        val status = state.request?.status
        val previous = statusBefore
        if (status != null) {
            if (previous != null && previous != status) onChanged()
            statusBefore = status
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is RequestDetailEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                is RequestDetailEvent.EditRequest -> onEdit(event.request)
                is RequestDetailEvent.Deleted -> onDeleted(event.externalId)
            }
        }
    }

    RequestDetailScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onRetry = viewModel::reload,
        onEdit = viewModel::onEditRequested,
        onArchive = viewModel::onArchiveRequested,
        onRestore = viewModel::restore,
        onPermanentDelete = viewModel::onPermanentDeleteRequested,
        onConfirmAction = viewModel::confirmAction,
        onDismissConfirmation = viewModel::dismissConfirmation,
        onCopied = {
            scope.launch { snackbarHostState.showSnackbar("Скопировано") }
        },
        onChangeStatus = viewModel::onStatusChangeRequested,
        onStatusSelected = viewModel::onStatusSelected,
        onConfirmStatus = viewModel::confirmStatusChange,
        onDismissStatus = viewModel::dismissStatusPicker,
        modifier = modifier,
    )
}
