package com.fordance.student.features.profile.domain.usecase

import com.fordance.student.core.common.ContentSyncBus
import com.fordance.student.core.common.ContentSyncEvent
import com.fordance.student.core.common.ResultWrapper
import com.fordance.student.features.auth.domain.model.StudentUser
import com.fordance.student.features.profile.domain.repository.ProfileRepository
import javax.inject.Inject

class UpdateMyProfileUseCase @Inject constructor(
    private val repository: ProfileRepository,
    private val contentSyncBus: ContentSyncBus
) {
    suspend operator fun invoke(
        name: String,
        phone: String?,
        prize: String?,
        introduce: String?,
        avatarUrl: String? = null
    ): ResultWrapper<StudentUser> {
        if (name.isBlank()) {
            return ResultWrapper.Error("Tên hiển thị không được để trống.")
        }
        val result = repository.updateMyProfile(
            name = name.trim(),
            phone = phone,
            prize = prize,
            introduce = introduce,
            avatarUrl = avatarUrl
        )
        if (result is ResultWrapper.Success) {
            contentSyncBus.emit(ContentSyncEvent.ProfileUpdated)
        }
        return result
    }
}
