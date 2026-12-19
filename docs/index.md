# SimpleDownloader Documentation

# API Reference

This section documents the public APIs provided by SimpleDownloader, including its main classes, methods, configuration options, callbacks, and task management features.

### SimpleDownloader

The main entry point for managing downloads.

You can use the default instance:

=== "Java"

    ```java
    SimpleDownloader downloader = SimpleDownloader.getInstance(context);
    ```

=== "Kotlin"

    ```kotlin
    val downloader = SimpleDownloader.getInstance(context)
    ```

Or create an independent instance using the builder:

=== "Java"

    ```java
    SimpleDownloader downloader = new SimpleDownloader.Builder(context)
        .setMaxConcurrent(3)
        .setRetryCount(3)
        .enableHistory(true)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val downloader = SimpleDownloader.Builder(context)
        .setMaxConcurrent(3)
        .setRetryCount(3)
        .enableHistory(true)
        .build()
    ```

### DownloadRequest

`DownloadRequest` describes a download, including its URL, output destination, filename, and optional configuration.

Example:

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.from(
        folderPath,
        FileName.AUTO,
        fileUrl
    );
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.from(
        folderPath,
        FileName.AUTO,
        fileUrl
    )
    ```

### DownloadTask

`DownloadTask` represents an individual download.

It provides access to task information, progress, status, output details, and task controls.

Example:

=== "Java"

    ```java
    DownloadTask task = downloader.startDownload(request);

    int progress = task.getProgress();
    Status status = task.getStatus();
    ```

=== "Kotlin"

    ```kotlin
    val task = downloader.startDownload(request)

    val progress = task.progress
    val status = task.status
    ```

### Listeners and Observers

SimpleDownloader provides:

- `SimpleDownloader.Listener` – observes downloads managed by a downloader.
- `DownloadTask.Listener` – observes an individual task.
- `TaskListObserver` – observes changes to the task list.

These APIs help you update your application's UI and respond to download events.

## API Documentation

Explore the individual API references:

- [SimpleDownloader](simple-downloader.md)
- [DownloadRequest](download-request.md)
- [DownloadTask](download-task.md)
- [Listeners and Callbacks](listeners-and-callbacks.md)

## Guides

For practical examples and feature-specific explanations, see the Guides section.
