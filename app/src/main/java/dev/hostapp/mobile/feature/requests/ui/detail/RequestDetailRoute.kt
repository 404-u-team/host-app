package dev.hostapp.mobile.feature.requests.ui.detail

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.hostapp.mobile.feature.requests.domain.Request
import kotlinx.coroutines.launch

/**
 * Точка входа экрана детали. Навигатор (I1) передаёт id заявки, колбэки «Назад», «Изменить»
 * и «Удалено навсегда». Снэкбары и переходы приходят одноразовыми событиями из ViewModel.
 */
@Composable
fun RequestDetailRoute(
    requestId: String,
    onBack: () -> Unit,
    onEdit: (Request) -> Unit,
    onDeleted: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RequestDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(requestId) { viewModel.load(requestId) }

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
        modifier = modifier,
    )
}
