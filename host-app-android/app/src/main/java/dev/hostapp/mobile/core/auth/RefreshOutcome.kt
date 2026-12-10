package dev.hostapp.mobile.core.auth

import dev.hostapp.mobile.core.network.AppError

sealed interface RefreshOutcome {
    data class Success(val pair: TokenPair) : RefreshOutcome

    /** В хранилище нет refresh-токена. */
    data object NoToken : RefreshOutcome

    /** Сервер отверг refresh: сессия закончена и очищена. */
    data object Rejected : RefreshOutcome

    /** Сеть или сервер недоступны: токен сохранён, сессию не трогаем. */
    data class Unavailable(val error: AppError) : RefreshOutcome

    /** Пока шёл refresh, началась новая сессия или был выход: результат отброшен. */
    data object Stale : RefreshOutcome
}
