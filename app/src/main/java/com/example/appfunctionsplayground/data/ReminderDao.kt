package com.example.appfunctionsplayground.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {
    @Insert
    suspend fun insert(reminder: ReminderEntity): Long

    @Query("SELECT * FROM reminders ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders ORDER BY createdAtMillis DESC")
    suspend fun listAll(): List<ReminderEntity>

    @Query(
        """
        SELECT * FROM reminders
        WHERE isCompleted = 0 AND dueAtMillis IS NOT NULL AND dueAtMillis >= :nowMillis
        ORDER BY dueAtMillis ASC
        """
    )
    suspend fun listUpcoming(nowMillis: Long): List<ReminderEntity>
}
