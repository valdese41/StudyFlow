package com.example.studyflow.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.studyflow.data.dao.*
import com.example.studyflow.data.model.*

@Database(
    entities = [
        Subject::class,
        Task::class,
        CalendarBlock::class,
        PomodoroSession::class,
        Attachment::class,
        Note::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class StudyFlowDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun taskDao(): TaskDao
    abstract fun calendarBlockDao(): CalendarBlockDao
    abstract fun pomodoroSessionDao(): PomodoroSessionDao
    abstract fun attachmentDao(): AttachmentDao
    abstract fun noteDao(): NoteDao
    
    companion object {
        const val DATABASE_NAME = "studyflow_database"
    }
}

