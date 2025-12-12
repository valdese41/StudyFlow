package com.example.studyflow.data.dao

import androidx.room.*
import com.example.studyflow.data.model.PomodoroSession
import kotlinx.coroutines.flow.Flow

@Dao
interface PomodoroSessionDao {
    @Query("SELECT * FROM pomodoro_sessions WHERE username = :username ORDER BY startTime DESC")
    fun getAllSessions(username: String): Flow<List<PomodoroSession>>
    
    @Query("SELECT * FROM pomodoro_sessions WHERE id = :id AND username = :username")
    suspend fun getSessionById(id: Long, username: String): PomodoroSession?
    
    @Query("SELECT * FROM pomodoro_sessions WHERE subjectId = :subjectId AND username = :username ORDER BY startTime DESC")
    fun getSessionsBySubject(subjectId: Long, username: String): Flow<List<PomodoroSession>>
    
    @Query("SELECT * FROM pomodoro_sessions WHERE startTime BETWEEN :startDate AND :endDate AND username = :username ORDER BY startTime DESC")
    fun getSessionsByDateRange(startDate: Long, endDate: Long, username: String): Flow<List<PomodoroSession>>
    
    @Query("SELECT SUM(actualDurationSeconds) FROM pomodoro_sessions WHERE subjectId = :subjectId AND username = :username")
    fun getTotalTimeBySubject(subjectId: Long, username: String): Flow<Long?>
    
    @Query("SELECT SUM(actualDurationSeconds) FROM pomodoro_sessions WHERE username = :username AND startTime BETWEEN :startDate AND :endDate")
    fun getTotalTimeByDateRange(startDate: Long, endDate: Long, username: String): Flow<Long?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: PomodoroSession): Long
    
    @Update
    suspend fun updateSession(session: PomodoroSession)
    
    @Delete
    suspend fun deleteSession(session: PomodoroSession)
}

