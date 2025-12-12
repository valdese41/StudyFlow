package com.example.studyflow.data.repository

import com.example.studyflow.data.dao.PomodoroSessionDao
import com.example.studyflow.data.model.PomodoroSession
import kotlinx.coroutines.flow.Flow

class PomodoroSessionRepository(private val pomodoroSessionDao: PomodoroSessionDao) {
    fun getAllSessions(username: String): Flow<List<PomodoroSession>> {
        return pomodoroSessionDao.getAllSessions(username)
    }
    
    suspend fun getSessionById(id: Long, username: String): PomodoroSession? {
        return pomodoroSessionDao.getSessionById(id, username)
    }
    
    fun getSessionsBySubject(subjectId: Long, username: String): Flow<List<PomodoroSession>> {
        return pomodoroSessionDao.getSessionsBySubject(subjectId, username)
    }
    
    fun getSessionsByDateRange(startDate: Long, endDate: Long, username: String): Flow<List<PomodoroSession>> {
        return pomodoroSessionDao.getSessionsByDateRange(startDate, endDate, username)
    }
    
    fun getTotalTimeBySubject(subjectId: Long, username: String): Flow<Long?> {
        return pomodoroSessionDao.getTotalTimeBySubject(subjectId, username)
    }
    
    fun getTotalTimeByDateRange(startDate: Long, endDate: Long, username: String): Flow<Long?> {
        return pomodoroSessionDao.getTotalTimeByDateRange(startDate, endDate, username)
    }
    
    suspend fun insertSession(session: PomodoroSession): Long {
        return pomodoroSessionDao.insertSession(session)
    }
    
    suspend fun updateSession(session: PomodoroSession) {
        pomodoroSessionDao.updateSession(session)
    }
    
    suspend fun deleteSession(session: PomodoroSession) {
        pomodoroSessionDao.deleteSession(session)
    }
}

