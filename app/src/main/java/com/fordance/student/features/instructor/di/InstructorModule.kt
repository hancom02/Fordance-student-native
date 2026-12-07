package com.fordance.student.features.instructor.di

import com.fordance.student.features.instructor.data.repository.InstructorRepositoryImpl
import com.fordance.student.features.instructor.domain.repository.InstructorRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class InstructorModule {

    @Binds
    @Singleton
    abstract fun bindInstructorRepository(
        impl: InstructorRepositoryImpl
    ): InstructorRepository
}
