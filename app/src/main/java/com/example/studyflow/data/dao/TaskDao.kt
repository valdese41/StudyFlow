package com.example.studyflow.data.dao

import androidx.room.*
import com.example.studyflow.data.model.Task
import com.example.studyflow.data.model.TaskPriority
import com.example.studyflow.data.model.TaskStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE username = :username ORDER BY dueDate ASC, priority DESC")
    fun getAllTasks(username: String): Flow<List<Task>>
    
    @Query("SELECT * FROM tasks WHERE id = :id AND username = :username")
    suspend fun getTaskById(id: Long, username: String): Task?
    
    @Query("SELECT * FROM tasks WHERE subjectId = :subjectId AND username = :username ORDER BY dueDate ASC")
    fun getTasksBySubject(subjectId: Long, username: String): Flow<List<Task>>
    
    @Query("SELECT * FROM tasks WHERE status = :status AND username = :username ORDER BY dueDate ASC")
    fun getTasksByStatus(status: String, username: String): Flow<List<Task>>
    
    @Query("SELECT * FROM tasks WHERE priority = :priority AND username = :username ORDER BY dueDate ASC")
    fun getTasksByPriority(priority: String, username: String): Flow<List<Task>>
    
    @Query("SELECT * FROM tasks WHERE dueDate BETWEEN :startDate AND :endDate AND username = :username ORDER BY dueDate ASC")
    fun getTasksByDateRange(startDate: Long, endDate: Long, username: String): Flow<List<Task>>
    
    @Query("SELECT * FROM tasks WHERE username = :username AND (title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%')")
    fun searchTasks(query: String, username: String): Flow<List<Task>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task): Long
    
    @Update
    suspend fun updateTask(task: Task)
    
    @Delete
    suspend fun deleteTask(task: Task)
    
    @Query("DELETE FROM tasks WHERE id = :id AND username = :username")
    suspend fun deleteTaskById(id: Long, username: String)
    
    @Query("SELECT COUNT(*) FROM tasks WHERE status = 'COMPLETED' AND username = :username")
    fun getCompletedTasksCount(username: String): Flow<Int>
}

