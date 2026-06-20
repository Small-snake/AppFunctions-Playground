# AppFunctions Playground

[English README](README.md)

一个教程优先的 Android demo，展示普通 App 如何通过 Android AppFunctions 暴露本地能力，让 App 像设备上的 MCP-style tool provider 一样被 agent 调用。

> AppFunctions 仍处于 experimental 阶段。本项目重点展示开发者接入、KDoc metadata、本地注册和 ADB 验证。完整的 Gemini 端到端调用能力可能依赖 private preview、系统版本和受支持设备。

## 项目亮点

- 用普通 Compose UI 实现 Notes 和 Reminders。
- 将相同工作流通过 AppFunctions 暴露给 assistant/agent。
- 使用 `isDescribedByKDoc = true` 编写 agent-friendly KDoc。
- 提供 ADB 命令检查 AppFunctions 注册结果。
- 展示窄范围、非破坏性本地函数的安全边界。

## Demo Media

第一版可以先放截图，后续再替换成 GIF。推荐 GIF 流程：

1. 在 UI 中创建一条 note。
2. 执行 `adb shell cmd app_function list-app-functions`。
3. 展示 `com.example.appfunctionsplayground` 注册出来的函数。
4. 回到 App UI，展示同一套数据已经可见。

## 环境要求

- Android Studio，且安装 Android SDK 37。
- Android 16+ 设备或模拟器，用于 AppFunctions 验证。
- Android Gradle Plugin 9.1.0 或更新版本。
- JDK 17 或更新版本。可以直接使用 Android Studio 自带 JBR。

当前 `androidx.appfunctions:1.0.0-alpha09` 要求 `compileSdk` 37 或更高。

## 快速开始

在本机可以使用 Android Studio 自带 JBR 和缓存的 Gradle distribution：

```bash
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" \
ANDROID_HOME="$HOME/Library/Android/sdk" \
GRADLE_USER_HOME="$PWD/.gradle-work" \
~/.gradle/wrapper/dists/gradle-9.4.1-bin/arn2x92ynaizyzdaamcbpbhtj/gradle-9.4.1/bin/gradle testDebugUnitTest

JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" \
ANDROID_HOME="$HOME/Library/Android/sdk" \
GRADLE_USER_HOME="$PWD/.gradle-work" \
~/.gradle/wrapper/dists/gradle-9.4.1-bin/arn2x92ynaizyzdaamcbpbhtj/gradle-9.4.1/bin/gradle assembleDebug
```

也可以直接用 Android Studio 打开项目，然后运行 `app` 配置。

## 已暴露的 AppFunctions

- `createNote`
- `searchNotes`
- `createReminder`
- `listReminders`
- `generateChecklistFromNotes`

## ADB 验证

```bash
adb shell cmd app_function list-app-functions
adb shell cmd app_function list-app-functions | grep --after-context 10 com.example.appfunctionsplayground
```

## 项目结构

```text
app/src/main/java/com/example/appfunctionsplayground/
  appfunctions/   面向 agent 的 AppFunctions 和可序列化 DTO
  data/           Room entities、DAOs 和 repositories
  demo/           示例数据初始化
  domain/         确定性的 checklist 生成和时间范围解析
  ui/             Compose 页面
docs/             面向开发者的说明文档
```

## 文档

- [KDoc guide](docs/kdoc-guide.md)
- [ADB debugging](docs/adb-debugging.md)
- [Security notes](docs/security-notes.md)
- [UI vs AppFunction](docs/ui-vs-appfunction.md)

## Roadmap

- 添加截图和短 Demo GIF。
- 在受支持设备上补充 AppFunction 调用记录。
- 增加对生成的 AppFunctions metadata 的深入说明。
- 等教程主线稳定后，再考虑加入 Expense domain。
