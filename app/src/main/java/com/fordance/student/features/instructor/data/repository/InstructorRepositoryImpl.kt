package com.fordance.student.features.instructor.data.repository

import androidx.paging.Pager
import androidx.paging.PagingData
import com.fordance.student.core.common.IoDispatcher
import com.fordance.student.core.common.ResultWrapper
import com.fordance.student.core.data.mapper.toDomain
import com.fordance.student.core.domain.model.DanceClass
import com.fordance.student.core.domain.model.InstructorDetail
import com.fordance.student.core.domain.model.Session
import com.fordance.student.core.network.ForDanceApiService
import com.fordance.student.core.paging.PagePagingSource
import com.fordance.student.core.paging.PageResult
import com.fordance.student.features.instructor.domain.repository.InstructorRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InstructorRepositoryImpl @Inject constructor(
    private val apiService: ForDanceApiService,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : InstructorRepository {

    override suspend fun getInstructorDetail(instructorId: String): ResultWrapper<InstructorDetail> =
        withContext(ioDispatcher) {
            try {
                val response = apiService.getInstructorDetail(instructorId)
                if (response.success && response.data != null) {
                    ResultWrapper.Success(response.data.toDomain())
                } else {
                    ResultWrapper.Error(response.message ?: "Không tìm thấy thông tin giảng viên.")
                }
            } catch (e: Exception) {
                ResultWrapper.Error(e.localizedMessage ?: "Không thể tải thông tin giảng viên.", e)
            }
        }

    override fun getInstructorSessionsPagingFlow(instructorId: String): Flow<PagingData<Session>> {
        return Pager(
            config = PagePagingSource.defaultPagingConfig(),
            pagingSourceFactory = {
                PagePagingSource { page, limit ->
                    withContext(ioDispatcher) {
                        val response = apiService.getInstructorSessions(
                            instructorId = instructorId,
                            page = page,
                            limit = limit
                        )
                        if (!response.success) {
                            throw IllegalStateException(response.message ?: "Không thể tải danh sách buổi học.")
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

    override fun getInstructorClassesPagingFlow(instructorId: String): Flow<PagingData<DanceClass>> {
        return Pager(
            config = PagePagingSource.defaultPagingConfig(),
            pagingSourceFactory = {
                PagePagingSource { page, limit ->
                    withContext(ioDispatcher) {
                        val response = apiService.getInstructorClasses(
                            instructorId = instructorId,
                            page = page,
                            limit = limit
                        )
                        if (!response.success) {
                            throw IllegalStateException(response.message ?: "Không thể tải danh sách khóa học.")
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
