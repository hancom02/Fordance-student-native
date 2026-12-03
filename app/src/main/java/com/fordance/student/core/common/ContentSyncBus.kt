package com.fordance.student.core.common

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

sealed interface ContentSyncEvent {
    data class SessionJoinChanged(val sessionId: String, val isJoined: Boolean) : ContentSyncEvent
    data class SessionFavoriteChanged(val sessionId: String, val isFavorited: Boolean) : ContentSyncEvent
    data object ProfileUpdated : ContentSyncEvent
}

@Singleton
class ContentSyncBus @Inject constructor() {
    private val _events = MutableSharedFlow<ContentSyncEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<ContentSyncEvent> = _events.asSharedFlow()

    fun emit(event: ContentSyncEvent) {
        _events.tryEmit(event)
    }
}
