package com.example.studypartner.di

import com.example.studypartner.data.repository.SessionRepositoryImpl
import com.example.studypartner.data.repository.SubjectRepositoryImpl
import com.example.studypartner.data.repository.TaskRepositoryImpl
import com.example.studypartner.domain.repository.SessionRepository
import com.example.studypartner.domain.repository.SubjectRepository
import com.example.studypartner.domain.repository.TaskRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {


@Singleton
@Binds
    abstract fun bindSubjectRepository(
        impl: SubjectRepositoryImpl
    ): SubjectRepository

    @Singleton
    @Binds
    abstract fun bindTaskRepository(
        impl: TaskRepositoryImpl
    ): TaskRepository

    @Singleton
    @Binds
    abstract fun bindSessionRepository(
        impl: SessionRepositoryImpl
    ): SessionRepository
}