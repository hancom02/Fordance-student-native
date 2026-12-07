package com.fordance.student.features.saved_sessions.domain.repository

import androidx.paging.PagingData
import com.fordance.student.core.domain.model.Session
import kotlinx.coroutines.flow.Flow

interface SavedSessionsRepository {
    fun getJoinedSessionsPagingFlow(): Flow<PagingData<Session>>
    fun getFavouriteSessionsPagingFlow(): Flow<PagingData<Session>>
}
