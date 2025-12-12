package com.example.studyflow.data.repository

import com.example.studyflow.data.dao.AttachmentDao
import com.example.studyflow.data.model.Attachment
import kotlinx.coroutines.flow.Flow

class AttachmentRepository(private val attachmentDao: AttachmentDao) {
    fun getAllAttachments(username: String): Flow<List<Attachment>> {
        return attachmentDao.getAllAttachments(username)
    }
    
    suspend fun getAttachmentById(id: Long, username: String): Attachment? {
        return attachmentDao.getAttachmentById(id, username)
    }
    
    fun getAttachmentsBySubject(subjectId: Long, username: String): Flow<List<Attachment>> {
        return attachmentDao.getAttachmentsBySubject(subjectId, username)
    }
    
    fun getAttachmentsByTask(taskId: Long, username: String): Flow<List<Attachment>> {
        return attachmentDao.getAttachmentsByTask(taskId, username)
    }
    
    suspend fun insertAttachment(attachment: Attachment): Long {
        return attachmentDao.insertAttachment(attachment)
    }
    
    suspend fun updateAttachment(attachment: Attachment) {
        attachmentDao.updateAttachment(attachment)
    }
    
    suspend fun deleteAttachment(attachment: Attachment) {
        attachmentDao.deleteAttachment(attachment)
    }
    
    suspend fun deleteAttachmentById(id: Long, username: String) {
        attachmentDao.deleteAttachmentById(id, username)
    }
}

