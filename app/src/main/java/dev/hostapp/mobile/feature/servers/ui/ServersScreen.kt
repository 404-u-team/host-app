package dev.hostapp.mobile.feature.servers.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.hostapp.mobile.core.ui.components.list.PearlEmptyState
import dev.hostapp.mobile.core.ui.components.list.PearlErrorState
import dev.hostapp.mobile.core.ui.components.list.PearlListSkeleton
import dev.hostapp.mobile.core.ui.components.list.PearlSearchField
import dev.hostapp.mobile.core.ui.components.list.ServerCard
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import dev.hostapp.mobile.feature.servers.domain.ServerItem

enum class ServersListMode { NORMAL, EMPTY, LOADING, ERROR }

data class ServersListUiState(
    val mode: ServersListMode = ServersListMode.LOADING,
    val query: String = "",
    val items: List<ServerItem> = emptyList(),
    val banner: ErrorBanner? = null,
    val refreshing: Boolean = false,
    val canLoadMore: Boolean = false,
    val loadingMore: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServersListContent(
    state: ServersListUiState,
    onQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onItemClick: (ServerItem) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxSize().padding(horizontal = PearlTheme.spacing.screenHorizontal)) {
        Text("Серверы", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = PearlTheme.spacing.xl, bottom = PearlTheme.spacing.md))
        PearlSearchField(value = state.query, onValueChange = onQueryChange, placeholder = "Поиск по серверам")
        Box(Modifier.fillMaxSize().padding(top = PearlTheme.spacing.md)) {
            when (state.mode) {
                ServersListMode.LOADING -> PearlListSkeleton(rows = 5)
                ServersListMode.ERROR -> PearlErrorState(
                    banner = state.banner ?: ErrorBanner("Не удалось загрузить серверы"),
                    onRetry = onRetry,
                    retryLabel = "Повторить",
                )
                ServersListMode.EMPTY -> PearlEmptyState(
                    title = "Серверов пока нет",
                    text = "Доступные серверы появятся здесь.",
                )
                ServersListMode.NORMAL -> {
                    PullToRefreshBox(isRefreshing = state.refreshing, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
                        val listState = rememberLazyListState()
                        val shouldLoadMore by remember {
                            derivedStateOf {
                                val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                                state.canLoadMore && !state.loadingMore && !state.refreshing && last >= state.items.lastIndex - 2
                            }
                        }
                        LaunchedEffect(shouldLoadMore) { if (shouldLoadMore) onLoadMore() }
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = PearlTheme.spacing.xxl),
                            verticalArrangement = Arrangement.spacedBy(PearlTheme.spacing.listGap),
                        ) {
                            items(state.items, key = { it.id }) { item ->
                                ServerCard(item = item, onClick = { onItemClick(item) })
                            }
                            if (state.loadingMore) {
                                item("loading-more") {
                                    Box(Modifier.fillMaxWidth().padding(PearlTheme.spacing.lg), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
