package com.example.appfunctionsplayground.data

interface NoteRepository {
    suspend fun createNote(
        title: String,
        content: String,
        tags: List<String>,
        nowMillis: Long = System.currentTimeMillis()
    ): NoteEntity

    suspend fun searchNotes(query: String): List<NoteEntity>
    suspend fun listNotes(): List<NoteEntity>
}

class InMemoryNoteRepository : NoteRepository {
    private val notes = mutableListOf<NoteEntity>()
    private var nextId = 1L

    override suspend fun createNote(
        title: String,
        content: String,
        tags: List<String>,
        nowMillis: Long
    ): NoteEntity {
        val note = NoteEntity(
            id = nextId++,
            title = title.trim(),
            content = content.trim(),
            tags = tags.joinToString(",") { it.trim() },
            createdAtMillis = nowMillis,
            updatedAtMillis = nowMillis
        )
        notes += note
        return note
    }

    override suspend fun searchNotes(query: String): List<NoteEntity> {
        val normalized = query.trim().lowercase()
        if (normalized.isBlank()) return notes.toList()
        return notes.filter { note ->
            note.title.lowercase().contains(normalized) ||
                note.content.lowercase().contains(normalized) ||
                note.tagList().any { tag -> tag.lowercase().contains(normalized) }
        }
    }

    override suspend fun listNotes(): List<NoteEntity> = notes.toList()
}

class RoomNoteRepository(
    private val dao: NoteDao
) : NoteRepository {
    override suspend fun createNote(
        title: String,
        content: String,
        tags: List<String>,
        nowMillis: Long
    ): NoteEntity {
        val draft = NoteEntity(
            title = title.trim(),
            content = content.trim(),
            tags = tags.joinToString(",") { it.trim() },
            createdAtMillis = nowMillis,
            updatedAtMillis = nowMillis
        )
        val id = dao.insert(draft)
        return draft.copy(id = id)
    }

    override suspend fun searchNotes(query: String): List<NoteEntity> {
        return if (query.isBlank()) dao.listAll() else dao.search(query.trim())
    }

    override suspend fun listNotes(): List<NoteEntity> = dao.listAll()
}
