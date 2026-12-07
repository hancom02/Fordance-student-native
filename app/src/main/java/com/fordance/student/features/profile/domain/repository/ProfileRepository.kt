package com.fordance.student.features.profile.domain.repository

import android.net.Uri
import com.fordance.student.core.common.ResultWrapper
import com.fordance.student.features.auth.domain.model.StudentUser

interface ProfileRepository {
    suspend fun getMyProfile(): ResultWrapper<StudentUser>
    suspend fun updateMyProfile(
        name: String,
        phone: String?,
        prize: String?,
        introduce: String?,
        avatarUrl: String? = null
    ): ResultWrapper<StudentUser>
    suspend fun uploadAvatar(imageUri: Uri): ResultWrapper<String>
}
