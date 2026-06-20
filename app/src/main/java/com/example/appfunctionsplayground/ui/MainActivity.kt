package com.example.appfunctionsplayground.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.appfunctionsplayground.AppFunctionsPlaygroundApplication

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as AppFunctionsPlaygroundApplication
        setContent {
            PlaygroundApp(
                noteRepository = app.noteRepository,
                reminderRepository = app.reminderRepository
            )
        }
    }
}
