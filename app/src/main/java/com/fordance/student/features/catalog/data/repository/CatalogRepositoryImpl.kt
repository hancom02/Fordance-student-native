package com.fordance.student.features.catalog.data.repository

import androidx.paging.Pager
import androidx.paging.PagingData
import com.fordance.student.core.common.IoDispatcher
import com.fordance.student.core.common.ResultWrapper
import com.fordance.student.core.data.mapper.toDomain
import com.fordance.student.core.domain.model.CatalogFilter
import com.fordance.student.core.domain.model.DanceClass
import com.fordance.student.core.domain.model.Instructor
import com.fordance.student.core.domain.model.Session
import com.fordance.student.core.network.ForDanceApiService
import com.fordance.student.core.paging.PagePagingSource
import com.fordance.student.core.paging.PageResult
import com.fordance.student.features.catalog.domain.repository.CatalogRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CatalogRepositoryImpl @Inject constructor(
    private val apiService: ForDanceApiService,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : CatalogRepository {

    override fun getSessionsPagingFlow(
        query: String?,
        filter: CatalogFilter?
    ): Flow<PagingData<Session>> {
        return Pager(
            config = PagePagingSource.defaultPagingConfig(),
            pagingSourceFactory = {
                PagePagingSource { page, limit ->
                    withContext(ioDispatcher) {
                        val response = apiService.getCatalogSessions(
                            page = page,
                            limit = limit,
                            query = query?.takeIf { it.isNotBlank() },
                            level = filter?.toLevelQueryParam(),
                            genre = filter?.toGenreQueryParam(),
                            instructorId = filter?.toInstructorIdsQueryParam()
                        )
                        if (!response.success) {
                            throw IllegalStateException(response.message ?: "Failed to load sessions")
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

    override fun getClassesPagingFlow(
        query: String?,
        filter: CatalogFilter?
    ): Flow<PagingData<DanceClass>> {
        return Pager(
            config = PagePagingSource.defaultPagingConfig(),
            pagingSourceFactory = {
                PagePagingSource { page, limit ->
                    withContext(ioDispatcher) {
                        val response = apiService.getCatalogClasses(
                            page = page,
                            limit = limit,
                            query = query?.takeIf { it.isNotBlank() },
                            level = filter?.toLevelQueryParam(),
                            genre = filter?.toGenreQueryParam(),
                            instructorId = filter?.toInstructorIdsQueryParam()
                        )
                        if (!response.success) {
                            throw IllegalStateException(response.message ?: "Failed to load classes")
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

    override fun getInstructorsPagingFlow(query: String?): Flow<PagingData<Instructor>> {
        return Pager(
            config = PagePagingSource.defaultPagingConfig(),
            pagingSourceFactory = {
                PagePagingSource { page, limit ->
                    withContext(ioDispatcher) {
                        val response = apiService.getCatalogInstructors(
                            page = page,
                            limit = limit,
                            query = query?.takeIf { it.isNotBlank() }
                        )
                        if (!response.success) {
                            throw IllegalStateException(response.message ?: "Failed to load instructors")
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

    override suspend fun searchSessions(
        query: String?,
        filter: CatalogFilter?
    ): ResultWrapper<List<Session>> = withContext(ioDispatcher) {
        try {
            val response = apiService.getCatalogSessions(
                page = 1,
                limit = 50,
                query = query?.takeIf { it.isNotBlank() },
                level = filter?.toLevelQueryParam(),
                genre = filter?.toGenreQueryParam(),
                instructorId = filter?.toInstructorIdsQueryParam()
            )
            if (response.success) {
                ResultWrapper.Success(response.data.map { it.toDomain() })
            } else {
                ResultWrapper.Error(response.message ?: "Failed to search sessions")
            }
        } catch (e: Exception) {
            ResultWrapper.Error(e.message ?: "Failed to search sessions", e)
        }
    }

    override suspend fun searchClasses(
        query: String?,
        filter: CatalogFilter?
    ): ResultWrapper<List<DanceClass>> = withContext(ioDispatcher) {
        try {
            val response = apiService.getCatalogClasses(
                page = 1,
                limit = 50,
                query = query?.takeIf { it.isNotBlank() },
                level = filter?.toLevelQueryParam(),
                genre = filter?.toGenreQueryParam(),
                instructorId = filter?.toInstructorIdsQueryParam()
            )
            if (response.success) {
                ResultWrapper.Success(response.data.map { it.toDomain() })
            } else {
                ResultWrapper.Error(response.message ?: "Failed to search classes")
            }
        } catch (e: Exception) {
            ResultWrapper.Error(e.message ?: "Failed to search classes", e)
        }
    }

    override suspend fun searchInstructors(query: String?): ResultWrapper<List<Instructor>> = withContext(ioDispatcher) {
        try {
            val response = apiService.getCatalogInstructors(
                page = 1,
                limit = 50,
                query = query?.takeIf { it.isNotBlank() }
            )
            if (response.success) {
                ResultWrapper.Success(response.data.map { it.toDomain() })
            } else {
                ResultWrapper.Error(response.message ?: "Failed to search instructors")
            }
        } catch (e: Exception) {
            ResultWrapper.Error(e.message ?: "Failed to search instructors", e)
        }
    }

    override suspend fun getInstructors(): ResultWrapper<List<Instructor>> = withContext(ioDispatcher) {
        try {
            val response = apiService.getCatalogInstructors(page = 1, limit = 50)
            if (response.success) {
                ResultWrapper.Success(response.data.map { it.toDomain() })
            } else {
                ResultWrapper.Error(response.message ?: "Failed to fetch instructors")
            }
        } catch (e: Exception) {
            ResultWrapper.Error(e.message ?: "Failed to fetch instructors", e)
        }
    }
}
