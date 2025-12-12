package com.example.studyflow.data.database

import androidx.room.TypeConverter
import com.example.studyflow.data.model.TaskPriority
import com.example.studyflow.data.model.TaskStatus

class Converters {
    @TypeConverter
    fun fromPriority(priority: TaskPriority): String {
        return priority.name
    }
    
    @TypeConverter
    fun toPriority(priority: String): TaskPriority {
        return TaskPriority.valueOf(priority)
    }
    
    @TypeConverter
    fun fromStatus(status: TaskStatus): String {
        return status.name
    }
    
    @TypeConverter
    fun toStatus(status: String): TaskStatus {
        return TaskStatus.valueOf(status)
    }
}

