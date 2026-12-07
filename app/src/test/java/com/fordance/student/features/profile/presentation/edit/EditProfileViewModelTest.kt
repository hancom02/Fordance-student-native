package com.fordance.student.features.profile.presentation.edit

import android.net.Uri
import com.fordance.student.core.common.ContentSyncBus
import com.fordance.student.core.common.ResultWrapper
import com.fordance.student.features.auth.domain.model.StudentUser
import com.fordance.student.features.profile.domain.repository.ProfileRepository
import com.fordance.student.features.profile.domain.usecase.GetMyProfileUseCase
import com.fordance.student.features.profile.domain.usecase.UpdateMyProfileUseCase
import com.fordance.student.features.profile.domain.usecase.UploadAvatarUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EditProfileViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeProfileRepository(
        var profile: StudentUser = StudentUser(
            id = "u1",
            email = "student@fordance.com",
            username = "student1",
            name = "Ngoc Han",
            phone = "0909123456",
            prize = "HipHop Battle 2025",
            introduce = "Love dancing",
            avatarUrl = "https://example.com/a.jpg"
        ),
        var shouldFailUpdate: Boolean = false
    ) : ProfileRepository {
        override suspend fun getMyProfile(): ResultWrapper<StudentUser> = ResultWrapper.Success(profile)

        override suspend fun updateMyProfile(
            name: String,
            phone: String?,
            prize: String?,
            introduce: String?,
            avatarUrl: String?
        ): ResultWrapper<StudentUser> {
            if (shouldFailUpdate) return ResultWrapper.Error("Server error")
            val updated = profile.copy(
                name = name,
                phone = phone.orEmpty(),
                prize = prize.orEmpty(),
                introduce = introduce.orEmpty(),
                avatarUrl = avatarUrl ?: profile.avatarUrl
            )
            profile = updated
            return ResultWrapper.Success(updated)
        }

        override suspend fun uploadAvatar(imageUri: Uri): ResultWrapper<String> =
            ResultWrapper.Success("https://example.com/new.jpg")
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
    fun init_loadsProfileIntoFormFields() = runTest {
        val repo = FakeProfileRepository()
        val bus = ContentSyncBus()
        val vm = EditProfileViewModel(
            GetMyProfileUseCase(repo),
            UpdateMyProfileUseCase(repo, bus),
            UploadAvatarUseCase(repo, bus)
        )

        advanceUntilIdle()
        val state = vm.uiState.value
        assertEquals(false, state.isLoading)
        assertEquals("Ngoc Han", state.name)
        assertEquals("student@fordance.com", state.email)
        assertEquals("0909123456", state.phone)
    }

    @Test
    fun saveClicked_withBlankName_setsInlineError() = runTest {
        val repo = FakeProfileRepository()
        val bus = ContentSyncBus()
        val vm = EditProfileViewModel(
            GetMyProfileUseCase(repo),
            UpdateMyProfileUseCase(repo, bus),
            UploadAvatarUseCase(repo, bus)
        )

        advanceUntilIdle()
        vm.onEvent(EditProfileUiEvent.NameChanged("   "))
        vm.onEvent(EditProfileUiEvent.SaveClicked)
        advanceUntilIdle()

        assertNotNull(vm.uiState.value.nameError)
        assertEquals(false, vm.uiState.value.isSaving)
    }

    @Test
    fun saveClicked_validInputs_savesAndShowsSuccessFeedback() = runTest {
        val repo = FakeProfileRepository()
        val bus = ContentSyncBus()
        val vm = EditProfileViewModel(
            GetMyProfileUseCase(repo),
            UpdateMyProfileUseCase(repo, bus),
            UploadAvatarUseCase(repo, bus)
        )

        advanceUntilIdle()
        vm.onEvent(EditProfileUiEvent.NameChanged("Updated Student"))
        vm.onEvent(EditProfileUiEvent.PhoneChanged("0988777666"))
        vm.onEvent(EditProfileUiEvent.SaveClicked)
        advanceUntilIdle()

        assertNull(vm.uiState.value.nameError)
        assertEquals("Updated Student", vm.uiState.value.name)
        assertEquals("0988777666", vm.uiState.value.phone)
        assertNotNull(vm.uiState.value.feedbackMessage)
    }

    @Test
    fun saveClicked_onFailure_preservesUnsavedInputs() = runTest {
        val repo = FakeProfileRepository(shouldFailUpdate = true)
        val bus = ContentSyncBus()
        val vm = EditProfileViewModel(
            GetMyProfileUseCase(repo),
            UpdateMyProfileUseCase(repo, bus),
            UploadAvatarUseCase(repo, bus)
        )

        advanceUntilIdle()
        vm.onEvent(EditProfileUiEvent.NameChanged("Draft Name"))
        vm.onEvent(EditProfileUiEvent.SaveClicked)
        advanceUntilIdle()

        assertEquals("Draft Name", vm.uiState.value.name)
        assertEquals("Server error", vm.uiState.value.feedbackMessage)
    }
}
