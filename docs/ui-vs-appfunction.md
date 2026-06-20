# UI vs AppFunction

The normal UI proves the app is useful without an agent. AppFunctions expose the same workflows to assistants.

| Task | UI flow | AppFunction flow |
| --- | --- | --- |
| Create a note | Open Notes, type title and content, tap Create | `createNote` |
| Search notes | Type query, tap Search | `searchNotes` |
| Create reminder | Open Reminders, type title, tap Create | `createReminder` |
| List reminders | Open Reminders and scan the list | `listReminders` |
| Generate checklist | Read notes manually and rewrite items | `generateChecklistFromNotes` |

The important design rule is shared data: items created by AppFunctions should appear in the UI because both paths use the same repositories.

## Why This Matters

Traditional UI is optimized for direct human manipulation. AppFunctions are optimized for delegated local actions, such as:

- "Save this summary as a note."
- "Find notes about AppFunctions."
- "Make a checklist from my Android notes."

That difference is the point of the playground.
