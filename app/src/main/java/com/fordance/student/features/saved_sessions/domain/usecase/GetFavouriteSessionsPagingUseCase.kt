package com.fordance.student.features.saved_sessions.domain.usecase

import androidx.paging.PagingData
import com.fordance.student.core.domain.model.Session
import com.fordance.student.features.saved_sessions.domain.repository.SavedSessionsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFavouriteSessionsPagingUseCase @Inject constructor(
    private val repository: SavedSessionsRepository
) {
    operator fun invoke(): Flow<PagingData<Session>> = repository.getFavouriteSessionsPagingFlow()
}
