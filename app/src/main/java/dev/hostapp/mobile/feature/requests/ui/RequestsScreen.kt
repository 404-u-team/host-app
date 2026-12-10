package dev.hostapp.mobile.feature.requests.ui

import androidx.compose.foundation.background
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
import dev.hostapp.mobile.core.ui.components.PearlErrorBanner
import dev.hostapp.mobile.core.ui.components.PearlSegmentedTabs
import dev.hostapp.mobile.core.ui.components.list.PearlEmptyState
import dev.hostapp.mobile.core.ui.components.list.PearlErrorState
import dev.hostapp.mobile.core.ui.components.list.PearlFilterButton
import dev.hostapp.mobile.core.ui.components.list.PearlListSkeleton
import dev.hostapp.mobile.core.ui.components.list.PearlSearchField
import dev.hostapp.mobile.core.ui.components.list.PearlStat
import dev.hostapp.mobile.core.ui.components.list.PearlStatsRow
import dev.hostapp.mobile.core.ui.components.list.PearlStatsSkeleton
import dev.hostapp.mobile.core.ui.components.list.RequestCard
import dev.hostapp.mobile.core.ui.error.ErrorBanner
import dev.hostapp.mobile.core.ui.theme.PearlTheme
import dev.hostapp.mobile.feature.requests.domain.ArchiveFilter
import dev.hostapp.mobile.feature.requests.domain.Request
import dev.hostapp.mobile.feature.requests.domain.RequestStatus
import dev.hostapp.mobile.feature.requests.ui.list.RequestsFilterSheet

enum class RequestsListMode { NORMAL, EMPTY, LOADING, ERROR }

/**
 * Сегмент списка. Определяет `archive` в запросе к серверу:
 * «Активные» → [ArchiveFilter.ACTIVE], «Архив» → [ArchiveFilter.ARCHIVED], «Все» → [ArchiveFilter.ALL].
 */
enum class RequestsSegment(val label: String) {
    ACTIVE("Активные"),
    ARCHIVE("Архив"),
    ALL("Все"),
}

fun RequestsSegment.toArchiveFilter(): ArchiveFilter = when (this) {
    RequestsSegment.ACTIVE -> ArchiveFilter.ACTIVE
    RequestsSegment.ARCHIVE -> ArchiveFilter.ARCHIVED
    RequestsSegment.ALL -> ArchiveFilter.ALL
}

data class RequestsListUiState(
    val mode: RequestsListMode = RequestsListMode.LOADING,
    val query: String = "",
    val segment: RequestsSegment = RequestsSegment.ACTIVE,
    val filters: RequestsFilters = RequestsFilters(),
    val filterSheet: RequestsFilterSheetState = RequestsFilterSheetState(),
    val items: List<Request> = emptyList(),
    val banner: ErrorBanner? = null,
    val refreshing: Boolean = false,
    val canLoadMore: Boolean = false,
    val loadingMore: Boolean = false,
)

private fun Request.isActive(): Boolean = !archived

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestsListContent(
    state: RequestsListUiState,
    onQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
    onItemClick: (Request) -> Unit = {},
    showHeader: Boolean = true,
    onCreateRequest: (() -> Unit)? = null,
    onFilterEvent: (RequestsFilterEvent) -> Unit = {},
    onSegmentChange: ((RequestsSegment) -> Unit)? = null,
) {
    // Сегмент поднимается в состояние экрана, когда хост передаёт onSegmentChange;
    // без колбэка (превью/скриншоты) экран хранит его локально.
    var localSegment by rememberSaveable { mutableStateOf(state.segment) }
    val segment = if (onSegmentChange != null) state.segment else localSegment
    val selectSegment: (RequestsSegment) -> Unit = { target ->
        if (onSegmentChange != null) onSegmentChange(target) else localSegment = target
    }
    val activeCount = remember(state.items) { state.items.count { it.isActive() } }
    val newCount = remember(state.items) { state.items.count { it.status == RequestStatus.CREATED } }
    val urgentCount = remember(state.items) { state.items.count { it.urgent && !it.archived } }
    val archiveCount = remember(state.items) { state.items.count { !it.isActive() } }
    val stats = listOf(
        PearlStat("Активные", activeCount),
        PearlStat("Новые", newCount, PearlTheme.colors.accentNumber),
        PearlStat("Срочные", urgentCount, MaterialTheme.colorScheme.error),
        PearlStat("В архиве", archiveCount, MaterialTheme.colorScheme.onSurfaceVariant),
    )
    val visibleItems = remember(state.items, segment) {
        when (segment) {
            RequestsSegment.ACTIVE -> state.items.filter { it.isActive() }
            RequestsSegment.ARCHIVE -> state.items.filter { it.archived }
            RequestsSegment.ALL -> state.items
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
                text = "Заявки",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 24.dp),
            )
            Text(
                text = waitingLabel(newCount),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
            Spacer(Modifier.height(24.dp))
        } else {
            Spacer(Modifier.height(24.dp))
        }

        if (state.mode != RequestsListMode.ERROR) {
            if (state.mode == RequestsListMode.LOADING) {
                PearlStatsSkeleton()
            } else {
                PearlStatsRow(
                    stats = stats,
                    selectedIndex = when (segment) {
                        RequestsSegment.ACTIVE -> 0
                        RequestsSegment.ARCHIVE -> 3
                        RequestsSegment.ALL -> null
                    },
                    onSelect = { index ->
                        selectSegment(if (index == 3) RequestsSegment.ARCHIVE else RequestsSegment.ACTIVE)
                    },
                )
            }
            Spacer(Modifier.height(14.dp))
        }

        PearlSegmentedTabs(
            labels = RequestsSegment.entries.map { it.label },
            selectedIndex = segment.ordinal,
            onSelect = { selectSegment(RequestsSegment.entries[it]) },
        )
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PearlSearchField(
                value = state.query,
                onValueChange = onQueryChange,
                placeholder = "Название, код, тег",
                modifier = Modifier.weight(1f),
            )
            PearlFilterButton(
                onClick = { onFilterEvent(RequestsFilterEvent.Open) },
                active = state.filters.hasActiveFilters,
                count = state.filters.activeCount,
            )
        }

        // Ошибка обновления/подгрузки при уже показанном списке: не прячем данные, показываем плашку.
        state.banner?.takeIf { state.mode != RequestsListMode.ERROR }?.let { banner ->
            Spacer(Modifier.height(PearlTheme.spacing.md))
            PearlErrorBanner(
                banner = banner,
                actionLabel = "Повторить",
                onAction = onRetry,
            )
        }

        Box(Modifier.fillMaxWidth().weight(1f).padding(top = 16.dp)) {
            when {
                state.mode == RequestsListMode.LOADING -> PearlListSkeleton(rows = 4)
                state.mode == RequestsListMode.ERROR -> PearlErrorState(
                    banner = state.banner ?: ErrorBanner("Не удалось загрузить заявки"),
                    onRetry = onRetry,
                    retryLabel = "Повторить",
                )
                visibleItems.isEmpty() -> EmptyRequests(
                    state = state,
                    segment = segment,
                    onCreateRequest = onCreateRequest,
                    onResetFilters = { onFilterEvent(RequestsFilterEvent.Reset) },
                )
                else -> RequestsList(
                    state = state,
                    items = visibleItems,
                    onRefresh = onRefresh,
                    onLoadMore = onLoadMore,
                    onItemClick = onItemClick,
                )
            }
        }
    }

    if (state.filterSheet.open) {
        RequestsFilterSheet(
            state = state.filterSheet,
            onDismiss = { onFilterEvent(RequestsFilterEvent.Dismiss) },
            onDraftChange = { onFilterEvent(RequestsFilterEvent.Update(it)) },
            onApply = { onFilterEvent(RequestsFilterEvent.Apply) },
            onReset = { onFilterEvent(RequestsFilterEvent.Reset) },
            onRetryReferences = { onFilterEvent(RequestsFilterEvent.RetryReferences) },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RequestsList(
    state: RequestsListUiState,
    items: List<Request>,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onItemClick: (Request) -> Unit,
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
                RequestCard(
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

@Composable
private fun EmptyRequests(
    state: RequestsListUiState,
    segment: RequestsSegment,
    onCreateRequest: (() -> Unit)?,
    onResetFilters: () -> Unit,
) {
    when {
        state.query.isNotBlank() || state.filters.hasActiveFilters -> PearlEmptyState(
            title = "Ничего не нашлось",
            text = "Попробуйте изменить запрос или сбросить фильтры.",
            actionLabel = "Сбросить фильтры",
            onAction = onResetFilters,
        )
        segment == RequestsSegment.ARCHIVE -> PearlEmptyState(
            title = "В архиве пусто",
            text = "Заявки, которые завершены или отклонены, появятся здесь.",
        )
        onCreateRequest != null -> PearlEmptyState(
            title = "Здесь появятся заявки",
            text = "Создайте заявку на сервер: укажите ОС, CPU, память и диск. Администратор получит её сразу.",
            actionLabel = "Новая заявка",
            onAction = onCreateRequest,
        )
        else -> PearlEmptyState(
            title = "Заявок пока нет",
            text = "Когда коллеги создадут заявки, они появятся здесь.",
        )
    }
}

private fun waitingLabel(count: Int): String = when {
    count == 0 -> "Активных заявок пока нет"
    count % 10 == 1 && count % 100 != 11 -> "$count новая ждёт решения"
    count % 10 in 2..4 && count % 100 !in 12..14 -> "$count новые ждут решения"
    else -> "$count новых ждут решения"
}
