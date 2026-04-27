# Oh My Closet M1 Local Closet Skeleton Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the first runnable Android app slice: local closet CRUD, required garment metadata, favorites, filters, batch deletion, and home statistics without model inference or network calls.

**Architecture:** This plan creates a single-module native Android app with clear local boundaries: Room stores garment data, app-private file storage stores garment images, a repository mediates data access, and Compose renders Home/Add/Recommend navigation. M1 uses a generated sample garment image so local data flows work before camera, segmentation, weather, and recommendation modules are added in separate plans.

**Tech Stack:** Kotlin, Jetpack Compose, Room 2.8.4, Android Gradle Plugin 8.13.2, Gradle 8.13 wrapper, Kotlin 2.3.20, Compose BOM 2026.04.01, JDK 17.

---

## Scope Check

The approved MVP contains four independent implementation areas: local closet skeleton, segmentation, recommendation/weather, and insights polish. This plan implements only M1 because it produces working, testable software on its own. Separate plans should implement segmentation, recommendation/weather, and full insights after M1 is green.

## File Structure

Create these files:

- `settings.gradle.kts`: Gradle plugin repositories and root project name.
- `build.gradle.kts`: top-level Android, Kotlin, and kapt plugin versions.
- `gradle.properties`: AndroidX, Kotlin, and Gradle settings.
- `app/build.gradle.kts`: app module config and dependencies.
- `app/src/main/AndroidManifest.xml`: app entry point.
- `app/src/main/res/values/strings.xml`: app name.
- `app/src/main/res/values/themes.xml`: Activity launch theme.
- `app/src/main/java/li/imvanessa/ohmycloset/MainActivity.kt`: Activity entry point.
- `app/src/main/java/li/imvanessa/ohmycloset/OhMyClosetApp.kt`: app composition root.
- `app/src/main/java/li/imvanessa/ohmycloset/data/TagCodec.kt`: stable string encoding for sets.
- `app/src/main/java/li/imvanessa/ohmycloset/data/ClosetEntities.kt`: Room entities.
- `app/src/main/java/li/imvanessa/ohmycloset/data/ClosetDao.kt`: Room DAO.
- `app/src/main/java/li/imvanessa/ohmycloset/data/ClosetDatabase.kt`: Room database.
- `app/src/main/java/li/imvanessa/ohmycloset/domain/ClosetModels.kt`: domain models and constants.
- `app/src/main/java/li/imvanessa/ohmycloset/domain/GarmentValidator.kt`: required-field validation.
- `app/src/main/java/li/imvanessa/ohmycloset/domain/ClosetStatsCalculator.kt`: home overview calculation.
- `app/src/main/java/li/imvanessa/ohmycloset/storage/GarmentImageStorage.kt`: app-private image storage interface and implementation.
- `app/src/main/java/li/imvanessa/ohmycloset/storage/SampleGarmentImage.kt`: generated sample garment bitmap.
- `app/src/main/java/li/imvanessa/ohmycloset/data/ClosetRepository.kt`: repository interface and Room implementation.
- `app/src/main/java/li/imvanessa/ohmycloset/AppGraph.kt`: simple dependency container.
- `app/src/main/java/li/imvanessa/ohmycloset/ui/ClosetViewModel.kt`: screen state and actions.
- `app/src/main/java/li/imvanessa/ohmycloset/ui/ClosetScreens.kt`: Compose Home/Add/Recommend screens.
- `app/src/main/java/li/imvanessa/ohmycloset/ui/theme/Theme.kt`: Compose theme.
- `app/src/test/java/li/imvanessa/ohmycloset/data/TagCodecTest.kt`: encoding tests.
- `app/src/test/java/li/imvanessa/ohmycloset/domain/GarmentValidatorTest.kt`: validation tests.
- `app/src/test/java/li/imvanessa/ohmycloset/domain/ClosetStatsCalculatorTest.kt`: statistics tests.
- `app/src/androidTest/java/li/imvanessa/ohmycloset/data/ClosetDaoTest.kt`: Room DAO tests.
- `app/src/androidTest/java/li/imvanessa/ohmycloset/storage/GarmentImageStorageTest.kt`: image storage tests.
- `app/src/androidTest/java/li/imvanessa/ohmycloset/ui/ClosetFlowTest.kt`: Compose smoke flow tests.

Modify:

- `.gitignore`: keep Android build outputs and local SDK/credential files ignored.

## Task 0: Local Android Toolchain

**Files:**
- Modify: none
- Test: shell verification only

- [ ] **Step 1: Check current toolchain**

Run:

```bash
java -version
command -v gradle
command -v adb
test -d "$HOME/Library/Android/sdk" && find "$HOME/Library/Android/sdk" -maxdepth 2 -type d | sed -n '1,20p'
```

Expected in the current workspace before setup: Java, Gradle, adb, and Android SDK may be missing. Java was missing during plan writing.

- [ ] **Step 2: Install macOS prerequisites when missing**

Run:

```bash
brew install --cask temurin@17 android-studio
brew install gradle
```

Expected: Homebrew installs JDK 17, Android Studio, and a Gradle command capable of generating the project wrapper.

- [ ] **Step 3: Configure shell environment for this terminal**

Run:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
export ANDROID_HOME="$HOME/Library/Android/sdk"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/cmdline-tools/latest/bin:$PATH"
java -version
```

Expected: `java -version` reports a 17.x runtime.

- [ ] **Step 4: Install Android SDK pieces**

Run:

```bash
yes | "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" \
  "platforms;android-36" \
  "build-tools;35.0.0" \
  "platform-tools"
```

Expected: SDK platform 36, Build Tools 35.0.0, and platform-tools install successfully.

- [ ] **Step 5: Commit nothing**

No repository files change in this task.

## Task 1: Gradle Android Project Shell

**Files:**
- Create: `settings.gradle.kts`
- Create: `build.gradle.kts`
- Create: `gradle.properties`
- Create: `app/build.gradle.kts`
- Create: `app/src/main/AndroidManifest.xml`
- Create: `app/src/main/res/values/strings.xml`
- Create: `app/src/main/java/li/imvanessa/ohmycloset/MainActivity.kt`
- Create: `app/src/main/java/li/imvanessa/ohmycloset/OhMyClosetApp.kt`
- Create: `app/src/main/java/li/imvanessa/ohmycloset/ui/theme/Theme.kt`
- Modify: `.gitignore`

- [ ] **Step 1: Generate Gradle wrapper**

Run:

```bash
gradle wrapper --gradle-version 8.13 --distribution-type bin
```

Expected: `gradlew`, `gradlew.bat`, and `gradle/wrapper/*` are created.

- [ ] **Step 2: Write root build files**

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

rootProject.name = "OhMyCloset"
include(":app")
```

Create `build.gradle.kts`:

```kotlin
plugins {
    id("com.android.application") version "8.13.2" apply false
    id("org.jetbrains.kotlin.android") version "2.3.20" apply false
    id("org.jetbrains.kotlin.kapt") version "2.3.20" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.20" apply false
}
```

Create `gradle.properties`:

```properties
org.gradle.jvmargs=-Xmx4096m -Dfile.encoding=UTF-8
android.useAndroidX=true
android.nonTransitiveRClass=true
kotlin.code.style=official
```

- [ ] **Step 3: Write app Gradle file**

Create `app/build.gradle.kts`:

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.kapt")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "li.imvanessa.ohmycloset"
    compileSdk = 36

    defaultConfig {
        applicationId = "li.imvanessa.ohmycloset"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.04.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.10.0")

    implementation("androidx.room:room-runtime:2.8.4")
    implementation("androidx.room:room-ktx:2.8.4")
    kapt("androidx.room:room-compiler:2.8.4")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")

    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test:core:1.7.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.room:room-testing:2.8.4")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
```

- [ ] **Step 4: Write initial app files**

Create `app/src/main/res/values/strings.xml`:

```xml
<resources>
    <string name="app_name">Oh My Closet</string>
</resources>
```

Create `app/src/main/AndroidManifest.xml`:

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application
        android:allowBackup="true"
        android:label="@string/app_name"
        android:supportsRtl="true"
        android:theme="@style/AppTheme">
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

Create `app/src/main/res/values/themes.xml`:

```xml
<resources>
    <style name="AppTheme" parent="android:style/Theme.Material.Light.NoActionBar">
        <item name="android:windowNoTitle">true</item>
        <item name="android:windowActionBar">false</item>
        <item name="android:windowLightStatusBar">true</item>
        <item name="android:statusBarColor">#FAF7F1</item>
        <item name="android:navigationBarColor">#FFFCF6</item>
    </style>
</resources>
```

Create `app/src/main/java/li/imvanessa/ohmycloset/MainActivity.kt`:

```kotlin
package li.imvanessa.ohmycloset

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import li.imvanessa.ohmycloset.ui.theme.OhMyClosetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OhMyClosetTheme {
                OhMyClosetApp()
            }
        }
    }
}
```

Create `app/src/main/java/li/imvanessa/ohmycloset/OhMyClosetApp.kt`:

```kotlin
package li.imvanessa.ohmycloset

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun OhMyClosetApp() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("Oh My Closet")
    }
}
```

Create `app/src/main/java/li/imvanessa/ohmycloset/ui/theme/Theme.kt`:

```kotlin
package li.imvanessa.ohmycloset.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ClosetColors = lightColorScheme(
    primary = Color(0xFF2A2722),
    secondary = Color(0xFF746A5D),
    background = Color(0xFFFAF7F1),
    surface = Color(0xFFFFFCF6),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF211F1B),
    onSurface = Color(0xFF211F1B)
)

@Composable
fun OhMyClosetTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ClosetColors,
        content = content
    )
}
```

- [ ] **Step 5: Add Android ignores**

Ensure `.gitignore` contains:

```gitignore
.superpowers/
local.properties
*.jks
*.keystore
.gradle/
build/
captures/
.idea/
*.iml
app/build/
```

- [ ] **Step 6: Build shell**

Run:

```bash
./gradlew :app:assembleDebug
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 7: Commit**

Run:

```bash
git add settings.gradle.kts build.gradle.kts gradle.properties gradlew gradlew.bat gradle app .gitignore
git commit -m "chore: scaffold Android app shell"
```

## Task 2: Domain Models and Validation

**Files:**
- Create: `app/src/main/java/li/imvanessa/ohmycloset/domain/ClosetModels.kt`
- Create: `app/src/main/java/li/imvanessa/ohmycloset/domain/GarmentValidator.kt`
- Create: `app/src/test/java/li/imvanessa/ohmycloset/domain/GarmentValidatorTest.kt`

- [ ] **Step 1: Write failing validation tests**

Create `app/src/test/java/li/imvanessa/ohmycloset/domain/GarmentValidatorTest.kt`:

```kotlin
package li.imvanessa.ohmycloset.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GarmentValidatorTest {
    @Test
    fun validDraftHasNoErrors() {
        val draft = GarmentDraft(
            imagePath = "/tmp/sample.png",
            category = "Top",
            colors = setOf("White"),
            seasons = setOf("Spring"),
            formality = "Medium",
            styles = setOf("Clean"),
            scenes = setOf("Commute"),
            material = "Cotton",
            customTags = setOf("Interview"),
            isFavorite = true,
            note = "Crisp shirt"
        )

        assertTrue(GarmentValidator.validate(draft).isEmpty())
    }

    @Test
    fun missingRequiredFieldsReturnConcreteErrors() {
        val draft = GarmentDraft(
            imagePath = "",
            category = "",
            colors = emptySet(),
            seasons = emptySet(),
            formality = "",
            styles = emptySet(),
            scenes = emptySet(),
            material = null,
            customTags = emptySet(),
            isFavorite = false,
            note = null
        )

        assertEquals(
            listOf(
                ValidationError("imagePath", "Image is required"),
                ValidationError("category", "Category is required"),
                ValidationError("colors", "At least one color is required"),
                ValidationError("seasons", "At least one season is required"),
                ValidationError("formality", "Formality is required")
            ),
            GarmentValidator.validate(draft)
        )
    }
}
```

- [ ] **Step 2: Run tests and verify failure**

Run:

```bash
./gradlew :app:testDebugUnitTest --tests li.imvanessa.ohmycloset.domain.GarmentValidatorTest
```

Expected: compilation fails because `GarmentDraft`, `ValidationError`, and `GarmentValidator` are not defined.

- [ ] **Step 3: Write domain models and validator**

Create `app/src/main/java/li/imvanessa/ohmycloset/domain/ClosetModels.kt`:

```kotlin
package li.imvanessa.ohmycloset.domain

data class Garment(
    val id: Long,
    val imagePath: String,
    val category: String,
    val colors: Set<String>,
    val seasons: Set<String>,
    val formality: String,
    val styles: Set<String> = emptySet(),
    val scenes: Set<String> = emptySet(),
    val material: String? = null,
    val customTags: Set<String> = emptySet(),
    val isFavorite: Boolean = false,
    val note: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)

data class GarmentDraft(
    val imagePath: String,
    val category: String,
    val colors: Set<String>,
    val seasons: Set<String>,
    val formality: String,
    val styles: Set<String>,
    val scenes: Set<String>,
    val material: String?,
    val customTags: Set<String>,
    val isFavorite: Boolean,
    val note: String?
)

data class ValidationError(
    val field: String,
    val message: String
)

object SystemTags {
    val categories = listOf("Top", "Bottom", "Outerwear", "Dress", "Shoes", "Bag", "Accessory")
    val colors = listOf("Black", "White", "Gray", "Blue", "Navy", "Brown", "Beige", "Green", "Red")
    val seasons = listOf("Spring", "Summer", "Autumn", "Winter")
    val formalities = listOf("Low", "Medium", "High")
    val styles = listOf("Clean", "Casual", "Business", "Sport", "Minimal", "Bright")
    val scenes = listOf("Commute", "Date", "Sport", "Travel", "Interview", "Formal", "Daily")
}
```

Create `app/src/main/java/li/imvanessa/ohmycloset/domain/GarmentValidator.kt`:

```kotlin
package li.imvanessa.ohmycloset.domain

object GarmentValidator {
    fun validate(draft: GarmentDraft): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()

        if (draft.imagePath.isBlank()) {
            errors += ValidationError("imagePath", "Image is required")
        }
        if (draft.category.isBlank()) {
            errors += ValidationError("category", "Category is required")
        }
        if (draft.colors.isEmpty()) {
            errors += ValidationError("colors", "At least one color is required")
        }
        if (draft.seasons.isEmpty()) {
            errors += ValidationError("seasons", "At least one season is required")
        }
        if (draft.formality.isBlank()) {
            errors += ValidationError("formality", "Formality is required")
        }

        return errors
    }
}
```

- [ ] **Step 4: Run tests and verify pass**

Run:

```bash
./gradlew :app:testDebugUnitTest --tests li.imvanessa.ohmycloset.domain.GarmentValidatorTest
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 5: Commit**

Run:

```bash
git add app/src/main/java/li/imvanessa/ohmycloset/domain app/src/test/java/li/imvanessa/ohmycloset/domain
git commit -m "feat: add garment domain validation"
```

## Task 3: Tag Encoding and Statistics

**Files:**
- Create: `app/src/main/java/li/imvanessa/ohmycloset/data/TagCodec.kt`
- Create: `app/src/main/java/li/imvanessa/ohmycloset/domain/ClosetStatsCalculator.kt`
- Create: `app/src/test/java/li/imvanessa/ohmycloset/data/TagCodecTest.kt`
- Create: `app/src/test/java/li/imvanessa/ohmycloset/domain/ClosetStatsCalculatorTest.kt`

- [ ] **Step 1: Write failing tests**

Create `app/src/test/java/li/imvanessa/ohmycloset/data/TagCodecTest.kt`:

```kotlin
package li.imvanessa.ohmycloset.data

import org.junit.Assert.assertEquals
import org.junit.Test

class TagCodecTest {
    @Test
    fun encodesSortedDistinctTags() {
        assertEquals("Blue|White", TagCodec.encode(setOf("White", "Blue", "White")))
    }

    @Test
    fun decodesBlankAsEmptySet() {
        assertEquals(emptySet<String>(), TagCodec.decode(""))
    }

    @Test
    fun trimsAndDropsBlankTags() {
        assertEquals(setOf("Blue", "White"), TagCodec.decode(" Blue | | White "))
    }
}
```

Create `app/src/test/java/li/imvanessa/ohmycloset/domain/ClosetStatsCalculatorTest.kt`:

```kotlin
package li.imvanessa.ohmycloset.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ClosetStatsCalculatorTest {
    @Test
    fun calculatesCountsAndDistributions() {
        val garments = listOf(
            garment(id = 1, category = "Top", colors = setOf("White"), seasons = setOf("Spring"), favorite = true),
            garment(id = 2, category = "Top", colors = setOf("Blue"), seasons = setOf("Spring"), favorite = false),
            garment(id = 3, category = "Shoes", colors = setOf("White"), seasons = setOf("Autumn"), favorite = true)
        )

        val stats = ClosetStatsCalculator.calculate(garments)

        assertEquals(3, stats.garmentCount)
        assertEquals(2, stats.favoriteCount)
        assertEquals(mapOf("Top" to 2, "Shoes" to 1), stats.categoryCounts)
        assertEquals(mapOf("White" to 2, "Blue" to 1), stats.colorCounts)
        assertEquals(mapOf("Spring" to 2, "Autumn" to 1), stats.seasonCounts)
        assertEquals("Outerwear is underrepresented in this closet.", stats.organizationSuggestion)
    }

    private fun garment(
        id: Long,
        category: String,
        colors: Set<String>,
        seasons: Set<String>,
        favorite: Boolean
    ) = Garment(
        id = id,
        imagePath = "/tmp/$id.png",
        category = category,
        colors = colors,
        seasons = seasons,
        formality = "Medium",
        isFavorite = favorite,
        createdAt = id,
        updatedAt = id
    )
}
```

- [ ] **Step 2: Run tests and verify failure**

Run:

```bash
./gradlew :app:testDebugUnitTest --tests li.imvanessa.ohmycloset.data.TagCodecTest --tests li.imvanessa.ohmycloset.domain.ClosetStatsCalculatorTest
```

Expected: compilation fails because `TagCodec`, `ClosetStatsCalculator`, and `ClosetStats` are missing.

- [ ] **Step 3: Implement encoding and stats**

Create `app/src/main/java/li/imvanessa/ohmycloset/data/TagCodec.kt`:

```kotlin
package li.imvanessa.ohmycloset.data

object TagCodec {
    fun encode(values: Set<String>): String =
        values.map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()
            .joinToString("|")

    fun decode(value: String): Set<String> =
        value.split("|")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
}
```

Create `app/src/main/java/li/imvanessa/ohmycloset/domain/ClosetStatsCalculator.kt`:

```kotlin
package li.imvanessa.ohmycloset.domain

data class ClosetStats(
    val garmentCount: Int,
    val favoriteCount: Int,
    val categoryCounts: Map<String, Int>,
    val colorCounts: Map<String, Int>,
    val seasonCounts: Map<String, Int>,
    val organizationSuggestion: String
)

object ClosetStatsCalculator {
    fun calculate(garments: List<Garment>): ClosetStats {
        val categoryCounts = garments.groupingBy { it.category }.eachCount()
        val colorCounts = garments.flatMap { it.colors }.groupingBy { it }.eachCount()
        val seasonCounts = garments.flatMap { it.seasons }.groupingBy { it }.eachCount()

        return ClosetStats(
            garmentCount = garments.size,
            favoriteCount = garments.count { it.isFavorite },
            categoryCounts = categoryCounts,
            colorCounts = colorCounts,
            seasonCounts = seasonCounts,
            organizationSuggestion = suggestion(categoryCounts)
        )
    }

    private fun suggestion(categoryCounts: Map<String, Int>): String {
        val importantCategories = listOf("Top", "Bottom", "Outerwear", "Shoes")
        val missing = importantCategories.firstOrNull { categoryCounts.getOrDefault(it, 0) == 0 }
        return if (missing != null) {
            "$missing is underrepresented in this closet."
        } else {
            "Core categories are balanced enough for basic outfit planning."
        }
    }
}
```

- [ ] **Step 4: Run tests and verify pass**

Run:

```bash
./gradlew :app:testDebugUnitTest --tests li.imvanessa.ohmycloset.data.TagCodecTest --tests li.imvanessa.ohmycloset.domain.ClosetStatsCalculatorTest
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 5: Commit**

Run:

```bash
git add app/src/main/java/li/imvanessa/ohmycloset/data/TagCodec.kt app/src/main/java/li/imvanessa/ohmycloset/domain/ClosetStatsCalculator.kt app/src/test/java/li/imvanessa/ohmycloset
git commit -m "feat: add closet tag stats"
```

## Task 4: Room Schema and DAO

**Files:**
- Create: `app/src/main/java/li/imvanessa/ohmycloset/data/ClosetEntities.kt`
- Create: `app/src/main/java/li/imvanessa/ohmycloset/data/ClosetDao.kt`
- Create: `app/src/main/java/li/imvanessa/ohmycloset/data/ClosetDatabase.kt`
- Create: `app/src/androidTest/java/li/imvanessa/ohmycloset/data/ClosetDaoTest.kt`

- [ ] **Step 1: Write failing DAO test**

Create `app/src/androidTest/java/li/imvanessa/ohmycloset/data/ClosetDaoTest.kt`:

```kotlin
package li.imvanessa.ohmycloset.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ClosetDaoTest {
    private lateinit var database: ClosetDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, ClosetDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertsUpdatesAndDeletesGarments() = runBlocking {
        val dao = database.closetDao()
        val id = dao.insertGarment(entity(category = "Top", favorite = false))

        assertEquals(1, dao.observeGarments().first().size)

        dao.updateFavorite(id, true, updatedAt = 20L)
        assertEquals(true, dao.observeGarments().first().first().isFavorite)

        dao.deleteGarments(listOf(id))
        assertEquals(emptyList<GarmentEntity>(), dao.observeGarments().first())
    }

    private fun entity(category: String, favorite: Boolean) = GarmentEntity(
        imagePath = "/tmp/sample.png",
        category = category,
        colors = "White",
        seasons = "Spring",
        formality = "Medium",
        styles = "",
        scenes = "",
        material = null,
        customTags = "",
        isFavorite = favorite,
        note = null,
        createdAt = 10L,
        updatedAt = 10L
    )
}
```

- [ ] **Step 2: Run test and verify failure**

Run:

```bash
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=li.imvanessa.ohmycloset.data.ClosetDaoTest
```

Expected: compilation fails because Room database files are missing. If no emulator or device is connected, start an emulator from Android Studio Device Manager and rerun.

- [ ] **Step 3: Implement Room schema**

Create `app/src/main/java/li/imvanessa/ohmycloset/data/ClosetEntities.kt`:

```kotlin
package li.imvanessa.ohmycloset.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "garments")
data class GarmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val imagePath: String,
    val category: String,
    val colors: String,
    val seasons: String,
    val formality: String,
    val styles: String,
    val scenes: String,
    val material: String?,
    val customTags: String,
    val isFavorite: Boolean,
    val note: String?,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "outfits")
data class OutfitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val garmentIds: String,
    val recommendationSnapshot: String,
    val isFavorite: Boolean,
    val createdAt: Long,
    val lastWornAt: Long?,
    val wearCount: Int
)

@Entity(tableName = "wear_logs")
data class WearLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val outfitId: Long,
    val garmentIds: String,
    val wornAt: Long,
    val weatherSnapshot: String?,
    val scene: String?,
    val note: String?
)
```

Create `app/src/main/java/li/imvanessa/ohmycloset/data/ClosetDao.kt`:

```kotlin
package li.imvanessa.ohmycloset.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ClosetDao {
    @Query("SELECT * FROM garments ORDER BY createdAt DESC")
    fun observeGarments(): Flow<List<GarmentEntity>>

    @Query("SELECT * FROM garments WHERE id IN (:ids)")
    suspend fun getGarmentsByIds(ids: List<Long>): List<GarmentEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertGarment(entity: GarmentEntity): Long

    @Query("UPDATE garments SET isFavorite = :isFavorite, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean, updatedAt: Long)

    @Query("DELETE FROM garments WHERE id IN (:ids)")
    suspend fun deleteGarments(ids: List<Long>)

    @Query("DELETE FROM outfits WHERE garmentIds LIKE '%' || :encodedId || '%'")
    suspend fun deleteOutfitsContaining(encodedId: String)

    @Query("DELETE FROM wear_logs WHERE garmentIds LIKE '%' || :encodedId || '%'")
    suspend fun deleteWearLogsContaining(encodedId: String)
}
```

Create `app/src/main/java/li/imvanessa/ohmycloset/data/ClosetDatabase.kt`:

```kotlin
package li.imvanessa.ohmycloset.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [GarmentEntity::class, OutfitEntity::class, WearLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ClosetDatabase : RoomDatabase() {
    abstract fun closetDao(): ClosetDao
}
```

- [ ] **Step 4: Run DAO test and verify pass**

Run:

```bash
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=li.imvanessa.ohmycloset.data.ClosetDaoTest
```

Expected with connected emulator or device: `BUILD SUCCESSFUL`.

- [ ] **Step 5: Commit**

Run:

```bash
git add app/src/main/java/li/imvanessa/ohmycloset/data/ClosetEntities.kt app/src/main/java/li/imvanessa/ohmycloset/data/ClosetDao.kt app/src/main/java/li/imvanessa/ohmycloset/data/ClosetDatabase.kt app/src/androidTest/java/li/imvanessa/ohmycloset/data/ClosetDaoTest.kt
git commit -m "feat: add closet Room schema"
```

## Task 5: Image Storage and Repository

**Files:**
- Create: `app/src/main/java/li/imvanessa/ohmycloset/storage/GarmentImageStorage.kt`
- Create: `app/src/main/java/li/imvanessa/ohmycloset/storage/SampleGarmentImage.kt`
- Create: `app/src/main/java/li/imvanessa/ohmycloset/data/ClosetRepository.kt`
- Create: `app/src/androidTest/java/li/imvanessa/ohmycloset/storage/GarmentImageStorageTest.kt`

- [ ] **Step 1: Write failing image storage test**

Create `app/src/androidTest/java/li/imvanessa/ohmycloset/storage/GarmentImageStorageTest.kt`:

```kotlin
package li.imvanessa.ohmycloset.storage

import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GarmentImageStorageTest {
    @Test
    fun savesAndDeletesPng() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val storage = FileGarmentImageStorage(context)
        val bitmap = Bitmap.createBitmap(12, 12, Bitmap.Config.ARGB_8888)

        val path = storage.saveBitmap(bitmap)
        assertTrue(java.io.File(path).exists())

        storage.delete(path)
        assertFalse(java.io.File(path).exists())
    }
}
```

- [ ] **Step 2: Run test and verify failure**

Run:

```bash
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=li.imvanessa.ohmycloset.storage.GarmentImageStorageTest
```

Expected: compilation fails because `FileGarmentImageStorage` does not exist. If no emulator or device is connected, start an emulator from Android Studio Device Manager and rerun.

- [ ] **Step 3: Implement image storage and sample bitmap**

Create `app/src/main/java/li/imvanessa/ohmycloset/storage/GarmentImageStorage.kt`:

```kotlin
package li.imvanessa.ohmycloset.storage

import android.content.Context
import android.graphics.Bitmap
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

interface GarmentImageStorage {
    fun saveBitmap(bitmap: Bitmap): String
    fun delete(path: String)
}

class FileGarmentImageStorage(
    context: Context
) : GarmentImageStorage {
    private val directory = File(context.filesDir, "garments").apply { mkdirs() }

    override fun saveBitmap(bitmap: Bitmap): String {
        val file = File(directory, "${UUID.randomUUID()}.png")
        FileOutputStream(file).use { output ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
        }
        return file.absolutePath
    }

    override fun delete(path: String) {
        File(path).delete()
    }
}
```

Create `app/src/main/java/li/imvanessa/ohmycloset/storage/SampleGarmentImage.kt`:

```kotlin
package li.imvanessa.ohmycloset.storage

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path

object SampleGarmentImage {
    fun create(): Bitmap {
        val bitmap = Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val shirt = Path().apply {
            moveTo(150f, 130f)
            lineTo(215f, 95f)
            lineTo(256f, 140f)
            lineTo(297f, 95f)
            lineTo(362f, 130f)
            lineTo(410f, 220f)
            lineTo(344f, 250f)
            lineTo(344f, 405f)
            lineTo(168f, 405f)
            lineTo(168f, 250f)
            lineTo(102f, 220f)
            close()
        }

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(238, 241, 245)
            style = Paint.Style.FILL
        }
        canvas.drawPath(shirt, paint)

        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(80, 86, 96)
            style = Paint.Style.STROKE
            strokeWidth = 8f
        }
        canvas.drawPath(shirt, stroke)

        return bitmap
    }
}
```

- [ ] **Step 4: Implement repository**

Create `app/src/main/java/li/imvanessa/ohmycloset/data/ClosetRepository.kt`:

```kotlin
package li.imvanessa.ohmycloset.data

import li.imvanessa.ohmycloset.domain.Garment
import li.imvanessa.ohmycloset.domain.GarmentDraft
import li.imvanessa.ohmycloset.domain.GarmentValidator
import li.imvanessa.ohmycloset.storage.GarmentImageStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface ClosetRepository {
    fun observeGarments(): Flow<List<Garment>>
    suspend fun addGarment(draft: GarmentDraft): Long
    suspend fun setFavorite(id: Long, isFavorite: Boolean)
    suspend fun deleteGarments(ids: Set<Long>)
}

class RoomClosetRepository(
    private val dao: ClosetDao,
    private val imageStorage: GarmentImageStorage,
    private val clock: () -> Long = { System.currentTimeMillis() }
) : ClosetRepository {
    override fun observeGarments(): Flow<List<Garment>> =
        dao.observeGarments().map { entities -> entities.map { it.toDomain() } }

    override suspend fun addGarment(draft: GarmentDraft): Long {
        val errors = GarmentValidator.validate(draft)
        require(errors.isEmpty()) { errors.joinToString { it.message } }
        val now = clock()
        return dao.insertGarment(draft.toEntity(now))
    }

    override suspend fun setFavorite(id: Long, isFavorite: Boolean) {
        dao.updateFavorite(id, isFavorite, clock())
    }

    override suspend fun deleteGarments(ids: Set<Long>) {
        val garments = dao.getGarmentsByIds(ids.toList())
        garments.forEach { garment ->
            imageStorage.delete(garment.imagePath)
            val token = "|${garment.id}|"
            dao.deleteOutfitsContaining(token)
            dao.deleteWearLogsContaining(token)
        }
        dao.deleteGarments(ids.toList())
    }
}

private fun GarmentDraft.toEntity(now: Long): GarmentEntity =
    GarmentEntity(
        imagePath = imagePath,
        category = category,
        colors = TagCodec.encode(colors),
        seasons = TagCodec.encode(seasons),
        formality = formality,
        styles = TagCodec.encode(styles),
        scenes = TagCodec.encode(scenes),
        material = material,
        customTags = TagCodec.encode(customTags),
        isFavorite = isFavorite,
        note = note,
        createdAt = now,
        updatedAt = now
    )

private fun GarmentEntity.toDomain(): Garment =
    Garment(
        id = id,
        imagePath = imagePath,
        category = category,
        colors = TagCodec.decode(colors),
        seasons = TagCodec.decode(seasons),
        formality = formality,
        styles = TagCodec.decode(styles),
        scenes = TagCodec.decode(scenes),
        material = material,
        customTags = TagCodec.decode(customTags),
        isFavorite = isFavorite,
        note = note,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
```

- [ ] **Step 5: Run tests**

Run:

```bash
./gradlew :app:testDebugUnitTest
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 6: Commit**

Run:

```bash
git add app/src/main/java/li/imvanessa/ohmycloset/storage app/src/main/java/li/imvanessa/ohmycloset/data/ClosetRepository.kt app/src/androidTest/java/li/imvanessa/ohmycloset/storage
git commit -m "feat: add garment image storage"
```

## Task 6: App Graph and ViewModel State

**Files:**
- Create: `app/src/main/java/li/imvanessa/ohmycloset/AppGraph.kt`
- Create: `app/src/main/java/li/imvanessa/ohmycloset/ui/ClosetViewModel.kt`

- [ ] **Step 1: Write dependency container**

Create `app/src/main/java/li/imvanessa/ohmycloset/AppGraph.kt`:

```kotlin
package li.imvanessa.ohmycloset

import android.content.Context
import androidx.room.Room
import li.imvanessa.ohmycloset.data.ClosetDatabase
import li.imvanessa.ohmycloset.data.ClosetRepository
import li.imvanessa.ohmycloset.data.RoomClosetRepository
import li.imvanessa.ohmycloset.storage.FileGarmentImageStorage

object AppGraph {
    @Volatile private var repository: ClosetRepository? = null

    fun closetRepository(context: Context): ClosetRepository =
        repository ?: synchronized(this) {
            repository ?: buildRepository(context.applicationContext).also { repository = it }
        }

    private fun buildRepository(context: Context): ClosetRepository {
        val database = Room.databaseBuilder(
            context,
            ClosetDatabase::class.java,
            "oh_my_closet.db"
        ).build()

        return RoomClosetRepository(
            dao = database.closetDao(),
            imageStorage = FileGarmentImageStorage(context)
        )
    }
}
```

- [ ] **Step 2: Write ViewModel**

Create `app/src/main/java/li/imvanessa/ohmycloset/ui/ClosetViewModel.kt`:

```kotlin
package li.imvanessa.ohmycloset.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import li.imvanessa.ohmycloset.data.ClosetRepository
import li.imvanessa.ohmycloset.domain.ClosetStats
import li.imvanessa.ohmycloset.domain.ClosetStatsCalculator
import li.imvanessa.ohmycloset.domain.Garment
import li.imvanessa.ohmycloset.domain.GarmentDraft
import li.imvanessa.ohmycloset.domain.SystemTags
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ClosetUiState(
    val garments: List<Garment> = emptyList(),
    val selectedIds: Set<Long> = emptySet(),
    val categoryFilter: String? = null,
    val favoriteOnly: Boolean = false,
    val stats: ClosetStats = ClosetStatsCalculator.calculate(emptyList())
) {
    val visibleGarments: List<Garment> =
        garments.filter { garment ->
            (categoryFilter == null || garment.category == categoryFilter) &&
                (!favoriteOnly || garment.isFavorite)
        }
}

class ClosetViewModel(
    private val repository: ClosetRepository
) : ViewModel() {
    private val selectedIds = MutableStateFlow(emptySet<Long>())
    private val categoryFilter = MutableStateFlow<String?>(null)
    private val favoriteOnly = MutableStateFlow(false)

    val uiState: StateFlow<ClosetUiState> =
        combine(repository.observeGarments(), selectedIds, categoryFilter, favoriteOnly) { garments, selected, category, favorites ->
            ClosetUiState(
                garments = garments,
                selectedIds = selected,
                categoryFilter = category,
                favoriteOnly = favorites,
                stats = ClosetStatsCalculator.calculate(garments)
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ClosetUiState())

    fun addSampleGarment(imagePath: String) {
        viewModelScope.launch {
            repository.addGarment(
                GarmentDraft(
                    imagePath = imagePath,
                    category = "Top",
                    colors = setOf("White"),
                    seasons = setOf("Spring"),
                    formality = "Medium",
                    styles = setOf("Clean"),
                    scenes = setOf("Commute"),
                    material = "Cotton",
                    customTags = emptySet(),
                    isFavorite = false,
                    note = "Sample garment"
                )
            )
        }
    }

    fun setCategoryFilter(category: String?) {
        categoryFilter.value = category
    }

    fun setFavoriteOnly(value: Boolean) {
        favoriteOnly.value = value
    }

    fun toggleSelection(id: Long) {
        selectedIds.value = if (id in selectedIds.value) {
            selectedIds.value - id
        } else {
            selectedIds.value + id
        }
    }

    fun toggleFavorite(garment: Garment) {
        viewModelScope.launch {
            repository.setFavorite(garment.id, !garment.isFavorite)
        }
    }

    fun deleteSelected() {
        viewModelScope.launch {
            repository.deleteGarments(selectedIds.value)
            selectedIds.value = emptySet()
        }
    }
}

class ClosetViewModelFactory(
    private val repository: ClosetRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ClosetViewModel(repository) as T
    }
}
```

- [ ] **Step 3: Build**

Run:

```bash
./gradlew :app:assembleDebug
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 4: Commit**

Run:

```bash
git add app/src/main/java/li/imvanessa/ohmycloset/AppGraph.kt app/src/main/java/li/imvanessa/ohmycloset/ui/ClosetViewModel.kt
git commit -m "feat: add closet view model state"
```

## Task 7: Compose Home/Add/Recommend UI

**Files:**
- Modify: `app/src/main/java/li/imvanessa/ohmycloset/OhMyClosetApp.kt`
- Create: `app/src/main/java/li/imvanessa/ohmycloset/ui/ClosetScreens.kt`

- [ ] **Step 1: Write Compose screens**

Create `app/src/main/java/li/imvanessa/ohmycloset/ui/ClosetScreens.kt`:

```kotlin
package li.imvanessa.ohmycloset.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import li.imvanessa.ohmycloset.domain.Garment
import li.imvanessa.ohmycloset.domain.SystemTags

enum class ClosetTab {
    Home,
    Add,
    Recommend
}

@Composable
fun ClosetScaffold(
    state: ClosetUiState,
    onAddSample: () -> Unit,
    onCategoryFilter: (String?) -> Unit,
    onFavoriteOnly: (Boolean) -> Unit,
    onToggleSelection: (Long) -> Unit,
    onToggleFavorite: (Garment) -> Unit,
    onDeleteSelected: () -> Unit
) {
    var tab by remember { mutableStateOf(ClosetTab.Home) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == ClosetTab.Home,
                    onClick = { tab = ClosetTab.Home },
                    icon = { Text("⌂") },
                    label = { Text("首页") }
                )
                NavigationBarItem(
                    selected = tab == ClosetTab.Add,
                    onClick = { tab = ClosetTab.Add },
                    icon = {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("+", color = MaterialTheme.colorScheme.onPrimary)
                        }
                    },
                    label = { Text("录入") }
                )
                NavigationBarItem(
                    selected = tab == ClosetTab.Recommend,
                    onClick = { tab = ClosetTab.Recommend },
                    icon = { Text("★") },
                    label = { Text("推荐") }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (tab) {
                ClosetTab.Home -> HomeScreen(
                    state = state,
                    onCategoryFilter = onCategoryFilter,
                    onFavoriteOnly = onFavoriteOnly,
                    onToggleSelection = onToggleSelection,
                    onToggleFavorite = onToggleFavorite,
                    onDeleteSelected = onDeleteSelected
                )
                ClosetTab.Add -> AddScreen(onAddSample = onAddSample)
                ClosetTab.Recommend -> RecommendScreen()
            }
        }
    }
}

@Composable
private fun HomeScreen(
    state: ClosetUiState,
    onCategoryFilter: (String?) -> Unit,
    onFavoriteOnly: (Boolean) -> Unit,
    onToggleSelection: (Long) -> Unit,
    onToggleFavorite: (Garment) -> Unit,
    onDeleteSelected: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text("我的衣橱", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        StatsOverview(state)
        Spacer(Modifier.height(12.dp))
        FilterRow(state, onCategoryFilter, onFavoriteOnly)
        Spacer(Modifier.height(12.dp))
        if (state.selectedIds.isNotEmpty()) {
            Button(
                onClick = onDeleteSelected,
                modifier = Modifier.testTag("delete-selected")
            ) {
                Text("删除已选 ${state.selectedIds.size} 件")
            }
            Spacer(Modifier.height(8.dp))
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(state.visibleGarments, key = { it.id }) { garment ->
                GarmentCard(
                    garment = garment,
                    selected = garment.id in state.selectedIds,
                    onToggleSelection = onToggleSelection,
                    onToggleFavorite = onToggleFavorite
                )
            }
        }
    }
}

@Composable
private fun StatsOverview(state: ClosetUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCell("衣物总数", state.stats.garmentCount.toString(), Modifier.weight(1f))
            StatCell("收藏", state.stats.favoriteCount.toString(), Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Text(state.stats.organizationSuggestion, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun StatCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun FilterRow(
    state: ClosetUiState,
    onCategoryFilter: (String?) -> Unit,
    onFavoriteOnly: (Boolean) -> Unit
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = state.categoryFilter == null,
            onClick = { onCategoryFilter(null) },
            label = { Text("全部") }
        )
        SystemTags.categories.forEach { category ->
            FilterChip(
                selected = state.categoryFilter == category,
                onClick = { onCategoryFilter(category) },
                label = { Text(category) }
            )
        }
        FilterChip(
            selected = state.favoriteOnly,
            onClick = { onFavoriteOnly(!state.favoriteOnly) },
            label = { Text("收藏") }
        )
    }
}

@Composable
private fun GarmentCard(
    garment: Garment,
    selected: Boolean,
    onToggleSelection: (Long) -> Unit,
    onToggleFavorite: (Garment) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("garment-card")
            .clickable { onToggleSelection(garment.id) },
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(Modifier.padding(10.dp)) {
            val bitmap = remember(garment.imagePath) { BitmapFactory.decodeFile(garment.imagePath) }
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = garment.category,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(androidx.compose.ui.graphics.Color.White)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(garment.category, fontWeight = FontWeight.Bold)
            Text("${garment.colors.joinToString()} · ${garment.seasons.joinToString()} · ${garment.formality}")
            Text(
                if (garment.isFavorite) "已收藏" else "收藏",
                modifier = Modifier
                    .testTag("favorite-action")
                    .clickable { onToggleFavorite(garment) },
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun AddScreen(onAddSample: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("录入衣物", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text("M1 使用本地生成的样衣图片跑通衣橱数据闭环。")
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onAddSample,
            modifier = Modifier.testTag("add-sample")
        ) {
            Text("添加一件样衣")
        }
    }
}

@Composable
private fun RecommendScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text("推荐", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text("搭配推荐、天气和穿着记录将在后续里程碑接入。")
    }
}
```

- [ ] **Step 2: Wire app composition root**

Replace `app/src/main/java/li/imvanessa/ohmycloset/OhMyClosetApp.kt` with:

```kotlin
package li.imvanessa.ohmycloset

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import li.imvanessa.ohmycloset.storage.SampleGarmentImage
import li.imvanessa.ohmycloset.ui.ClosetScaffold
import li.imvanessa.ohmycloset.ui.ClosetViewModel
import li.imvanessa.ohmycloset.ui.ClosetViewModelFactory
import li.imvanessa.ohmycloset.storage.FileGarmentImageStorage

@Composable
fun OhMyClosetApp() {
    val context = LocalContext.current
    val repository = AppGraph.closetRepository(context)
    val viewModel: ClosetViewModel = viewModel(factory = ClosetViewModelFactory(repository))
    val state by viewModel.uiState.collectAsState()
    val imageStorage = remember(context) { FileGarmentImageStorage(context) }

    ClosetScaffold(
        state = state,
        onAddSample = {
            val imagePath = imageStorage.saveBitmap(SampleGarmentImage.create())
            viewModel.addSampleGarment(imagePath)
        },
        onCategoryFilter = viewModel::setCategoryFilter,
        onFavoriteOnly = viewModel::setFavoriteOnly,
        onToggleSelection = viewModel::toggleSelection,
        onToggleFavorite = viewModel::toggleFavorite,
        onDeleteSelected = viewModel::deleteSelected
    )
}
```

- [ ] **Step 3: Build**

Run:

```bash
./gradlew :app:assembleDebug
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 4: Commit**

Run:

```bash
git add app/src/main/java/li/imvanessa/ohmycloset/OhMyClosetApp.kt app/src/main/java/li/imvanessa/ohmycloset/ui/ClosetScreens.kt
git commit -m "feat: add local closet screens"
```

## Task 8: UI Smoke Tests and Final Verification

**Files:**
- Create: `app/src/androidTest/java/li/imvanessa/ohmycloset/ui/ClosetFlowTest.kt`

- [ ] **Step 1: Write Compose smoke test**

Create `app/src/androidTest/java/li/imvanessa/ohmycloset/ui/ClosetFlowTest.kt`:

```kotlin
package li.imvanessa.ohmycloset.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import li.imvanessa.ohmycloset.MainActivity
import org.junit.Rule
import org.junit.Test

class ClosetFlowTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun addSampleFavoriteFilterAndDeleteFlowIsReachable() {
        compose.onNodeWithText("录入").performClick()
        compose.onNodeWithTag("add-sample").performClick()

        compose.onNodeWithText("首页").performClick()
        compose.onNodeWithText("我的衣橱").assertIsDisplayed()
        compose.onNodeWithText("Top").assertIsDisplayed()

        compose.onAllNodesWithTag("favorite-action").onFirst().performClick()
        compose.onNodeWithText("已收藏").assertIsDisplayed()

        compose.onAllNodesWithTag("garment-card").onFirst().performClick()
        compose.onNodeWithTag("delete-selected").performClick()
        compose.onNodeWithText("衣物总数").assertIsDisplayed()
    }
}
```

- [ ] **Step 2: Run full local unit tests**

Run:

```bash
./gradlew :app:testDebugUnitTest
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 3: Run instrumentation tests**

Run:

```bash
./gradlew :app:connectedDebugAndroidTest
```

Expected with connected emulator or device: `BUILD SUCCESSFUL`.

- [ ] **Step 4: Build debug APK**

Run:

```bash
./gradlew :app:assembleDebug
```

Expected: `BUILD SUCCESSFUL` and debug APK at `app/build/outputs/apk/debug/app-debug.apk`.

- [ ] **Step 5: Commit**

Run:

```bash
git add app/src/androidTest/java/li/imvanessa/ohmycloset/ui/ClosetFlowTest.kt
git commit -m "test: cover local closet smoke flow"
```

## Final M1 Acceptance Check

Run:

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
git status --short --ignored
```

Expected:

- Unit tests pass.
- Debug APK builds.
- `git status --short --ignored` shows no uncommitted tracked files.
- `.superpowers/` may appear only as ignored output.

Run with emulator when available:

```bash
./gradlew :app:connectedDebugAndroidTest
```

Expected:

- DAO and Compose smoke tests pass on a connected emulator or Android device.

## Spec Coverage Review

Covered by this plan:

- Native Android app shell.
- Home/Add/Recommend navigation.
- Room schema.
- Local image storage abstraction.
- Create garment from generated sample image.
- Required metadata via `GarmentDraft` and validation.
- Favorite, filter, batch select, and delete.
- First home statistics from local garment data.
- No network dependency.

Covered by separate plans:

- Camera/gallery input.
- TFLite segmentation.
- White-background candidate confirmation.
- Manual crop fallback.
- Weather through QWeather.
- Local recommendation rules.
- Outfit favorites.
- Wear logging.
- Full usage insights.

## References

- Android Gradle Plugin 8.13.0 compatibility: https://developer.android.com/build/releases/agp-8-13-0-release-notes
- Kotlin 2.3.20 Gradle compatibility: https://kotlinlang.org/docs/whatsnew2320.html
- Compose April 2026 BOM: https://developer.android.com/blog/posts/whats-new-in-the-jetpack-compose-april-26-release
- Room 2.8.4 dependency guidance: https://developer.android.com/jetpack/androidx/releases/room
