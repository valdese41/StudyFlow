package com.example.studyflow.data.dao

import androidx.room.*
import com.example.studyflow.data.model.Subject
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects WHERE username = :username ORDER BY name ASC")
    fun getAllSubjects(username: String): Flow<List<Subject>>
    
    @Query("SELECT * FROM subjects WHERE id = :id AND username = :username")
    suspend fun getSubjectById(id: Long, username: String): Subject?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: Subject): Long
    
    @Update
    suspend fun updateSubject(subject: Subject)
    
    @Delete
    suspend fun deleteSubject(subject: Subject)
    
    @Query("DELETE FROM subjects WHERE id = :id AND username = :username")
    suspend fun deleteSubjectById(id: Long, username: String)
}

