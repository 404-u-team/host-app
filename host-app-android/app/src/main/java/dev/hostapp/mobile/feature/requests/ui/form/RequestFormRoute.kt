package dev.hostapp.mobile.feature.requests.ui.form

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import dev.hostapp.mobile.feature.requests.domain.Request

/**
 * Точка входа экрана формы для навигации. Навигатор передаёт `requestId` в режиме
 * редактирования и получает созданную/обновлённую заявку через [onSaved].
 *
 * Вкладки и граф навигации здесь не трогаются: подключение делает интегратор.
 */
@Composable
fun RequestFormRoute(
    onBack: () -> Unit,
    onSaved: (Request) -> Unit,
    modifier: Modifier = Modifier,
    requestId: String? = null,
    viewModel: RequestFormViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(requestId) { viewModel.start(requestId) }
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is RequestFormEvent.Saved -> onSaved(event.request)
            }
        }
    }

    RequestFormContent(
        state = state,
        onBack = onBack,
        onExternalIdChange = viewModel::onExternalIdChange,
        onTitleChange = viewModel::onTitleChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onReferenceSelect = viewModel::onReferenceSelect,
        onCpuChange = viewModel::onCpuChange,
        onRamChange = viewModel::onRamChange,
        onDiskChange = viewModel::onDiskChange,
        onUrgentChange = viewModel::onUrgentChange,
        onTagInputChange = viewModel::onTagInputChange,
        onAddTag = viewModel::onAddTag,
        onRemoveTag = viewModel::onRemoveTag,
        onSubmit = viewModel::submit,
        onRetryLoad = viewModel::retryLoad,
        onReloadAfterConflict = viewModel::reloadAfterConflict,
        onDismissConflict = viewModel::dismissVersionConflict,
        onRetryReferences = viewModel::loadReferences,
        modifier = modifier,
    )
}
