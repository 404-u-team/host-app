package dev.hostapp.mobile.feature.requests.ui.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.hostapp.mobile.feature.requests.ui.RequestsFilterEvent
import dev.hostapp.mobile.feature.requests.ui.RequestsListContent

/**
 * Точка входа экрана заявок: подключает [RequestsListViewModel] к переиспользуемому
 * [RequestsListContent]. Навигация наружу — только колбэками, экран их не знает.
 *
 * @param onItemClick открыть заявку по `id` (навигация подключается в I1, по умолчанию no-op).
 * @param onCreateRequest создание заявки; `null` — действие скрыто (например, для `VIEWER`).
 */
@Composable
fun RequestsListRoute(
    modifier: Modifier = Modifier,
    showHeader: Boolean = true,
    onItemClick: (String) -> Unit = {},
    onCreateRequest: (() -> Unit)? = null,
    onFilterEvent: (RequestsFilterEvent) -> Unit = {},
    viewModel: RequestsListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    RequestsListContent(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onRefresh = viewModel::onRefresh,
        onRetry = viewModel::onRetry,
        onLoadMore = viewModel::onLoadMore,
        modifier = modifier,
        onItemClick = { request -> onItemClick(request.id) },
        showHeader = showHeader,
        onCreateRequest = onCreateRequest,
        onFilterEvent = onFilterEvent,
        onSegmentChange = viewModel::onSegmentChange,
    )
}
