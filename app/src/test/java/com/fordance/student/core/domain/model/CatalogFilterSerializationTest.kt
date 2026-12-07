package com.fordance.student.core.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CatalogFilterSerializationTest {

    @Test
    fun emptyFilter_returnsNullQueryParams() {
        val filter = CatalogFilter()
        assertNull(filter.toLevelQueryParam())
        assertNull(filter.toGenreQueryParam())
        assertNull(filter.toInstructorIdsQueryParam())
    }

    @Test
    fun multiSelectionFilter_serializesCommaSeparatedValues() {
        val filter = CatalogFilter(
            levels = linkedSetOf(DanceLevel.BEGINNER, DanceLevel.ADVANCED),
            genres = linkedSetOf("hiphop", "ballet"),
            selectedInstructorIds = linkedSetOf("id-1", "id-2")
        )

        assertEquals("beginner,advanced", filter.toLevelQueryParam())
        assertEquals("hiphop,ballet", filter.toGenreQueryParam())
        assertEquals("id-1,id-2", filter.toInstructorIdsQueryParam())
    }
}
