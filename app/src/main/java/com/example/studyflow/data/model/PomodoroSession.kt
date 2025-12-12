package com.example.studyflow.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "pomodoro_sessions",
    foreignKeys = [
        ForeignKey(
            entity = Subject::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.SET_NULL
        )
    ]
)
data class PomodoroSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val subjectId: Long? = null, // Opcional, puede ser sesión libre
    val durationMinutes: Int = 25,
    val actualDurationSeconds: Int = 0, // Tiempo real trabajado
    val startTime: Long, // Timestamp en milisegundos
    val endTime: Long? = null, // Timestamp en milisegundos (null si no terminó)
    val username: String // Usuario propietario
)

