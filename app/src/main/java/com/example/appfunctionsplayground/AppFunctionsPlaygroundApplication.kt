package com.example.appfunctionsplayground

import android.app.Application
import androidx.room.Room
import com.example.appfunctionsplayground.data.AppDatabase
import com.example.appfunctionsplayground.data.NoteRepository
import com.example.appfunctionsplayground.data.ReminderRepository
import com.example.appfunctionsplayground.data.RoomNoteRepository
import com.example.appfunctionsplayground.data.RoomReminderRepository
import com.example.appfunctionsplayground.demo.DemoDataSeeder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppFunctionsPlaygroundApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var database: AppDatabase
        private set

    lateinit var noteRepository: NoteRepository
        private set

    lateinit var reminderRepository: ReminderRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(this, AppDatabase::class.java, "playground.db").build()
        noteRepository = RoomNoteRepository(database.noteDao())
        reminderRepository = RoomReminderRepository(database.reminderDao())

        applicationScope.launch {
            DemoDataSeeder(noteRepository, reminderRepository).seedIfEmpty()
        }
    }
}
