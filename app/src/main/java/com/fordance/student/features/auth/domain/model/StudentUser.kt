package com.fordance.student.features.auth.domain.model

data class StudentUser(
    val id: String,
    val email: String,
    val username: String,
    val name: String = "",
    val phone: String = "",
    val prize: String = "",
    val introduce: String = "",
    val avatarUrl: String? = null,
    val role: String = "student"
) {
    val displayName: String
        get() = name.ifBlank { username.ifBlank { email.substringBefore("@") } }
}

data class UserSession(
    val user: StudentUser,
    val accessToken: String?,
    val refreshToken: String?
)
