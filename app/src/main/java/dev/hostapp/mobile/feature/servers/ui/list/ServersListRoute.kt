package dev.hostapp.mobile.feature.servers.ui.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.hostapp.mobile.feature.servers.domain.Server
import dev.hostapp.mobile.feature.servers.ui.ServersListContent

@Composable
fun ServersListRoute(
    onItemClick: (Server) -> Unit = {},
    modifier: Modifier = Modifier,
    showHeader: Boolean = true,
    viewModel: ServersListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ServersListContent(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::retry,
        // Legacy `/servers` не поддерживает пагинацию: canLoadMore всегда false.
        onLoadMore = {},
        modifier = modifier,
        onItemClick = onItemClick,
        showHeader = showHeader,
    )
}
