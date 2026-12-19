# Restore Tasks and Database

SimpleDownloader can persist download tasks and restore them when a downloader instance is created again.

You can configure task restoration, control whether previously active downloads resume automatically, and enable history to keep completed tasks in the database.

## Restore tasks

Task restoration is enabled by default.

To configure it explicitly:

=== "Java"

    ```java
    SimpleDownloader downloader = SimpleDownloader.builder(context)
        .restoreTasks(true)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val downloader = SimpleDownloader.builder(context)
        .restoreTasks(true)
        .build()
    ```

When restoration is disabled, previously persisted tasks are not restored:

=== "Java"

    ```java
    SimpleDownloader downloader = SimpleDownloader.builder(context)
        .restoreTasks(false)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val downloader = SimpleDownloader.builder(context)
        .restoreTasks(false)
        .build()
    ```

## Resume active tasks after restoration

You can control whether tasks that were active or downloading before restoration should automatically resume.

This behavior is enabled by default.

=== "Java"

    ```java
    SimpleDownloader downloader = SimpleDownloader.builder(context)
        .setResumeActiveOnRestore(true)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val downloader = SimpleDownloader.builder(context)
        .setResumeActiveOnRestore(true)
        .build()
    ```

### Restore active tasks as paused

Set the option to `false` if you want previously active tasks to be restored as paused instead of automatically resuming.

=== "Java"

    ```java
    SimpleDownloader downloader = SimpleDownloader.builder(context)
        .setResumeActiveOnRestore(false)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val downloader = SimpleDownloader.builder(context)
        .setResumeActiveOnRestore(false)
        .build()
    ```

You can resume restored tasks later whenever you want.

Resume all tasks:

=== "Java"

    ```java
    downloader.resumeAll();
    ```

=== "Kotlin"

    ```kotlin
    downloader.resumeAll()
    ```

Or resume an individual task:

=== "Java"

    ```java
    DownloadTask task = downloader.getTask(id);

    if (task != null) {
        task.resume();
    }
    ```

=== "Kotlin"

    ```kotlin
    val task = downloader.getTask(id)
    task?.resume()
    ```

## Task history

Finished tasks are kept in the database only when history is enabled.

History is disabled by default. Enable it when building the downloader:

=== "Java"

    ```java
    SimpleDownloader downloader = SimpleDownloader.builder(context)
        .enableHistory(true)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val downloader = SimpleDownloader.builder(context)
        .enableHistory(true)
        .build()
    ```

When history is disabled, finished tasks are not retained in the database as task history.

## Database management

SimpleDownloader provides database methods for deleting persisted task data.

These methods affect database records. They do not delete downloaded files or remove tasks from the in-memory registry.

### Delete data for a task

Delete the persisted database record for a specific task ID.

=== "Java"

    ```java
    SimpleDownloader.database().deleteForTask(taskId);
    ```

=== "Kotlin"

    ```kotlin
    SimpleDownloader.database().deleteForTask(taskId)
    ```

### Delete data for an owner

Delete persisted records belonging to a specific owner ID.

=== "Java"

    ```java
    SimpleDownloader.database().deleteForOwner(ownerId);
    ```

=== "Kotlin"

    ```kotlin
    SimpleDownloader.database().deleteForOwner(ownerId)
    ```

### Delete data for the default owner

=== "Java"

    ```java
    SimpleDownloader.database().deleteForDefaultOwner();
    ```

=== "Kotlin"

    ```kotlin
    SimpleDownloader.database().deleteForDefaultOwner()
    ```

### Delete all persisted task data

=== "Java"

    ```java"
    SimpleDownloader.database().deleteForAll();
    ```

=== "Kotlin"

    ```kotlin
    SimpleDownloader.database().deleteForAll()
    ```

### Reset the tasks table

You can reset the internal tasks table:

=== "Java"

    ```java
    SimpleDownloader.database().resetTasksTable();
    ```

=== "Kotlin"

    ```kotlin
    SimpleDownloader.database().resetTasksTable()
    ```

<warning>
These database operations can cause unwanted task-data loss. Read the method documentation (Javadoc) before using them.
</warning>

## Important notes

- Task restoration is enabled by default.
- Automatic resumption of previously active tasks is enabled by default.
- Completed-task history is disabled by default.
- Database deletion does not delete downloaded files.
- Database deletion does not remove tasks from the in-memory registry.

## Related APIs

| API | Purpose |
|---|---|
| `restoreTasks(boolean enable)` | Enable or disable task restoration |
| `setResumeActiveOnRestore(boolean enable)` | Control automatic resumption after restoration |
| `enableHistory(boolean enable)` | Enable or disable completed-task history |
| `SimpleDownloader.database()` | Access database management methods |
| `deleteForTask(long taskId)` | Delete persisted data for one task |
| `deleteForOwner(String ownerId)` | Delete persisted data for an owner |
| `deleteForDefaultOwner()` | Delete default-owner data |
| `deleteForAll()` | Delete all persisted task data |
| `resetTasksTable()` | Reset the internal tasks table |

## Related documentation

- [SimpleDownloader](simple-downloader.md)
- [DownloadTask](download-task.md)
- [Queue and Concurrency](queue-and-concurrency.md)
- [Listeners and Callbacks](listeners-and-callbacks.md)