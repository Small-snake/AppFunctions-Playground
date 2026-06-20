package com.example.appfunctionsplayground.demo

import com.example.appfunctionsplayground.data.NoteRepository
import com.example.appfunctionsplayground.data.ReminderRepository

class DemoDataSeeder(
    private val noteRepository: NoteRepository,
    private val reminderRepository: ReminderRepository
) {
    suspend fun seedIfEmpty(nowMillis: Long = System.currentTimeMillis()) {
        if (noteRepository.listNotes().isNotEmpty()) return

        noteRepository.createNote(
            title = "AppFunctions implementation checklist",
            content = """
                - Add AppFunctions dependencies
                - Annotate functions with KDoc
                - Verify registration with adb shell cmd app_function
            """.trimIndent(),
            tags = listOf("android", "agent", "appfunctions"),
            nowMillis = nowMillis
        )
        noteRepository.createNote(
            title = "README demo plan",
            content = "Show normal UI creation, then show the same data created through AppFunctions.",
            tags = listOf("docs", "demo"),
            nowMillis = nowMillis
        )
        reminderRepository.createReminder(
            title = "Record AppFunctions demo GIF",
            dueAtMillis = nowMillis + 86_400_000L,
            location = "Android Studio",
            nowMillis = nowMillis
        )
    }
}
