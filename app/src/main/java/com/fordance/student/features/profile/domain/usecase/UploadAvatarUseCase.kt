package com.fordance.student.features.profile.domain.usecase

import android.net.Uri
import com.fordance.student.core.common.ContentSyncBus
import com.fordance.student.core.common.ContentSyncEvent
import com.fordance.student.core.common.ResultWrapper
import com.fordance.student.features.profile.domain.repository.ProfileRepository
import javax.inject.Inject

class UploadAvatarUseCase @Inject constructor(
    private val repository: ProfileRepository,
    private val contentSyncBus: ContentSyncBus
) {
    suspend operator fun invoke(imageUri: Uri): ResultWrapper<String> {
        val result = repository.uploadAvatar(imageUri)
        if (result is ResultWrapper.Success) {
            contentSyncBus.emit(ContentSyncEvent.ProfileUpdated)
        }
        return result
    }
}
