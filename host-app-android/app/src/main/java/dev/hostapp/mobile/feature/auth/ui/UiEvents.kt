package dev.hostapp.mobile.feature.auth.ui

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/** Одноразовые события ViewModel (навигация, снэкбар). Не теряются при смене конфигурации. */
class EventChannel<T> {
    private val channel = Channel<T>(Channel.BUFFERED)
    val events: Flow<T> = channel.receiveAsFlow()

    fun send(event: T) {
        channel.trySend(event)
    }
}
