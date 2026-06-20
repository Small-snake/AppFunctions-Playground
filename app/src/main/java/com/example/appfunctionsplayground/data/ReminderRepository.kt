package com.example.appfunctionsplayground.data

interface ReminderRepository {
    suspend fun createReminder(
        title: String,
        dueAtMillis: Long?,
        location: String?,
        nowMillis: Long = System.currentTimeMillis()
    ): ReminderEntity

    suspend fun listReminders(): List<ReminderEntity>
    suspend fun listUpcoming(nowMillis: Long = System.currentTimeMillis()): List<ReminderEntity>
}

class InMemoryReminderRepository : ReminderRepository {
    private val reminders = mutableListOf<ReminderEntity>()
    private var nextId = 1L

    override suspend fun createReminder(
        title: String,
        dueAtMillis: Long?,
        location: String?,
        nowMillis: Long
    ): ReminderEntity {
        val reminder = ReminderEntity(
            id = nextId++,
            title = title.trim(),
            dueAtMillis = dueAtMillis,
            location = location?.trim()?.takeIf { it.isNotBlank() },
            isCompleted = false,
            createdAtMillis = nowMillis
        )
        reminders += reminder
        return reminder
    }

    override suspend fun listReminders(): List<ReminderEntity> = reminders.toList()

    override suspend fun listUpcoming(nowMillis: Long): List<ReminderEntity> {
        return reminders.filter { reminder ->
            !reminder.isCompleted && reminder.dueAtMillis?.let { it >= nowMillis } == true
        }
    }
}

class RoomReminderRepository(
    private val dao: ReminderDao
) : ReminderRepository {
    override suspend fun createReminder(
        title: String,
        dueAtMillis: Long?,
        location: String?,
        nowMillis: Long
    ): ReminderEntity {
        val draft = ReminderEntity(
            title = title.trim(),
            dueAtMillis = dueAtMillis,
            location = location?.trim()?.takeIf { it.isNotBlank() },
            isCompleted = false,
            createdAtMillis = nowMillis
        )
        val id = dao.insert(draft)
        return draft.copy(id = id)
    }

    override suspend fun listReminders(): List<ReminderEntity> = dao.listAll()

    override suspend fun listUpcoming(nowMillis: Long): List<ReminderEntity> {
        return dao.listUpcoming(nowMillis)
    }
}
