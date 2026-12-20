# SimpleDownloader Documentation

[![JitPack](https://jitpack.io/v/jeetarc/SimpleDownloader.svg)](https://jitpack.io/#jeetarc/SimpleDownloader)
![Downloads](https://jitpack.io/v/jeetarc/SimpleDownloader/month.svg)
[![License](https://img.shields.io/badge/License-Apache%202.0-D22128?logo=apache&logoColor=white)](https://raw.githubusercontent.com/jeetarc/SimpleDownloader/refs/heads/main/LICENSE)
[![Android API](https://img.shields.io/badge/Android-API%2021%2B-3DDC84?logo=android&logoColor=white)](https://github.com/jeetarc/SimpleDownloader/releases/download/1.1.0/SimpleDownloader-1.1.0.apk)
[![Reddit](https://img.shields.io/badge/Reddit-%20community-FF4500?logo=reddit&logoColor=white)](https://www.reddit.com/r/SimpleDownloader/)

SimpleDownloader is an all-in-one Android file downloader library. It handles the parts that usually make downloading difficult: queues, concurrent downloads, pause and resume, unstable networks, scoped storage, task persistence, foreground, notifications, progress updates, etc.

**A simple API:**

```java
DownloadTask task = SimpleDownloader.getInstance(context)
    .startDownload(DownloadRequest.from(folderPath, FileName.AUTO, fileUrl));
```

**Screenshots:**

<table cellpadding="0" cellspacing="0">
  <tr>
    <td>
      <img src="https://raw.githubusercontent.com/jeetarc/SimpleDownloader/refs/heads/main/assets/screenshots/simpledownloader_downloads_ui.jpg" width="300" alt="SimpleDownloader Downloads UI">
    </td>
    <td>
      <img src="https://raw.githubusercontent.com/jeetarc/SimpleDownloader/refs/heads/main/assets/screenshots/simpledownloader_notification_group.jpg" width="300" alt="SimpleDownloader Group Notification">
    </td>
    <td>
      <img src="https://raw.githubusercontent.com/jeetarc/SimpleDownloader/refs/heads/main/assets/screenshots/simpledownloader_notification_complete.jpg" width="300" alt="SimpleDownloader Complete Notification">
    </td>
  </tr>
</table>

**Sample APK to test:**
[SimpleDownloader-sample-1.1.0.apk](https://github.com/jeetarc/SimpleDownloader/releases/download/1.1.0/SimpleDownloader-1.1.0.apk)

## Features

- Multi-download management
- Multiple downloads with queue and priority support
- automatic download concurrency
- Pause, resume, cancel, retry, remove, requeue, and force download
- Resume using HTTP range requests
- Network loss handling and Wi-Fi-only downloads
- Task persistence and restoration with filters.
- Complete built-in storage support for filesystem paths, SAF/document-tree output, and MediaStore output.
- Built-in Subfolder support
- Built-in file overwrite support
- Automatic file name and MIME type resolution
- Progress, speed, ETA, status, and lifecycle callbacks
- Progress, completion, and error notifications with actions, thumbnails, customization and more.
- Optional foreground execution
- Custom OkHttpClient support
- Custom task Comparator
- RetryPolicy, timeouts, headers, cookies, checksums and many more
- Minimum Android version: API 21

## Dependency

=== "Groovy"

    ```groovy
    dependencies {
        implementation 'com.github.jeetarc:SimpleDownloader:1.1.0'
    }
    ```

=== "Kotlin"

    ```kotlin
    dependencies {
        implementation("com.github.jeetarc:SimpleDownloader:1.1.0")
    }
    ```
For complete setup instructions, see the [Installation and Setup](getting-started/installation-and-setup.md) guide.

## API Reference

### SimpleDownloader

The main entry point for managing downloads. You can use the default instance:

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

Explore [SimpleDownloader](api-reference/simple-downloader.md) for complete instruction.

### DownloadRequest

`DownloadRequest` describes a download, including its URL, output destination, filename, and optional configuration.

Example:

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.from(folderPath, FileName.AUTO, fileUrl);
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.from(folderPath, FileName.AUTO, fileUrl)
    ```
Explore [DownloadRequest](../api-reference/download-request.md) for complete instruction.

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
Explore [DownloadTask](tapi-reference/download-task.md) for complete instruction.

### Listeners and Observers

SimpleDownloader provides:

- `SimpleDownloader.Listener` – observes downloads managed by a downloader.
- `DownloadTask.Listener` – observes an individual task.
- `TaskListObserver` – observes changes to the task list.

These APIs help you update your application's UI and respond to download events.

Explore [Listeners and Callbacks](api-reference/listeners-and-callbacks.md) for complete instruction.

## API Documentation
- [SimpleDownloader](api-reference/simple-downloader.md)
- [Download Request](api-reference/download-request.md)
- [Download Task](api-reference/download-task.md)
- [Listeners and Callbacks](api-reference/listeners-and-callbacks.md)
- [Queue and Concurrency](api-reference/queue-and-concurrency.md)
- [Restore Tasks and Database](api-reference/restore-tasks-and-database.md)
- [Retry Policy](api-reference/retry-policy.md)
- [Task Status and Priority](api-reference/task-status-and-priority.md)
- [Task Fields](api-reference/task-field.md)
- [Foreground and Notifications](api-reference/foreground-and-notifications.md)
- [Error Handling](api-reference/error-handling.md)
- [Custom HTTP Client](api-reference/custom-http-client.md)
- [Custom Task List Order](api-reference/custom-task-list-order.md)
- [File Name and MIME Type](api-reference/file-name-and-mime-type.md)
- [Authorization](api-reference/authorization.md)
- [Network](api-reference/network.md)
- [Checksums](api-reference/checksums.md)
- [Cleanup](api-reference/cleanup.md)
- [Utilities](api-reference/utilities.md)

## License

```license
   Copyright (C) 2026 Jeet / Jeetarc

   Licensed under the Apache License, Version 2.0 (the "License");
   you may not use this file except in compliance with the License.
   You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
```

## Support

Found a problem or have a suggestion? Open an issue:
https://github.com/jeetarc/SimpleDownloader/issues

<p align="center">
  <img src="https://raw.githubusercontent.com/jeetarc/SimpleDownloader/refs/heads/main/assets/SimpleDownloader-logo-rounded-512x512px.png" style="width: 25%;" />
</p>

*Copyright (C) 2026 Jeet / Jeetarc
SimpleDownloader is distributed under the [Apache-2.0 License](apache-license.md).*
