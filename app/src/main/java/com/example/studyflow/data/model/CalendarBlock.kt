package com.example.studyflow.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "calendar_blocks",
    foreignKeys = [
        ForeignKey(
            entity = Subject::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class CalendarBlock(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val subjectId: Long? = null, // Opcional, puede ser bloque libre
    val title: String,
    val description: String = "",
    val startTime: Long, // Timestamp en milisegundos
    val endTime: Long, // Timestamp en milisegundos
    val username: String // Usuario propietario
)

