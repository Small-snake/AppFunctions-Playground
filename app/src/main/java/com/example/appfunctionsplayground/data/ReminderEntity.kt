package com.example.appfunctionsplayground.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dueAtMillis: Long?,
    val location: String?,
    val isCompleted: Boolean,
    val createdAtMillis: Long
)
