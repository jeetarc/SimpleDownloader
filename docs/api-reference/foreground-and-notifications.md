# Foreground and Notifications

SimpleDownloader supports foreground service execution and built-in download notifications. You can enable notifications independently or use foreground mode for downloads that need foreground service execution.

## Foreground mode

=== "Java"

    ```java title="Enable foreground mode through the builder"
    SimpleDownloader downloader = SimpleDownloader.builder(context)
        .enableForeground(true)
        .build();
    ```

=== "Kotlin"

    ```kotlin title="Enable foreground mode through the builder"
    val downloader = SimpleDownloader.builder(context)
        .enableForeground(true)
        .build()
    ```

Foreground mode automatically enables notifications.

!!! tip "Important"

    - Foreground mode cannot be enabled without notifications.
    - Notifications can be enabled without foreground mode.
    - Foreground mode requires the appropriate manifest permissions.

See [Setup](../getting-started/installation-and-setup.md#Setup) for permission configuration.

## Enable notifications without foreground mode

Notifications are disabled by default. You can enable them independently:

=== "Java"

    ```java
    SimpleDownloader downloader = SimpleDownloader.builder(context)
        .enableNotifications(true)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val downloader = SimpleDownloader.builder(context)
        .enableNotifications(true)
        .build()
    ```

When notifications are enabled without a custom configuration, SimpleDownloader uses its default notification configuration.

## Customize the default notification

Use `DownloadNotification.getInstance()` to obtain a copy of the default notification configuration. You can then change only the options you need.

=== "Java"

    ```java
    DownloadNotification notification = DownloadNotification.getInstance();

    notification.setAutoCancel(false)
        .setShowPauseAction(true)
        .setShowCancelAction(false);
    ```

=== "Kotlin"

    ```kotlin
    val notification = DownloadNotification.getInstance()

    notification.setAutoCancel(false)
        .setShowPauseAction(true)
        .setShowCancelAction(false)
    ```

## Create a notification configuration

You can create a notification configuration using `DownloadNotification.Builder`.

=== "Java"

    ```java
    DownloadNotification notification = DownloadNotification.builder()
        .setChannelId("my_downloads")
        .setChannelName("My Downloads")
        .setChannelDescription("Download notifications")
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val notification = DownloadNotification.builder()
        .setChannelId("my_downloads")
        .setChannelName("My Downloads")
        .setChannelDescription("Download notifications")
        .build()
    ```

### Builder options

| Method | Description |
|---|---|
| `setChannelId(String)` | Sets the notification channel ID. |
| `setChannelName(String)` | Sets the notification channel name. |
| `setChannelDescription(String)` | Sets the notification channel description. |
| `setChannelImportance(int)` | Sets the channel importance. |
| `setForegroundId(int)` | Sets the foreground notification ID. |
| `setSoundEnabled(boolean)` | Enables or disables notification sound. |
| `setSound(Uri)` | Sets the notification sound URI. |
| `setVibrationEnabled(boolean)` | Enables or disables vibration. |
| `setVibrationPattern(long[])` | Sets the vibration pattern. |
| `build()` | Builds the notification configuration. |

## Apply the notification configuration

Pass your `DownloadNotification` instance to the downloader using `setNotification()`.

=== "Java"

    ```java
    SimpleDownloader downloader = SimpleDownloader.builder(context)
        .enableNotifications(true)
        .setNotification(notification)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val downloader = SimpleDownloader.builder(context)
        .enableNotifications(true)
        .setNotification(notification)
        .build()
    ```

## Notification customization options

`DownloadNotification` provides methods to customize the appearance and behavior of notifications.

| Method | Description |
|---|---|
| `setSmallIcon(int)` | Sets the small notification icon. |
| `setCompleteIcon(int)` | Sets the completion notification icon. |
| `setErrorIcon(int)` | Sets the error notification icon. |
| `setColorAccent(int)` | Sets the notification accent color. |
| `setColorAccentResource(int)` | Sets the accent color from a resource. |
| `clearColorAccent()` | Clears the configured accent color. |
| `setColorized(boolean)` | Enables or disables colorized notifications. |
| `setAutoCancel(boolean)` | Controls automatic dismissal when tapped. |
| `setClickIntent(PendingIntent)` | Sets the notification click action. |
| `setGroupKey(String)` | Sets the notification group key. |
| `setLockscreenVisibility(int)` | Sets lock-screen visibility. |
| `setThumbnail(Bitmap)` | Sets a notification thumbnail. |
| `clearThumbnail()` | Clears the configured thumbnail. |
| `setShowThumbnail(boolean)` | Controls thumbnail visibility. |
| `setShowPauseAction(boolean)` | Shows or hides the pause action. |
| `setShowCancelAction(boolean)` | Shows or hides the cancel action. |
| `setShowRetryAction(boolean)` | Shows or hides the retry action. |
| `setShowCompleteNotification(boolean)` | Controls completion notifications. |
| `setShowErrorNotification(boolean)` | Controls error notifications. |
| `setNotificationUpdateInterval(long)` | Sets the notification update interval. |
| `setFactory(Factory)` | Sets a custom notification factory. |
| `clearFactory()` | Clears the custom notification factory. |

## Custom notification factory

For more control over notification content, use `DownloadNotification.Factory`. Override only the notification methods you want to customize. Returning `null` uses the library's default notification.

The factory provides four notification methods:

| Method | Purpose |
|---|---|
| `buildProgress()` | Builds a download progress notification. |
| `buildComplete()` | Builds a completed-download notification. |
| `buildFailed()` | Builds a failed-download notification. |
| `buildSummary()` | Builds the grouped summary notification. |

=== "Java"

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

            if (thumbnail != null) {
                builder.setLargeIcon(thumbnail);
            }

            return builder.build();
        }

        @Override
        public Notification buildComplete(Notification.Builder builder, DownloadTask task, Uri fileUri, Bitmap thumbnail) {
            // Customize the completion notification.
            return builder.build();
        }

        @Override
        public Notification buildFailed(Notification.Builder builder, DownloadTask task, Throwable error, Bitmap thumbnail) {
            // Customize the failed notification.
            return builder.build();
        }

        @Override
        public Notification buildSummary(Notification.Builder builder, int count, boolean foregroundMode) {
            // Customize the group summary notification.
            return builder.build();
        }
    });
    ```

=== "Kotlin"

    ```kotlin
    notification.setFactory(object : DownloadNotification.Factory {
        override fun buildProgress(builder: Notification.Builder, task: DownloadTask, thumbnail: Bitmap?, content: String, subText: String?, indeterminate: Boolean): Notification? {
            builder.setContentTitle(task.getFileName())
                .setContentText(content)
                .setProgress(100, task.getProgress(), indeterminate)

            if (task.isPaused()) {
                builder.addAction(android.R.drawable.ic_media_play, "Resume", DownloadService.performAction(DownloadService.ACTION_RESUME, task))
            } else {
                builder.addAction(android.R.drawable.ic_media_pause, "Pause", DownloadService.performAction(DownloadService.ACTION_PAUSE, task))
            }

            thumbnail?.let {
                builder.setLargeIcon(it)
            }

            return builder.build()
        }

        override fun buildComplete(builder: Notification.Builder, task: DownloadTask, fileUri: Uri?, thumbnail: Bitmap?): Notification? {
            // Customize the completion notification.
            return builder.build()
        }

        override fun buildFailed(builder: Notification.Builder, task: DownloadTask, error: Throwable?, thumbnail: Bitmap?): Notification? {
            // Customize the failed notification.
            return builder.build()
        }

        override fun buildSummary(builder: Notification.Builder, count: Int, foregroundMode: Boolean): Notification? {
            // Customize the group summary notification.
            return builder.build()
        }
    })
    ```

## Notification actions

SimpleDownloader provides action strings for controlling downloads through the notification service.

| Action | Description |
|---|---|
| `DownloadService.ACTION_PAUSE` | Pauses a download. |
| `DownloadService.ACTION_RESUME` | Resumes a download. |
| `DownloadService.ACTION_CANCEL` | Cancels a download. |
| `DownloadService.ACTION_RETRY` | Retries a download. |
| `DownloadService.ACTION_DISMISS` | Dismisses a notification. |
| `DownloadService.ACTION_REMOVE` | Removes a task. |
| `DownloadService.EXTRA_TASK_ID` | Extra containing the task ID. |

Use `DownloadService.performAction()` to create a `PendingIntent` for a task action.

=== "Java"

    ```java
    PendingIntent pauseIntent = DownloadService.performAction(DownloadService.ACTION_PAUSE, task);
    ```

=== "Kotlin"

    ```kotlin
    val pauseIntent = DownloadService.performAction(DownloadService.ACTION_PAUSE, task)
    ```

You can use the returned `PendingIntent` when building custom notification actions.

## Notification thumbnails

SimpleDownloader includes a built-in thumbnail system for supported file types. It can generate thumbnails for:

- Video files
- Image files
- Audio files
- APK files
- PDF files

=== "Java"

    ```java title="You can also provide a thumbnail manually"
    notification.setThumbnail(bitmap);
    ```

=== "Kotlin"

    ```kotlin title="You can also provide a thumbnail manually"
    notification.setThumbnail(bitmap)
    ```


=== "Java"

    ```java title="Control whether thumbnails are displayed"
notification.setShowThumbnail(true);
    ```

=== "Kotlin"

    ```kotlin title="Control whether thumbnails are displayed"
    notification.setShowThumbnail(true)
    ```

!!! tip "Important notes"

    - Notifications are disabled by default.
    - Foreground mode automatically enables notifications.
    - Foreground mode cannot run without notifications.
    - Notifications can be enabled without foreground mode.
    - A custom `DownloadNotification` configuration is optional.
    - Without a custom configuration, the library uses its default notification configuration.
    - Returning `null` from a custom factory method uses the library's default notification for that method.

## Related documentation
- [Installation and Setup](../getting-started/installation-and-setup.md)
- [DownloadTask](download-task.md)
- [Listeners and Callbacks](listeners-and-callbacks.md)
