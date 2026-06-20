# Security Notes

This demo exposes narrow, non-destructive functions.

The first release avoids delete operations because destructive actions should require explicit in-app confirmation. Notes and reminders can contain personal data, so production apps should only expose data needed to satisfy a specific user request.

Callers outside the package need the relevant AppFunctions execution permission to discover and invoke functions. This project documents that boundary instead of bypassing it.

## Current Boundaries

- AppFunctions create and read only this app's local notes and reminders.
- `generateChecklistFromNotes` uses deterministic local parsing.
- No remote LLM call is made by the app.
- No delete-all or bulk destructive function is exposed.
- Reminder creation stores data locally and does not claim production notification scheduling.

## Production Considerations

For a production app, add confirmation and audit trails around destructive or sensitive workflows. Also consider per-function access policy, data minimization, and clear user-visible explanations of what an assistant can do.
