# SimpleDownloader

[![JitPack](https://jitpack.io/v/jeetarc/SimpleDownloader.svg)](https://jitpack.io/#jeetarc/SimpleDownloader)
[![GitHub Release](https://img.shields.io/github/v/release/jeetarc/SimpleDownloader?include_prereleases&logo=github&logoColor=white)](https://github.com/jeetarc/SimpleDownloader/releases)
![Downloads](https://jitpack.io/v/jeetarc/SimpleDownloader/month.svg)
[![License](https://img.shields.io/badge/License-Apache%202.0-D22128?logo=apache&logoColor=white)](https://raw.githubusercontent.com/jeetarc/SimpleDownloader/refs/heads/main/LICENSE)
[![Android API](https://img.shields.io/badge/Android-API%2021%2B-3DDC84?logo=android&logoColor=white)](https://github.com/jeetarc/SimpleDownloader/releases/download/1.1.0/SimpleDownloader-1.1.0.apk)
[![Reddit](https://img.shields.io/badge/Reddit-%20community-FF4500?logo=reddit&logoColor=white)](https://www.reddit.com/r/SimpleDownloader/)
[![SourceForge](https://img.shields.io/badge/SourceForge-SimpleDownloader-orange?logo=sourceforge&logoColor=white)](https://sourceforge.net/projects/simpledownloader-jeearc)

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

## Installation

Add JitPack to your repositories:

```gradle
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url "https://jitpack.io" } // add this
    }
}
```

Add SimpleDownloader to your app module:

```gradle
dependencies {
    implementation "com.github.jeetarc:SimpleDownloader:1.1.0"
}
```

## Setup

If you enable notifications, add:
```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```
On Android 13 and newer, request this permission at runtime.

If you enable `enableForeground(true)`, also add:
```xml
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_DATA_SYNC" />
```
Foreground mode automatically enables notifications. You can also use `enableNotifications(true)` without foreground mode.

If using normal filesystem path, add:
``` XML
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
```
and request the permission at runtime.
Storage permissions are not required when saving to an app-specific folder or using folderUri via MediaStore or Storage Access Framework.

> All other required permissions and components are added by default.

Imports:
```java
import com.jeetarc.simpledownloader.<ClassName>;
```
Replace `<ClassName>` with the class you want to import.

## Quick start

**1. Get a SimpleDownloader instance**

```java
// get the default instance (simple)
SimpleDownloader downloader = SimpleDownloader.getInstance(context);

// Or create your own instance
SimpleDownloader downloader = new SimpleDownloader.Builder(context)
    .setMaxConcurrent(3)
    .setRetryCount(3)
    .enableHistory(true)
    .enableForeground(true)
    .build();
```

**2. Start downloads using `downloader`**

SimpleDownloader has three built-in storage modes.

 a) Download into a filesystem folder:

```java
DownloadRequest request = DownloadRequest.from(folderPath, FileName.AUTO, fileUrl);
DownloadTask task = downloader.startDownload(request);
```

b) Download into a MediaStore collection (Android 10+):

```java
DownloadRequest request = DownloadRequest.from(MediaStore.Downloads.EXTERNAL_CONTENT_URI, FileName.AUTO, fileUrl);
DownloadTask task = downloader.startDownload(request);
```

You can also use other MediaStore collections:

```java
MediaStore.Images.Media.EXTERNAL_CONTENT_URI
MediaStore.Video.Media.EXTERNAL_CONTENT_URI
MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
```

c) Download into a selected folder via SAF/document-tree:

```java
DownloadRequest request = DownloadRequest.from(treeUri, FileName.AUTO, fileUrl);
DownloadTask task = downloader.startDownload(request);
```

Keep the URI permission:

```java
int flags = Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION;
getContentResolver().takePersistableUriPermission(treeUri, flags);
```

**You can also use a custom file name:** 
```java
DownloadRequest request = DownloadRequest.from(folderPath, "example.mp4", fileUrl);
```

> SimpleDownloader creates a new file inside each output folder. If the same name already exists, it creates a unique name automatically.

**Overwrite a file:**

a) Using a DocumentFile URI or specific MediaStore item URI

```java
DownloadRequest request = DownloadRequest.fromOverwrite(fileUri, fileUrl);
DownloadTask task = downloader.startDownload(request);
```

b) Using a file path:

```java
DownloadRequest request = DownloadRequest.fromOverwrite(file.getAbsolutePath(), fileUrl);
DownloadTask task = downloader.startDownload(request);
```

**Start multiple downloads:**

You can start several downloads together:

```java
List<DownloadRequest> requests = new ArrayList<>();
requests.add(DownloadRequest.from(folderUri, "one.mp4", url1));
requests.add(DownloadRequest.from(folderUri, "two.mp4", url2));
requests.add(DownloadRequest.from(folderUri, "three.mp4", url3));

List<DownloadTask> tasks = downloader.startDownloads(requests);
```

## SimpleDownloader

Create an independent downloader with a builder:

```java
SimpleDownloader downloader = new SimpleDownloader.Builder(context)
    .setMaxConcurrent(3)
    .setRetryCount(3)
    .enableHistory(true)
    .build();
```

Available `SimpleDownloader.Builder` settings:
```java
.setOwnerId(String ownerId)
.setHttpClient(OkHttpClient client)
.setMaxConcurrent(int max)
.enableHistory(boolean enable)
.enableForeground(boolean enable)
.enableNotifications(boolean enable)
.setNotification(DownloadNotification notification)
.setProgressInterval(long ms)
.setConnectTimeout(int ms)
.setReadTimeout(int ms)
.setBufferSize(int bytes)
.setRetryCount(int count)
.setRetryPolicy(RetryPolicy retryPolicy)
.enableResumeOnNetworkGain(boolean enable)
.setHoldSlotOnPause(boolean enable)
.restoreTasks(boolean enable)
.setResumeActiveOnRestore(boolean enable)
.enableSorting(boolean enable)
.setTaskComparator(Comparator<DownloadTask> comparator)
```

You can also use the default-owner downloader:

```java
SimpleDownloader downloader = SimpleDownloader.getInstance(context);
```
The default instance has a simple configuration. It is recommended to build your own instance for full features.
- `builder(context)` creates a new independent instance.
- `getInstance(context)` returns the application's default-owner instance.

### Owner ID

Use an owner ID when you want separate download profiles.

```java
SimpleDownloader downloader = SimpleDownloader.builder(context)
    .setOwnerId("media_downloads")
    .build();
```
Tasks restored by this downloader belong to its owner ID.

### Controls

Control a task through the downloader by ID:

```java
downloader.pause(id);
downloader.resume(id);
downloader.cancel(id);
downloader.retry(id);
downloader.requeue(id);
downloader.remove(id);
downloader.forceDownload(id);
```

Control multiple tasks:

```java
downloader.pauseAll();
downloader.resumeAll();
downloader.cancelAll();
downloader.retryAll();
downloader.requeueAll();
downloader.removeAll();
```

Update a task by ID:

```java
downloader.setWifiOnly(id, true);
downloader.setLockedInQueue(id, true);
downloader.setDeleteOnRemoval(id, true);
```

Find tasks:

```java
DownloadTask task = downloader.getTask(id);
List<DownloadTask> all = downloader.getTasks();
List<DownloadTask> completedTasks = downloader.getTasks(TaskField.STATUS, Status.COMPLETED);
DownloadTask task = downloader.getTask(TaskField.FILE_NAME, fileName);
```
`getTask(TaskField, value)` returns the latest matching task, or `null` when no task matches.
You can filter the task list by any supported `TaskField`.

Available SimpleDownloader instance settings:
```java
.setMaxConcurrent(int max)
.enableHistory(boolean enable)
.enableForeground(boolean enable)
.enableNotifications(boolean enable)
.setProgressInterval(long ms)
.setConnectTimeout(int ms)
.setReadTimeout(int ms)
.setBufferSize(int bytes)
.setRetryCount(int count)
.setRetryPolicy(RetryPolicy retryPolicy)
.setHoldSlotOnPause(boolean enable)
.enableResumeOnNetworkGain(boolean enable)
.setDownloadOnSlotFree(boolean enable)
.setTaskComparator(Comparator<DownloadTask> comparator)
.setSubFolder(String value)
.setHeaders(Map<String,String> headers)
.addHeader(String key, String value)
.setUserAgent(String value)
.setCookies(String value)
.setWifiOnly(boolean enable)
.setDeleteOnRemoval(boolean enable)
```

You can overwrite SimpleDownloader common request fields by setting them again for each request using `DownloadRequest.builder()`

Downloader configuration and state can be get back with:

```java
downloader.getOwnerId();
downloader.getRetryPolicy();
downloader.getConnectTimeout();
downloader.getReadTimeout();
downloader.getProgressInterval();
downloader.getBufferSize();
downloader.getMaxConcurrent();
downloader.getTotalCount();
downloader.getActiveCount();
downloader.getQueuedCount();
downloader.getOccupiedCount();
downloader.getEffectiveMaxConcurrent();
downloader.getSubFolder();
downloader.getHeaders();
downloader.getUserAgent();
downloader.getCookies();
downloader.isDownloading();
downloader.isDownloading(id);
downloader.isWifiOnlyDefault();
downloader.isDeleteOnRemovalDefault();
downloader.areNotificationsEnabled();
downloader.isForegroundEnabled();
downloader.isAdaptiveConcurrencyEnabled();
downloader.hasTask(id);
downloader.hasTask(fileUrl);
downloader.hasListeners()
downloader.hasListener(listener)
downloader.hasObservers()
downloader.hasObserver(observer)
```

If something doesn't work as expected, enable logging to see the internal failure:

```java
SimpleDownloader.enableLogging(true);
```

Disable it for production releases.

More:
- [Callbacks and Listeners](#Callbacks-and-Listeners)
- [Restore tasks](#Restore-tasks-and-Database)
- [Foreground and Notifications](#Foreground-and-Notifications)
- [Cleanup](#Cleanup)

## DownloadRequest

`DownloadRequest` is the description of a single download.

Shortcut factory methods:

```java
DownloadRequest.from(folderUri, fileName, fileUrl)
DownloadRequest.from(folderUri, FileName.AUTO, fileUrl)
DownloadRequest.from(folderPath, fileName, fileUrl)
DownloadRequest.from(folderPath, FileName.AUTO, fileUrl)
DownloadRequest.fromOverwrite(fileUri, fileUrl)
DownloadRequest.fromOverwrite(filePath, fileUrl)
```

Use the builder when you need more control.

```java
DownloadRequest request = DownloadRequest.builder()
    .setFileUrl(fileUrl)
    .setOutput(folderUri, FileName.AUTO)
    .addHeader("Authorization", "Bearer " + token)
    .setPriority(Priority.HIGH)
    .build();
```

Available request settings:

```java
.setId(long id)
.setFileUrl(String fileUrl)
.setOutput(Uri folderUri, String fileName)
.setOutput(Uri folderUri, FileName fileName)
.setOutput(String folderPath, String fileName)
.setOutput(String folderPath, FileName fileName)
.overwrite(String outputPath)
.overwrite(Uri fileUri)
.setSubFolder(String subFolder)
.setMimeType(String mimeType)
.setMimeType(MimeType mimeType)
.setUserAgent(String userAgent)
.addHeader(String key, String value)
.setHeaders(Map<String, String> headers)
.setCookies(String cookies)
.setChecksum(String algorithm, String checksum)
.setPriority(Priority priority)
.setWifiOnly(boolean wifiOnly)
.setLockedInQueue(boolean enable)
.setDeleteOnRemoval(boolean enable)
```
More:
- [Authorize via headers, cookies](#Authorization)
- [Set Subfolder](#Subfolder)
- [FileName and MimeType modes](#FileName-and-MimeType-modes)
- [Checksums](#Checksums)


## DownloadTask
`DownloadTask` is a live task object and provides access to its state, output, configuration, listeners, controls, etc.

### Task Controls and information

```java
task.pause();
task.resume();
task.cancel();
task.retry();
task.requeue();
task.remove();
task.forceDownload();
task.setWifiOnly(true);
task.setLockedInQueue(true);
task.setDeleteOnRemoval(true);

task.getId();
task.getFileUrl();
task.getFileName();
task.getMimeType();

task.getOutputUri();
task.getOutputFile();
task.getOutputDocumentFile();
task.getOutputFolderUri();
task.getOutputFolderPath();
task.getSubFolderPath();
task.getOutputPath();
task.getOverwriteUri();

task.getProgress();
task.getDownloadedBytes();
task.getTotalBytes();
task.getSpeed();
task.getEtaMs();

task.getStatus();
task.getPriority();
task.getError();
task.getCreatedAt();
task.getRetryCount();

task.canPause();
task.canResume();
task.canRetry();

task.isActive();
task.isQueued();
task.isPaused();
task.isWaitingForNetwork();
task.isFinished();
task.isOccupiedSlot();
task.hasListeners()
task.hasListener(listener)
```

Note:
- `cancel()` stops the task and deletes its output.
- `remove()` removes the task from SimpleDownloader register.
- `remove()` deletes the output only when `setDeleteOnRemoval(true)` is enabled.
- `forceDownload()` starts a queued task even when it is locked. It doesn't care about the concurrency limit

More:
- [Task status](#Task-status)
- [Understand TaskField](#TaskField)
- [Task Listeners](#DownloadTask.Listener)
- [Error handling](#Error-handling)

## Callbacks and Listeners
Use listeners and the observer to listen for download updates. All callbacks run on the main thread and are optional.

### SimpleDownloader.Listener

`SimpleDownloader.Listener` receives updates from every task owned by that downloader:

```java
SimpleDownloader.Listener listener = new SimpleDownloader.Listener() {
    @Override
    public void onProgress(int progress, long speed, long etaMs, DownloadTask task) {
        progressBar.setProgress(progress);
        speedText.setText(Formatter.formatSpeed(speed));
        etaText.setText(Formatter.formatEta(etaMs));
        downloadedText.setText(Formatter.formatBytes(task.getDownloadedBytes());
        totalText.setText(Formatter.formatBytes(task.getTotalBytes());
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
Remove listeners when they are no longer needed:

```java
downloader.removeListener(listener);
downloader.removeAllListeners();
```

### DownloadTask.Listener
`DownloadTask.Listener` receives updates only for the task it attached to.

```java
DownloadTask.Listener taskListener = new DownloadTask.Listener() {
    @Override
    public void onProgress(int progress, long speed, long etaMs, DownloadTask task) {
        // Updates for this task only.
        downloadedText.setText(Formatter.formatBytes(task.getDownloadedBytes());
        totalText.setText(Formatter.formatBytes(task.getTotalBytes());
    }

    @Override
    public void onComplete(Uri outputUri, DownloadTask task) {
        // This task finished.
    }
};

task.addListener(taskListener);
```
Remove listeners when they are no longer needed:

```java
task.removeListener(taskListener);
task.removeAllListeners();
```

**Available callbacks are:**

```java
onStart(DownloadTask task) {}
onQueued(int position, DownloadTask task) {}
onProgress(int progress, long speed, long etaMs, DownloadTask task) {}
onPaused(DownloadTask task) {}
onResumed(DownloadTask task) {}
onCancelled(DownloadTask task) {}
onComplete(Uri outputUri, DownloadTask task) {}
onError(Uri outputUri, Exception error, DownloadTask task) {}
onRemoved(boolean outputDeleted, DownloadTask task) {}
onRetry(int attempt, DownloadTask task) {}
onWaitingForNetwork(int networkType, DownloadTask task) {}
onStatusChanged(Status status, DownloadTask task) {}
onActiveChanged(boolean isActive, DownloadTask task) {}
onLifecycleChanged(int lifecycle, DownloadTask task) {}
```
The callback method signatures are the same for `DownloadTask.Listener` and `SimpleDownloader.Listener`.

> `onStart()` can run again when a task starts after resume or retry. Use `onLifecycleChanged()` when you need to know the beginning or end of the full task lifecycle.

### TaskListObaerver
`TaskListObserver` observes the full task list. Use it when showing all downloads in a list, RecyclerView, etc.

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
The list passed to `onTasksChanged()` is an unmodifiable snapshot. The `DownloadTask` objects inside it are still live and can update.

Release it when not needed:

```java
downloader.removeObserver(observer);
```
**Full cleanup:**
- `SimpleDownloader.Listener`
- `DownloadTask.Listener`
- `TaskListObserver`

```java
downloader.releaseAllCallbacks();
```

## Restore tasks and Database

Restore methods are configured on the `SimpleDownloader.Builder`:

```java
SimpleDownloader downloader = SimpleDownloader.builder(context)
    .restoreTasks(true) // Enabled by default
    .build();
```
When desabled the previous tasks won't be restore. 

You can control whether previously active/downloading tasks should automatically resume after restore using:
```java
SimpleDownloader downloader = SimpleDownloader.builder(context)
    .setResumeActiveOnRestore(true) // Enabled by default
    .build();
```
When desabled, the task restored as paused, You can resume them normally whenever you want:

```java
downloader.resumeAll();
// Or
DownloadTask task = downloader.getTask(id);
task.resume();
```

Finished tasks are kept in the database only when history is enabled:

```java
SimpleDownloader downloader = SimpleDownloader.builder(context)
   .enableHistory(true) // Desabled by default
   .built();
```

**Clear database**

Clear the persisted data for the tasks form the database or reset the internal data table. 
This does not delete the downloaded file or remove the task from in-memory registry.

```java
SimpleDownloader.database().deleteForTask(taskId);
SimpleDownloader.database().deleteForOwner(ownerId);
SimpleDownloader.database().deleteForDefaultOwner();
SimpleDownloader.database().deleteForAll();
SimpleDownloader.database().resetTasksTable();
```

> Read the Javadoc for the methods before using. These can cause unwanted tasks data lose.

## Queue and concurrency

By default, SimpleDownloader uses automatic concurrency. It starts with 1 and can increase up to 10 slots based on download speed.

Automatic concurrency is enabled with `setMaxConcurrent(0)` or when it is not set.

Use a fixed number of concurrent downloads when needed:

```java
SimpleDownloader downloader = SimpleDownloader.builder(context)
    .setMaxConcurrent(3)
    .build();
```

There is also a global concurrency cap shared by downloader instances:

```java
SimpleDownloader.setGlobalConcurrent(5);
```
Use `0` to disable the global cap.

Hold slot on pause:
```java
// Builder
SimpleDownloader.builder(context)
    .setHoldSlotOnPause(true)
    .build();

// or at runtime
downloader.setHoldSlotOnPause(true);
```
When true, a paused task keeps its concurrency slot occupied instead of releasing it for other queued tasks. Default is false.

Stop queued tasks from starting automatically when a slot becomes free:

```java
downloader.setDownloadOnSlotFree(false);
```
When false, queued tasks do not auto start when a slot becomes free. You must explicitly resume / force them. Default is true.

Lock a queued task:

```java
task.setLockedInQueue(true);

// or
downloader.setLockedInQueue(id);
```

## Task Priorities

```java
Priority.HIGH
Priority.NORMAL
Priority.LOW

// HIGH > NORMAL > LOW
```

## Task status

Available statuses:
```java
Status.STARTING
Status.QUEUED
Status.CONNECTING
Status.DOWNLOADING
Status.PAUSED
Status.CANCELLED
Status.WAITING_FOR_NETWORK
Status.RETRYING
Status.COMPLETED
Status.FAILED
```

Convenience methods on Status:
`isActive()`, `isFinished()`, `isQueued()`, `isPaused()`, `isComplete()`, `isFailed()`, `isCancelled()`, etc.

## Retry policy

The default retry policy allows one automatic retry. Configure it when needed:

```java
RetryPolicy retryPolicy = RetryPolicy.builder()
    .retryCount(3)
    .initialDelayMs(750)
    .multiplier(2.0)
    .maxDelayMs(30_000)
    .build();

SimpleDownloader downloader = SimpleDownloader.builder(context)
    .setRetryPolicy(retryPolicy)
    .build();
```

Or simply set the retry count:

```java
SimpleDownloader.builder(context)
    .setRetryCount(3)
    .build();
```

```java
RetryPolicy retryPolicy = RetryPolicy.ofAttempts(3);
```

Read the configured retry policy when needed:
```java
retryPolicy.getRetryCount();
retryPolicy.getInitialDelayMs();
retryPolicy.getMaxDelayMs();
retryPolicy.getMultiplier();
```

## MIME Type

A MIME type is used to identify the format of a file. SimpleDownloader resolves it automatically, but you can set it explicitly:

```java
DownloadRequest request = DownloadRequest.builder()
    .setOutput(folderUri, "manual.pdf")
    .setMimeType("application/pdf")
    .setFileUrl(fileUrl)
    .build();
```

Or use automatic resolution:

```java
.setMimeType(MimeType.AUTO)
```

Resolve the MIME type from the final file name only:

```java
.setMimeType(MimeType.FROM_NAME)
```

## FileName and MimeType modes

```java
FileName.AUTO
FileName.TIME_BASED
```

```java
MimeType.AUTO
MimeType.FROM_NAME
```

- `FileName.AUTO` uses the URL, response headers, file extension, and content type to resolve the name.
- `FileName.TIME_BASED` creates a time-based file name.
- `MimeType.AUTO` uses the URL, response headers, file extension, and content type to resolve the MIME type.
- `MimeType.FROM_NAME` resolves it from the file name.

## Subfolder

A subfolder is an optional folder inside the main output folder where you want the downloaded file to be saved.

```java
DownloadRequest request = DownloadRequest.builder()
    .setOutput(folderUri, FileName.AUTO)
    .setSubFolder("App")
    .setFileUrl(fileUrl)
    .build();
```

Subfolders can be nested, for example `"App/videos"`. They work with filesystem paths, SAF/document-tree output, and MediaStore output.

## Authorization 
Authorize via headers, cookies, and a user agent.

```java
DownloadRequest request = DownloadRequest.builder()
    .setOutput(folderUri, FileName.AUTO)
    .setFileUrl(fileUrl)
    .setUserAgent(userAgent)
    .addHeader("Authorization", "Bearer " + token)
    .addHeader("Referer", pageUrl)   // or .setHeaders(headersMap);
    .setCookies("session=" + sessionId)
    .setWifiOnly(true)
    .build();
```

**You can set common authorization on the `downloader` directly:**

```java
Map<String, String> headers = new HashMap<>();
headers.put("Authorization", "Bearer " + token);
headers.put("Referer", pageUrl);
downloader.setHeaders(headers);

//Or add a single common header:
downloader.addHeader("Authorization", "Bearer " + token);
```

Set a common user agent or cookies:

```java
downloader.setUserAgent(userAgent);
downloader.setCookies(cookies);
```

## Network

```java
boolean available = downloader.isNetworkAvailable();
int networkType = downloader.getNetworkType();
```

Network constants:

```java
SimpleDownloader.NETWORK_TYPE_NONE
SimpleDownloader.NETWORK_TYPE_UNKNOWN
SimpleDownloader.NETWORK_TYPE_WIFI
SimpleDownloader.NETWORK_TYPE_CELLULAR
SimpleDownloader.NETWORK_TYPE_ETHERNET
SimpleDownloader.NETWORK_TYPE_BLUETOOTH
SimpleDownloader.NETWORK_TYPE_VPN
SimpleDownloader.NETWORK_TYPE_USB
SimpleDownloader.NETWORK_TYPE_ROAMING
```

By default, waiting tasks automatically resume when the network becomes available. Disable this when needed:

```java
downloader.enableResumeOnNetworkGain(false);
```

You can set Wi-Fi-only downloader too:

```java
downloader.setWifiOnly(true);
```
## Foreground and Notifications

Run tasks using a foreground service:

```java
SimpleDownloader downloader = SimpleDownloader.builder(context)
    .enableForeground(true)
    .build();
```
Make sure declare permissions in manufast. View [Setup guide](#Setup).

Notifications are disabled by default. Foreground mode automatically enables notifications.
- Foreground mode cannot be enabled without notifications.
- Notifications can be enabled without foreground mode.

Use `DownloadNotification.getInstance()` to get a copy of the default notification configuration, then customize only the options you need:
```java
DownloadNotification notification = DownloadNotification.getInstance();

notification.setAutoCancel(false)
    .setShowPauseAction(true)
    .setShowCancelAction(false);
```

You can create a notification configuration from using `DownloadNotification.Builder`:
```java
DownloadNotification notification = DownloadNotification.builder()
    .setChannelId("my_downloads")
    .setChannelName("My Downloads")
    .setChannelDescription("Download notifications")
    .build();
```

To castomize the notifications, use `DownloadNotification.Factory`. Override only the notification methods you want to customize. Returning null uses the library's default:
```java
notification.setFactory(new DownloadNotification.Factory() {
	@Override
	public Notification buildProgress(Notification.Builder builder, DownloadTask task, Bitmap thumbnail, String content, String subText, boolean indeterminate) {
		
		builder.setContentTitle(task.getFileName())
		       .setContentText(content)
		       .setProgress(100, task.getProgress(), indeterminate);
		
		if (task.isPaused()) {
			builder.addAction(android.R.drawable.ic_media_play, "Resume", DownloadService.performAction(DownloadService.ACTION_RESUME, task));
		} else {
			builder.addAction(android.R.drawable.ic_media_pause, "Pause", DownloadService.performAction(DownloadService.ACTION_PAUSE, task));
		}
		
		if (thumbnail != null) builder.setLargeIcon(thumbnail);
		return builder.build();  // return your custom Notification
	}
	
	@Override
	public Notification buildComplete(Notification.Builder builder, DownloadTask task, Uri fileUri, Bitmap thumbnail) {
		// Customize complete notification.
		return builder.build();
	}
	
	@Override
	public Notification buildFailed(Notification.Builder builder, DownloadTask task, Throwable error, Bitmap thumbnail) {
		// Customize failed notification 
		return builder.build();
	}
	
	@Override
	public Notification buildSummary(Notification.Builder builder, int count, boolean foregroundMode) {
		// Customize the group summary notification
		return builder.build();
	}
}
```

Use the action strings when building custom notification actions that talk to the service:
```java
DownloadService.ACTION_PAUSE DownloadService.ACTION_RESUME
DownloadService.ACTION_CANCEL
DownloadService.ACTION_RETRY
DownloadService.ACTION_DISMISS
DownloadService.ACTION_REMOVE
DownloadService.EXTRA_TASK_ID
```

Use `DownloadService.performAction(...)` to perform any action on the service:
```java
PendingIntent pauseIntent = DownloadService.performAction(DownloadService.ACTION_PAUSE, task);
```

Apply the notification to the downloader:
```java
SimpleDownloader downloader = SimpleDownloader.builder(context)
    .enableNotifications(true)
    .setNotification(notification)
    .build();
```

**DownloadNotification.Builder configurations:**
```java
.setChannelId(String channelId)
.setChannelName(String channelName)
.setChannelDescription(String channelDescription)
.setChannelImportance(int channelImportance)
.setForegroundId(int foregroundNotificationId)
.setSoundEnabled(boolean soundEnabled)
.setSound(Uri soundUri)
.setVibrationEnabled(boolean vibrationEnabled)
.setVibrationPattern(long[] vibrationPattern)
.build()
```

**DownloadNotification configurations:**
```java
.setSmallIcon(int smallIcon)
.setCompleteIcon(int completeIcon)
.setErrorIcon(int errorIcon)
.setColorAccent(int colorAccent)
.setColorAccentResource(int colorAccentRes)
.clearColorAccent()
.setColorized(boolean colorized)
.setAutoCancel(boolean autoCancel)
.setClickIntent(PendingIntent pendingIntent)
.setGroupKey(String groupKey)
.setLockscreenVisibility(int visibility)
.setThumbnail(Bitmap bitmap)
.clearThumbnail()
.setShowThumbnail(boolean showThumbnail)
.setShowPauseAction(boolean showPauseAction)
.setShowCancelAction(boolean showCancelAction)
.setShowRetryAction(boolean showRetryAction)
.setShowCompleteNotification(boolean showCompleteNotification)
.setShowErrorNotification(boolean showErrorNotification)
.setNotificationUpdateInterval(long millis)
.setFactory(Factory factory)
.clearFactory()
```

`DownloadNotification` configuration is optional. When notifications are enabled without a custom configuration, the default configuration is used.

SimpleDownloader has a built-in thumbnail system for notifications. It can generate thumbnails from supported video, image, audio, APK, and PDF files.

You can also set a thumbnail directly:

```java
notification.setThumbnail(bitmap);
```

## Checksums

Verify the completed file with algorithms supported by `MessageDigest`, such as SHA-256, SHA-1, or MD5:

```java
DownloadRequest request = DownloadRequest.builder()
    .setChecksum("SHA-256", expectedChecksum)
    .setOutput(folderUri, FileName.AUTO)
    .setFileUrl(fileUrl)
    .build();
```

## Error handling

Download failures are reported as `DownloadException` when the library can classify the failure:

```java
@Override
public void onError(Uri outputUri, Exception error, DownloadTask task) {
    if (!(error instanceof DownloadException)) return;

    DownloadException failure = (DownloadException) error;

    DownloadException.Type type = failure.getType();
    int httpCode = failure.getCode();
    boolean retryable = failure.isRetryable();
    Throwable cause = failure.getCause();
}
```

Error types:

```java
DownloadException.Type.NETWORK_LOST
DownloadException.Type.TIMEOUT
DownloadException.Type.DNS_ERROR
DownloadException.Type.SSL_ERROR
DownloadException.Type.HTTP_ERROR
DownloadException.Type.ENOSPC
DownloadException.Type.FILE_ERROR
DownloadException.Type.STORAGE_PERMISSION_DENIED
DownloadException.Type.OUTPUT_INVALID
DownloadException.Type.RANGE_NOT_SUPPORTED
DownloadException.Type.EMPTY_RESPONSE
DownloadException.Type.CHECKSUM_FAILED
DownloadException.Type.CANCELLED
DownloadException.Type.UNKNOWN
```

For HTTP errors, `getCode()` contains the HTTP status code. For errors without an HTTP status, the code is not an HTTP status code.

## Custom HTTP client

Use your own `OkHttpClient`:

```java
OkHttpClient client = new OkHttpClient.Builder()
    .followRedirects(true)
    .build();

SimpleDownloader downloader = SimpleDownloader.builder(context)
    .setHttpClient(client)
    .build();
```

The HTTP client cannot be replaced while a worker is running or already scheduled.

## Custom task list order

Use a custom comparator for the task list:

```java
SimpleDownloader downloader = SimpleDownloader.builder(context)
    .setTaskComparator(myComparator)
    .build();
```

Sorting is disabled by default. Enable it when needed:

```java
downloader.enableSorting(true);
```

## TaskField

`TaskField` is used to tell SimpleDownloader which property of a download task you want to filter or search by.

For example:
```java
List<DownloadTask> tasks = downloader.getTasks(TaskField.STATUS, Status.COMPLETED);
```
This means: get tasks whose STATUS is COMPLETED. 

- field = WHAT should it check?
- value = WHAT should it equal?

Available TaskFields:

```java
ID
FILE_URL
STATUS
PRIORITY
MIME_TYPE
FILE_NAME
CREATED_AT
WIFI_ONLY
PROGRESS
BYTES_DOWNLOADED
TOTAL_BYTES
OUTPUT_URI
OUTPUT_PATH
OVERWRITE_URI
OVERWRITE_PATH
OUTPUT_FOLDER_URI
OUTPUT_FOLDER_PATH
SUB_FOLDER_PATH
DELETE_ON_REMOVAL
LOCKED_IN_QUEUE
```

## Cleanup

When listeners and observers are owned by an Activity or Fragment, release them from the same downloader instance:

```java
@Override
protected void onDestroy() {
    downloader.releaseAllCallbacks();
    super.onDestroy();
}
```

You can also remove a specific listener or observer with `removeListener()` and `removeObserver()`.

Call `shutdown()` only when you intentionally want to stop the downloader and release its workers, network callbacks, HTTP resources, thumbnails, and other runtime resources:

```java
downloader.shutdown();
```

For the default-owner instance You can also use:

```java
SimpleDownloader.shutdownDefault();
```

You do not need to call `shutdown()` normally or when an Activity is destroyed. Do not use a shut down downloader again.

## Utilities

```java
import com.jeetarc.simpledownloader.util.<ClassName>;
```

```java
String size = Formatter.formatBytes(bytes);
String speed = Formatter.formatSpeed(bytesPerSecond);
String eta = Formatter.formatEta(etaMs);
String ratio = Formatter.formatRatio(part, total);
Formatter.formatTime(timeMillis, format)
// more
```

`TypeResolver` is used internally, but it is also available for resolving file extensions and MIME types. If unresolved it returns `""` (empty String).

```java
String extension = TypeResolver.getExtension(fileName);
String mime = TypeResolver.getMimeFromName(fileName);
String mimeFromUrl = TypeResolver.getMimeFromUrl(fileUrl);
// more
```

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
  <img src="https://raw.githubusercontent.com/jeetarc/SimpleDownloader/refs/heads/main/assets/SimpleDownloader-logo-rounded-512x512px.png" style="width: 20%;" />
</p>

*Copyright (c) 2026 Jeet / Jeetarc.*
