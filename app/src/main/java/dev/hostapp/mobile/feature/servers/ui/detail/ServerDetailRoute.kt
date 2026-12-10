package dev.hostapp.mobile.feature.servers.ui.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.hostapp.mobile.feature.servers.domain.Server

/**
 * Hilt-обёртка детального экрана сервера. id берётся из nav-аргумента [SERVER_DETAIL_ID_ARG],
 * поэтому навигация должна объявить аргумент с этим именем.
 *
 * [onUpdated] вызывается после успешного сохранения (список может обновить карточку),
 * [onDeleted] — после удаления; по умолчанию это возврат назад.
 */
@Composable
fun ServerDetailRoute(
    onBack: () -> Unit,
    onUpdated: (Server) -> Unit = {},
    onDeleted: () -> Unit = onBack,
    modifier: Modifier = Modifier,
    viewModel: ServerDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is ServerDetailEvent.Updated -> onUpdated(event.server)
                ServerDetailEvent.Deleted -> onDeleted()
            }
        }
    }

    ServerDetailScreen(
        state = state,
        onBack = onBack,
        onRetry = viewModel::retry,
        onEdit = viewModel::onEdit,
        onCancelEdit = viewModel::onCancelEdit,
        onHostnameChange = viewModel::onHostnameChange,
        onIpv4Change = viewModel::onIpv4Change,
        onIpv6Change = viewModel::onIpv6Change,
        onCpuChange = viewModel::onCpuChange,
        onRamChange = viewModel::onRamChange,
        onDiskChange = viewModel::onDiskChange,
        onSave = viewModel::save,
        onDeleteClick = viewModel::requestDelete,
        onDeleteDismiss = viewModel::dismissDelete,
        onDeleteConfirm = viewModel::confirmDelete,
        onMessageShown = viewModel::onMessageShown,
        modifier = modifier,
    )
}
