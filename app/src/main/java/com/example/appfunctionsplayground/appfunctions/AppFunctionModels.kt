package com.example.appfunctionsplayground.appfunctions

import androidx.appfunctions.AppFunctionSerializable

/** The parameters an assistant passes to create a local note. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class CreateNoteParams(
    /** A short human-readable note title. */
    val title: String,
    /** The full note body to save locally. */
    val content: String,
    /** Optional tags that help future note searches. */
    val tags: List<String> = emptyList()
)

/** A local note summary returned to an assistant. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class NoteResult(
    /** The local note identifier. */
    val id: Long,
    /** The note title. */
    val title: String,
    /** A concise preview of the note content. */
    val preview: String,
    /** Tags saved with the note. */
    val tags: List<String>
)

/** The parameters an assistant passes to create a reminder. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class CreateReminderParams(
    /** A short reminder title describing what the user wants to remember. */
    val title: String,
    /** Optional due time represented as Unix epoch milliseconds. */
    val dueAtMillis: Long? = null,
    /** Optional physical or contextual location, such as "Office". */
    val location: String? = null
)

/** A reminder returned to an assistant. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class ReminderResult(
    /** The local reminder identifier. */
    val id: Long,
    /** The reminder title. */
    val title: String,
    /** Optional due time represented as Unix epoch milliseconds. */
    val dueAtMillis: Long?,
    /** Optional physical or contextual location. */
    val location: String?
)

/** A checklist generated from local notes. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class ChecklistResult(
    /** The checklist title. */
    val title: String,
    /** Deterministic checklist items extracted from matching notes. */
    val items: List<String>
)
