??? question "1. What is SimpleDownloader?"
    SimpleDownloader is an all-in-one Android file downloader library. It handles the parts that usually make downloading difficult: queues, concurrent downloads, pause and resume, unstable networks, scoped storage, task persistence, foreground services, notifications, progress updates, and more — with a simple API. **Minimum Android version:** API 21

??? question "2. How do I add SimpleDownloader to my project?"
    SimpleDownloader is available through [JitPack](https://jitpack.io/). For complete dependency and project configuration instructions, see the [Installation and Setup](getting-started/installation-and-setup.md) guide.

??? question "3. What is the simplest way to start a download?"
    === "Java"

        ```java
        DownloadTask task = SimpleDownloader.getInstance(context)
            .startDownload(DownloadRequest.from(folderPath, FileName.AUTO, fileUrl));
        ```

    === "Kotlin"

        ```kotlin
        val task = SimpleDownloader.getInstance(context)
            .startDownload(DownloadRequest.from(folderPath, FileName.AUTO, fileUrl))
        ```

    See [Quick Start](getting-started/quick-start.md) for a complete working example and [Download Request](api-reference/download-request.md) for available request options.

??? question "4. What permissions do I need?"
    - **Notifications** (Android 13+): `POST_NOTIFICATIONS` and request at runtime.
    - **Foreground service**: `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_DATA_SYNC`.
    - **Traditional filesystem paths**: `WRITE_EXTERNAL_STORAGE` / `READ_EXTERNAL_STORAGE` (request at runtime where required).

    Storage permissions are **not required** when saving to:

    - App-specific folders
    - MediaStore
    - Storage Access Framework (SAF) document trees

    All other required permissions and components are added by the library automatically. For complete setup details, see [Installation and Setup](getting-started/installation-and-setup.md).

??? question "5. How do I save files to different locations?"
    SimpleDownloader supports multiple output destinations:

    - **Filesystem path:** `DownloadRequest.from(folderPath, FileName.AUTO, fileUrl)`
    - **MediaStore:** `DownloadRequest.from(MediaStore.Downloads.EXTERNAL_CONTENT_URI, FileName.AUTO, fileUrl)`
    - **SAF / Document Tree:** Use a user-selected tree URI and take persistable URI permission.
    - **Overwrite an existing file:** Use `fromOverwrite(...)` or the builder's `.overwrite(...)` method.

    See [DownloadRequest](api-reference/download-requset.md) for request mathods.

??? question "6. Can I pause, resume, cancel, or retry downloads?"
    Yes. You can control individual tasks by ID or operate on all tasks:

    === "Java"

        ```java
        downloader.pause(id);
        downloader.resume(id);
        downloader.cancel(id);
        downloader.retry(id);
        downloader.requeue(id);
        downloader.remove(id);
        downloader.forceDownload(id);

        // Or control all tasks
        downloader.pauseAll();
        downloader.resumeAll();
        downloader.cancelAll();
        ```

    === "Kotlin"

        ```kotlin
        downloader.pause(id)
        downloader.resume(id)
        downloader.cancel(id)
        downloader.retry(id)
        downloader.requeue(id)
        downloader.remove(id)
        downloader.forceDownload(id)

        // Or control all tasks
        downloader.pauseAll()
        downloader.resumeAll()
        downloader.cancelAll()
        ```

    See [DownloadTask](api-reference/download-task.md) for task controls and [Simpledownloader](api-reference/simple-downloader.md) for downloader controls.

??? question "7. How does concurrency and queueing work?"
    - **Automatic concurrency** (default): Starts with 1 slot and can scale up to 10 based on download speed (`setMaxConcurrent(0)`).
    - **Fixed limit:** `setMaxConcurrent(3)` (or any positive number).
    - **Global limit** across all downloader instances: `SimpleDownloader.setGlobalConcurrent(5)`.
    - Queued tasks start automatically when a slot becomes free (can be disabled with `setDownloadOnSlotFree(false)`).
    - You can lock a task in the queue so it doesn't start automatically.
    - Priority support: `HIGH > NORMAL > LOW`.

    See [Queue and Concurrency](api-reference/queue-and-concurrency.md) for configuration details.

??? question "8. Does it support Wi-Fi only downloads and network recovery?"
    Yes.

    - Set Wi-Fi only per request or as a default on the downloader (`setWifiOnly(true)`).
    - Automatic resume when network connectivity returns can be enabled with `enableResumeOnNetworkGain(true)`.

    See [Network](api-reference/network.md) for network monitoring and configuration details.

??? question "9. How do notifications and foreground mode work?"
    - Notifications are **disabled by default**.
    - Enable with `.enableNotifications(true)`.
    - Foreground mode (`.enableForeground(true)`) automatically enables notifications and requires the foreground service permissions.
    - Notifications support customization of channels, icons, actions, thumbnails, colors, grouping, and custom factories.

    See [Foreground and Notifications](api-reference/foreground-and-notifications.md) for complete configuration details.

??? question "10. Can downloads survive app restarts?"
    Yes. Enable history and task restoration:

    === "Java"

        ```java
        SimpleDownloader downloader = new SimpleDownloader.Builder(context)
            .enableHistory(true)
            .restoreTasks(true)
            // optionally: .setResumeActiveOnRestore(true)
            .build();
        ```

    === "Kotlin"

        ```kotlin
        val downloader = SimpleDownloader.Builder(context)
            .enableHistory(true)
            .restoreTasks(true)
            // optionally: .setResumeActiveOnRestore(true)
            .build()
        ```

    You can also filter restored tasks. See [Restore Tasks and Database](api-reference/restore-tasks-and-database.md) for more details.

??? question "11. How do I get progress, speed, ETA, and status updates?"
    Use the available listeners:

    - `SimpleDownloader.Listener` – observes all downloads managed by a downloader.
    - `DownloadTask.Listener` – observes an individual task.
    - `TaskListObserver` – observes changes to the task list.

    You can also poll the `DownloadTask` object directly for progress, status, speed, ETA, etc. See [Listeners and Callbacks](api-reference/listeners-and-callbacks.md) for callback details and examples.

??? question "12. Can I use a custom OkHttpClient or add headers/cookies?"
    Yes.

    - Pass a custom `OkHttpClient` via the builder (`.setHttpClient(...)`).
    - Set common headers, user-agent, or cookies on the downloader.
    - Override them per-request using `DownloadRequest.builder().addHeader(...)`, `.setCookies(...)`, etc.

    See [Custom HTTP Client](api-reference/custom-http-client.md) and [Authorization](api-reference/authorization.md) for more information.

??? question "13. How do I handle authentication (Bearer tokens, etc.)?"
    Add an Authorization header (or any other header) either globally on the downloader or per request:

    === "Java"

        ```java
        .addHeader("Authorization", "Bearer " + token)
        ```

    === "Kotlin"

        ```kotlin
        .addHeader("Authorization", "Bearer $token")
        ```

    See [Authorization](api-reference/authorization.md) for more examples.

??? question "14. Does it support checksum verification?"
    Yes. You can set the expected checksum and algorithm directly on the `DownloadRequest` using `.setChecksum(algorithm, checksum)`.

    See [Checksums](api-reference/checksums.md) for supported algorithms and usage examples.

??? question "15. What is the difference between the default instance and a custom Builder instance?"
    - `SimpleDownloader.getInstance(context)` → simple shared default instance.
    - `SimpleDownloader.Builder(context)...build()` → independent instance with full configuration control.

    You can also use different **owner IDs** to keep separate download groups in the same app.
    
    See [SimpleDownloader](api-reference/simple-downloader.md) for instance creation and configuration details.

??? question "16. What is DownloadNotification.Factory?"
    `DownloadNotification.Factory` is an interface that allows you to customize how download notifications are created.

    This is useful when you want custom notification layouts, icons, actions, colors, or other notification-specific behavior instead of the default.

    See [Foreground and Notifications](api-reference/foreground-and-notifications.md) for implementation details and examples.

??? question "17. What is TaskField?"
    `TaskField` is an enum that represents the available fields of a download task. It allows you to filter and retrieve tasks based on specific properties.

    For example, you can find tasks by their status, priority, file name, URL, or other supported fields.

    See [Task Fields](api-reference/task-field.md) for the complete list of fields and usage examples.

??? question "18. What is RetryPolicy?"
    `RetryPolicy` allows you to customize how failed downloads are retried.

    You can configure:

    - Maximum retry attempts
    - Initial retry delay
    - Delay multiplier
    - Maximum retry delay

    This helps handle temporary network failures and other retryable errors automatically.

    See [Retry Policy](api-reference/retry-policy.md) for configuration examples.

??? question "19. How do I delete download history?"
    You can delete download history using the database API.

    === "Java"

        ```java
        // Delete history for a specific task
        SimpleDownloader.database().deleteForTask(taskId);

        // Delete history for a specific owner
        SimpleDownloader.database().deleteForOwner(ownerId);

        // Delete default owner's history
        SimpleDownloader.database().deleteForDefaultOwner();

        // Delete all download history
        SimpleDownloader.database().deleteForAll();
        ```

    === "Kotlin"

        ```kotlin
        // Delete history for a specific task
        SimpleDownloader.database().deleteForTask(taskId)

        // Delete history for a specific owner
        SimpleDownloader.database().deleteForOwner(ownerId)

        // Delete default owner's history
        SimpleDownloader.database().deleteForDefaultOwner()

        // Delete all download history
        SimpleDownloader.database().deleteForAll()
        ```

    **Note:** Deleting database history does not automatically delete downloaded files or remove active tasks from the in-memory registry.

    See [Restore Tasks and Database](api-reference/restore-tasks-and-database.md) for more details.

??? question "20. How do I handle download errors?"
    You can handle download errors using `onError()` in your download listeners.

    The callback provides the output URI, the exception, and the associated `DownloadTask`, allowing you to inspect the failure and respond accordingly.

    You can also inspect a `DownloadException` to get additional information, such as the error type, HTTP response code, and whether the error is retryable.

    See [Error Handling](api-reference/error-handling.md) for error types and handling examples.

??? question "21. How do I format download values like file size, speed, ETA, etc.?"
    SimpleDownloader has `Formatter` utility class to convert raw values into human-readable strings.

    You can use it to format:

    - **File sizes:** `Formatter.formatBytes(bytes)` → `10.5 MB`
    - **Download speeds:** `Formatter.formatSpeed(bytesPerSecond)` → `2.5 MB/s`
    - **Estimated time:** `Formatter.formatEta(etaMs)` → `2m 30s`
    - **Time values:** `Formatter.formatTime(timeMillis, format)`
    - **Ratios:** `Formatter.formatRatio(part, total)` → `50 / 100`

    === "Java"

        ```java
        String size = Formatter.formatBytes(10485760);
        String speed = Formatter.formatSpeed(2621440);
        String eta = Formatter.formatEta(150000);
        String ratio = Formatter.formatRatio("50", "100");
        String time = Formatter.formatTime(System.currentTimeMillis(), "yyyy-MM-dd HH:mm:ss");
        ```

    === "Kotlin"

        ```kotlin
        val size = Formatter.formatBytes(10485760)
        val speed = Formatter.formatSpeed(2621440)
        val eta = Formatter.formatEta(150000)
        val ratio = Formatter.formatRatio("50", "100")
        val time = Formatter.formatTime(System.currentTimeMillis(), "yyyy-MM-dd HH:mm:ss")
        ```

    See [Utilities](api-reference/utilities.md) for all available formatting methods.

??? question "22. What is TaskListObserver?"
    `TaskListObserver` is an interface that allows you to observe changes to the download task list.

    It notifies you when:

    - The task list changes (tasks are added or removed).
    - An existing task is updated.

    It provides two callbacks:

    - `onTasksChanged()` – called when the task list changes.
    - `onTaskUpdated()` – called when an individual task is updated.

    This is useful when building download managers or UI screens that display and manage multiple downloads.

    See [Listeners and Callbacks](api-reference/listeners-and-callbacks.md) for registration and usage examples.

??? question "23. What is the difference between SimpleDownloader.Listener and DownloadTask.Listener?"
    Both interfaces allow you to listen for download events, but they work at different levels.

    | Listener | Scope | Purpose |
    |---|---|---|
    | `SimpleDownloader.Listener` | Downloader-wide | Observes events from all downloads managed by a downloader instance. |
    | `DownloadTask.Listener` | Individual task | Observes events for one specific download task. |

    **Use `SimpleDownloader.Listener`** when you want to monitor all downloads from one downloader instance.

    **Use `DownloadTask.Listener`** when you only need updates for a particular download task.

    See [Listeners and Callbacks](api-reference/listeners-and-callbacks.md) for callback details and examples.

??? question "24. What is a subfolder, and how do I use it?"
    A subfolder allows you to download files inside a sub-folder in the selected output directly, instead of saving everything directly in the selected directory.

    You can set a subfolder using `.setSubFolder("folderName")` when building a `DownloadRequest`.

    === "Java"

        ```java
        DownloadRequest request = DownloadRequest.builder()
            .setOutput(folderPath, FileName.AUTO)
            .setSubFolder("Movies")
            .setFileUrl(fileUrl)
            .build();
        ```

    === "Kotlin"

        ```kotlin
        val request = DownloadRequest.builder()
            .setOutput(folderPath, FileName.AUTO)
            .setSubFolder("Movies")
            .setFileUrl(fileUrl)
            .build()
        ```

    Subfolders work with filesystem paths, MediaStore, and Storage Access Framework (SAF) output locations.

    See [Download Request](api-reference/download-request.md) for more details about output locations and request configuration.

??? question "25. Can I create multiple downloader instances with different configurations or profiles?"
    Yes. You can create multiple independent `SimpleDownloader` instances, each with its own configuration and download tasks.

    Useful when different sections of your app need different download settings.

    === "Java"

        ```java
        SimpleDownloader mediaDownloader = new SimpleDownloader.Builder(context)
            .setOwnerId("media")
            .setMaxConcurrent(3)
            .setRetryCount(3)
            .build();

        SimpleDownloader documentDownloader = new SimpleDownloader.Builder(context)
            .setOwnerId("documents")
            .setMaxConcurrent(2)
            .setRetryCount(5)
            .build();
        ```

    === "Kotlin"

        ```kotlin
        val mediaDownloader = SimpleDownloader.Builder(context)
            .setOwnerId("media")
            .setMaxConcurrent(3)
            .setRetryCount(3)
            .build()

        val documentDownloader = SimpleDownloader.Builder(context)
            .setOwnerId("documents")
            .setMaxConcurrent(2)
            .setRetryCount(5)
            .build()
        ```

    See [SimpleDownloader](api-reference/simple-downloader.md) for details.

??? question "26. What is ownerId?"
    `ownerId` is an identifier used to maintain separate download profiles within your application.

    For example, you can use different owner IDs for different sections of your app:

    - `"media"` for media downloads.
    - `"documents"` for document downloads.
    - `"update"` for update downloads.

    Set the owner ID using `.setOwnerId()` when creating a downloader instance.

    Tasks restored by a downloader belong to its configured owner ID. The default instance obtained through `SimpleDownloader.getInstance(context)` or `SimpleDownloader.Builder` configurations without explicitly setting the owner Id uses `"default_owner"` as a ID internally.

    See [SimpleDownloader](api-reference/simple-downloader.md) and [Restore Tasks and Database](api-reference/restore-tasks-and-database.md) for details.

??? question "27. Where can I get help or report issues?"
    Open an issue on the [GitHub Issues page](https://github.com/jeetarc/SimpleDownloader/issues).
