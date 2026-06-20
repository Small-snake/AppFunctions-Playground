package com.example.appfunctionsplayground.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appfunctionsplayground.data.NoteEntity
import com.example.appfunctionsplayground.data.NoteRepository
import com.example.appfunctionsplayground.data.ReminderEntity
import com.example.appfunctionsplayground.data.ReminderRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaygroundApp(
    noteRepository: NoteRepository,
    reminderRepository: ReminderRepository
) {
    MaterialTheme {
        var selectedTab by remember { mutableIntStateOf(0) }
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("AppFunctions Playground") },
                    colors = TopAppBarDefaults.topAppBarColors()
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Notes") })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Reminders") })
                }
                if (selectedTab == 0) {
                    NotesScreen(noteRepository)
                } else {
                    RemindersScreen(reminderRepository)
                }
            }
        }
    }
}

@Composable
private fun NotesScreen(noteRepository: NoteRepository) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf<List<NoteEntity>>(emptyList()) }

    fun refresh() {
        scope.launch { notes = noteRepository.searchNotes(query) }
    }

    LaunchedEffect(Unit) {
        notes = noteRepository.listNotes()
    }

    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DemoPrompts()
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search notes") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = { refresh() }) { Text("Search") }
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Note title") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Note content") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                scope.launch {
                    noteRepository.createNote(title, content, listOf("manual"))
                    title = ""
                    content = ""
                    notes = noteRepository.listNotes()
                }
            }
        ) {
            Text("Create note")
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(notes) { note ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(note.title, style = MaterialTheme.typography.titleMedium)
                        Text(note.content)
                        Text("Tags: ${note.tags}")
                    }
                }
            }
        }
    }
}

@Composable
private fun RemindersScreen(reminderRepository: ReminderRepository) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var reminders by remember { mutableStateOf<List<ReminderEntity>>(emptyList()) }

    LaunchedEffect(Unit) {
        reminders = reminderRepository.listReminders()
    }

    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Reminder title") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = location,
            onValueChange = { location = it },
            label = { Text("Location") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                scope.launch {
                    reminderRepository.createReminder(title, null, location)
                    title = ""
                    location = ""
                    reminders = reminderRepository.listReminders()
                }
            }
        ) {
            Text("Create reminder")
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(reminders) { reminder ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(reminder.title, style = MaterialTheme.typography.titleMedium)
                        Text(reminder.location ?: "No location")
                    }
                }
            }
        }
    }
}

@Composable
private fun DemoPrompts() {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text("Agent demo prompts", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row { Text("Create note: Save this AppFunctions checklist.") }
            Row { Text("Search notes: Find notes mentioning agent.") }
            Row { Text("Generate checklist: Make a checklist from Android notes.") }
        }
    }
}
