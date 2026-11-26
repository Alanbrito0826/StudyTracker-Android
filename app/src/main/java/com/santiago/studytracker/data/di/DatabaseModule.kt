package com.santiago.studytracker.data.di

import android.content.Context
import androidx.room.Room
import com.santiago.studytracker.data.database.AppDatabase
import com.santiago.studytracker.data.database.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Singleton
    @Provides
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return synchronized(this) {
            Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "studytracker.db"
            )
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
        }
    }

    @Provides
    fun provideMateriaDao(db: AppDatabase): MateriaDao = db.materiaDao()

    @Provides
    fun provideTareaDao(db: AppDatabase): TareaDao = db.tareaDao()

    @Provides
    fun provideNotaDao(db: AppDatabase): NotaDao = db.notaDao()

    @Provides
    fun provideRecursoDao(db: AppDatabase): RecursoDao = db.recursoDao()

    @Provides
    fun provideSesionEstudioDao(db: AppDatabase): SesionEstudioDao = db.sesionEstudioDao()
}