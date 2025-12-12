package com.example.studyflow.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "attachments",
    foreignKeys = [
        ForeignKey(
            entity = Subject::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Task::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Attachment(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val subjectId: Long? = null, // Adjunto a un ramo
    val taskId: Long? = null, // Adjunto a una tarea
    val filePath: String, // Ruta del archivo
    val fileName: String,
    val fileType: String, // "image", "pdf", "document", etc.
    val uploadDate: Long, // Timestamp en milisegundos
    val username: String // Usuario propietario
)

