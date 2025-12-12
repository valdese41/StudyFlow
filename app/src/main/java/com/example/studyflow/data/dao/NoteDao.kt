package com.example.studyflow.data.dao

import androidx.room.*
import com.example.studyflow.data.model.Note
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes WHERE subjectId = :subjectId AND username = :username ORDER BY updatedAt DESC")
    fun getNotesBySubject(subjectId: Long, username: String): Flow<List<Note>>
    
    @Query("SELECT * FROM notes WHERE id = :id AND username = :username")
    suspend fun getNoteById(id: Long, username: String): Note?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note): Long
    
    @Update
    suspend fun updateNote(note: Note)
    
    @Delete
    suspend fun deleteNote(note: Note)
    
    @Query("DELETE FROM notes WHERE id = :id AND username = :username")
    suspend fun deleteNoteById(id: Long, username: String)
}

