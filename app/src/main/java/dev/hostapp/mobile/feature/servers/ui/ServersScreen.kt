package dev.hostapp.mobile.feature.servers.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.hostapp.mobile.core.ui.components.list.PearlEmptyState
import dev.hostapp.mobile.core.ui.components.list.PearlErrorState
import dev.hostapp.mobile.core.ui.components.list.PearlFilterChip
import dev.hostapp.mobile.core.ui.components.list.PearlListSkeleton
import dev.hostapp.mobile.core.ui.components.list.PearlSearchField
import dev.hostapp.mobile.core.ui.components.list.ServerCard
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import dev.hostapp.mobile.feature.servers.domain.Server

enum class ServersListMode { NORMAL, EMPTY, LOADING, ERROR }

data class ServersListUiState(
    val mode: ServersListMode = ServersListMode.LOADING,
    val query: String = "",
    val items: List<Server> = emptyList(),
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
    modifier: Modifier = Modifier,
    onItemClick: (Server) -> Unit = {},
    showHeader: Boolean = true,
) {
    var selectedOs by rememberSaveable { mutableStateOf<String?>(null) }
    val osOptions = remember(state.items) {
        state.items.mapNotNull { it.os?.substringBefore(' ')?.takeIf { os -> os.isNotBlank() } }.distinct()
    }
    val visibleItems = remember(state.items, selectedOs) {
        if (selectedOs == null) {
            state.items
        } else {
            state.items.filter { it.os?.substringBefore(' ') == selectedOs }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .then(if (showHeader) Modifier.background(MaterialTheme.colorScheme.background).statusBarsPadding() else Modifier)
            .padding(horizontal = PearlTheme.spacing.screenHorizontal),
    ) {
        if (showHeader) {
            Text(
                text = "Серверы",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 24.dp),
            )
            Text(
                text = serverCountLabel(state.items.size),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
            Spacer(Modifier.height(24.dp))
        } else {
            Spacer(Modifier.height(12.dp))
        }

        PearlSearchField(
            value = state.query,
            onValueChange = onQueryChange,
            placeholder = "Имя, ОС или IP-адрес",
        )

        if (state.mode == ServersListMode.NORMAL || state.mode == ServersListMode.EMPTY) {
            if (osOptions.size > 1) {
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PearlFilterChip(
                        label = "Все",
                        selected = selectedOs == null,
                        onClick = { selectedOs = null },
                    )
                    osOptions.forEach { os ->
                        PearlFilterChip(
                            label = os,
                            selected = selectedOs == os,
                            onClick = { selectedOs = if (selectedOs == os) null else os },
                        )
                    }
                }
            }
        }

        Box(Modifier.fillMaxWidth().weight(1f).padding(top = 16.dp)) {
            when {
                state.mode == ServersListMode.LOADING -> PearlListSkeleton(rows = 4)
                state.mode == ServersListMode.ERROR -> PearlErrorState(
                    banner = state.banner ?: ErrorBanner("Не удалось загрузить серверы"),
                    onRetry = onRetry,
                    retryLabel = "Повторить",
                )
                visibleItems.isEmpty() && (state.query.isNotBlank() || selectedOs != null) -> PearlEmptyState(
                    title = "Ничего не нашлось",
                    text = "Попробуйте изменить запрос или сбросить фильтры.",
                    actionLabel = "Сбросить фильтры",
                    onAction = {
                        onQueryChange("")
                        selectedOs = null
                    },
                )
                visibleItems.isEmpty() -> PearlEmptyState(
                    title = "Серверов пока нет",
                    text = "Сервер появится, когда администратор выполнит заявку на создание.",
                )
                else -> ServersList(
                    state = state,
                    items = visibleItems,
                    onRefresh = onRefresh,
                    onLoadMore = onLoadMore,
                    onItemClick = onItemClick,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServersList(
    state: ServersListUiState,
    items: List<Server>,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onItemClick: (Server) -> Unit,
) {
    PullToRefreshBox(
        isRefreshing = state.refreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        val listState = rememberLazyListState()
        val shouldLoadMore by remember {
            derivedStateOf {
                val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                state.canLoadMore && !state.loadingMore && !state.refreshing && last >= items.lastIndex - 2
            }
        }
        LaunchedEffect(shouldLoadMore) { if (shouldLoadMore) onLoadMore() }
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = PearlTheme.spacing.xxl),
            verticalArrangement = Arrangement.spacedBy(PearlTheme.spacing.listGap),
        ) {
            items(items, key = { it.id }) { item ->
                ServerCard(
                    item = item,
                    onClick = { onItemClick(item) },
                    modifier = Modifier.animateItem(),
                )
            }
            if (state.loadingMore) {
                item("loading-more") {
                    Box(
                        Modifier.fillMaxWidth().padding(PearlTheme.spacing.lg),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

private fun serverCountLabel(count: Int): String = when {
    count == 0 -> "Серверов пока нет"
    count % 10 == 1 && count % 100 != 11 -> "$count сервер в реестре"
    count % 10 in 2..4 && count % 100 !in 12..14 -> "$count сервера в реестре"
    else -> "$count серверов в реестре"
}
