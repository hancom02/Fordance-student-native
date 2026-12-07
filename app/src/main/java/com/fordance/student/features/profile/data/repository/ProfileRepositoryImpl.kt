package com.fordance.student.features.profile.data.repository

import android.net.Uri
import com.fordance.student.core.common.IoDispatcher
import com.fordance.student.core.common.ResultWrapper
import com.fordance.student.core.data.mapper.toDomain
import com.fordance.student.core.datastore.UserPreferencesDataStore
import com.fordance.student.core.network.ForDanceApiService
import com.fordance.student.core.network.UpdateProfileRequest
import com.fordance.student.features.auth.domain.model.StudentUser
import com.fordance.student.features.profile.data.ImageUploadHelper
import com.fordance.student.features.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val apiService: ForDanceApiService,
    private val dataStore: UserPreferencesDataStore,
    private val imageUploadHelper: ImageUploadHelper,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ProfileRepository {

    override suspend fun getMyProfile(): ResultWrapper<StudentUser> = withContext(ioDispatcher) {
        try {
            val response = apiService.getMyProfile()
            if (response.success && response.data != null) {
                val user = response.data.toDomain()
                dataStore.updateProfileCache(
                    name = user.name.ifBlank { user.username },
                    avatarUrl = user.avatarUrl
                )
                ResultWrapper.Success(user)
            } else {
                ResultWrapper.Error(response.message ?: "Không thể tải hồ sơ cá nhân.")
            }
        } catch (e: Exception) {
            ResultWrapper.Error(e.localizedMessage ?: "Lỗi kết nối khi tải hồ sơ.", e)
        }
    }

    override suspend fun updateMyProfile(
        name: String,
        phone: String?,
        prize: String?,
        introduce: String?,
        avatarUrl: String?
    ): ResultWrapper<StudentUser> = withContext(ioDispatcher) {
        try {
            val response = apiService.updateMyProfile(
                UpdateProfileRequest(
                    name = name.trim(),
                    phone = phone?.trim(),
                    prize = prize?.trim(),
                    introduce = introduce?.trim(),
                    avatarUrl = avatarUrl?.trim()
                )
            )
            if (response.success && response.data != null) {
                val user = response.data.toDomain()
                dataStore.updateProfileCache(
                    name = user.name.ifBlank { user.username },
                    avatarUrl = user.avatarUrl
                )
                ResultWrapper.Success(user)
            } else {
                ResultWrapper.Error(response.message ?: "Không thể cập nhật hồ sơ.")
            }
        } catch (e: Exception) {
            ResultWrapper.Error(e.localizedMessage ?: "Lỗi kết nối khi cập nhật hồ sơ.", e)
        }
    }

    override suspend fun uploadAvatar(imageUri: Uri): ResultWrapper<String> = withContext(ioDispatcher) {
        try {
            val part = imageUploadHelper.prepareAvatarMultipart(imageUri)
            val response = apiService.uploadAvatar(part)
            if (response.success && response.data != null && response.data.avatarUrl.isNotBlank()) {
                val newUrl = response.data.avatarUrl
                dataStore.updateProfileCache(avatarUrl = newUrl)
                ResultWrapper.Success(newUrl)
            } else {
                ResultWrapper.Error(response.message ?: "Không thể tải ảnh đại diện lên máy chủ.")
            }
        } catch (e: Exception) {
            ResultWrapper.Error(e.localizedMessage ?: "Tải ảnh đại diện thất bại.", e)
        }
    }
}
