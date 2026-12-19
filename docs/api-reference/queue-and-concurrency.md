# Queue and Concurrency

SimpleDownloader manages multiple downloads through a task queue and a concurrency system. It supports automatic concurrency, fixed concurrency limits, global limits, and manual control over queued tasks.

## Automatic concurrency

By default, SimpleDownloader uses automatic concurrency.

- It starts with one concurrent download slot.
- It can increase up to 10 slots based on download speed.
- Automatic concurrency is enabled when `setMaxConcurrent(0)` is used or when the maximum is not configured.

You can explicitly enable automatic concurrency:

=== "Java"

    ```java
    SimpleDownloader downloader = SimpleDownloader.builder(context)
        .setMaxConcurrent(0)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val downloader = SimpleDownloader.builder(context)
        .setMaxConcurrent(0)
        .build()
    ```

## Fixed concurrency

You can limit the number of downloads running at the same time by setting a fixed maximum.

For example, to allow up to three concurrent downloads:

=== "Java"

    ```java
    SimpleDownloader downloader = SimpleDownloader.builder(context)
        .setMaxConcurrent(3)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val downloader = SimpleDownloader.builder(context)
        .setMaxConcurrent(3)
        .build()
    ```

When the limit is reached, additional downloads remain queued until a slot becomes available.

## Global concurrency limit

You can also configure a global concurrency limit shared across downloader instances.

=== "Java"

    ```java
    SimpleDownloader.setGlobalConcurrent(5);
    ```

=== "Kotlin"

    ```kotlin
    SimpleDownloader.setGlobalConcurrent(5)
    ```

Use `0` to disable the global concurrency limit:

=== "Java"

    ```java
    SimpleDownloader.setGlobalConcurrent(0);
    ```

=== "Kotlin"

    ```kotlin
    SimpleDownloader.setGlobalConcurrent(0)
    ```

## Hold a slot when paused

By default, a paused task releases its concurrency slot so another queued task can start.

You can change this behavior with `setHoldSlotOnPause(true)`.

### Configure through the Builder

=== "Java"

    ```java
    SimpleDownloader downloader = SimpleDownloader.builder(context)
        .setHoldSlotOnPause(true)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val downloader = SimpleDownloader.builder(context)
        .setHoldSlotOnPause(true)
        .build()
    ```

### Change at runtime

You can also update this setting on an existing downloader:

=== "Java"

    ```java
    downloader.setHoldSlotOnPause(true);
    ```

=== "Kotlin"

    ```kotlin
    downloader.setHoldSlotOnPause(true)
    ```

When enabled, a paused task continues occupying its concurrency slot instead of releasing it for another queued task.

**The default value is `false`.**

## Control automatic queue processing

By default, queued tasks automatically start when a concurrency slot becomes available.

You can disable this behavior:

=== "Java"

    ```java
    downloader.setDownloadOnSlotFree(false);
    ```

=== "Kotlin"

    ```kotlin
    downloader.setDownloadOnSlotFree(false)
    ```

When disabled, queued tasks do not start automatically when a slot becomes free. You must explicitly resume or force the tasks you want to start.

**The default value is `true`.**

## Lock a task in the queue

You can prevent a queued task from starting automatically by locking it in the queue.

### Through DownloadTask

=== "Java"

    ```java
    task.setLockedInQueue(true);
    ```

=== "Kotlin"

    ```kotlin
    task.setLockedInQueue(true)
    ```

### Through SimpleDownloader

You can also lock a task using its ID:

=== "Java"

    ```java
    downloader.setLockedInQueue(id, true);
    ```

=== "Kotlin"

    ```kotlin
    downloader.setLockedInQueue(id, true)
    ```

A locked task remains queued until you unlock it or explicitly force it to start.

## Task priorities

SimpleDownloader supports three task priorities:

| Priority | Description |
|---|---|
| `Priority.HIGH` | High priority |
| `Priority.NORMAL` | Normal priority |
| `Priority.LOW` | Low priority |

Priority order:

`HIGH > NORMAL > LOW`

Set the priority when creating a `DownloadRequest`:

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

## Related APIs

- `SimpleDownloader.setGlobalConcurrent(int max)`
- `SimpleDownloader.setMaxConcurrent(int max)`
- `SimpleDownloader.setHoldSlotOnPause(boolean enable)`
- `SimpleDownloader.setDownloadOnSlotFree(boolean enable)`
- `SimpleDownloader.setLockedInQueue(long id, boolean enable)`
- `DownloadTask.setLockedInQueue(boolean enable)`
- `DownloadRequest.Builder.setPriority(Priority priority)`

## Related documentation

- [SimpleDownloader](simple-downloader.md)
- [DownloadRequest](download-request.md)
- [DownloadTask](download-task.md)
- [Restore Tasks and Database](restore-tasks-and-database.md)