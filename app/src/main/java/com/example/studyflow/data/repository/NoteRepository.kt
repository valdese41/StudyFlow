package com.example.studyflow.data.repository

import com.example.studyflow.data.dao.NoteDao
import com.example.studyflow.data.model.Note
import kotlinx.coroutines.flow.Flow

class NoteRepository(private val noteDao: NoteDao) {
    fun getNotesBySubject(subjectId: Long, username: String): Flow<List<Note>> {
        return noteDao.getNotesBySubject(subjectId, username)
    }
    
    suspend fun getNoteById(id: Long, username: String): Note? {
        return noteDao.getNoteById(id, username)
    }
    
    suspend fun insertNote(note: Note): Long {
        return noteDao.insertNote(note)
    }
    
    suspend fun updateNote(note: Note) {
        noteDao.updateNote(note)
    }
    
    suspend fun deleteNote(note: Note) {
        noteDao.deleteNote(note)
    }
    
    suspend fun deleteNoteById(id: Long, username: String) {
        noteDao.deleteNoteById(id, username)
    }
}

