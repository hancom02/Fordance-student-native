package com.fordance.student.features.saved_sessions.di

import com.fordance.student.features.saved_sessions.data.repository.SavedSessionsRepositoryImpl
import com.fordance.student.features.saved_sessions.domain.repository.SavedSessionsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SavedSessionsModule {

    @Binds
    @Singleton
    abstract fun bindSavedSessionsRepository(
        impl: SavedSessionsRepositoryImpl
    ): SavedSessionsRepository
}
