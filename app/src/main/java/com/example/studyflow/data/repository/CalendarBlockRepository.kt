package com.example.studyflow.data.repository

import com.example.studyflow.data.dao.CalendarBlockDao
import com.example.studyflow.data.model.CalendarBlock
import kotlinx.coroutines.flow.Flow

class CalendarBlockRepository(private val calendarBlockDao: CalendarBlockDao) {
    fun getAllBlocks(username: String): Flow<List<CalendarBlock>> {
        return calendarBlockDao.getAllBlocks(username)
    }
    
    suspend fun getBlockById(id: Long, username: String): CalendarBlock? {
        return calendarBlockDao.getBlockById(id, username)
    }
    
    fun getBlocksByDateRange(startDate: Long, endDate: Long, username: String): Flow<List<CalendarBlock>> {
        return calendarBlockDao.getBlocksByDateRange(startDate, endDate, username)
    }
    
    fun getBlocksBySubject(subjectId: Long, username: String): Flow<List<CalendarBlock>> {
        return calendarBlockDao.getBlocksBySubject(subjectId, username)
    }
    
    suspend fun insertBlock(block: CalendarBlock): Long {
        return calendarBlockDao.insertBlock(block)
    }
    
    suspend fun updateBlock(block: CalendarBlock) {
        calendarBlockDao.updateBlock(block)
    }
    
    suspend fun deleteBlock(block: CalendarBlock) {
        calendarBlockDao.deleteBlock(block)
    }
    
    suspend fun deleteBlockById(id: Long, username: String) {
        calendarBlockDao.deleteBlockById(id, username)
    }
}

