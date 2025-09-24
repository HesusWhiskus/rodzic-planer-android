package com.rodzicplaner.di

import android.content.Context
import androidx.room.Room
import com.rodzicplaner.data.database.RodzicPlanerDatabase
import com.rodzicplaner.data.database.dao.ChildDao
import com.rodzicplaner.data.database.dao.AuditLogDao
import com.rodzicplaner.data.repository.ChildRepository
import com.rodzicplaner.domain.use_case.ChildUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RodzicPlanerDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            RodzicPlanerDatabase::class.java,
            "rodzic_planer_database"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    fun provideChildDao(database: RodzicPlanerDatabase): ChildDao {
        return database.childDao()
    }

    @Provides
    fun provideAuditLogDao(database: RodzicPlanerDatabase): AuditLogDao {
        return database.auditLogDao()
    }

    @Provides
    @Singleton
    fun provideChildRepository(childDao: ChildDao, auditLogDao: AuditLogDao): ChildRepository {
        return ChildRepository(childDao, auditLogDao)
    }

    @Provides
    @Singleton
    fun provideChildUseCase(childRepository: ChildRepository): ChildUseCase {
        return ChildUseCase(childRepository)
    }
}
