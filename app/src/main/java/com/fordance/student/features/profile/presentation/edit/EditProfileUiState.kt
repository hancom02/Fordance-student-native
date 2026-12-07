package com.fordance.student.features.profile.presentation.edit

import android.net.Uri

data class EditProfileUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isUploadingAvatar: Boolean = false,
    val email: String = "",
    val name: String = "",
    val phone: String = "",
    val prize: String = "",
    val introduce: String = "",
    val avatarUrl: String = "",
    val pendingAvatarPreviewUri: Uri? = null,
    val nameError: String? = null,
    val loadError: String? = null,
    val feedbackMessage: String? = null
)

sealed interface EditProfileUiEvent {
    data class NameChanged(val value: String) : EditProfileUiEvent
    data class PhoneChanged(val value: String) : EditProfileUiEvent
    data class PrizeChanged(val value: String) : EditProfileUiEvent
    data class IntroduceChanged(val value: String) : EditProfileUiEvent
    data class AvatarPicked(val uri: Uri) : EditProfileUiEvent
    data object SaveClicked : EditProfileUiEvent
    data object RetryLoad : EditProfileUiEvent
    data object FeedbackDismissed : EditProfileUiEvent
}
