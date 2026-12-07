package com.fordance.student.core.paging

import androidx.paging.PagingSource
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class PagePagingSourceTest {

    @Test
    fun load_firstPageWithMore_returnsPrevNullAndNextTwo() = runTest {
        val source = PagePagingSource { page, limit ->
            assertEquals(1, page)
            assertEquals(10, limit)
            PageResult(items = listOf("A", "B"), hasMore = true)
        }

        val result = source.load(
            PagingSource.LoadParams.Refresh(
                key = null,
                loadSize = 10,
                placeholdersEnabled = false
            )
        )

        assertTrue(result is PagingSource.LoadResult.Page)
        val page = result as PagingSource.LoadResult.Page
        assertEquals(listOf("A", "B"), page.data)
        assertNull(page.prevKey)
        assertEquals(2, page.nextKey)
    }

    @Test
    fun load_lastPage_returnsPrevAndNextNull() = runTest {
        val source = PagePagingSource { page, _ ->
            assertEquals(3, page)
            PageResult(items = listOf("Z"), hasMore = false)
        }

        val result = source.load(
            PagingSource.LoadParams.Append(
                key = 3,
                loadSize = 10,
                placeholdersEnabled = false
            )
        )

        assertTrue(result is PagingSource.LoadResult.Page)
        val page = result as PagingSource.LoadResult.Page
        assertEquals(listOf("Z"), page.data)
        assertEquals(2, page.prevKey)
        assertNull(page.nextKey)
    }

    @Test
    fun load_exceptionThrown_returnsLoadResultError() = runTest {
        val expectedException = IOException("Network down")
        val source = PagePagingSource<String> { _, _ ->
            throw expectedException
        }

        val result = source.load(
            PagingSource.LoadParams.Refresh(
                key = null,
                loadSize = 10,
                placeholdersEnabled = false
            )
        )

        assertTrue(result is PagingSource.LoadResult.Error)
        assertEquals(expectedException, (result as PagingSource.LoadResult.Error).throwable)
    }
}
