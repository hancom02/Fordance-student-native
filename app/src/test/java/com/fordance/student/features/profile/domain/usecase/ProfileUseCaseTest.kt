package com.fordance.student.features.profile.domain.usecase

import android.net.Uri
import com.fordance.student.core.common.ContentSyncBus
import com.fordance.student.core.common.ContentSyncEvent
import com.fordance.student.core.common.ResultWrapper
import com.fordance.student.features.auth.domain.model.StudentUser
import com.fordance.student.features.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileUseCaseTest {

    private class FakeProfileRepository(
        var updateResult: ResultWrapper<StudentUser> = ResultWrapper.Success(
            StudentUser(id = "u1", email = "s@test.com", username = "s", name = "New Name")
        )
    ) : ProfileRepository {
        var updateCalled = false

        override suspend fun getMyProfile(): ResultWrapper<StudentUser> = updateResult

        override suspend fun updateMyProfile(
            name: String,
            phone: String?,
            prize: String?,
            introduce: String?,
            avatarUrl: String?
        ): ResultWrapper<StudentUser> {
            updateCalled = true
            return updateResult
        }

        override suspend fun uploadAvatar(imageUri: Uri): ResultWrapper<String> =
            ResultWrapper.Success("https://example.com/avatar.jpg")
    }

    @Test
    fun updateProfile_blankName_returnsErrorWithoutCallingRepo() = runTest {
        val repo = FakeProfileRepository()
        val syncBus = ContentSyncBus()
        val useCase = UpdateMyProfileUseCase(repo, syncBus)

        val result = useCase(name = "   ", phone = null, prize = null, introduce = null)

        assertTrue(result is ResultWrapper.Error)
        assertEquals(false, repo.updateCalled)
    }

    @Test
    fun updateProfile_validName_emitsProfileUpdatedEvent() = runTest {
        val repo = FakeProfileRepository()
        val syncBus = ContentSyncBus()
        val useCase = UpdateMyProfileUseCase(repo, syncBus)

        var receivedEvent: ContentSyncEvent? = null
        val job = launch {
            receivedEvent = syncBus.events.first()
        }
        advanceUntilIdle()

        val result = useCase(name = "Han Nguyen", phone = "0901234567", prize = "1st", introduce = "Dancer")
        advanceUntilIdle()

        assertTrue(result is ResultWrapper.Success)
        assertEquals(ContentSyncEvent.ProfileUpdated, receivedEvent)
        job.cancel()
    }
}
