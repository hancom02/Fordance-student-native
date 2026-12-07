package com.fordance.student.features.instructor.domain.usecase

import androidx.paging.PagingData
import com.fordance.student.core.domain.model.Session
import com.fordance.student.features.instructor.domain.repository.InstructorRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetInstructorSessionsPagingUseCase @Inject constructor(
    private val repository: InstructorRepository
) {
    operator fun invoke(instructorId: String): Flow<PagingData<Session>> {
        return repository.getInstructorSessionsPagingFlow(instructorId)
    }
}
