package com.example.appfunctionsplayground.appfunctions

import androidx.appfunctions.AppFunctionContext
import androidx.appfunctions.AppFunctionInvalidArgumentException
import androidx.appfunctions.service.AppFunction
import com.example.appfunctionsplayground.data.NoteEntity
import com.example.appfunctionsplayground.data.NoteRepository
import com.example.appfunctionsplayground.data.ReminderEntity
import com.example.appfunctionsplayground.data.ReminderRepository
import com.example.appfunctionsplayground.domain.ChecklistGenerator
import com.example.appfunctionsplayground.domain.ChecklistSource
import com.example.appfunctionsplayground.domain.TimeRange
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PlaygroundAppFunctions(
    private val noteRepository: NoteRepository,
    private val reminderRepository: ReminderRepository,
    private val checklistGenerator: ChecklistGenerator = ChecklistGenerator()
) {
    /**
     * Creates a local note that can later be searched by title, content, or tags.
     *
     * Use this when the user asks to save information, preserve a summary, or capture
     * a reusable note. This function only writes to this app's local database and does
     * not call a remote AI service.
     *
     * @param appFunctionContext The execution context provided by Android.
     * @param params The title, content, and optional tags for the note.
     * @return A summary of the note that was created.
     */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun createNote(
        appFunctionContext: AppFunctionContext,
        params: CreateNoteParams
    ): NoteResult = withContext(Dispatchers.IO) {
        if (params.title.isBlank() && params.content.isBlank()) {
            throw AppFunctionInvalidArgumentException("A note needs a title or content.")
        }
        noteRepository.createNote(params.title, params.content, params.tags).toResult()
    }

    /**
     * Searches saved notes by title, content, and tags.
     *
     * Use this before answering questions that depend on information the user saved in
     * this app. A blank query returns recent notes.
     *
     * @param appFunctionContext The execution context provided by Android.
     * @param query Search text such as "Android 16", "packing", or "agent".
     * @return Matching local note summaries.
     */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun searchNotes(
        appFunctionContext: AppFunctionContext,
        query: String
    ): List<NoteResult> = withContext(Dispatchers.IO) {
        noteRepository.searchNotes(query).map { it.toResult() }
    }

    /**
     * Creates a local reminder with an optional due time and location.
     *
     * Use this when the user asks to remember an action at a time, place, or general
     * context. This demo stores reminders locally and does not schedule production
     * notifications.
     *
     * @param appFunctionContext The execution context provided by Android.
     * @param params Reminder title, optional due time, and optional location.
     * @return The created reminder.
     */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun createReminder(
        appFunctionContext: AppFunctionContext,
        params: CreateReminderParams
    ): ReminderResult = withContext(Dispatchers.IO) {
        if (params.title.isBlank()) {
            throw AppFunctionInvalidArgumentException("A reminder needs a title.")
        }
        reminderRepository
            .createReminder(params.title, params.dueAtMillis, params.location)
            .toResult()
    }

    /**
     * Lists reminders from this app.
     *
     * Use `today`, `upcoming`, or `all` for [timeRange]. In this MVP, `today` is treated
     * as all local reminders because calendar-day filtering depends on locale and user
     * timezone policy that is outside the demo scope.
     *
     * @param appFunctionContext The execution context provided by Android.
     * @param timeRange Optional range: "all", "today", or "upcoming".
     * @return Matching reminders.
     */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun listReminders(
        appFunctionContext: AppFunctionContext,
        timeRange: String? = null
    ): List<ReminderResult> = withContext(Dispatchers.IO) {
        when (TimeRange.from(timeRange)) {
            TimeRange.Upcoming -> reminderRepository.listUpcoming()
            TimeRange.Today,
            TimeRange.All -> reminderRepository.listReminders()
        }.map { it.toResult() }
    }

    /**
     * Searches local notes and turns their content into a deterministic checklist.
     *
     * Use this when the user asks to create a checklist from saved notes, such as an
     * implementation checklist, packing list, or reading list. This function does not
     * call a remote LLM; checklist items come only from matching local note content.
     *
     * @param appFunctionContext The execution context provided by Android.
     * @param query Search text used to find relevant notes before generating the checklist.
     * @return A checklist title and extracted checklist items.
     */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun generateChecklistFromNotes(
        appFunctionContext: AppFunctionContext,
        query: String
    ): ChecklistResult = withContext(Dispatchers.IO) {
        val notes = noteRepository.searchNotes(query)
        val checklist = checklistGenerator.generate(
            query = query,
            sources = notes.map { ChecklistSource(it.title, it.content) }
        )
        ChecklistResult(checklist.title, checklist.items)
    }

    private fun NoteEntity.toResult(): NoteResult {
        return NoteResult(
            id = id,
            title = title,
            preview = content.take(120),
            tags = tagList()
        )
    }

    private fun ReminderEntity.toResult(): ReminderResult {
        return ReminderResult(id, title, dueAtMillis, location)
    }
}
