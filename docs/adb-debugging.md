# ADB Debugging

Use ADB to verify that Android indexed the app's AppFunctions.

```bash
adb shell cmd app_function list-app-functions
adb shell cmd app_function list-app-functions | grep --after-context 10 com.example.appfunctionsplayground
```

If the package does not appear:

- Confirm the app is installed on Android 16+.
- Confirm `compileSdk` is 37 or higher for the current AppFunctions artifacts.
- Confirm Android Gradle Plugin is 9.1.0 or higher.
- Rebuild after AppFunction signature changes.
- Check KSP output under `app/build/generated/ksp/debug/kotlin`.

Useful generated files include:

```text
app/build/generated/ksp/debug/kotlin/com/example/appfunctionsplayground/appfunctions/$PlaygroundAppFunctions_AppFunctionInventory.kt
app/build/generated/ksp/debug/kotlin/com/example/appfunctionsplayground/appfunctions/$PlaygroundAppFunctions_AppFunctionInvoker.kt
app/build/generated/ksp/debug/kotlin/com/example/appfunctionsplayground/appfunctions/PlaygroundAppFunctionsIds.kt
```
