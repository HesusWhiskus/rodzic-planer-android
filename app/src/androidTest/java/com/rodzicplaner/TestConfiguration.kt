package com.rodzicplaner

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.rodzicplaner.data.database.RodzicPlanerDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [com.rodzicplaner.di.DatabaseModule::class]
)
object TestDatabaseModule {

    @Provides
    @Singleton
    fun provideTestDatabase(): RodzicPlanerDatabase {
        val context = ApplicationProvider.getApplicationContext<Context>()
        return Room.inMemoryDatabaseBuilder(
            context,
            RodzicPlanerDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
    }
}
