package com.fordance.student.features.profile.presentation.edit

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fordance.student.core.common.ResultWrapper
import com.fordance.student.features.profile.domain.usecase.GetMyProfileUseCase
import com.fordance.student.features.profile.domain.usecase.UpdateMyProfileUseCase
import com.fordance.student.features.profile.domain.usecase.UploadAvatarUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val getMyProfileUseCase: GetMyProfileUseCase,
    private val updateMyProfileUseCase: UpdateMyProfileUseCase,
    private val uploadAvatarUseCase: UploadAvatarUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun onEvent(event: EditProfileUiEvent) {
        when (event) {
            is EditProfileUiEvent.NameChanged -> _uiState.update {
                it.copy(name = event.value, nameError = null)
            }
            is EditProfileUiEvent.PhoneChanged -> _uiState.update { it.copy(phone = event.value) }
            is EditProfileUiEvent.PrizeChanged -> _uiState.update { it.copy(prize = event.value) }
            is EditProfileUiEvent.IntroduceChanged -> _uiState.update { it.copy(introduce = event.value) }
            is EditProfileUiEvent.AvatarPicked -> uploadAvatar(event.uri)
            EditProfileUiEvent.SaveClicked -> saveProfile()
            EditProfileUiEvent.RetryLoad -> loadProfile()
            EditProfileUiEvent.FeedbackDismissed -> _uiState.update { it.copy(feedbackMessage = null) }
        }
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadError = null) }
            when (val result = getMyProfileUseCase()) {
                is ResultWrapper.Success -> {
                    val user = result.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            email = user.email,
                            name = user.name.ifBlank { user.username },
                            phone = user.phone,
                            prize = user.prize,
                            introduce = user.introduce,
                            avatarUrl = user.avatarUrl.orEmpty(),
                            loadError = null
                        )
                    }
                }
                is ResultWrapper.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loadError = result.message
                        )
                    }
                }
                is ResultWrapper.Loading -> Unit
            }
        }
    }

    private fun uploadAvatar(uri: Uri) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isUploadingAvatar = true,
                    pendingAvatarPreviewUri = uri,
                    feedbackMessage = null
                )
            }
            when (val result = uploadAvatarUseCase(uri)) {
                is ResultWrapper.Success -> {
                    _uiState.update {
                        it.copy(
                            isUploadingAvatar = false,
                            avatarUrl = result.data,
                            pendingAvatarPreviewUri = null,
                            feedbackMessage = "Đã cập nhật ảnh đại diện!"
                        )
                    }
                }
                is ResultWrapper.Error -> {
                    _uiState.update {
                        it.copy(
                            isUploadingAvatar = false,
                            pendingAvatarPreviewUri = null,
                            feedbackMessage = result.message
                        )
                    }
                }
                is ResultWrapper.Loading -> Unit
            }
        }
    }

    private fun saveProfile() {
        val current = _uiState.value
        if (current.name.isBlank()) {
            _uiState.update { it.copy(nameError = "Tên hiển thị không được để trống.") }
            return
        }
        if (current.isUploadingAvatar || current.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, nameError = null, feedbackMessage = null) }
            val result = updateMyProfileUseCase(
                name = current.name,
                phone = current.phone,
                prize = current.prize,
                introduce = current.introduce,
                avatarUrl = current.avatarUrl.ifBlank { null }
            )
            when (result) {
                is ResultWrapper.Success -> {
                    val updated = result.data
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            name = updated.name.ifBlank { current.name.trim() },
                            phone = updated.phone,
                            prize = updated.prize,
                            introduce = updated.introduce,
                            avatarUrl = updated.avatarUrl.orEmpty(),
                            feedbackMessage = "Đã lưu thay đổi hồ sơ!"
                        )
                    }
                }
                is ResultWrapper.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            feedbackMessage = result.message
                        )
                    }
                }
                is ResultWrapper.Loading -> Unit
            }
        }
    }
}
