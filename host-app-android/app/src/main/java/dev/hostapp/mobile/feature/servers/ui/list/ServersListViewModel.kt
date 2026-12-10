package dev.hostapp.mobile.feature.servers.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.hostapp.mobile.core.network.asAppError
import dev.hostapp.mobile.core.ui.error.toBanner
import dev.hostapp.mobile.feature.servers.domain.Server
import dev.hostapp.mobile.feature.servers.domain.ServersRepository
import dev.hostapp.mobile.feature.servers.ui.ServersListMode
import dev.hostapp.mobile.feature.servers.ui.ServersListUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Список серверов из legacy `/servers`: бэкенд отдаёт весь список сразу,
 * поэтому пагинации нет, а поиск по hostname/ОС/IP фильтруется локально.
 */
@HiltViewModel
class ServersListViewModel @Inject constructor(
    private val repository: ServersRepository,
) : ViewModel() {

    /** Последний успешный ответ бэкенда: фильтр по запросу не ходит в сеть. */
    private var servers: List<Server> = emptyList()
    private var loading = false

    private val _state = MutableStateFlow(ServersListUiState())
    val state: StateFlow<ServersListUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun onQueryChange(query: String) = _state.update { it.withQuery(query) }

    /** Pull-to-refresh: при уже загруженном списке показываем индикатор, а не скелетон. */
    fun refresh() = load(isRefresh = true)

    fun retry() = load()

    private fun load(isRefresh: Boolean = false) {
        if (loading) return
        loading = true
        _state.update { current ->
            if (isRefresh && current.items.isNotEmpty()) {
                current.copy(refreshing = true)
            } else {
                current.copy(mode = ServersListMode.LOADING, banner = null, refreshing = false)
            }
        }
        viewModelScope.launch {
            val result = repository.list()
            loading = false
            result.fold(
                onSuccess = { list ->
                    servers = list
                    _state.update { it.copy(refreshing = false, banner = null).withQuery() }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            mode = ServersListMode.ERROR,
                            banner = error.asAppError().toBanner(),
                            refreshing = false,
                            canLoadMore = false,
                            loadingMore = false,
                        )
                    }
                },
            )
        }
    }

    private fun ServersListUiState.withQuery(query: String = this.query): ServersListUiState {
        val filtered = filterServers(servers, query)
        return copy(
            query = query,
            items = filtered,
            mode = when {
                banner != null -> ServersListMode.ERROR
                filtered.isEmpty() -> ServersListMode.EMPTY
                else -> ServersListMode.NORMAL
            },
            canLoadMore = false,
            loadingMore = false,
        )
    }

    private fun filterServers(source: List<Server>, query: String): List<Server> {
        val q = query.trim()
        if (q.isEmpty()) return source
        return source.filter { server ->
            server.hostname.contains(q, ignoreCase = true) ||
                (server.os?.contains(q, ignoreCase = true) == true) ||
                server.ipv4Addresses.any { ip -> ip.contains(q, ignoreCase = true) }
        }
    }
}
