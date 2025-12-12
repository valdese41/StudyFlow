package com.example.studyflow.data.database

import android.content.Context
import androidx.room.Room

object DatabaseModule {
    @Volatile
    private var INSTANCE: StudyFlowDatabase? = null
    
    fun getDatabase(context: Context): StudyFlowDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                StudyFlowDatabase::class.java,
                StudyFlowDatabase.DATABASE_NAME
            )
                .fallbackToDestructiveMigration()
                .build()
            INSTANCE = instance
            instance
        }
    }
}

