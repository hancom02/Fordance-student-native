package com.fordance.student.features.instructor.presentation

import com.fordance.student.core.domain.model.InstructorDetail

enum class InstructorTab {
    SESSIONS,
    CLASSES
}

sealed interface InstructorProfileUiState {
    data object Loading : InstructorProfileUiState
    data class Error(val message: String) : InstructorProfileUiState
    data class Success(
        val instructor: InstructorDetail,
        val selectedTab: InstructorTab = InstructorTab.SESSIONS
    ) : InstructorProfileUiState
}
