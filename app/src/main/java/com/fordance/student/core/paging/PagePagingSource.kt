package com.fordance.student.core.paging

import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState

data class PageResult<T>(
    val items: List<T>,
    val hasMore: Boolean
)

class PagePagingSource<T : Any>(
    private val fetchPage: suspend (page: Int, limit: Int) -> PageResult<T>
) : PagingSource<Int, T>() {

    override fun getRefreshKey(state: PagingState<Int, T>): Int? {
        return state.anchorPosition?.let { anchor ->
            val anchorPage = state.closestPageToPosition(anchor)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> {
        val page = params.key ?: STARTING_PAGE_INDEX
        val limit = params.loadSize

        return try {
            val result = fetchPage(page, limit)
            LoadResult.Page(
                data = result.items,
                prevKey = if (page == STARTING_PAGE_INDEX) null else page - 1,
                nextKey = if (result.hasMore && result.items.isNotEmpty()) page + 1 else null
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    companion object {
        const val STARTING_PAGE_INDEX = 1
        const val DEFAULT_PAGE_SIZE = 10

        fun defaultPagingConfig(pageSize: Int = DEFAULT_PAGE_SIZE): PagingConfig = PagingConfig(
            pageSize = pageSize,
            prefetchDistance = 3,
            enablePlaceholders = false,
            initialLoadSize = pageSize
        )
    }
}
