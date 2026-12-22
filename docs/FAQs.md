!!! question "1. What is SimpleDownloader?"
    SimpleDownloader is an all-in-one Android file downloader library. It handles the parts that usually make downloading difficult: queues, concurrent downloads, pause and resume, unstable networks, scoped storage, task persistence, foreground services, notifications, progress updates, and more — with a simple API. **Minimum Android version:** API 21

!!! question "2. How do I add SimpleDownloader to my project?"
    SimpleDownloader is available through [JitPack](https://jitpack.io/). For complete dependency and project configuration instructions, see the [Installation and Setup](getting-started/installation-and-setup.md) guide.

!!! question "3. What is the simplest way to start a download?"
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

!!! question "4. What permissions do I need?"
    - **Notifications** (Android 13+): `POST_NOTIFICATIONS` and request at runtime.
    - **Foreground service**: `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_DATA_SYNC`.
    - **Traditional filesystem paths**: `WRITE_EXTERNAL_STORAGE` / `READ_EXTERNAL_STORAGE` (request at runtime where required).

    Storage permissions are **not required** when saving to:

    - App-specific folders
    - MediaStore
    - Storage Access Framework (SAF) document trees

    All other required permissions and components are added by the library automatically. For complete setup details, see [Installation and Setup](getting-started/installation-and-setup.md).

!!! question "5. How do I save files to different locations?"
    SimpleDownloader supports multiple output destinations:

    - **Filesystem path:** `DownloadRequest.from(folderPath, FileName.AUTO, fileUrl)`
    - **MediaStore:** `DownloadRequest.from(MediaStore.Downloads.EXTERNAL_CONTENT_URI, FileName.AUTO, fileUrl)`
    - **SAF / Document Tree:** Use a user-selected tree URI and take persistable URI permission.
    - **Overwrite an existing file:** Use `fromOverwrite(...)` or the builder's `.overwrite(...)` method.

    Subfolders are supported via `.setSubFolder("folderName")` and work with all output types.

!!! question "6. Can I pause, resume, cancel, or retry downloads?"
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

    Resume uses HTTP Range requests when the server supports it. See [Download Task](api-reference/download-task.md) for task controls.

!!! question "7. How does concurrency and queueing work?"
    - **Automatic concurrency** (default): Starts with 1 slot and can scale up to 10 based on download speed (`setMaxConcurrent(0)`).
    - **Fixed limit:** `setMaxConcurrent(3)` (or any positive number).
    - **Global limit** across all downloader instances: `SimpleDownloader.setGlobalConcurrent(5)`.
    - Queued tasks start automatically when a slot becomes free (can be disabled with `setDownloadOnSlotFree(false)`).
    - You can lock a task in the queue so it doesn't start automatically.
    - Priority support: `HIGH > NORMAL > LOW`.

    See [Queue and Concurrency](api-reference/queue-and-concurrency.md) for configuration details.

!!! question "8. Does it support Wi-Fi only downloads and network recovery?"
    Yes.

    - Set Wi-Fi only per request or as a default on the downloader (`setWifiOnly(true)`).
    - Automatic resume when network connectivity returns can be enabled with `enableResumeOnNetworkGain(true)`.

    See [Network](api-reference/network.md) for network monitoring and configuration details.

!!! question "9. How do notifications and foreground mode work?"
    - Notifications are **disabled by default**.
    - Enable with `.enableNotifications(true)`.
    - Foreground mode (`.enableForeground(true)`) automatically enables notifications and requires the foreground service permissions.
    - Notifications support customization of channels, icons, actions, thumbnails, colors, grouping, and custom factories.

    See [Foreground and Notifications](api-reference/foreground-and-notifications.md) for complete configuration details.

!!! question "10. Can downloads survive app restarts?"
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

!!! question "11. How do I get progress, speed, ETA, and status updates?"
    Use the available listeners:

    - `SimpleDownloader.Listener` – observes all downloads managed by a downloader.
    - `DownloadTask.Listener` – observes an individual task.
    - `TaskListObserver` – observes changes to the task list.

    You can also poll the `DownloadTask` object directly for progress, status, speed, ETA, etc. See [Listeners and Callbacks](api-reference/listeners-and-callbacks.md) for callback details and examples.

!!! question "12. Can I use a custom OkHttpClient or add headers/cookies?"
    Yes.

    - Pass a custom `OkHttpClient` via the builder (`.setHttpClient(...)`).
    - Set common headers, user-agent, or cookies on the downloader.
    - Override them per-request using `DownloadRequest.builder().addHeader(...)`, `.setCookies(...)`, etc.

    See [Custom HTTP Client](api-reference/custom-http-client.md) and [Authorization](api-reference/authorization.md) for more information.

!!! question "13. How do I handle authentication (Bearer tokens, etc.)?"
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

!!! question "14. Does it support checksum verification?"
    Yes. You can set the expected checksum and algorithm directly on the `DownloadRequest` using `.setChecksum(algorithm, checksum)`.

    See [Checksums](api-reference/checksums.md) for supported algorithms and usage examples.

!!! question "What is the difference between the default instance and a custom Builder instance?"
    - `SimpleDownloader.getInstance(context)` → simple shared default instance.
    - `SimpleDownloader.Builder(context)...build()` → independent instance with full configuration control.

    You can also use different **owner IDs** to keep separate download groups in the same app.
    
    See [SimpleDownloader](api-reference/simple-downloader.md) for instance creation and configuration details.

!!! question "Where can I get help or report issues?"
    Open an issue on the [GitHub Issues page](https://github.com/jeetarc/SimpleDownloader/issues).
