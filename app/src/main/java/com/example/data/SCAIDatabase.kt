package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SCAIConfigEntity::class, SCAITaskLogEntity::class, SCAIMemoryEntity::class], version = 2, exportSchema = false)
abstract class SCAIDatabase : RoomDatabase() {
    abstract fun scaiDao(): SCAIDao

    companion object {
        @Volatile
        private var INSTANCE: SCAIDatabase? = null

        fun getDatabase(context: Context): SCAIDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SCAIDatabase::class.java,
                    "scai_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
