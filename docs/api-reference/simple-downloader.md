# SimpleDownloader

`SimpleDownloader` is the main entry point of the library. It manages download tasks, concurrency, queues, configuration, task restoration, and download controls.

You can use the application's default downloader instance or create independent instances with your own configuration.

## 1. Creating an Instance

`SimpleDownloader` provides two ways to obtain an instance.

### Default Instance

Use `getInstance(context)` to access the application's default-owner downloader.

=== "Java"

    ```java
    SimpleDownloader downloader = SimpleDownloader.getInstance(context);
    ```

=== "Kotlin"

    ```kotlin
    val downloader = SimpleDownloader.getInstance(context)
    ```

The default instance uses a simple configuration.

### Independent Instance

Create an independent downloader when you need custom configuration.

=== "Java"

    ```java
    SimpleDownloader downloader = new SimpleDownloader.Builder(context)
        .setMaxConcurrent(3)
        .setRetryCount(3)
        .enableHistory(true)
        .enableForeground(true)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val downloader = SimpleDownloader.Builder(context)
        .setMaxConcurrent(3)
        .setRetryCount(3)
        .enableHistory(true)
        .enableForeground(true)
        .build()
    ```

Each independent instance manages its own download tasks and configuration.

!!! tip "Recommendation"
    Build your own instance when you need full control over downloader behaviour.

## 2. Builder Configuration

The builder allows you to configure the downloader before creating the instance.

### Available Builder Methods

| Method | Description |
|---|---|
| `setOwnerId(String ownerId)` | Sets the owner ID for the downloader. |
| `setHttpClient(OkHttpClient client)` | Sets a custom OkHttp client. |
| `setMaxConcurrent(int max)` | Configures the maximum concurrent downloads. |
| `enableHistory(boolean enable)` | Enables or disables download history. |
| `enableForeground(boolean enable)` | Enables or disables foreground execution. |
| `enableNotifications(boolean enable)` | Enables or disables notifications. |
| `setNotification(DownloadNotification notification)` | Sets the notification configuration. |
| `setProgressInterval(long ms)` | Sets the progress update interval. |
| `setConnectTimeout(int ms)` | Sets the connection timeout. |
| `setReadTimeout(int ms)` | Sets the read timeout. |
| `setBufferSize(int bytes)` | Sets the download buffer size. |
| `setRetryCount(int count)` | Sets the retry count. |
| `setRetryPolicy(RetryPolicy retryPolicy)` | Sets a custom retry policy. |
| `enableResumeOnNetworkGain(boolean enable)` | Configures automatic resumption when network connectivity returns. |
| `setHoldSlotOnPause(boolean enable)` | Controls whether a paused task retains its concurrency slot. |
| `restoreTasks(boolean enable)` | Enables or disables task restoration. |
| `setResumeActiveOnRestore(boolean enable)` | Controls whether previously active tasks resume after restoration. |
| `enableSorting(boolean enable)` | Enables or disables task sorting. |
| `setTaskComparator(Comparator<DownloadTask> comparator)` | Sets a custom task comparator. |

### Example

=== "Java"

    ```java
    SimpleDownloader downloader = new SimpleDownloader.Builder(context)
        .setMaxConcurrent(3)
        .setConnectTimeout(30_000)
        .setReadTimeout(30_000)
        .setBufferSize(16 * 1024)
        .setRetryCount(3)
        .enableHistory(true)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val downloader = SimpleDownloader.Builder(context)
        .setMaxConcurrent(3)
        .setConnectTimeout(30_000)
        .setReadTimeout(30_000)
        .setBufferSize(16 * 1024)
        .setRetryCount(3)
        .enableHistory(true)
        .build()
    ```

## 3. Owner ID

`ownerId` is an identifier used to maintain separate download profiles within your application.

    For example, you can use different owner IDs for different sections of your app:

- `"media"` for media downloads.
- `"documents"` for document downloads.
- `"update"` for update downloads.

Set the owner ID using `.setOwnerId()` when creating a downloader instance.

Tasks restored by a downloader belong to its configured owner ID. The default instance obtained through `SimpleDownloader.getInstance(context)` or `SimpleDownloader.Builder` configurations without explicitly setting the owner Id uses `"default_owner"` as a ID internally.

=== "Java"

    ```java
    SimpleDownloader mediaDownloader = new SimpleDownloader.Builder(context)
        .setOwnerId("media")
        .setMaxConcurrent(3)
        .setRetryCount(3)
        .build();

    SimpleDownloader updateDownloader = new SimpleDownloader.Builder(context)
        .setOwnerId("update")
        .setMaxConcurrent(1)
        .setRetryCount(2)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val mediaDownloader = SimpleDownloader.Builder(context)
        .setOwnerId("media")
        .setMaxConcurrent(3)
        .setRetryCount(3)
        .build()
    
    val updateDownloader = SimpleDownloader.Builder(context)
        .setOwnerId("update")
        .setMaxConcurrent(1)
        .setRetryCount(2)
        .build()
    ```

!!! info "Important"
    If creating multiple independent `SimpleDownloader` instances, each with its own configuration, settings, the owner ID is necessary for reliable restore.

## 4. Runtime Configuration

You can also configure many downloader settings directly on an existing instance.

### Available Instance Settings

| Method | Description |
|---|---|
| `setMaxConcurrent(int max)` | Sets the maximum concurrent downloads. |
| `enableHistory(boolean enable)` | Enables or disables history. |
| `enableForeground(boolean enable)` | Enables or disables foreground execution. |
| `enableNotifications(boolean enable)` | Enables or disables notifications. |
| `setProgressInterval(long ms)` | Sets the progress update interval. |
| `setConnectTimeout(int ms)` | Sets the connection timeout. |
| `setReadTimeout(int ms)` | Sets the read timeout. |
| `setBufferSize(int bytes)` | Sets the buffer size. |
| `setRetryCount(int count)` | Sets the retry count. |
| `setRetryPolicy(RetryPolicy retryPolicy)` | Sets the retry policy. |
| `setHoldSlotOnPause(boolean enable)` | Controls slot retention when paused. |
| `enableResumeOnNetworkGain(boolean enable)` | Configures resumption when network connectivity returns. |
| `setDownloadOnSlotFree(boolean enable)` | Controls automatic starting of queued tasks when a slot becomes free. |
| `setTaskComparator(Comparator<DownloadTask> comparator)` | Sets the task comparator. |
| `setSubFolder(String value)` | Sets the common output subfolder. |
| `setHeaders(Map<String, String> headers)` | Sets common request headers. |
| `addHeader(String key, String value)` | Adds a common request header. |
| `setUserAgent(String value)` | Sets the common user agent. |
| `setCookies(String value)` | Sets common cookies. |
| `setWifiOnly(boolean enable)` | Configures Wi-Fi-only downloads by default. |
| `setDeleteOnRemoval(boolean enable)` | Configures output deletion when tasks are removed. |

### Example

=== "Java"

    ```java
    downloader.setMaxConcurrent(3);
    downloader.setProgressInterval(300);
    downloader.setWifiOnly(true);
    downloader.setDeleteOnRemoval(false);
    ```

=== "Kotlin"

    ```kotlin
    downloader.setMaxConcurrent(3)
    downloader.setProgressInterval(300)
    downloader.setWifiOnly(true)
    downloader.setDeleteOnRemoval(false)
    ```

### Common Request Headers

You can configure common headers for requests managed by the downloader.

=== "Java"

    ```java
    Map<String, String> headers = new HashMap<>();
    headers.put("Authorization", "Bearer " + token);
    headers.put("Referer", pageUrl);

    downloader.setHeaders(headers);

    // Add a single header
    downloader.addHeader("Authorization", "Bearer " + token);
    ```

=== "Kotlin"

    ```kotlin
    val headers = mapOf("Authorization" to "Bearer $token", "Referer" to pageUrl)

    downloader.setHeaders(headers)

    // Add a single header
    downloader.addHeader("Authorization", "Bearer $token")
    ```

You can also configure request-specific headers through `DownloadRequest`.

See [DownloadRequest](download-request.md) for details.

## 5. Task Controls

`SimpleDownloader` provides methods to control individual tasks using their IDs.

### Individual Task Controls

| Method | Description |
|---|---|
| `pause(id)` | Pauses a task. |
| `resume(id)` | Resumes a task. |
| `cancel(id)` | Cancels a task. |
| `retry(id)` | Retries a task. |
| `requeue(id)` | Adds a task back to the queue. |
| `remove(id)` | Removes a task. |
| `forceDownload(id)` | Forces a queued task to start. |

### Example

=== "Java"

    ```java
    downloader.pause(id);
    downloader.resume(id);
    downloader.cancel(id);
    downloader.retry(id);
    downloader.requeue(id);
    downloader.remove(id);
    downloader.forceDownload(id);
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
    ```

### Multiple Task Controls

You can also control all tasks managed by an instance.

| Method | Description |
|---|---|
| `pauseAll()` | Pauses all tasks. |
| `resumeAll()` | Resumes all tasks. |
| `cancelAll()` | Cancels all tasks. |
| `retryAll()` | Retries all tasks. |
| `requeueAll()` | Requeues all tasks. |
| `removeAll()` | Removes all tasks. |

=== "Java"

    ```java
    downloader.pauseAll();
    downloader.resumeAll();
    downloader.cancelAll();
    downloader.retryAll();
    downloader.requeueAll();
    downloader.removeAll();
    ```

=== "Kotlin"

    ```kotlin
    downloader.pauseAll()
    downloader.resumeAll()
    downloader.cancelAll()
    downloader.retryAll()
    downloader.requeueAll()
    downloader.removeAll()
    ```

### Updating Task Options

You can update specific task options using its ID.

=== "Java"

    ```java
    downloader.setWifiOnly(id, true);
    downloader.setLockedInQueue(id, true);
    downloader.setDeleteOnRemoval(id, true);
    ```

=== "Kotlin"

    ```kotlin
    downloader.setWifiOnly(id, true)
    downloader.setLockedInQueue(id, true)
    downloader.setDeleteOnRemoval(id, true)
    ```

## 6. Finding and Filtering Tasks

`SimpleDownloader` provides methods to retrieve individual tasks and task lists.

### Get a Task by ID

=== "Java"

    ```java
    DownloadTask task = downloader.getTask(id);
    ```

=== "Kotlin"

    ```kotlin
    val task = downloader.getTask(id)
    ```

### Get All Tasks

=== "Java"

    ```java
    List<DownloadTask> tasks = downloader.getTasks();
    ```

=== "Kotlin"

    ```kotlin
    val tasks = downloader.getTasks()
    ```

### Filter Tasks

You can filter tasks using a supported `TaskField`.

=== "Java"

    ```java
    List<DownloadTask> completedTasks = downloader.getTasks(TaskField.STATUS, Status.COMPLETED);
    ```

=== "Kotlin"

    ```kotlin
    val completedTasks = downloader.getTasks(TaskField.STATUS, Status.COMPLETED)
    ```

### Find a Task by Field

=== "Java"

    ```java
    DownloadTask task = downloader.getTask(TaskField.FILE_NAME, fileName);
    ```

=== "Kotlin"

    ```kotlin
    val task = downloader.getTask(TaskField.FILE_NAME, fileName)
    ```

`getTask(TaskField, value)` returns the latest matching task or `null` when no task matches.

You can filter the task list using any supported `TaskField`.

See [DownloadTask](download-task.md) for task information and [TaskField](task-field.md) for available task fields.

## 7. Reading Downloader Configuration and State

`SimpleDownloader` provides getter methods to read its configuration and current state.

### Configuration Getters

| Method | Description |
|---|---|
| `getOwnerId()` | Returns the owner ID. |
| `getRetryPolicy()` | Returns the configured retry policy. |
| `getConnectTimeout()` | Returns the connection timeout. |
| `getReadTimeout()` | Returns the read timeout. |
| `getProgressInterval()` | Returns the progress update interval. |
| `getBufferSize()` | Returns the buffer size. |
| `getMaxConcurrent()` | Returns the maximum concurrency setting. |
| `getSubFolder()` | Returns the configured subfolder. |
| `getHeaders()` | Returns the configured headers. |
| `getUserAgent()` | Returns the configured user agent. |
| `getCookies()` | Returns the configured cookies. |

### Task Count Getters

| Method | Description |
|---|---|
| `getTotalCount()` | Returns the total task count. |
| `getActiveCount()` | Returns the active task count. |
| `getQueuedCount()` | Returns the queued task count. |
| `getOccupiedCount()` | Returns the occupied slot count. |
| `getEffectiveMaxConcurrent()` | Returns the effective concurrency limit. |

### State Checks

| Method | Description |
|---|---|
| `isDownloading()` | Checks whether the downloader is downloading. |
| `isDownloading(id)` | Checks whether the specified task is downloading. |
| `isWifiOnlyDefault()` | Checks the default Wi-Fi-only setting. |
| `isDeleteOnRemovalDefault()` | Checks the default delete-on-removal setting. |
| `areNotificationsEnabled()` | Checks whether notifications are enabled. |
| `isForegroundEnabled()` | Checks whether foreground execution is enabled. |
| `isAdaptiveConcurrencyEnabled()` | Checks whether adaptive concurrency is enabled. |
| `hasTask(id)` | Checks whether a task with the given ID exists. |
| `hasTask(fileUrl)` | Checks whether a task with the given URL exists. |
| `hasListeners()` | Checks whether listeners are registered. |
| `hasListener(listener)` | Checks whether a specific listener is registered. |
| `hasObservers()` | Checks whether observers are registered. |
| `hasObserver(observer)` | Checks whether a specific observer is registered. |

### Example

=== "Java"

    ```java
    int total = downloader.getTotalCount();
    int active = downloader.getActiveCount();
    int queued = downloader.getQueuedCount();

    boolean downloading = downloader.isDownloading();
    boolean notificationsEnabled = downloader.areNotificationsEnabled();
    ```

=== "Kotlin"

    ```kotlin
    val total = downloader.getTotalCount()
    val active = downloader.getActiveCount()
    val queued = downloader.getQueuedCount()

    val downloading = downloader.isDownloading()
    val notificationsEnabled = downloader.areNotificationsEnabled()
    ```

## 8. Logging

`SimpleDownloader` provides a logging option to help troubleshoot internal failures.
Enable logging during development:

=== "Java"

    ```java
    SimpleDownloader.enableLogging(true);
    ```

=== "Kotlin"

    ```kotlin
    SimpleDownloader.enableLogging(true)
    ```

Disable logging for production releases:

=== "Java"

    ```java
    SimpleDownloader.enableLogging(false);
    ```

=== "Kotlin"

    ```kotlin
    SimpleDownloader.enableLogging(false)
    ```

## Releted ducometions:
- [Installation and Setup](../getting-started/installation-and-setup.md)
- [DownloadRequest](download-request.md)
- [DownloadTask](download-task.md)
- [Listeners and Callbacks](listeners-and-callbacks.md)
