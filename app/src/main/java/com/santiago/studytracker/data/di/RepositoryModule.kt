package com.santiago.studytracker.data.di
import com.santiago.studytracker.data.repository.StudyRepositoryImp
import com.santiago.studytracker.domain.repository.StudyRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindStudyRepository(
        studyRepositoryImp: StudyRepositoryImp
    ): StudyRepository
}