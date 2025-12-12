package com.example.studyflow.data.repository

import com.example.studyflow.data.dao.SubjectDao
import com.example.studyflow.data.model.Subject
import kotlinx.coroutines.flow.Flow

class SubjectRepository(private val subjectDao: SubjectDao) {
    fun getAllSubjects(username: String): Flow<List<Subject>> {
        return subjectDao.getAllSubjects(username)
    }
    
    suspend fun getSubjectById(id: Long, username: String): Subject? {
        return subjectDao.getSubjectById(id, username)
    }
    
    suspend fun insertSubject(subject: Subject): Long {
        return subjectDao.insertSubject(subject)
    }
    
    suspend fun updateSubject(subject: Subject) {
        subjectDao.updateSubject(subject)
    }
    
    suspend fun deleteSubject(subject: Subject) {
        subjectDao.deleteSubject(subject)
    }
    
    suspend fun deleteSubjectById(id: Long, username: String) {
        subjectDao.deleteSubjectById(id, username)
    }
}

