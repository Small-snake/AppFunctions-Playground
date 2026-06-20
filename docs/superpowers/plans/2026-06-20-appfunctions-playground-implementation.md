# AppFunctions Playground Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the first runnable `AppFunctions Playground` Android app with Notes, Reminders, Room persistence, Compose UI, AppFunctions, documentation, and verification commands.

**Architecture:** Use one Android app module to keep the repository tutorial-first. Keep business behavior in small domain/repository classes that are testable without Android UI, then expose the same repositories through Compose screens and AppFunctions.

**Tech Stack:** Kotlin, Gradle Kotlin DSL, Android Gradle Plugin, Jetpack Compose, Room, KSP, Kotlin coroutines, AndroidX AppFunctions `1.0.0-alpha09`, JUnit.

---

## Source Notes

- Android AppFunctions docs say AppFunctions are an Android platform API with a Jetpack library, available on Android 16+ devices.
- The official setup uses `compileSdk = 36`, AppFunctions dependencies, and KSP.
- The official examples use `@AppFunction(isDescribedByKDoc = true)`, `AppFunctionContext`, `@AppFunctionSerializable`, and ADB verification with `adb shell cmd app_function list-app-functions`.
- AppFunction logic runs on the UI thread by default, so repository work must use a suitable dispatcher.

## File Structure

Create:

```text
.gitignore
README.md
settings.gradle.kts
build.gradle.kts
gradle.properties
app/build.gradle.kts
app/src/main/AndroidManifest.xml
app/src/main/java/com/example/appfunctionsplayground/AppFunctionsPlaygroundApplication.kt
app/src/main/java/com/example/appfunctionsplayground/data/AppDatabase.kt
app/src/main/java/com/example/appfunctionsplayground/data/NoteDao.kt
app/src/main/java/com/example/appfunctionsplayground/data/ReminderDao.kt
app/src/main/java/com/example/appfunctionsplayground/data/NoteEntity.kt
app/src/main/java/com/example/appfunctionsplayground/data/ReminderEntity.kt
app/src/main/java/com/example/appfunctionsplayground/data/NoteRepository.kt
app/src/main/java/com/example/appfunctionsplayground/data/ReminderRepository.kt
app/src/main/java/com/example/appfunctionsplayground/demo/DemoDataSeeder.kt
app/src/main/java/com/example/appfunctionsplayground/domain/ChecklistGenerator.kt
app/src/main/java/com/example/appfunctionsplayground/domain/TimeRange.kt
app/src/main/java/com/example/appfunctionsplayground/appfunctions/AppFunctionModels.kt
app/src/main/java/com/example/appfunctionsplayground/appfunctions/PlaygroundAppFunctions.kt
app/src/main/java/com/example/appfunctionsplayground/ui/MainActivity.kt
app/src/main/java/com/example/appfunctionsplayground/ui/PlaygroundApp.kt
app/src/test/java/com/example/appfunctionsplayground/domain/ChecklistGeneratorTest.kt
app/src/test/java/com/example/appfunctionsplayground/data/RepositoryTest.kt
docs/kdoc-guide.md
docs/adb-debugging.md
docs/security-notes.md
docs/ui-vs-appfunction.md
```

Responsibilities:

- `domain/ChecklistGenerator.kt`: deterministic note-to-checklist transformation.
- `domain/TimeRange.kt`: small parser for reminder ranges such as `today`, `upcoming`, and `all`.
- `data/*`: Room entities, DAOs, database, and repository APIs.
- `demo/DemoDataSeeder.kt`: inserts sample notes/reminders once.
- `appfunctions/*`: serializable AppFunction DTOs and agent-facing functions.
- `ui/*`: simple Compose app showing Notes, Reminders, and demo prompts.
- `docs/*`: developer-facing tutorial docs.

---

### Task 1: Scaffold Gradle Android Project

**Files:**
- Create: `.gitignore`
- Create: `settings.gradle.kts`
- Create: `build.gradle.kts`
- Create: `gradle.properties`
- Create: `app/build.gradle.kts`
- Create: `app/src/main/AndroidManifest.xml`

- [ ] **Step 1: Create root Gradle files**

Create `.gitignore`:

```gitignore
.gradle/
.idea/
.kotlin/
build/
local.properties
*.iml
captures/
app/build/
.superpowers/
```

Create `settings.gradle.kts`:

```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "AppFunctionsPlayground"
include(":app")
```

Create root `build.gradle.kts`:

```kotlin
plugins {
    id("com.android.application") version "8.10.1" apply false
    id("org.jetbrains.kotlin.android") version "2.1.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.21" apply false
    id("com.google.devtools.ksp") version "2.1.21-2.0.1" apply false
}
```

Create `gradle.properties`:

```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
android.nonTransitiveRClass=true
```

- [ ] **Step 2: Create app Gradle file**

Create `app/build.gradle.kts`:

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.example.appfunctionsplayground"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.appfunctionsplayground"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.1")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation(platform("androidx.compose:compose-bom:2025.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    debugImplementation("androidx.compose.ui:ui-tooling")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("androidx.room:room-runtime:2.7.1")
    implementation("androidx.room:room-ktx:2.7.1")
    ksp("androidx.room:room-compiler:2.7.1")

    implementation("androidx.appfunctions:appfunctions:1.0.0-alpha09")
    implementation("androidx.appfunctions:appfunctions-service:1.0.0-alpha09")
    ksp("androidx.appfunctions:appfunctions-compiler:1.0.0-alpha09")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
}
```

- [ ] **Step 3: Create manifest**

Create `app/src/main/AndroidManifest.xml`:

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application
        android:name=".AppFunctionsPlaygroundApplication"
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="AppFunctions Playground"
        android:theme="@style/Theme.AppFunctionsPlayground">
        <activity
            android:name=".ui.MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

- [ ] **Step 4: Commit scaffold**

Run:

```bash
git add .gitignore settings.gradle.kts build.gradle.kts gradle.properties app/build.gradle.kts app/src/main/AndroidManifest.xml
git commit -m "chore: scaffold Android project"
```

Expected: commit succeeds.

---

### Task 2: Add Domain Tests And Implement Checklist Generation

**Files:**
- Create: `app/src/test/java/com/example/appfunctionsplayground/domain/ChecklistGeneratorTest.kt`
- Create: `app/src/main/java/com/example/appfunctionsplayground/domain/ChecklistGenerator.kt`
- Create: `app/src/main/java/com/example/appfunctionsplayground/domain/TimeRange.kt`

- [ ] **Step 1: Write failing tests**

Create `app/src/test/java/com/example/appfunctionsplayground/domain/ChecklistGeneratorTest.kt`:

```kotlin
package com.example.appfunctionsplayground.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChecklistGeneratorTest {
    @Test
    fun generate_returnsChecklistItemsFromBulletsAndSentences() {
        val notes = listOf(
            ChecklistSource(
                title = "AppFunctions setup",
                content = """
                    - Add AppFunctions dependencies
                    - Enable KSP
                    Write KDoc that explains parameters.
                """.trimIndent()
            )
        )

        val result = ChecklistGenerator().generate("AppFunctions", notes)

        assertEquals("Checklist for AppFunctions", result.title)
        assertEquals(
            listOf(
                "Add AppFunctions dependencies",
                "Enable KSP",
                "Write KDoc that explains parameters"
            ),
            result.items
        )
    }

    @Test
    fun generate_returnsEmptyChecklistWhenNoRelevantContentExists() {
        val result = ChecklistGenerator().generate("travel", emptyList())

        assertEquals("Checklist for travel", result.title)
        assertTrue(result.items.isEmpty())
    }
}
```

- [ ] **Step 2: Run tests to verify RED**

Run:

```bash
./gradlew testDebugUnitTest --tests "com.example.appfunctionsplayground.domain.ChecklistGeneratorTest"
```

Expected: FAIL because `ChecklistSource` and `ChecklistGenerator` do not exist.

- [ ] **Step 3: Implement minimal domain code**

Create `app/src/main/java/com/example/appfunctionsplayground/domain/ChecklistGenerator.kt`:

```kotlin
package com.example.appfunctionsplayground.domain

data class ChecklistSource(
    val title: String,
    val content: String
)

data class GeneratedChecklist(
    val title: String,
    val items: List<String>
)

class ChecklistGenerator {
    fun generate(query: String, sources: List<ChecklistSource>): GeneratedChecklist {
        val items = sources
            .flatMap { source -> source.content.lines() }
            .map { line -> line.trim().removePrefix("-").trim() }
            .map { item -> item.trimEnd('.') }
            .filter { item -> item.isNotBlank() }
            .distinct()

        return GeneratedChecklist(
            title = "Checklist for ${query.ifBlank { "notes" }}",
            items = items
        )
    }
}
```

Create `app/src/main/java/com/example/appfunctionsplayground/domain/TimeRange.kt`:

```kotlin
package com.example.appfunctionsplayground.domain

enum class TimeRange {
    All,
    Today,
    Upcoming;

    companion object {
        fun from(value: String?): TimeRange {
            return when (value?.trim()?.lowercase()) {
                null, "", "all" -> All
                "today" -> Today
                "upcoming", "future" -> Upcoming
                else -> All
            }
        }
    }
}
```

- [ ] **Step 4: Run tests to verify GREEN**

Run:

```bash
./gradlew testDebugUnitTest --tests "com.example.appfunctionsplayground.domain.ChecklistGeneratorTest"
```

Expected: PASS.

- [ ] **Step 5: Commit domain logic**

Run:

```bash
git add app/src/main/java/com/example/appfunctionsplayground/domain app/src/test/java/com/example/appfunctionsplayground/domain
git commit -m "feat: add checklist domain logic"
```

Expected: commit succeeds.

---

### Task 3: Add Room Data Layer And Repository Tests

**Files:**
- Create: `app/src/main/java/com/example/appfunctionsplayground/data/NoteEntity.kt`
- Create: `app/src/main/java/com/example/appfunctionsplayground/data/ReminderEntity.kt`
- Create: `app/src/main/java/com/example/appfunctionsplayground/data/NoteDao.kt`
- Create: `app/src/main/java/com/example/appfunctionsplayground/data/ReminderDao.kt`
- Create: `app/src/main/java/com/example/appfunctionsplayground/data/AppDatabase.kt`
- Create: `app/src/main/java/com/example/appfunctionsplayground/data/NoteRepository.kt`
- Create: `app/src/main/java/com/example/appfunctionsplayground/data/ReminderRepository.kt`
- Create: `app/src/test/java/com/example/appfunctionsplayground/data/RepositoryTest.kt`

- [ ] **Step 1: Write failing repository tests**

Create `app/src/test/java/com/example/appfunctionsplayground/data/RepositoryTest.kt`:

```kotlin
package com.example.appfunctionsplayground.data

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RepositoryTest {
    @Test
    fun noteRepository_searchesTitleContentAndTags() = runTest {
        val repository = InMemoryNoteRepository()

        repository.createNote("Android 16", "AppFunctions setup notes", listOf("ai", "agent"))
        repository.createNote("Groceries", "Buy coffee", listOf("home"))

        val result = repository.searchNotes("agent")

        assertEquals(1, result.size)
        assertEquals("Android 16", result.first().title)
    }

    @Test
    fun reminderRepository_listsUpcomingReminders() = runTest {
        val repository = InMemoryReminderRepository()
        val now = 1_000L

        repository.createReminder("Past", dueAtMillis = 500L, location = null, nowMillis = now)
        repository.createReminder("Future", dueAtMillis = 2_000L, location = "Office", nowMillis = now)

        val result = repository.listUpcoming(now)

        assertEquals(listOf("Future"), result.map { it.title })
        assertTrue(result.first().location == "Office")
    }
}
```

- [ ] **Step 2: Run tests to verify RED**

Run:

```bash
./gradlew testDebugUnitTest --tests "com.example.appfunctionsplayground.data.RepositoryTest"
```

Expected: FAIL because repositories and entities do not exist.

- [ ] **Step 3: Implement entities and repository contracts**

Create `app/src/main/java/com/example/appfunctionsplayground/data/NoteEntity.kt`:

```kotlin
package com.example.appfunctionsplayground.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val tags: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun tagList(): List<String> = tags.split(",").map { it.trim() }.filter { it.isNotBlank() }
}
```

Create `app/src/main/java/com/example/appfunctionsplayground/data/ReminderEntity.kt`:

```kotlin
package com.example.appfunctionsplayground.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dueAtMillis: Long?,
    val location: String?,
    val isCompleted: Boolean,
    val createdAtMillis: Long
)
```

Create `app/src/main/java/com/example/appfunctionsplayground/data/NoteRepository.kt`:

```kotlin
package com.example.appfunctionsplayground.data

interface NoteRepository {
    suspend fun createNote(
        title: String,
        content: String,
        tags: List<String>,
        nowMillis: Long = System.currentTimeMillis()
    ): NoteEntity

    suspend fun searchNotes(query: String): List<NoteEntity>
    suspend fun listNotes(): List<NoteEntity>
}

class InMemoryNoteRepository : NoteRepository {
    private val notes = mutableListOf<NoteEntity>()
    private var nextId = 1L

    override suspend fun createNote(
        title: String,
        content: String,
        tags: List<String>,
        nowMillis: Long
    ): NoteEntity {
        val note = NoteEntity(
            id = nextId++,
            title = title.trim(),
            content = content.trim(),
            tags = tags.joinToString(",") { it.trim() },
            createdAtMillis = nowMillis,
            updatedAtMillis = nowMillis
        )
        notes += note
        return note
    }

    override suspend fun searchNotes(query: String): List<NoteEntity> {
        val normalized = query.trim().lowercase()
        if (normalized.isBlank()) return notes.toList()
        return notes.filter { note ->
            note.title.lowercase().contains(normalized) ||
                note.content.lowercase().contains(normalized) ||
                note.tagList().any { tag -> tag.lowercase().contains(normalized) }
        }
    }

    override suspend fun listNotes(): List<NoteEntity> = notes.toList()
}
```

Create `app/src/main/java/com/example/appfunctionsplayground/data/ReminderRepository.kt`:

```kotlin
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
```

- [ ] **Step 4: Implement Room DAOs and database**

Create `app/src/main/java/com/example/appfunctionsplayground/data/NoteDao.kt`:

```kotlin
package com.example.appfunctionsplayground.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Insert
    suspend fun insert(note: NoteEntity): Long

    @Query("SELECT * FROM notes ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<NoteEntity>>

    @Query(
        """
        SELECT * FROM notes
        WHERE lower(title) LIKE '%' || lower(:query) || '%'
           OR lower(content) LIKE '%' || lower(:query) || '%'
           OR lower(tags) LIKE '%' || lower(:query) || '%'
        ORDER BY updatedAtMillis DESC
        """
    )
    suspend fun search(query: String): List<NoteEntity>

    @Query("SELECT * FROM notes ORDER BY updatedAtMillis DESC")
    suspend fun listAll(): List<NoteEntity>
}
```

Create `app/src/main/java/com/example/appfunctionsplayground/data/ReminderDao.kt`:

```kotlin
package com.example.appfunctionsplayground.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {
    @Insert
    suspend fun insert(reminder: ReminderEntity): Long

    @Query("SELECT * FROM reminders ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders ORDER BY createdAtMillis DESC")
    suspend fun listAll(): List<ReminderEntity>

    @Query(
        """
        SELECT * FROM reminders
        WHERE isCompleted = 0 AND dueAtMillis IS NOT NULL AND dueAtMillis >= :nowMillis
        ORDER BY dueAtMillis ASC
        """
    )
    suspend fun listUpcoming(nowMillis: Long): List<ReminderEntity>
}
```

Create `app/src/main/java/com/example/appfunctionsplayground/data/AppDatabase.kt`:

```kotlin
package com.example.appfunctionsplayground.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [NoteEntity::class, ReminderEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun reminderDao(): ReminderDao
}
```

- [ ] **Step 5: Run repository tests to verify GREEN**

Run:

```bash
./gradlew testDebugUnitTest --tests "com.example.appfunctionsplayground.data.RepositoryTest"
```

Expected: PASS.

- [ ] **Step 6: Commit data layer**

Run:

```bash
git add app/src/main/java/com/example/appfunctionsplayground/data app/src/test/java/com/example/appfunctionsplayground/data
git commit -m "feat: add notes and reminders data layer"
```

Expected: commit succeeds.

---

### Task 4: Add Application Wiring And Demo Seed Data

**Files:**
- Create: `app/src/main/java/com/example/appfunctionsplayground/AppFunctionsPlaygroundApplication.kt`
- Create: `app/src/main/java/com/example/appfunctionsplayground/demo/DemoDataSeeder.kt`
- Modify: `app/src/main/java/com/example/appfunctionsplayground/data/NoteRepository.kt`
- Modify: `app/src/main/java/com/example/appfunctionsplayground/data/ReminderRepository.kt`

- [ ] **Step 1: Add Room-backed repository implementations**

Append to `NoteRepository.kt`:

```kotlin
class RoomNoteRepository(
    private val dao: NoteDao
) : NoteRepository {
    override suspend fun createNote(
        title: String,
        content: String,
        tags: List<String>,
        nowMillis: Long
    ): NoteEntity {
        val draft = NoteEntity(
            title = title.trim(),
            content = content.trim(),
            tags = tags.joinToString(",") { it.trim() },
            createdAtMillis = nowMillis,
            updatedAtMillis = nowMillis
        )
        val id = dao.insert(draft)
        return draft.copy(id = id)
    }

    override suspend fun searchNotes(query: String): List<NoteEntity> {
        return if (query.isBlank()) dao.listAll() else dao.search(query.trim())
    }

    override suspend fun listNotes(): List<NoteEntity> = dao.listAll()
}
```

Append to `ReminderRepository.kt`:

```kotlin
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
```

- [ ] **Step 2: Add application service locator**

Create `app/src/main/java/com/example/appfunctionsplayground/AppFunctionsPlaygroundApplication.kt`:

```kotlin
package com.example.appfunctionsplayground

import android.app.Application
import androidx.appfunctions.service.AppFunctionConfiguration
import androidx.room.Room
import com.example.appfunctionsplayground.appfunctions.PlaygroundAppFunctions
import com.example.appfunctionsplayground.data.AppDatabase
import com.example.appfunctionsplayground.data.NoteRepository
import com.example.appfunctionsplayground.data.ReminderRepository
import com.example.appfunctionsplayground.data.RoomNoteRepository
import com.example.appfunctionsplayground.data.RoomReminderRepository
import com.example.appfunctionsplayground.demo.DemoDataSeeder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppFunctionsPlaygroundApplication : Application(), AppFunctionConfiguration.Provider {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var database: AppDatabase
        private set

    lateinit var noteRepository: NoteRepository
        private set

    lateinit var reminderRepository: ReminderRepository
        private set

    private lateinit var playgroundAppFunctions: PlaygroundAppFunctions

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(this, AppDatabase::class.java, "playground.db").build()
        noteRepository = RoomNoteRepository(database.noteDao())
        reminderRepository = RoomReminderRepository(database.reminderDao())
        playgroundAppFunctions = PlaygroundAppFunctions(noteRepository, reminderRepository)

        applicationScope.launch {
            DemoDataSeeder(noteRepository, reminderRepository).seedIfEmpty()
        }
    }

    override val appFunctionConfiguration: AppFunctionConfiguration
        get() = AppFunctionConfiguration.Builder()
            .addEnclosingClassFactory(PlaygroundAppFunctions::class.java) { playgroundAppFunctions }
            .build()
}
```

- [ ] **Step 3: Add demo seed data**

Create `app/src/main/java/com/example/appfunctionsplayground/demo/DemoDataSeeder.kt`:

```kotlin
package com.example.appfunctionsplayground.demo

import com.example.appfunctionsplayground.data.NoteRepository
import com.example.appfunctionsplayground.data.ReminderRepository

class DemoDataSeeder(
    private val noteRepository: NoteRepository,
    private val reminderRepository: ReminderRepository
) {
    suspend fun seedIfEmpty(nowMillis: Long = System.currentTimeMillis()) {
        if (noteRepository.listNotes().isNotEmpty()) return

        noteRepository.createNote(
            title = "AppFunctions implementation checklist",
            content = """
                - Add AppFunctions dependencies
                - Annotate functions with KDoc
                - Verify registration with adb shell cmd app_function
            """.trimIndent(),
            tags = listOf("android", "agent", "appfunctions"),
            nowMillis = nowMillis
        )
        noteRepository.createNote(
            title = "README demo plan",
            content = "Show normal UI creation, then show the same data created through AppFunctions.",
            tags = listOf("docs", "demo"),
            nowMillis = nowMillis
        )
        reminderRepository.createReminder(
            title = "Record AppFunctions demo GIF",
            dueAtMillis = nowMillis + 86_400_000L,
            location = "Android Studio",
            nowMillis = nowMillis
        )
    }
}
```

- [ ] **Step 4: Run unit tests**

Run:

```bash
./gradlew testDebugUnitTest
```

Expected: PASS.

- [ ] **Step 5: Commit application wiring**

Run:

```bash
git add app/src/main/java/com/example/appfunctionsplayground app/src/test/java/com/example/appfunctionsplayground
git commit -m "feat: wire app data services"
```

Expected: commit succeeds.

---

### Task 5: Implement AppFunctions Layer

**Files:**
- Create: `app/src/main/java/com/example/appfunctionsplayground/appfunctions/AppFunctionModels.kt`
- Create: `app/src/main/java/com/example/appfunctionsplayground/appfunctions/PlaygroundAppFunctions.kt`
- Modify: `app/src/main/java/com/example/appfunctionsplayground/AppFunctionsPlaygroundApplication.kt`

- [ ] **Step 1: Create serializable AppFunction models**

Create `app/src/main/java/com/example/appfunctionsplayground/appfunctions/AppFunctionModels.kt`:

```kotlin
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
```

- [ ] **Step 2: Create AppFunctions implementation**

Create `app/src/main/java/com/example/appfunctionsplayground/appfunctions/PlaygroundAppFunctions.kt`:

```kotlin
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
```

- [ ] **Step 3: Build to verify KSP generation**

Run:

```bash
./gradlew assembleDebug
```

Expected: PASS. If it fails on AppFunctions API shape, update imports and signatures to match the current official library.

- [ ] **Step 4: Commit AppFunctions**

Run:

```bash
git add app/src/main/java/com/example/appfunctionsplayground/appfunctions app/src/main/java/com/example/appfunctionsplayground/AppFunctionsPlaygroundApplication.kt
git commit -m "feat: expose playground AppFunctions"
```

Expected: commit succeeds.

---

### Task 6: Implement Compose UI

**Files:**
- Create: `app/src/main/java/com/example/appfunctionsplayground/ui/MainActivity.kt`
- Create: `app/src/main/java/com/example/appfunctionsplayground/ui/PlaygroundApp.kt`

- [ ] **Step 1: Create activity**

Create `app/src/main/java/com/example/appfunctionsplayground/ui/MainActivity.kt`:

```kotlin
package com.example.appfunctionsplayground.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.appfunctionsplayground.AppFunctionsPlaygroundApplication

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as AppFunctionsPlaygroundApplication
        setContent {
            PlaygroundApp(
                noteRepository = app.noteRepository,
                reminderRepository = app.reminderRepository
            )
        }
    }
}
```

- [ ] **Step 2: Create Compose app**

Create `app/src/main/java/com/example/appfunctionsplayground/ui/PlaygroundApp.kt`:

```kotlin
package com.example.appfunctionsplayground.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appfunctionsplayground.data.NoteEntity
import com.example.appfunctionsplayground.data.NoteRepository
import com.example.appfunctionsplayground.data.ReminderEntity
import com.example.appfunctionsplayground.data.ReminderRepository
import kotlinx.coroutines.launch

@Composable
fun PlaygroundApp(
    noteRepository: NoteRepository,
    reminderRepository: ReminderRepository
) {
    MaterialTheme {
        var selectedTab by remember { mutableIntStateOf(0) }
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("AppFunctions Playground") },
                    colors = TopAppBarDefaults.topAppBarColors()
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Notes") })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Reminders") })
                }
                if (selectedTab == 0) {
                    NotesScreen(noteRepository)
                } else {
                    RemindersScreen(reminderRepository)
                }
            }
        }
    }
}

@Composable
private fun NotesScreen(noteRepository: NoteRepository) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf<List<NoteEntity>>(emptyList()) }

    fun refresh() {
        scope.launch { notes = noteRepository.searchNotes(query) }
    }

    LaunchedEffect(Unit) {
        notes = noteRepository.listNotes()
    }

    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DemoPrompts()
        OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("Search notes") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = { refresh() }) { Text("Search") }
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Note title") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Note content") }, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = {
                scope.launch {
                    noteRepository.createNote(title, content, listOf("manual"))
                    title = ""
                    content = ""
                    notes = noteRepository.listNotes()
                }
            }
        ) {
            Text("Create note")
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(notes) { note ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(note.title, style = MaterialTheme.typography.titleMedium)
                        Text(note.content)
                        Text("Tags: ${note.tags}")
                    }
                }
            }
        }
    }
}

@Composable
private fun RemindersScreen(reminderRepository: ReminderRepository) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var reminders by remember { mutableStateOf<List<ReminderEntity>>(emptyList()) }

    LaunchedEffect(Unit) {
        reminders = reminderRepository.listReminders()
    }

    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Reminder title") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") }, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = {
                scope.launch {
                    reminderRepository.createReminder(title, null, location)
                    title = ""
                    location = ""
                    reminders = reminderRepository.listReminders()
                }
            }
        ) {
            Text("Create reminder")
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(reminders) { reminder ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(reminder.title, style = MaterialTheme.typography.titleMedium)
                        Text(reminder.location ?: "No location")
                    }
                }
            }
        }
    }
}

@Composable
private fun DemoPrompts() {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text("Agent demo prompts", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Row { Text("Create note: Save this AppFunctions checklist.") }
            Row { Text("Search notes: Find notes mentioning agent.") }
            Row { Text("Generate checklist: Make a checklist from Android notes.") }
        }
    }
}
```

- [ ] **Step 3: Build UI**

Run:

```bash
./gradlew assembleDebug
```

Expected: PASS.

- [ ] **Step 4: Commit UI**

Run:

```bash
git add app/src/main/java/com/example/appfunctionsplayground/ui
git commit -m "feat: add Compose playground UI"
```

Expected: commit succeeds.

---

### Task 7: Add README And Developer Docs

**Files:**
- Create: `README.md`
- Create: `docs/kdoc-guide.md`
- Create: `docs/adb-debugging.md`
- Create: `docs/security-notes.md`
- Create: `docs/ui-vs-appfunction.md`

- [ ] **Step 1: Create README**

Create `README.md`:

```markdown
# AppFunctions Playground

A tutorial-first Android demo that shows how a regular app can expose local capabilities through Android AppFunctions, making the app behave like an on-device MCP-style tool provider for agents.

> AppFunctions is experimental. This project focuses on developer integration, KDoc metadata, local registration, and ADB verification. Full Gemini end-to-end access may depend on private preview availability and supported devices.

## What This Demonstrates

- Notes and reminders in a normal Compose UI.
- The same workflows exposed as AppFunctions.
- Agent-friendly KDoc with `isDescribedByKDoc = true`.
- ADB commands for inspecting registered AppFunctions.
- Security boundaries for narrow, non-destructive local functions.

## Demo Media

First release media can start as screenshots. Recommended GIF flow:

1. Create a note in the UI.
2. Run `adb shell cmd app_function list-app-functions`.
3. Show the registered functions for `com.example.appfunctionsplayground`.
4. Show the same data visible in the app UI.

## Requirements

- Android Studio with Android SDK 36 support.
- Android 16+ device or emulator for AppFunctions verification.
- JDK 17.

## Quick Start

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## AppFunctions

- `createNote`
- `searchNotes`
- `createReminder`
- `listReminders`
- `generateChecklistFromNotes`

## ADB Verification

```bash
adb shell cmd app_function list-app-functions
adb shell cmd app_function list-app-functions | grep --after-context 10 com.example.appfunctionsplayground
```

## Docs

- [KDoc guide](docs/kdoc-guide.md)
- [ADB debugging](docs/adb-debugging.md)
- [Security notes](docs/security-notes.md)
- [UI vs AppFunction](docs/ui-vs-appfunction.md)
```

- [ ] **Step 2: Create docs**

Create `docs/kdoc-guide.md`:

```markdown
# KDoc Guide

Agent-facing KDoc should describe intent, parameters, return values, and limits.

Good AppFunction KDoc answers:

- When should an assistant use this function?
- What does each parameter mean?
- What local data will be read or written?
- What does the return value contain?
- What does the function deliberately not do?

Avoid vague descriptions such as "does search." Prefer descriptions like:

> Searches saved notes by title, content, and tags, then returns concise note summaries that help an assistant decide what to do next.
```

Create `docs/adb-debugging.md`:

```markdown
# ADB Debugging

Use ADB to verify that Android indexed the app's AppFunctions.

```bash
adb shell cmd app_function list-app-functions
adb shell cmd app_function list-app-functions | grep --after-context 10 com.example.appfunctionsplayground
```

If the package does not appear:

- Confirm the app is installed on Android 16+.
- Confirm `compileSdk` is 36 or higher.
- Rebuild after AppFunction signature changes.
- Check KSP output and Gradle build logs.
```

Create `docs/security-notes.md`:

```markdown
# Security Notes

This demo exposes narrow, non-destructive functions.

The first release avoids delete operations because destructive actions should require explicit in-app confirmation. Notes and reminders can contain personal data, so production apps should only expose data needed to satisfy a specific user request.

Callers outside the package need the relevant AppFunctions execution permission to discover and invoke functions. This project documents that boundary instead of bypassing it.
```

Create `docs/ui-vs-appfunction.md`:

```markdown
# UI vs AppFunction

The normal UI proves the app is useful without an agent. AppFunctions expose the same workflows to assistants.

| Task | UI flow | AppFunction flow |
| --- | --- | --- |
| Create a note | Open Notes, type title and content, tap Create | `createNote` |
| Search notes | Type query, tap Search | `searchNotes` |
| Create reminder | Open Reminders, type title, tap Create | `createReminder` |
| Generate checklist | Read notes manually and rewrite items | `generateChecklistFromNotes` |

The important design rule is shared data: items created by AppFunctions should appear in the UI because both paths use the same repositories.
```

- [ ] **Step 3: Commit docs**

Run:

```bash
git add README.md docs/kdoc-guide.md docs/adb-debugging.md docs/security-notes.md docs/ui-vs-appfunction.md
git commit -m "docs: add AppFunctions playground guide"
```

Expected: commit succeeds.

---

### Task 8: Final Verification And Release Polish

**Files:**
- Modify if needed: files touched by compile/test failures.

- [ ] **Step 1: Run unit tests**

Run:

```bash
./gradlew testDebugUnitTest
```

Expected: PASS.

- [ ] **Step 2: Run debug build**

Run:

```bash
./gradlew assembleDebug
```

Expected: PASS.

- [ ] **Step 3: Inspect generated AppFunctions artifacts**

Run:

```bash
find app/build/generated -iname '*AppFunction*' -o -iname '*appfunction*'
```

Expected: generated AppFunctions metadata or source artifacts are present after a successful KSP build.

- [ ] **Step 4: Check repository status**

Run:

```bash
git status --short
```

Expected: no uncommitted changes, unless a compile fix was made in this task.

- [ ] **Step 5: Commit final fixes if needed**

If verification required code or doc fixes, run:

```bash
git add .
git commit -m "chore: finalize AppFunctions playground"
```

Expected: commit succeeds only if there were changes.

---

## Self-Review

Spec coverage:

- Notes and Reminders UI: Task 6.
- Room persistence: Task 3 and Task 4.
- Five AppFunctions: Task 5.
- Agent-friendly KDoc: Task 5 and Task 7.
- ADB debugging docs: Task 7.
- Security docs: Task 7.
- UI vs AppFunction comparison: Task 7.
- Unit tests: Task 2, Task 3, and Task 8.
- Build verification: Task 5, Task 6, and Task 8.

Placeholder scan:

- No placeholder marker or intentionally incomplete implementation step is present.
- The only conditional item is final verification fixup, scoped to actual compile/test failures.

Type consistency:

- `NoteEntity`, `ReminderEntity`, `NoteRepository`, and `ReminderRepository` are introduced before UI and AppFunctions consume them.
- AppFunction DTO names are stable: `CreateNoteParams`, `NoteResult`, `CreateReminderParams`, `ReminderResult`, and `ChecklistResult`.
- Domain types are stable: `ChecklistSource`, `GeneratedChecklist`, `ChecklistGenerator`, and `TimeRange`.
