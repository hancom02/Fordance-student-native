package com.fordance.student.core.domain.model

data class InstructorDetail(
    val id: String,
    val name: String,
    val username: String,
    val avatarUrl: String,
    val prize: String,
    val introduce: String,
    val sessionsCount: Int,
    val classesCount: Int
)
