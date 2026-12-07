package com.fordance.student.features.instructor.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.paging.PagingData
import com.fordance.student.core.common.ResultWrapper
import com.fordance.student.core.domain.model.DanceClass
import com.fordance.student.core.domain.model.InstructorDetail
import com.fordance.student.core.domain.model.Session
import com.fordance.student.features.instructor.domain.repository.InstructorRepository
import com.fordance.student.features.instructor.domain.usecase.GetInstructorClassesPagingUseCase
import com.fordance.student.features.instructor.domain.usecase.GetInstructorDetailUseCase
import com.fordance.student.features.instructor.domain.usecase.GetInstructorSessionsPagingUseCase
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
class InstructorProfileViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeInstructorRepository(
        var detailResult: ResultWrapper<InstructorDetail>
    ) : InstructorRepository {
        override suspend fun getInstructorDetail(instructorId: String): ResultWrapper<InstructorDetail> =
            detailResult

        override fun getInstructorSessionsPagingFlow(instructorId: String): Flow<PagingData<Session>> =
            flowOf(PagingData.empty())

        override fun getInstructorClassesPagingFlow(instructorId: String): Flow<PagingData<DanceClass>> =
            flowOf(PagingData.empty())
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
    fun loadInstructorDetail_success_updatesUiStateAndAllowsTabSwitching() = runTest {
        val sample = InstructorDetail(
            id = "inst-1",
            name = "Albey Hery",
            username = "albey",
            avatarUrl = "https://example.com/a.jpg",
            prize = "Champion 2024",
            introduce = "Hip-hop choreographer",
            sessionsCount = 4,
            classesCount = 2
        )
        val repo = FakeInstructorRepository(ResultWrapper.Success(sample))
        val vm = InstructorProfileViewModel(
            getInstructorDetailUseCase = GetInstructorDetailUseCase(repo),
            getInstructorSessionsPagingUseCase = GetInstructorSessionsPagingUseCase(repo),
            getInstructorClassesPagingUseCase = GetInstructorClassesPagingUseCase(repo),
            savedStateHandle = SavedStateHandle(mapOf("instructorId" to "inst-1"))
        )

        advanceUntilIdle()
        val state = vm.uiState.value
        assertTrue(state is InstructorProfileUiState.Success)
        assertEquals("Albey Hery", (state as InstructorProfileUiState.Success).instructor.name)
        assertEquals(InstructorTab.SESSIONS, state.selectedTab)

        vm.onTabSelected(InstructorTab.CLASSES)
        assertEquals(InstructorTab.CLASSES, (vm.uiState.value as InstructorProfileUiState.Success).selectedTab)
    }

    @Test
    fun loadInstructorDetail_error_updatesUiStateToError() = runTest {
        val repo = FakeInstructorRepository(ResultWrapper.Error("Not found"))
        val vm = InstructorProfileViewModel(
            getInstructorDetailUseCase = GetInstructorDetailUseCase(repo),
            getInstructorSessionsPagingUseCase = GetInstructorSessionsPagingUseCase(repo),
            getInstructorClassesPagingUseCase = GetInstructorClassesPagingUseCase(repo),
            savedStateHandle = SavedStateHandle(mapOf("instructorId" to "bad-id"))
        )

        advanceUntilIdle()
        val state = vm.uiState.value
        assertTrue(state is InstructorProfileUiState.Error)
        assertEquals("Not found", (state as InstructorProfileUiState.Error).message)
    }
}
