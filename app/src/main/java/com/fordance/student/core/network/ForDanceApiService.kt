package com.fordance.student.core.network

import com.fordance.student.core.data.dto.ClassDetailDto
import com.fordance.student.core.data.dto.ClassDto
import com.fordance.student.core.data.dto.InstructorDetailDto
import com.fordance.student.core.data.dto.InstructorDto
import com.fordance.student.core.data.dto.SessionDetailDto
import com.fordance.student.core.data.dto.SessionDto
import com.fordance.student.features.auth.data.remote.dto.UserDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ForDanceApiService {

    // Auth
    @POST("api/v1/auth/login")
    suspend fun login(@Body body: LoginRequest): ApiResponse<AuthResponseData>

    @POST("api/v1/auth/register")
    suspend fun register(@Body body: RegisterRequest): ApiResponse<AuthResponseData>

    @GET("api/v1/auth/me")
    suspend fun getCurrentUser(): ApiResponse<UserDto>

    // Discover
    @GET("api/v1/discover/feeds")
    suspend fun getDiscoverFeeds(
        @Query("limit") limit: Int? = null
    ): ApiResponse<DiscoverFeedsResponseData>

    // Catalog (Paginated)
    @GET("api/v1/catalog/sessions")
    suspend fun getCatalogSessions(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10,
        @Query("q") query: String? = null,
        @Query("level") level: String? = null,
        @Query("genre") genre: String? = null,
        @Query("instructor_id") instructorId: String? = null
    ): PaginatedApiResponse<SessionDto>

    @GET("api/v1/catalog/classes")
    suspend fun getCatalogClasses(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10,
        @Query("q") query: String? = null,
        @Query("level") level: String? = null,
        @Query("genre") genre: String? = null,
        @Query("instructor_id") instructorId: String? = null
    ): PaginatedApiResponse<ClassDto>

    @GET("api/v1/catalog/instructors")
    suspend fun getCatalogInstructors(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10,
        @Query("q") query: String? = null
    ): PaginatedApiResponse<InstructorDto>

    // Detail & Actions (Session & Class)
    @GET("api/v1/sessions/{id}")
    suspend fun getSessionDetail(@Path("id") sessionId: String): ApiResponse<SessionDetailDto>

    @POST("api/v1/sessions/{id}/join")
    suspend fun joinSession(@Path("id") sessionId: String): ApiResponse<Map<String, String>>

    @DELETE("api/v1/sessions/{id}/join")
    suspend fun leaveSession(@Path("id") sessionId: String): ApiResponse<Map<String, String>>

    @POST("api/v1/sessions/{id}/favorite")
    suspend fun favoriteSession(@Path("id") sessionId: String): ApiResponse<Map<String, String>>

    @DELETE("api/v1/sessions/{id}/favorite")
    suspend fun unfavoriteSession(@Path("id") sessionId: String): ApiResponse<Map<String, String>>

    @GET("api/v1/classes/{id}")
    suspend fun getClassDetail(@Path("id") classId: String): ApiResponse<ClassDetailDto>

    // Instructors
    @GET("api/v1/instructors/{id}")
    suspend fun getInstructorDetail(
        @Path("id") instructorId: String
    ): ApiResponse<InstructorDetailDto>

    @GET("api/v1/instructors/{id}/sessions")
    suspend fun getInstructorSessions(
        @Path("id") instructorId: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10
    ): PaginatedApiResponse<SessionDto>

    @GET("api/v1/instructors/{id}/classes")
    suspend fun getInstructorClasses(
        @Path("id") instructorId: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10
    ): PaginatedApiResponse<ClassDto>

    // Student Account & Saved Sessions
    @GET("api/v1/users/me")
    suspend fun getMyProfile(): ApiResponse<UserDto>

    @PATCH("api/v1/users/me")
    suspend fun updateMyProfile(@Body body: UpdateProfileRequest): ApiResponse<UserDto>

    @Multipart
    @POST("api/v1/users/me/avatar")
    suspend fun uploadAvatar(@Part avatar: MultipartBody.Part): ApiResponse<AvatarUploadData>

    @GET("api/v1/users/me/joined-sessions")
    suspend fun getJoinedSessions(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10
    ): PaginatedApiResponse<SessionDto>

    @GET("api/v1/users/me/favourite-sessions")
    suspend fun getFavouriteSessions(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10
    ): PaginatedApiResponse<SessionDto>
}
