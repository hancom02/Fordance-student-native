package com.fordance.student.features.saved_sessions.presentation

import androidx.paging.PagingData
import com.fordance.student.core.common.ContentSyncBus
import com.fordance.student.core.common.ContentSyncEvent
import com.fordance.student.core.domain.model.Session
import com.fordance.student.features.saved_sessions.domain.repository.SavedSessionsRepository
import com.fordance.student.features.saved_sessions.domain.usecase.GetFavouriteSessionsPagingUseCase
import com.fordance.student.features.saved_sessions.domain.usecase.GetJoinedSessionsPagingUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SavedSessionsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeSavedSessionsRepository : SavedSessionsRepository {
        var joinedFlowCreations = 0
        var favouriteFlowCreations = 0

        override fun getJoinedSessionsPagingFlow(): Flow<PagingData<Session>> {
            joinedFlowCreations++
            return flowOf(PagingData.empty())
        }

        override fun getFavouriteSessionsPagingFlow(): Flow<PagingData<Session>> {
            favouriteFlowCreations++
            return flowOf(PagingData.empty())
        }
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
    fun joinedSessionsViewModel_recreatesPagingFlowOnSessionJoinChanged() = runTest {
        val bus = ContentSyncBus()
        val repo = FakeSavedSessionsRepository()
        val vm = JoinedSessionsViewModel(
            GetJoinedSessionsPagingUseCase(repo),
            bus
        )
        val collectJob = launch { vm.sessionsPagingFlow.collect { } }
        advanceUntilIdle()
        assertEquals(1, repo.joinedFlowCreations)

        // Unrelated event must not trigger reload
        bus.emit(ContentSyncEvent.SessionFavoriteChanged(sessionId = "10", isFavorited = false))
        advanceUntilIdle()
        assertEquals(1, repo.joinedFlowCreations)

        // Matching event recreates paging flow even if UI temporarily disconnects
        collectJob.cancel()
        advanceUntilIdle()
        bus.emit(ContentSyncEvent.SessionJoinChanged(sessionId = "10", isJoined = false))
        advanceUntilIdle()
        assertEquals(2, repo.joinedFlowCreations)
    }

    @Test
    fun favouriteSessionsViewModel_recreatesPagingFlowOnSessionFavoriteChanged() = runTest {
        val bus = ContentSyncBus()
        val repo = FakeSavedSessionsRepository()
        val vm = FavouriteSessionsViewModel(
            GetFavouriteSessionsPagingUseCase(repo),
            bus
        )
        val collectJob = launch { vm.sessionsPagingFlow.collect { } }
        advanceUntilIdle()
        assertEquals(1, repo.favouriteFlowCreations)

        // Unrelated event must not trigger reload
        bus.emit(ContentSyncEvent.SessionJoinChanged(sessionId = "10", isJoined = false))
        advanceUntilIdle()
        assertEquals(1, repo.favouriteFlowCreations)

        // Matching event recreates paging flow even while screen is in back stack
        collectJob.cancel()
        advanceUntilIdle()
        bus.emit(ContentSyncEvent.SessionFavoriteChanged(sessionId = "10", isFavorited = false))
        advanceUntilIdle()
        assertEquals(2, repo.favouriteFlowCreations)
    }
}
