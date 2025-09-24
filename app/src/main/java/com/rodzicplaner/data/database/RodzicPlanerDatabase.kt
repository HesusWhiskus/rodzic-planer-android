package com.rodzicplaner.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.rodzicplaner.data.database.entities.Child
import com.rodzicplaner.data.database.entities.AuditLog
import com.rodzicplaner.data.database.dao.ChildDao
import com.rodzicplaner.data.database.dao.AuditLogDao
import com.rodzicplaner.data.database.converters.Converters

@Database(
    entities = [
        Child::class,
        AuditLog::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class RodzicPlanerDatabase : RoomDatabase() {
    
    abstract fun childDao(): ChildDao
    abstract fun auditLogDao(): AuditLogDao

    companion object {
        @Volatile
        private var INSTANCE: RodzicPlanerDatabase? = null

        fun getDatabase(context: Context): RodzicPlanerDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RodzicPlanerDatabase::class.java,
                    "rodzic_planer_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                
                INSTANCE = instance
                instance
            }
        }
    }
}
