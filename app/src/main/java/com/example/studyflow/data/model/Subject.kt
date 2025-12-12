package com.example.studyflow.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val section: String,
    val professor: String,
    val days: String, // JSON string o lista separada por comas
    val notes: String = "", // Notas del ramo
    val estimatedHours: Double = 0.0, // Ponderación estimada
    val username: String // Usuario propietario
)

