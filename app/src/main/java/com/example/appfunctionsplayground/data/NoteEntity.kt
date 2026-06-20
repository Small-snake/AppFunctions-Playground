package com.example.appfunctionsplayground.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val tags: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun tagList(): List<String> = tags.split(",").map { it.trim() }.filter { it.isNotBlank() }
}
