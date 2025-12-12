package com.example.studyflow.data.dao

import androidx.room.*
import com.example.studyflow.data.model.Attachment
import kotlinx.coroutines.flow.Flow

@Dao
interface AttachmentDao {
    @Query("SELECT * FROM attachments WHERE username = :username ORDER BY uploadDate DESC")
    fun getAllAttachments(username: String): Flow<List<Attachment>>
    
    @Query("SELECT * FROM attachments WHERE id = :id AND username = :username")
    suspend fun getAttachmentById(id: Long, username: String): Attachment?
    
    @Query("SELECT * FROM attachments WHERE subjectId = :subjectId AND username = :username ORDER BY uploadDate DESC")
    fun getAttachmentsBySubject(subjectId: Long, username: String): Flow<List<Attachment>>
    
    @Query("SELECT * FROM attachments WHERE taskId = :taskId AND username = :username ORDER BY uploadDate DESC")
    fun getAttachmentsByTask(taskId: Long, username: String): Flow<List<Attachment>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttachment(attachment: Attachment): Long
    
    @Update
    suspend fun updateAttachment(attachment: Attachment)
    
    @Delete
    suspend fun deleteAttachment(attachment: Attachment)
    
    @Query("DELETE FROM attachments WHERE id = :id AND username = :username")
    suspend fun deleteAttachmentById(id: Long, username: String)
}

