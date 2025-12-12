package com.example.studyflow.data.repository

import com.example.studyflow.data.dao.TaskDao
import com.example.studyflow.data.model.Task
import com.example.studyflow.data.model.TaskPriority
import com.example.studyflow.data.model.TaskStatus
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {
    fun getAllTasks(username: String): Flow<List<Task>> {
        return taskDao.getAllTasks(username)
    }
    
    suspend fun getTaskById(id: Long, username: String): Task? {
        return taskDao.getTaskById(id, username)
    }
    
    fun getTasksBySubject(subjectId: Long, username: String): Flow<List<Task>> {
        return taskDao.getTasksBySubject(subjectId, username)
    }
    
    fun getTasksByStatus(status: TaskStatus, username: String): Flow<List<Task>> {
        return taskDao.getTasksByStatus(status.name, username)
    }
    
    fun getTasksByPriority(priority: TaskPriority, username: String): Flow<List<Task>> {
        return taskDao.getTasksByPriority(priority.name, username)
    }
    
    fun getTasksByDateRange(startDate: Long, endDate: Long, username: String): Flow<List<Task>> {
        return taskDao.getTasksByDateRange(startDate, endDate, username)
    }
    
    fun searchTasks(query: String, username: String): Flow<List<Task>> {
        return taskDao.searchTasks(query, username)
    }
    
    suspend fun insertTask(task: Task): Long {
        return taskDao.insertTask(task)
    }
    
    suspend fun updateTask(task: Task) {
        taskDao.updateTask(task)
    }
    
    suspend fun deleteTask(task: Task) {
        taskDao.deleteTask(task)
    }
    
    suspend fun deleteTaskById(id: Long, username: String) {
        taskDao.deleteTaskById(id, username)
    }
    
    fun getCompletedTasksCount(username: String): Flow<Int> {
        return taskDao.getCompletedTasksCount(username)
    }
}

