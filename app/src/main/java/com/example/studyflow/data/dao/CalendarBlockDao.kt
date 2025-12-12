package com.example.studyflow.data.dao

import androidx.room.*
import com.example.studyflow.data.model.CalendarBlock
import kotlinx.coroutines.flow.Flow

@Dao
interface CalendarBlockDao {
    @Query("SELECT * FROM calendar_blocks WHERE username = :username ORDER BY startTime ASC")
    fun getAllBlocks(username: String): Flow<List<CalendarBlock>>
    
    @Query("SELECT * FROM calendar_blocks WHERE id = :id AND username = :username")
    suspend fun getBlockById(id: Long, username: String): CalendarBlock?
    
    @Query("SELECT * FROM calendar_blocks WHERE startTime BETWEEN :startDate AND :endDate AND username = :username ORDER BY startTime ASC")
    fun getBlocksByDateRange(startDate: Long, endDate: Long, username: String): Flow<List<CalendarBlock>>
    
    @Query("SELECT * FROM calendar_blocks WHERE subjectId = :subjectId AND username = :username ORDER BY startTime ASC")
    fun getBlocksBySubject(subjectId: Long, username: String): Flow<List<CalendarBlock>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlock(block: CalendarBlock): Long
    
    @Update
    suspend fun updateBlock(block: CalendarBlock)
    
    @Delete
    suspend fun deleteBlock(block: CalendarBlock)
    
    @Query("DELETE FROM calendar_blocks WHERE id = :id AND username = :username")
    suspend fun deleteBlockById(id: Long, username: String)
}

