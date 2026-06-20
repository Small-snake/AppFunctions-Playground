package com.example.appfunctionsplayground.data

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RepositoryTest {
    @Test
    fun noteRepository_searchesTitleContentAndTags() = runTest {
        val repository = InMemoryNoteRepository()

        repository.createNote("Android 16", "AppFunctions setup notes", listOf("ai", "agent"))
        repository.createNote("Groceries", "Buy coffee", listOf("home"))

        val result = repository.searchNotes("agent")

        assertEquals(1, result.size)
        assertEquals("Android 16", result.first().title)
    }

    @Test
    fun reminderRepository_listsUpcomingReminders() = runTest {
        val repository = InMemoryReminderRepository()
        val now = 1_000L

        repository.createReminder("Past", dueAtMillis = 500L, location = null, nowMillis = now)
        repository.createReminder("Future", dueAtMillis = 2_000L, location = "Office", nowMillis = now)

        val result = repository.listUpcoming(now)

        assertEquals(listOf("Future"), result.map { it.title })
        assertTrue(result.first().location == "Office")
    }
}
