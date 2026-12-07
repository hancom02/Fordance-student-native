package com.fordance.student.features.saved_sessions.data.repository

import androidx.paging.Pager
import androidx.paging.PagingData
import com.fordance.student.core.common.IoDispatcher
import com.fordance.student.core.data.mapper.toDomain
import com.fordance.student.core.domain.model.Session
import com.fordance.student.core.network.ForDanceApiService
import com.fordance.student.core.paging.PagePagingSource
import com.fordance.student.core.paging.PageResult
import com.fordance.student.features.saved_sessions.domain.repository.SavedSessionsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SavedSessionsRepositoryImpl @Inject constructor(
    private val apiService: ForDanceApiService,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : SavedSessionsRepository {

    override fun getJoinedSessionsPagingFlow(): Flow<PagingData<Session>> {
        return Pager(
            config = PagePagingSource.defaultPagingConfig(),
            pagingSourceFactory = {
                PagePagingSource { page, limit ->
                    withContext(ioDispatcher) {
                        val response = apiService.getJoinedSessions(page = page, limit = limit)
                        if (!response.success) {
                            throw IllegalStateException(response.message ?: "Không thể tải buổi học đã tham gia.")
                        }
                        PageResult(
                            items = response.data.map { it.toDomain() },
                            hasMore = response.pagination?.hasMore ?: false
                        )
                    }
                }
            }
        ).flow
    }

    override fun getFavouriteSessionsPagingFlow(): Flow<PagingData<Session>> {
        return Pager(
            config = PagePagingSource.defaultPagingConfig(),
            pagingSourceFactory = {
                PagePagingSource { page, limit ->
                    withContext(ioDispatcher) {
                        val response = apiService.getFavouriteSessions(page = page, limit = limit)
                        if (!response.success) {
                            throw IllegalStateException(response.message ?: "Không thể tải buổi học yêu thích.")
                        }
                        PageResult(
                            items = response.data.map { it.toDomain() },
                            hasMore = response.pagination?.hasMore ?: false
                        )
                    }
                }
            }
        ).flow
    }
}
