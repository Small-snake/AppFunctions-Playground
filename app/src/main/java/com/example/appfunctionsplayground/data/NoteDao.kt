package com.example.appfunctionsplayground.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Insert
    suspend fun insert(note: NoteEntity): Long

    @Query("SELECT * FROM notes ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<NoteEntity>>

    @Query(
        """
        SELECT * FROM notes
        WHERE lower(title) LIKE '%' || lower(:query) || '%'
           OR lower(content) LIKE '%' || lower(:query) || '%'
           OR lower(tags) LIKE '%' || lower(:query) || '%'
        ORDER BY updatedAtMillis DESC
        """
    )
    suspend fun search(query: String): List<NoteEntity>

    @Query("SELECT * FROM notes ORDER BY updatedAtMillis DESC")
    suspend fun listAll(): List<NoteEntity>
}
