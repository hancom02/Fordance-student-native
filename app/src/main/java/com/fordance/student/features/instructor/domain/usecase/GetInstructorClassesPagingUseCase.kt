package com.fordance.student.features.instructor.domain.usecase

import androidx.paging.PagingData
import com.fordance.student.core.domain.model.DanceClass
import com.fordance.student.features.instructor.domain.repository.InstructorRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetInstructorClassesPagingUseCase @Inject constructor(
    private val repository: InstructorRepository
) {
    operator fun invoke(instructorId: String): Flow<PagingData<DanceClass>> {
        return repository.getInstructorClassesPagingFlow(instructorId)
    }
}
