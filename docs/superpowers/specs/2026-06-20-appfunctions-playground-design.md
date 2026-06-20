# AppFunctions Playground Design / AppFunctions Playground 设计文档

Date / 日期: 2026-06-20

## Goal / 目标

构建 `AppFunctions Playground`，一个教程优先的 Android demo 仓库，用来展示普通 Android App 如何通过 AppFunctions 向 agent 暴露本地能力。

Build `AppFunctions Playground`, a tutorial-first Android demo repository that shows how a regular Android app can expose useful local capabilities through AppFunctions.

第一版应该通过以下内容提升作者的 GitHub 个人形象：

The first release should improve the owner's GitHub profile by demonstrating:

- 率先实践 Android AppFunctions 这一新方向。
- Early adoption of Android AppFunctions.
- 展示 Android + agentic AI 方向的工程判断力。
- Clear Android + agentic AI engineering judgment.
- 提供一个可运行的 Compose App，而不是只有代码片段。
- A runnable Compose app with practical functions, not only snippets.
- 面向开发者的文档，覆盖接入、KDoc、权限、调试和工程取舍。
- Developer-facing documentation that explains setup, KDoc, permissions, debugging, and tradeoffs.

## Product Positioning / 产品定位

这个项目不是普通 Todo App，而是一个用于学习 Android AppFunctions 的最小完整 Playground。

This project is not a generic Todo app. It is a minimal, complete playground for learning Android AppFunctions.

App 第一版包含两个面向用户的业务域：

The app contains two user-facing domains:

- Notes / 笔记
- Reminders / 提醒

每个核心流程都应该既能通过普通 Compose UI 完成，也能通过 AppFunction 调用完成。README 需要明显展示这种对比，让访问者一眼明白 AppFunctions 的价值。

Each core workflow should be possible through normal Compose UI and through an AppFunction call. The README should make that comparison obvious so visitors immediately understand why AppFunctions matter.

## MVP Scope / MVP 范围

MVP 包含：

The MVP includes:

- 单模块 Android App。
- A single-module Android app.
- 用于 notes 和 reminders 的 Jetpack Compose UI。
- Jetpack Compose UI for notes and reminders.
- 使用 Room 做本地持久化。
- Local persistence using Room.
- 为最有价值的 agent 工作流暴露 AppFunctions。
- AppFunctions exposed for the most useful agent workflows.
- 用于演示的样例数据。
- Sample data for demos.
- 针对 repository 和 checklist 生成逻辑的聚焦单元测试。
- Focused unit tests for repositories and checklist generation.
- 通过 Gradle 做构建验证。
- Build verification through Gradle.
- 覆盖接入、KDoc 风格、ADB 调试、安全和 UI-vs-AppFunction 对比的文档。
- Documentation for setup, KDoc style, ADB debugging, security, and UI-vs-AppFunction comparison.
- README 中提供 demo media 区域，第一版可以先放截图或录制流程，后续替换为 GIF。
- README with a demo media section that can start with screenshots or a documented recording workflow, then be replaced by a GIF.

MVP 不包含：

The MVP excludes:

- 记账或 Expense tracking。
- Expense tracking.
- 多模块架构。
- Multi-module architecture.
- 账号系统、同步、云备份或认证。
- Account systems, sync, cloud backup, or authentication.
- 删除所有内容等破坏性 AppFunctions。
- Destructive AppFunctions such as delete-all.
- 声称所有设备都能完整使用 Gemini 端到端调用。
- Claiming general Gemini end-to-end availability on all devices.
- 生产级任务调度或通知投递。
- Production-ready task scheduling or notification delivery.

## AppFunctions / AppFunctions 设计

第一版暴露 5 个 AppFunctions。

The first release exposes five AppFunctions.

### `createNote`

根据标题、内容和可选 tags 创建一条笔记。

Creates a note from a title, content, and optional tags.

预期 agent 使用方式：

Expected agent use:

- "Save this meeting summary as a note."
- "Create a note called Trip Ideas with these places."

### `searchNotes`

按标题、内容或 tags 搜索笔记。

Searches notes by title, content, or tags.

预期 agent 使用方式：

Expected agent use:

- "Find my notes about Android 16."
- "Search notes mentioning AppFunctions."

### `createReminder`

根据标题、可选到期时间和可选地点创建提醒。

Creates a reminder with a title, optional due time, and optional location.

预期 agent 使用方式：

Expected agent use:

- "Remind me to review the AppFunctions docs tomorrow at 9."
- "Create a reminder to buy coffee near work."

### `listReminders`

列出提醒，并支持可选的简单时间范围过滤。

Lists reminders, optionally filtered by a simple time range.

预期 agent 使用方式：

Expected agent use:

- "What reminders do I have today?"
- "Show upcoming reminders."

### `generateChecklistFromNotes`

搜索笔记，并把相关内容整理成 checklist 响应。这是主要展示函数，因为它体现了一个比手动点 UI 更自然的 agent-friendly 工作流。

Searches notes and turns relevant content into a checklist response. This is the main showcase function because it demonstrates an agent-friendly workflow that is more natural than tapping through screens.

预期 agent 使用方式：

Expected agent use:

- "Search my Android notes and generate a checklist for implementing AppFunctions."
- "Make a packing checklist from my trip notes."

MVP 中该函数使用确定性的本地解析逻辑，不调用远程 LLM。KDoc 需要明确说明生成的 checklist 只基于本地笔记内容。

This function should use deterministic local parsing in the MVP. It should not call a remote LLM. The KDoc should explain that the generated checklist is based only on local note content.

## KDoc Strategy / KDoc 策略

KDoc 是本项目的一等公民，因为 `isDescribedByKDoc = true` 会把开发者写的描述转成 metadata，帮助 agent 理解函数如何使用。

KDoc is a first-class part of the project because `isDescribedByKDoc = true` turns developer descriptions into metadata that helps agents understand function usage.

每个 AppFunction 的 KDoc 都应该包含：

Each AppFunction KDoc should include:

- 清晰的动作动词。
- A clear action verb.
- 这个函数应该在什么场景使用。
- When the function should be used.
- 参数含义和示例。
- Parameter meaning and examples.
- 返回值说明。
- What the function returns.
- 重要限制，例如不调用远程 AI、不执行破坏性动作。
- Important limits, such as no remote AI call or no destructive action.
- 输入缺失或非法时的错误行为。
- Error behavior when input is missing or invalid.

避免使用 "handles notes" 或 "does search" 这类模糊描述。优先使用更具体的表述，例如："Searches saved notes by title, content, and tags, then returns concise note summaries that help an assistant decide what to do next."

Avoid vague descriptions such as "handles notes" or "does search." Prefer specific phrasing such as "Searches saved notes by title, content, and tags, then returns concise note summaries that help an assistant decide what to do next."

## Architecture / 架构

使用单个 Android app module，让教程重点保持在 AppFunctions 上。

Use a single Android app module to keep the tutorial focused.

计划中的 package 结构：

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

`appfunctions` 层调用 repositories 和 domain helpers。UI state 也读取同一套 repositories，这样通过函数创建的内容可以立即出现在 App UI 中。

The appfunction layer should call repositories and domain helpers. UI state should also read from the same repositories so a function-created item appears in the app UI.

## Data Model / 数据模型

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

MVP 中 tags 使用简单的逗号分隔字符串保存，避免把复杂度从 AppFunctions 主题上移走。

Tags are stored as a simple comma-separated string in the MVP to avoid adding complexity that distracts from AppFunctions.

## UI Design / UI 设计

UI 应该克制，偏开发者工具风格。

The UI should be restrained and developer-tool-like:

- 顶部 App bar 显示项目名。
- Top app bar with project name.
- 两个 tab：Notes 和 Reminders。
- Two tabs: Notes and Reminders.
- Notes tab：列表、搜索框、创建笔记表单。
- Notes tab: list, search field, create note form.
- Reminders tab：列表、创建提醒表单。
- Reminders tab: list, create reminder form.
- 小型 "Agent demo prompts" 面板，展示自然语言示例和 AppFunctions 的映射关系。
- Small "Agent demo prompts" panel showing natural-language examples mapped to AppFunctions.

UI 不需要重动画或过度视觉打磨。它的职责是证明普通 UI 和 AppFunction 调用共享同一套数据。

The UI does not need heavy animation or polish. Its job is to prove that normal UI and AppFunction calls share the same data.

## Documentation / 文档

仓库文档：

Repository docs:

```text
README.md
docs/kdoc-guide.md
docs/adb-debugging.md
docs/security-notes.md
docs/ui-vs-appfunction.md
```

README 章节：

README sections:

- 本项目展示什么。
- What this project demonstrates.
- 当前 AppFunctions preview 限制。
- Current AppFunctions preview limitations.
- 环境要求：兼容 compileSdk 36 的 Android Studio preview/stable；用于 AppFunctions 验证的 Android 16+ 设备或模拟器。
- Requirements: Android Studio preview/stable compatible with compileSdk 36, Android 16+ device or emulator for AppFunctions verification.
- 快速开始。
- Quick start.
- Demo media 区域，包含截图或 GIF 录制说明。
- Demo media section with screenshots or GIF recording instructions.
- AppFunction 列表。
- AppFunction list.
- UI vs AppFunction walkthrough。
- UI vs AppFunction walkthrough.
- ADB 验证命令。
- ADB verification commands.
- 项目结构。
- Project structure.
- Roadmap。
- Roadmap.

README 必须诚实说明 AppFunctions 仍处于 experimental 阶段，完整系统 agent 集成可能仅限 private preview 环境。

The README must be honest that AppFunctions are experimental and full system-agent integration may be limited to private preview environments.

## Security And Permissions / 安全与权限

MVP 应避免敏感数据和破坏性动作。

The MVP should avoid sensitive data and destructive actions.

安全文档需要解释：

Security documentation should explain:

- 为什么暴露的函数保持窄范围。
- Why exposed functions are narrow.
- 为什么第一版不包含删除操作。
- Why delete operations are excluded from the first release.
- 为什么 reminders 和 notes 可能包含个人数据。
- How reminders and notes could contain personal data.
- 生产 App 应如何为破坏性动作增加确认。
- How a production app should add confirmation for destructive actions.
- 调用方为什么需要相关 AppFunctions execution permission 才能发现并调用其他 package 的函数。
- How callers need the relevant AppFunctions execution permission to discover and invoke functions outside their own package.

## Testing And Verification / 测试与验证

验证内容应包括：

Verification should include:

- 尽可能覆盖 repository 行为的单元测试。 / Unit tests for repository behavior where practical.
- `ChecklistGenerator` 的单元测试。 / Unit tests for `ChecklistGenerator`.
- `./gradlew test`
- `./gradlew assembleDebug`
- ADB 注册检查。 / ADB registration check:

```bash
adb shell cmd app_function list-app-functions
adb shell cmd app_function list-app-functions | grep --after-context 10 com.example.appfunctionsplayground
```

如果本地环境无法运行 Android build，README 仍应清楚记录预期命令和环境约束。

If the local environment cannot run Android builds, the README should still document expected commands and constraints clearly.

## Implementation Order / 实现顺序

1. 搭建 Android project，包含 Kotlin、Compose、Room、KSP 和 AppFunctions 依赖。 / Scaffold Android project with Kotlin, Compose, Room, KSP, and AppFunctions dependencies.
2. 实现数据模型、DAOs、repositories 和 demo seed data。 / Implement data models, DAOs, repositories, and demo seed data.
3. 实现 notes 和 reminders 的 Compose UI。 / Implement Compose UI for notes and reminders.
4. 实现 checklist 生成领域逻辑。 / Implement domain checklist generation.
5. 实现 AppFunctions 和 KDoc。 / Implement AppFunctions and KDoc.
6. 添加 docs 和 README。 / Add docs and README.
7. 添加测试并运行验证。 / Add tests and run verification.
8. 录制或记录 demo GIF 工作流。 / Record or document the demo GIF workflow.

## Success Criteria / 成功标准

第一版满足以下条件即视为成功：

The first release is successful when:

- 访问者能从 README 第一屏理解项目价值。 / A visitor can understand the project value from the README first screen.
- App 能使用文档中说明的 Android 工具链构建。 / The app builds with documented Android tooling.
- Notes 和 reminders 可以通过 UI 创建。 / Notes and reminders can be created through UI.
- AppFunctions 使用 agent-friendly KDoc 声明。 / AppFunctions are declared with agent-friendly KDoc.
- 在受支持设备上，可以通过 ADB 命令验证 AppFunction 注册。 / ADB commands can verify AppFunction registration on a supported device.
- 文档清楚解释限制，不夸大 Gemini 可用性。 / Documentation clearly explains limits and does not overclaim Gemini availability.
