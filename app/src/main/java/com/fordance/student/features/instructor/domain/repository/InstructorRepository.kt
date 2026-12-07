package com.fordance.student.features.instructor.domain.repository

import androidx.paging.PagingData
import com.fordance.student.core.common.ResultWrapper
import com.fordance.student.core.domain.model.DanceClass
import com.fordance.student.core.domain.model.InstructorDetail
import com.fordance.student.core.domain.model.Session
import kotlinx.coroutines.flow.Flow

interface InstructorRepository {
    suspend fun getInstructorDetail(instructorId: String): ResultWrapper<InstructorDetail>
    fun getInstructorSessionsPagingFlow(instructorId: String): Flow<PagingData<Session>>
    fun getInstructorClassesPagingFlow(instructorId: String): Flow<PagingData<DanceClass>>
}
