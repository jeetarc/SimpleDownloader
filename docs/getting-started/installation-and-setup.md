# Installation

SimpleDownloader is available through [JitPack](https://jitpack.io/).

## 1. Add the JitPack repository

In your project's `settings.gradle` or `settings.gradle.kts`, add JitPack to `dependencyResolutionManagement.repositories`.

=== "Groovy"

    ```groovy
    dependencyResolutionManagement {
        repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
        repositories {
            google()
            mavenCentral()
            maven { url 'https://jitpack.io' } // add this
        }
    }
    ```

=== "Kotlin"

    ```kotlin
    dependencyResolutionManagement {
        repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
        repositories {
            google()
            mavenCentral()
            maven("https://jitpack.io") // add this
        }
    }
    ```

## 2. Add the dependency

In your app module's `build.gradle` or `build.gradle.kts`, add:

=== "Groovy"

    ```groovy
    dependencies {
        implementation 'com.github.jeetarc:SimpleDownloader:1.1.0'
    }
    ```

=== "Kotlin"

    ```kotlin
    dependencies {
        implementation("com.github.jeetarc:SimpleDownloader:1.1.0")
    }
    ```

## 3. Sync your project

Sync your Android project with Gradle to download the library.

# Setup

## Android permissions

Add the following permissions to your `AndroidManifest.xml` based on the features you use.

### Notifications

If you enable notifications, add:

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

On Android 13 and newer, request this permission at runtime.

### Foreground service

If you enable `enableForeground(true)`, also add:

```xml
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_DATA_SYNC" />
```

Foreground mode automatically enables notifications. You can also use `enableNotifications(true)` without foreground mode.

### Storage permissions

If using a normal filesystem path, add:

```xml
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
```

Request the permissions at runtime where required.

Storage permissions are not required when saving to an app-specific folder or using `folderUri` via MediaStore or Storage Access Framework (SAF).

> All other required permissions and components are added by default.

## Imports

Import the classes you need:

```java
import com.jeetarc.simpledownloader.<ClassName>;
```

Replace `<ClassName>` with the class you want to import.

**Next:** [Quick Start](quick-start.md)
