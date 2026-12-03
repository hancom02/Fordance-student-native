package com.fordance.student.features.detail.domain.usecase

import com.fordance.student.core.common.ContentSyncBus
import com.fordance.student.core.common.ContentSyncEvent
import com.fordance.student.core.common.ResultWrapper
import com.fordance.student.features.detail.domain.repository.DetailRepository
import javax.inject.Inject

class ToggleJoinSessionUseCase @Inject constructor(
    private val repository: DetailRepository,
    private val contentSyncBus: ContentSyncBus
) {
    suspend operator fun invoke(sessionId: String, currentlyJoined: Boolean): ResultWrapper<Boolean> {
        val result = repository.toggleJoinSession(sessionId, currentlyJoined)
        if (result is ResultWrapper.Success) {
            contentSyncBus.emit(ContentSyncEvent.SessionJoinChanged(sessionId, result.data))
        }
        return result
    }
}
