package com.fordance.student.core.network

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val message: String? = null
)

@Serializable
data class PaginationMeta(
    val page: Int = 1,
    val limit: Int = 10,
    val total: Int = 0,
    val hasMore: Boolean = false
)

@Serializable
data class PaginatedApiResponse<T>(
    val success: Boolean,
    val data: List<T> = emptyList(),
    val pagination: PaginationMeta? = null,
    val message: String? = null
)
