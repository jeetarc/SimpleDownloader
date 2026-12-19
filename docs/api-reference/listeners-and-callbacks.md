# Listeners and Callbacks
SimpleDownloader provides listeners and observers to keep your application informed about download progress, task status, completion, errors, and task-list changes.
All callbacks run on the **main thread** and are optional. You only need to implement the callbacks your application requires.

There are three callback mechanisms:
- `SimpleDownloader.Listener` — receives updates from every task managed by a downloader instance.
- `DownloadTask.Listener` — receives updates from one specific download task.
- `TaskListObserver` — observes changes to the complete task list.

## 1. SimpleDownloader.Listener

`SimpleDownloader.Listener` receives updates from every task owned by the downloader instance. This is useful when you want to monitor downloads globally.

### Register a Listener

=== "Java"

    ```java
    SimpleDownloader.Listener listener = new SimpleDownloader.Listener() {

        @Override
        public void onProgress(int progress, long speed, long etaMs, DownloadTask task) {
            progressBar.setProgress(progress);
            speedText.setText(Formatter.formatSpeed(speed));
            etaText.setText(Formatter.formatEta(etaMs));
            downloadedText.setText(Formatter.formatBytes(task.getDownloadedBytes()));
            totalText.setText(Formatter.formatBytes(task.getTotalBytes()));
        }

        @Override
        public void onComplete(Uri outputUri, DownloadTask task) {
            // The download finished successfully.
        }

        @Override
        public void onError(Uri outputUri, Exception error, DownloadTask task) {
            // The download failed.
        }
    };

    downloader.addListener(listener);
    ```

=== "Kotlin"

    ```kotlin
    val listener = object : SimpleDownloader.Listener {

        override fun onProgress(progress: Int, speed: Long, etaMs: Long, task: DownloadTask) {
            progressBar.progress = progress
            speedText.text = Formatter.formatSpeed(speed)
            etaText.text = Formatter.formatEta(etaMs)
            downloadedText.text = Formatter.formatBytes(task.downloadedBytes)
            totalText.text = Formatter.formatBytes(task.totalBytes)
        }

        override fun onComplete(outputUri: Uri, task: DownloadTask) {
            // The download finished successfully.
        }

        override fun onError(outputUri: Uri, error: Exception, task: DownloadTask) {
            // The download failed.
        }
    }

    downloader.addListener(listener)
    ```

### Remove a Listener

Remove listeners when they are no longer needed.

=== "Java"

    ```java
    downloader.removeListener(listener);
    ```

=== "Kotlin"

    ```kotlin
    downloader.removeListener(listener)
    ```

Remove all listeners registered on the downloader:

=== "Java"

    ```java
    downloader.removeAllListeners();
    ```

=== "Kotlin"

    ```kotlin
    downloader.removeAllListeners()
    ```

## 2. DownloadTask.Listener

`DownloadTask.Listener` receives updates only for the task to which it is attached. Use it when you want to monitor an individual download independently of other tasks.

### Register a Task Listener

=== "Java"

    ```java
    DownloadTask.Listener taskListener = new DownloadTask.Listener() {

        @Override
        public void onProgress(int progress, long speed, long etaMs, DownloadTask task) {
            // Updates for this task only.

            downloadedText.setText(Formatter.formatBytes(task.getDownloadedBytes()));
            totalText.setText(Formatter.formatBytes(task.getTotalBytes()));
        }

        @Override
        public void onComplete(Uri outputUri, DownloadTask task) {
            // This task finished.
        }
    };

    task.addListener(taskListener);
    ```

=== "Kotlin"

    ```kotlin
    val taskListener = object : DownloadTask.Listener {

        override fun onProgress(progress: Int, speed: Long, etaMs: Long, task: DownloadTask) {
            // Updates for this task only.

            downloadedText.text = Formatter.formatBytes(task.downloadedBytes)
            totalText.text = Formatter.formatBytes(task.totalBytes)
        }

        override fun onComplete(outputUri: Uri, task: DownloadTask) {
            // This task finished.
        }
    }

    task.addListener(taskListener)
    ```

### Remove a Task Listener

Remove the listener when it is no longer needed:

=== "Java"

    ```java
    task.removeListener(taskListener);
    ```

=== "Kotlin"

    ```kotlin
    task.removeListener(taskListener)
    ```

Remove all listeners attached to the task:

=== "Java"

    ```java
    task.removeAllListeners();
    ```

=== "Kotlin"

    ```kotlin
    task.removeAllListeners()
    ```

## 3. Available Callbacks

Both `SimpleDownloader.Listener` and `DownloadTask.Listener` use the same callback method signatures.

You can override the callbacks you need.

| Callback | Description |
|---|---|
| `onStart(DownloadTask task)` | Called when a task starts. |
| `onQueued(int position, DownloadTask task)` | Called when a task is queued. |
| `onProgress(int progress, long speed, long etaMs, DownloadTask task)` | Reports download progress, speed, and estimated time remaining. |
| `onPaused(DownloadTask task)` | Called when a task is paused. |
| `onResumed(DownloadTask task)` | Called when a task resumes. |
| `onCancelled(DownloadTask task)` | Called when a task is cancelled. |
| `onComplete(Uri outputUri, DownloadTask task)` | Called when a download completes successfully. |
| `onError(Uri outputUri, Exception error, DownloadTask task)` | Called when a download fails. |
| `onRemoved(boolean outputDeleted, DownloadTask task)` | Called when a task is removed. |
| `onRetry(int attempt, DownloadTask task)` | Called when a task is retried. |
| `onWaitingForNetwork(int networkType, DownloadTask task)` | Called when a task is waiting for network connectivity. |
| `onStatusChanged(Status status, DownloadTask task)` | Called when the task status changes. |
| `onActiveChanged(boolean isActive, DownloadTask task)` | Called when the task's active state changes. |
| `onLifecycleChanged(int lifecycle, DownloadTask task)` | Called when the task lifecycle changes. |

### Important: onStart() and onLifecycleChanged()

`onStart()` can run again when a task starts after a resume or retry operation. Use `onLifecycleChanged()` when you need to know the beginning or end of the full task lifecycle.

## 4. TaskListObserver

`TaskListObserver` observes the complete task list managed by a downloader. Use it when displaying all downloads in a list, such as a RecyclerView.

It provides two callbacks:
- `onTasksChanged()` — called when the list order changes.
- `onTaskUpdated()` — called when an individual task is updated.

### Register an Observer

=== "Java"

    ```java
    TaskListObserver observer = new TaskListObserver() {

        @Override
        public void onTasksChanged(int size, List<DownloadTask> tasks) {
            // The list order changed.
        }

        @Override
        public void onTaskUpdated(long id, DownloadTask task) {
            // Update only the matching item.
        }
    };

    downloader.addObserver(observer);
    ```

=== "Kotlin"

    ```kotlin
    val observer = object : TaskListObserver {

        override fun onTasksChanged(size: Int, tasks: List<DownloadTask>) {
            // The list order changed.
        }

        override fun onTaskUpdated(id: Long, task: DownloadTask) {
            // Update only the matching item.
        }
    }

    downloader.addObserver(observer)
    ```

### Understanding the Task List Snapshot

The list passed to `onTasksChanged()` is an **unmodifiable snapshot**:
- You cannot modify the list itself.
- The `DownloadTask` objects inside the list are still live objects.
- Those task objects can continue to update as downloads progress.

### Remove an Observer

Release the observer when it is no longer needed:

=== "Java"

    ```java
    downloader.removeObserver(observer);
    ```

=== "Kotlin"

    ```kotlin
    downloader.removeObserver(observer)
    ```

## 5. Releasing All Callbacks

SimpleDownloader provides a single method to release all registered callbacks.

=== "Java"

    ```java
    downloader.releaseAllCallbacks();
    ```

=== "Kotlin"

    ```kotlin
    downloader.releaseAllCallbacks()
    ```

This releases callbacks associated with:
- `SimpleDownloader.Listener`
- `DownloadTask.Listener`
- `TaskListObserver`

Use this when you no longer need any callback registrations for the downloader.

## More
- [SimpleDownloader](simple-downloader.md)
- [DownloadTask](download-task.md)
- [DownloadCallbacksdownload-request.md)
