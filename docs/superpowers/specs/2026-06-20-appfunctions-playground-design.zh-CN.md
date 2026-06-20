# AppFunctions Playground 设计文档

日期：2026-06-20

## 目标

构建 `AppFunctions Playground`，一个教程优先的 Android demo 仓库，用来展示普通 Android App 如何通过 AppFunctions 向 agent 暴露本地能力。

第一版应该通过以下内容提升作者的 GitHub 个人形象：

- 率先实践 Android AppFunctions 这一新方向。
- 展示 Android + agentic AI 方向的工程判断力。
- 提供一个可运行的 Compose App，而不是只有代码片段。
- 面向开发者的文档，覆盖接入、KDoc、权限、调试和工程取舍。

## 产品定位

这个项目不是普通 Todo App，而是一个用于学习 Android AppFunctions 的最小完整 Playground。

App 第一版包含两个面向用户的业务域：

- Notes / 笔记
- Reminders / 提醒

每个核心流程都应该既能通过普通 Compose UI 完成，也能通过 AppFunction 调用完成。README 需要明显展示这种对比，让访问者一眼明白 AppFunctions 的价值。

## MVP 范围

MVP 包含：

- 单模块 Android App。
- 用于 notes 和 reminders 的 Jetpack Compose UI。
- 使用 Room 做本地持久化。
- 为最有价值的 agent 工作流暴露 AppFunctions。
- 用于演示的样例数据。
- 针对 repository 和 checklist 生成逻辑的聚焦单元测试。
- 通过 Gradle 做构建验证。
- 覆盖接入、KDoc 风格、ADB 调试、安全和 UI-vs-AppFunction 对比的文档。
- README 中提供 demo media 区域，第一版可以先放截图或录制流程，后续替换为 GIF。

MVP 不包含：

- 记账或 Expense tracking。
- 多模块架构。
- 账号系统、同步、云备份或认证。
- 删除所有内容等破坏性 AppFunctions。
- 声称所有设备都能完整使用 Gemini 端到端调用。
- 生产级任务调度或通知投递。

## AppFunctions 设计

第一版暴露 5 个 AppFunctions。

### `createNote`

根据标题、内容和可选 tags 创建一条笔记。

预期 agent 使用方式：

- "Save this meeting summary as a note."
- "Create a note called Trip Ideas with these places."

### `searchNotes`

按标题、内容或 tags 搜索笔记。

预期 agent 使用方式：

- "Find my notes about Android 16."
- "Search notes mentioning AppFunctions."

### `createReminder`

根据标题、可选到期时间和可选地点创建提醒。

预期 agent 使用方式：

- "Remind me to review the AppFunctions docs tomorrow at 9."
- "Create a reminder to buy coffee near work."

### `listReminders`

列出提醒，并支持可选的简单时间范围过滤。

预期 agent 使用方式：

- "What reminders do I have today?"
- "Show upcoming reminders."

### `generateChecklistFromNotes`

搜索笔记，并把相关内容整理成 checklist 响应。这是主要展示函数，因为它体现了一个比手动点 UI 更自然的 agent-friendly 工作流。

预期 agent 使用方式：

- "Search my Android notes and generate a checklist for implementing AppFunctions."
- "Make a packing checklist from my trip notes."

MVP 中该函数使用确定性的本地解析逻辑，不调用远程 LLM。KDoc 需要明确说明生成的 checklist 只基于本地笔记内容。

## KDoc 策略

KDoc 是本项目的一等公民，因为 `isDescribedByKDoc = true` 会把开发者写的描述转成 metadata，帮助 agent 理解函数如何使用。

每个 AppFunction 的 KDoc 都应该包含：

- 清晰的动作动词。
- 这个函数应该在什么场景使用。
- 参数含义和示例。
- 返回值说明。
- 重要限制，例如不调用远程 AI、不执行破坏性动作。
- 输入缺失或非法时的错误行为。

避免使用 "handles notes" 或 "does search" 这类模糊描述。优先使用更具体的表述，例如："Searches saved notes by title, content, and tags, then returns concise note summaries that help an assistant decide what to do next."

## 架构

使用单个 Android app module，让教程重点保持在 AppFunctions 上。

计划中的 package 结构：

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

## 数据模型

`NoteEntity`：

- `id: Long`
- `title: String`
- `content: String`
- `tags: String`
- `createdAtMillis: Long`
- `updatedAtMillis: Long`

`ReminderEntity`：

- `id: Long`
- `title: String`
- `dueAtMillis: Long?`
- `location: String?`
- `isCompleted: Boolean`
- `createdAtMillis: Long`

MVP 中 tags 使用简单的逗号分隔字符串保存，避免把复杂度从 AppFunctions 主题上移走。

## UI 设计

UI 应该克制，偏开发者工具风格。

- 顶部 App bar 显示项目名。
- 两个 tab：Notes 和 Reminders。
- Notes tab：列表、搜索框、创建笔记表单。
- Reminders tab：列表、创建提醒表单。
- 小型 "Agent demo prompts" 面板，展示自然语言示例和 AppFunctions 的映射关系。

UI 不需要重动画或过度视觉打磨。它的职责是证明普通 UI 和 AppFunction 调用共享同一套数据。

## 文档

仓库文档：

```text
README.md
docs/kdoc-guide.md
docs/adb-debugging.md
docs/security-notes.md
docs/ui-vs-appfunction.md
```

README 章节：

- 本项目展示什么。
- 当前 AppFunctions preview 限制。
- 环境要求：兼容 compileSdk 36 的 Android Studio preview/stable；用于 AppFunctions 验证的 Android 16+ 设备或模拟器。
- 快速开始。
- Demo media 区域，包含截图或 GIF 录制说明。
- AppFunction 列表。
- UI vs AppFunction walkthrough。
- ADB 验证命令。
- 项目结构。
- Roadmap。

README 必须诚实说明 AppFunctions 仍处于 experimental 阶段，完整系统 agent 集成可能仅限 private preview 环境。

## 安全与权限

MVP 应避免敏感数据和破坏性动作。

安全文档需要解释：

- 为什么暴露的函数保持窄范围。
- 为什么第一版不包含删除操作。
- 为什么 reminders 和 notes 可能包含个人数据。
- 生产 App 应如何为破坏性动作增加确认。
- 调用方为什么需要相关 AppFunctions execution permission 才能发现并调用其他 package 的函数。

## 测试与验证

验证内容应包括：

- 尽可能覆盖 repository 行为的单元测试。
- `ChecklistGenerator` 的单元测试。
- `./gradlew test`
- `./gradlew assembleDebug`
- ADB 注册检查：

```bash
adb shell cmd app_function list-app-functions
adb shell cmd app_function list-app-functions | grep --after-context 10 com.example.appfunctionsplayground
```

如果本地环境无法运行 Android build，README 仍应清楚记录预期命令和环境约束。

## 实现顺序

1. 搭建 Android project，包含 Kotlin、Compose、Room、KSP 和 AppFunctions 依赖。
2. 实现数据模型、DAOs、repositories 和 demo seed data。
3. 实现 notes 和 reminders 的 Compose UI。
4. 实现 checklist 生成领域逻辑。
5. 实现 AppFunctions 和 KDoc。
6. 添加 docs 和 README。
7. 添加测试并运行验证。
8. 录制或记录 demo GIF 工作流。

## 成功标准

第一版满足以下条件即视为成功：

- 访问者能从 README 第一屏理解项目价值。
- App 能使用文档中说明的 Android 工具链构建。
- Notes 和 reminders 可以通过 UI 创建。
- AppFunctions 使用 agent-friendly KDoc 声明。
- 在受支持设备上，可以通过 ADB 命令验证 AppFunction 注册。
- 文档清楚解释限制，不夸大 Gemini 可用性。
