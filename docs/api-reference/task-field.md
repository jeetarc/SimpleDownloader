# TaskField and Filtering

`TaskField` identifies which property of a download task SimpleDownloader should check when searching or filtering tasks.

You provide two values:

- **Field:** The task property to check.
- **Value:** The value that property should match.

## Available TaskFields

SimpleDownloader provides the following fields:

| TaskField | Description |
|---|---|
| `ID` | Task ID |
| `FILE_URL` | Download URL |
| `STATUS` | Task status |
| `PRIORITY` | Task priority |
| `MIME_TYPE` | File MIME type |
| `FILE_NAME` | File name |
| `CREATED_AT` | Task creation time |
| `WIFI_ONLY` | Wi-Fi-only setting |
| `PROGRESS` | Download progress |
| `BYTES_DOWNLOADED` | Number of downloaded bytes |
| `TOTAL_BYTES` | Total file size |
| `OUTPUT_URI` | Output URI |
| `OUTPUT_PATH` | Output file path |
| `OVERWRITE_URI` | Overwrite target URI |
| `OVERWRITE_PATH` | Overwrite target path |
| `OUTPUT_FOLDER_URI` | Output folder URI |
| `OUTPUT_FOLDER_PATH` | Output folder path |
| `SUB_FOLDER_PATH` | Subfolder path |
| `DELETE_ON_REMOVAL` | Delete-output-on-removal setting |
| `LOCKED_IN_QUEUE` | Queue-lock setting |

## Get all tasks

Use `getTasks()` without arguments to retrieve all tasks registered with the downloader.

=== "Java"

    ```java
    List<DownloadTask> tasks = downloader.getTasks();
    ```

=== "Kotlin"

    ```kotlin
    val tasks = downloader.getTasks()
    ```

## Filter tasks by a field

Use `getTasks(TaskField, value)` to retrieve tasks matching a field and value.

### Get completed tasks

=== "Java"

    ```java
    List<DownloadTask> completedTasks =
        downloader.getTasks(TaskField.STATUS, Status.COMPLETED);
    ```

=== "Kotlin"

    ```kotlin
    val completedTasks =
        downloader.getTasks(TaskField.STATUS, Status.COMPLETED)
    ```

### Get tasks by file name

=== "Java"

    ```java
    List<DownloadTask> tasks =
        downloader.getTasks(TaskField.FILE_NAME, fileName);
    ```

=== "Kotlin"

    ```kotlin
    val tasks = downloader.getTasks(TaskField.FILE_NAME, fileName)
    ```

You can use any supported `TaskField` with its corresponding value.

## Get a single matching task

Use `getTask(TaskField, value)` to retrieve the latest task matching the specified field and value.

=== "Java"

    ```java
    DownloadTask task =
        downloader.getTask(TaskField.FILE_NAME, fileName);

    if (task != null) {
        // Use the matching task.
    }
    ```

=== "Kotlin"

    ```kotlin
    val task = downloader.getTask(TaskField.FILE_NAME, fileName)

    task?.let {
        // Use the matching task.
    }
    ```

`getTask(TaskField, value)` returns the latest matching task, or `null` when no task matches.

## Restore tasks using a filter

You can also use a `TaskField` to restore only tasks matching a particular condition.

For example, restore paused tasks:

=== "Java"

    ```java
    SimpleDownloader downloader = SimpleDownloader.builder(context)
        .restoreTasks(TaskField.STATUS, Status.PAUSED)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val downloader = SimpleDownloader.builder(context)
        .restoreTasks(TaskField.STATUS, Status.PAUSED)
        .build()
    ```

This is useful when you want to restore only a specific group of persisted tasks.

## Related documentation

- [SimpleDownloader](simple-downloader.md)
- [DownloadTask](download-task.md)
- [Task Status and Priority](task-status-and-priority.md)
- [Restore Tasks and Database](restore-tasks-and-database.md)
