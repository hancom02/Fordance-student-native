package com.fordance.student.features.catalog.presentation

import androidx.paging.PagingData
import com.fordance.student.core.common.ResultWrapper
import com.fordance.student.core.domain.model.CatalogFilter
import com.fordance.student.core.domain.model.DanceClass
import com.fordance.student.core.domain.model.DanceLevel
import com.fordance.student.core.domain.model.Instructor
import com.fordance.student.core.domain.model.Session
import com.fordance.student.features.catalog.domain.repository.CatalogRepository
import com.fordance.student.features.catalog.domain.usecase.CatalogTab
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeCatalogRepository : CatalogRepository {
        val sessionsList = listOf(
            Session(
                id = 1L,
                sessionName = "HipHop 101",
                level = DanceLevel.BEGINNER,
                genre = "hiphop",
                videoUrl = "",
                thumbnailUrl = "",
                duration = "",
                classId = 1L,
                price = 0.0,
                instructorId = "1",
                status = "approved"
            )
        )
        val classesList = listOf(
            DanceClass(
                id = 1L,
                className = "Ballet Masterclass",
                whatLearn = "",
                whatPrepare = "",
                level = DanceLevel.ADVANCED,
                genre = "ballet",
                imageCoverUrl = "",
                instructorId = "2",
                instructorUsername = "maria",
                introduce = "",
                sessionCount = 5
            )
        )
        val instructorsList = listOf(
            Instructor(
                id = "1",
                name = "Dan",
                username = "dan_dance",
                avatarUrl = "",
                role = "instructor",
                active = true
            )
        )

        override fun getSessionsPagingFlow(query: String?, filter: CatalogFilter?): Flow<PagingData<Session>> =
            flowOf(PagingData.from(sessionsList))

        override fun getClassesPagingFlow(query: String?, filter: CatalogFilter?): Flow<PagingData<DanceClass>> =
            flowOf(PagingData.from(classesList))

        override fun getInstructorsPagingFlow(query: String?): Flow<PagingData<Instructor>> =
            flowOf(PagingData.from(instructorsList))

        override suspend fun searchSessions(query: String?, filter: CatalogFilter?): ResultWrapper<List<Session>> =
            ResultWrapper.Success(sessionsList)

        override suspend fun searchClasses(query: String?, filter: CatalogFilter?): ResultWrapper<List<DanceClass>> =
            ResultWrapper.Success(classesList)

        override suspend fun searchInstructors(query: String?): ResultWrapper<List<Instructor>> =
            ResultWrapper.Success(instructorsList)

        override suspend fun getInstructors(): ResultWrapper<List<Instructor>> =
            ResultWrapper.Success(instructorsList)
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testTabSelectionSwitchesTabAndResetsFilter() = runTest {
        val repo = FakeCatalogRepository()
        val viewModel = CatalogViewModel(repo)

        advanceUntilIdle()
        assertEquals(CatalogTab.SESSIONS, viewModel.uiState.value.selectedTab)
        assertEquals(1, viewModel.uiState.value.availableInstructors.size)

        viewModel.onEvent(CatalogUiEvent.FilterApplied(CatalogFilter(levels = setOf(DanceLevel.BEGINNER))))
        viewModel.onEvent(CatalogUiEvent.TabSelected(CatalogTab.CLASSES))
        advanceUntilIdle()

        assertEquals(CatalogTab.CLASSES, viewModel.uiState.value.selectedTab)
        assertTrue(viewModel.uiState.value.filter.isEmpty)
        assertEquals("", viewModel.uiState.value.searchQuery)
    }

    @Test
    fun testFilterToggleAndReset() = runTest {
        val repo = FakeCatalogRepository()
        val viewModel = CatalogViewModel(repo)

        advanceUntilIdle()
        val filter = CatalogFilter(levels = setOf(DanceLevel.BEGINNER, DanceLevel.INTERMEDIATE))
        viewModel.onEvent(CatalogUiEvent.FilterApplied(filter))
        advanceUntilIdle()

        assertEquals(setOf(DanceLevel.BEGINNER, DanceLevel.INTERMEDIATE), viewModel.uiState.value.filter.levels)

        viewModel.onEvent(CatalogUiEvent.ResetFilter)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.filter.isEmpty)
    }
}
