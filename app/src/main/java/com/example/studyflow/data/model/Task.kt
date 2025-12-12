package com.example.studyflow.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

enum class TaskPriority(val displayName: String) {
    LOW("Baja"), 
    MEDIUM("Media"), 
    HIGH("Alta")
}

enum class TaskStatus(val displayName: String) {
    PENDING("Pendiente"), 
    IN_PROGRESS("En progreso"), 
    COMPLETED("Completada"), 
    CANCELLED("Cancelada")
}

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = Subject::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    @ColumnInfo(index = true)
    val subjectId: Long? = null, // Puede estar asociada a un ramo o no
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val status: TaskStatus = TaskStatus.PENDING,
    val dueDate: Long? = null, // Timestamp en milisegundos
    val reminderDate: Long? = null, // Timestamp para recordatorio
    val username: String // Usuario propietario
)

