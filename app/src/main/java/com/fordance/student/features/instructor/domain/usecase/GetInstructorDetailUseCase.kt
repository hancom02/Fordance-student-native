package com.fordance.student.features.instructor.domain.usecase

import com.fordance.student.core.common.ResultWrapper
import com.fordance.student.core.domain.model.InstructorDetail
import com.fordance.student.features.instructor.domain.repository.InstructorRepository
import javax.inject.Inject

class GetInstructorDetailUseCase @Inject constructor(
    private val repository: InstructorRepository
) {
    suspend operator fun invoke(instructorId: String): ResultWrapper<InstructorDetail> {
        return repository.getInstructorDetail(instructorId)
    }
}
