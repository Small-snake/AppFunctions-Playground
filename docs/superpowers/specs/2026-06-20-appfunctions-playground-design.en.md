# AppFunctions Playground Design

Date: 2026-06-20

## Goal

Build `AppFunctions Playground`, a tutorial-first Android demo repository that shows how a regular Android app can expose useful local capabilities through AppFunctions.

The first release should improve the owner's GitHub profile by demonstrating:

- Early adoption of Android AppFunctions.
- Clear Android + agentic AI engineering judgment.
- A runnable Compose app with practical functions, not only snippets.
- Developer-facing documentation that explains setup, KDoc, permissions, debugging, and tradeoffs.

## Product Positioning

This project is not a generic Todo app. It is a minimal, complete playground for learning Android AppFunctions.

The app contains two user-facing domains:

- Notes
- Reminders

Each core workflow should be possible through normal Compose UI and through an AppFunction call. The README should make that comparison obvious so visitors immediately understand why AppFunctions matter.

## MVP Scope

The MVP includes:

- A single-module Android app.
- Jetpack Compose UI for notes and reminders.
- Local persistence using Room.
- AppFunctions exposed for the most useful agent workflows.
- Sample data for demos.
- Focused unit tests for repositories and checklist generation.
- Build verification through Gradle.
- Documentation for setup, KDoc style, ADB debugging, security, and UI-vs-AppFunction comparison.
- README with a demo media section that can start with screenshots or a documented recording workflow, then be replaced by a GIF.

The MVP excludes:

- Expense tracking.
- Multi-module architecture.
- Account systems, sync, cloud backup, or authentication.
- Destructive AppFunctions such as delete-all.
- Claiming general Gemini end-to-end availability on all devices.
- Production-ready task scheduling or notification delivery.

## AppFunctions

The first release exposes five AppFunctions.

### `createNote`

Creates a note from a title, content, and optional tags.

Expected agent use:

- "Save this meeting summary as a note."
- "Create a note called Trip Ideas with these places."

### `searchNotes`

Searches notes by title, content, or tags.

Expected agent use:

- "Find my notes about Android 16."
- "Search notes mentioning AppFunctions."

### `createReminder`

Creates a reminder with a title, optional due time, and optional location.

Expected agent use:

- "Remind me to review the AppFunctions docs tomorrow at 9."
- "Create a reminder to buy coffee near work."

### `listReminders`

Lists reminders, optionally filtered by a simple time range.

Expected agent use:

- "What reminders do I have today?"
- "Show upcoming reminders."

### `generateChecklistFromNotes`

Searches notes and turns relevant content into a checklist response. This is the main showcase function because it demonstrates an agent-friendly workflow that is more natural than tapping through screens.

Expected agent use:

- "Search my Android notes and generate a checklist for implementing AppFunctions."
- "Make a packing checklist from my trip notes."

This function should use deterministic local parsing in the MVP. It should not call a remote LLM. The KDoc should explain that the generated checklist is based only on local note content.

## KDoc Strategy

KDoc is a first-class part of the project because `isDescribedByKDoc = true` turns developer descriptions into metadata that helps agents understand function usage.

Each AppFunction KDoc should include:

- A clear action verb.
- When the function should be used.
- Parameter meaning and examples.
- What the function returns.
- Important limits, such as no remote AI call or no destructive action.
- Error behavior when input is missing or invalid.

Avoid vague descriptions such as "handles notes" or "does search." Prefer specific phrasing such as "Searches saved notes by title, content, and tags, then returns concise note summaries that help an assistant decide what to do next."

## Architecture

Use a single Android app module to keep the tutorial focused.

Planned package layout:

```text
app/src/main/java/com/example/appfunctionsplayground/
  AppFunctionsPlaygroundApplication.kt
  data/
    AppDatabase.kt
    NoteDao.kt
    ReminderDao.kt
    NoteEntity.kt
    ReminderEntity.kt
    NoteRepository.kt
    ReminderRepository.kt
  domain/
    ChecklistGenerator.kt
    TimeRange.kt
  appfunctions/
    PlaygroundAppFunctions.kt
    AppFunctionModels.kt
  ui/
    MainActivity.kt
    PlaygroundApp.kt
    notes/
    reminders/
    components/
  demo/
    DemoDataSeeder.kt
```

The appfunction layer should call repositories and domain helpers. UI state should also read from the same repositories so a function-created item appears in the app UI.

## Data Model

`NoteEntity`:

- `id: Long`
- `title: String`
- `content: String`
- `tags: String`
- `createdAtMillis: Long`
- `updatedAtMillis: Long`

`ReminderEntity`:

- `id: Long`
- `title: String`
- `dueAtMillis: Long?`
- `location: String?`
- `isCompleted: Boolean`
- `createdAtMillis: Long`

Tags are stored as a simple comma-separated string in the MVP to avoid adding complexity that distracts from AppFunctions.

## UI Design

The UI should be restrained and developer-tool-like:

- Top app bar with project name.
- Two tabs: Notes and Reminders.
- Notes tab: list, search field, create note form.
- Reminders tab: list, create reminder form.
- Small "Agent demo prompts" panel showing natural-language examples mapped to AppFunctions.

The UI does not need heavy animation or polish. Its job is to prove that normal UI and AppFunction calls share the same data.

## Documentation

Repository docs:

```text
README.md
docs/kdoc-guide.md
docs/adb-debugging.md
docs/security-notes.md
docs/ui-vs-appfunction.md
```

README sections:

- What this project demonstrates.
- Current AppFunctions preview limitations.
- Requirements: Android Studio preview/stable compatible with compileSdk 36, Android 16+ device or emulator for AppFunctions verification.
- Quick start.
- Demo media section with screenshots or GIF recording instructions.
- AppFunction list.
- UI vs AppFunction walkthrough.
- ADB verification commands.
- Project structure.
- Roadmap.

The README must be honest that AppFunctions are experimental and full system-agent integration may be limited to private preview environments.

## Security And Permissions

The MVP should avoid sensitive data and destructive actions.

Security documentation should explain:

- Why exposed functions are narrow.
- Why delete operations are excluded from the first release.
- How reminders and notes could contain personal data.
- How a production app should add confirmation for destructive actions.
- How callers need the relevant AppFunctions execution permission to discover and invoke functions outside their own package.

## Testing And Verification

Verification should include:

- Unit tests for repository behavior where practical.
- Unit tests for `ChecklistGenerator`.
- `./gradlew test`
- `./gradlew assembleDebug`
- ADB registration check:

```bash
adb shell cmd app_function list-app-functions
adb shell cmd app_function list-app-functions | grep --after-context 10 com.example.appfunctionsplayground
```

If the local environment cannot run Android builds, the README should still document expected commands and constraints clearly.

## Implementation Order

1. Scaffold Android project with Kotlin, Compose, Room, KSP, and AppFunctions dependencies.
2. Implement data models, DAOs, repositories, and demo seed data.
3. Implement Compose UI for notes and reminders.
4. Implement domain checklist generation.
5. Implement AppFunctions and KDoc.
6. Add docs and README.
7. Add tests and run verification.
8. Record or document the demo GIF workflow.

## Success Criteria

The first release is successful when:

- A visitor can understand the project value from the README first screen.
- The app builds with documented Android tooling.
- Notes and reminders can be created through UI.
- AppFunctions are declared with agent-friendly KDoc.
- ADB commands can verify AppFunction registration on a supported device.
- Documentation clearly explains limits and does not overclaim Gemini availability.
