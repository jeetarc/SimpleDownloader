# Task Status and Priority

Every download task has a status and a priority.

- **Status** tells you the current state of a download.
- **Priority** determines the task's position relative to other queued tasks.

## Task status

SimpleDownloader provides the following task statuses through the `Status` enum.

| Status | Description |
|---|---|
| `Status.STARTING` | The task is starting. |
| `Status.QUEUED` | The task is waiting in the queue. |
| `Status.CONNECTING` | The task is connecting to the server. |
| `Status.DOWNLOADING` | The task is downloading data. |
| `Status.PAUSED` | The task is paused. |
| `Status.CANCELLED` | The task has been cancelled. |
| `Status.WAITING_FOR_NETWORK` | The task is waiting for network availability. |
| `Status.RETRYING` | The task is being retried. |
| `Status.COMPLETED` | The download completed successfully. |
| `Status.FAILED` | The download failed. |

## Get a task's status

Use `getStatus()` to read the current status of a task.

=== "Java"

    ```java
    Status status = task.getStatus();
    ```

=== "Kotlin"

    ```kotlin
    val status = task.getStatus()
    ```

You can also check the status directly:

=== "Java"

    ```java
    if (task.getStatus() == Status.DOWNLOADING) {
        // The task is downloading.
    }
    ```

=== "Kotlin"

    ```kotlin
    if (task.getStatus() == Status.DOWNLOADING) {
        // The task is downloading.
    }
    ```

## Status helper methods

The `Status` enum provides convenience methods for checking task states.

| Method | Purpose |
|---|---|
| `isActive()` | The status is active. |
| `isFinished()` | The status represents a finished task. |
| `isQueued()` | The task is queued. |
| `isPaused()` | The task is paused. |
| `isComplete()` | The task is completed. |
| `isFailed()` | The task has failed. |
| `isCancelled()` | Task has been cancelled. |
| `getCode()` | The status code. |

You can also use the convenience methods on `DownloadTask`, such as `isActive()`, `isQueued()`, `isPaused()`, `isWaitingForNetwork()`, and `isFinished()`.

## Task priority

SimpleDownloader supports three priority levels.

| Priority | Description |
|---|---|
| `Priority.HIGH` | High priority |
| `Priority.NORMAL` | Normal priority |
| `Priority.LOW` | Low priority |

Priority order:

`HIGH > NORMAL > LOW`

Tasks with higher priority are given precedence over tasks with lower priority when selecting queued tasks to run.

## Set priority on a DownloadRequest

Set the priority when creating a download request using `setPriority()`.

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.builder()
        .setOutput(folderUri, FileName.AUTO)
        .setFileUrl(fileUrl)
        .setPriority(Priority.HIGH)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.builder()
        .setOutput(folderUri, FileName.AUTO)
        .setFileUrl(fileUrl)
        .setPriority(Priority.HIGH)
        .build()
    ```

Replace `Priority.HIGH` with `Priority.NORMAL` or `Priority.LOW` as needed.

## Get a task's priority

Use `getPriority()` to read the priority assigned to a task.

=== "Java"

    ```java
    Priority priority = task.getPriority();
    ```

=== "Kotlin"

    ```kotlin
    val priority = task.getPriority()
    ```

## Filter tasks by status

You can use `TaskField.STATUS` to retrieve tasks matching a particular status.

For example, retrieve all completed tasks:

=== "Java"

    ```java
    List<DownloadTask> completedTasks = downloader.getTasks(TaskField.STATUS, Status.COMPLETED);
    ```

=== "Kotlin"

    ```kotlin
    val completedTasks = downloader.getTasks(TaskField.STATUS, Status.COMPLETED)
    ```

You can use other status values in the same way.

See [TaskField](task-field.md) for all available task filtering fields.

## Listen for status changes

Use `onStatusChanged()` to receive status updates.

=== "Java"

    ```java
    @Override
    public void onStatusChanged(Status status, DownloadTask task) {
        // Handle the updated task status.
    }
    ```

=== "Kotlin"

    ```kotlin
    override fun onStatusChanged(status: Status, task: DownloadTask) {
        // Handle the updated task status.
    }
    ```

See [Listeners and Callbacks](listeners-and-callbacks.md) for complete listener examples.

## Related documentation

- [DownloadTask](download-task.md)
- [TaskField](task-field.md)
- [Queue and Concurrency](queue-and-concurrency.md)
- [Listeners and Callbacks](listeners-and-callbacks.md)