# DownloadTask

`DownloadTask` represents a single download managed by SimpleDownloader. It is a live task object that provides access to its current state, output information, configuration, listeners, and download controls.
A `DownloadTask` is returned when you start a download.

## 1. Getting a DownloadTask

You can obtain a task when starting a download or retrieve an existing task from `SimpleDownloader`.

### Start a Download

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.from(folderPath, FileName.AUTO, fileUrl);
    DownloadTask task = downloader.startDownload(request);
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.from(folderPath, FileName.AUTO, fileUrl)
    val task = downloader.startDownload(request)
    ```

### Get a Task by ID

=== "Java"

    ```java
    DownloadTask task = downloader.getTask(id);
    ```

=== "Kotlin"

    ```kotlin
    val task = downloader.getTask(id)
    ```

## 2. Task Controls

You can control an individual download directly through its `DownloadTask` object.

| Method | Description |
|---|---|
| `pause()` | Pauses the task. |
| `resume()` | Resumes the task. |
| `cancel()` | Cancels the task and deletes its output. |
| `retry()` | Retries the task. |
| `requeue()` | Adds the task back to the queue. |
| `remove()` | Removes the task from the SimpleDownloader registry. |
| `forceDownload()` | Forces a queued task to start. |

- `cancel()` stops the task and deletes its output.
- `remove()` removes the task from the SimpleDownloader registry.
- `remove()` deletes the output only when `setDeleteOnRemoval(true)` is enabled.
- `forceDownload()` starts a queued task even when it is locked. It does not follow the concurrency limit.

## 3. Updating Task Options

You can update certain options directly on a task.

| Method | Description |
|---|---|
| `setWifiOnly(boolean enable)` | Enables or disables Wi-Fi-only downloads for the task. |
| `setLockedInQueue(boolean enable)` | Locks or unlocks the task in the queue. |
| `setDeleteOnRemoval(boolean enable)` | Configures whether the output is deleted when the task is removed. |

## 4. Task Information

`DownloadTask` provides getter methods to retrieve task information.

### Basic Information

| Java Method | Kotlin Property | Description |
|---|---|---|
| `getId()` | `id` | Returns the task ID. |
| `getFileUrl()` | `fileUrl` | Returns the download URL. |
| `getFileName()` | `fileName` | Returns the filename. |
| `getMimeType()` | `mimeType` | Returns the MIME type. |

### Output Information

| Java Method | Kotlin Property | Description |
|---|---|---|
| `getOutputUri()` | `outputUri` | Returns the output URI. |
| `getOutputFile()` | `outputFile` | Returns the output file. |
| `getOutputDocumentFile()` | `outputDocumentFile` | Returns the output DocumentFile. |
| `getOutputFolderUri()` | `outputFolderUri` | Returns the output folder URI. |
| `getOutputFolderPath()` | `outputFolderPath` | Returns the output folder path. |
| `getSubFolderPath()` | `subFolderPath` | Returns the subfolder path. |
| `getOutputPath()` | `outputPath` | Returns the output path. |
| `getOverwriteUri()` | `overwriteUri` | Returns the overwrite URI. |

### Progress Information

| Java Method | Kotlin Property | Description |
|---|---|---|
| `getProgress()` | `progress` | Returns the download progress. |
| `getDownloadedBytes()` | `downloadedBytes` | Returns the number of downloaded bytes. |
| `getTotalBytes()` | `totalBytes` | Returns the total file size in bytes. |
| `getSpeed()` | `speed` | Returns the current download speed. |
| `getEtaMs()` | `etaMs` | Returns the estimated remaining time in milliseconds. |

### Status and Other Information

| Java Method | Kotlin Property | Description |
|---|---|---|
| `getStatus()` | `status` | Returns the current task status. |
| `getPriority()` | `priority` | Returns the task priority. |
| `getError()` | `error` | Returns the task error information. |
| `getCreatedAt()` | `createdAt` | Returns the task creation time. |
| `getRetryCount()` | `retryCount` | Returns the retry count. |

## 6. Task State Checks

`DownloadTask` provides convenience methods to check its current state.

| Method | Description |
|---|---|
| `canPause()` | Checks whether the task can be paused. |
| `canResume()` | Checks whether the task can be resumed. |
| `canRetry()` | Checks whether the task can be retried. |
| `isActive()` | Checks whether the task is active. |
| `isQueued()` | Checks whether the task is queued. |
| `isPaused()` | Checks whether the task is paused. |
| `isWaitingForNetwork()` | Checks whether the task is waiting for network connectivity. |
| `isFinished()` | Checks whether the task has finished. |
| `isOccupiedSlot()` | Checks whether the task occupies a concurrency slot. |
| `hasListeners()` | Checks whether listeners are registered. |
| `hasListener(listener)` | Checks whether a specific listener is registered. |

## 7. Task Listeners

You can attach a listener directly to a `DownloadTask` to receive updates for that specific task.

=== "Java"

    ```java
    DownloadTask.Listener listener = new DownloadTask.Listener() {
        @Override
        public void onProgress(int progress, long speed, long etaMs, DownloadTask task) {
            // Update this task's progress.
        }

        @Override
        public void onComplete(Uri outputUri, DownloadTask task) {
            // This task completed successfully.
        }
    };

    task.addListener(listener);
    ```

=== "Kotlin"

    ```kotlin
    val listener = object : DownloadTask.Listener {
        override fun onProgress(progress: Int, speed: Long, etaMs: Long, task: DownloadTask) {
            // Update this task's progress.
        }

        override fun onComplete(outputUri: Uri, task: DownloadTask) {
            // This task completed successfully.
        }
    }

    task.addListener(listener)
    ```

Remove the listener when it is no longer needed:

=== "Java"

    ```java
    task.removeListener(listener);
    ```

=== "Kotlin"

    ```kotlin
    task.removeListener(listener)
    ```

=== "Java"

    ```java
    task.removeAllListeners();
    ```

=== "Kotlin"

    ```kotlin
    task.removeAllListeners()
    ```

For all available callback methods, see [Listeners and Callbacks](listeners-and-callbacks.md).

## Related Documentation

- [SimpleDownloader](simple-downloader.md)
- [DownloadRequest](download-request.md)
- [Listeners and Callbacks](listeners-and-callbacks.md)
