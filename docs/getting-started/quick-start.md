# Quick Start

## 1. Get a SimpleDownloader instance

Get the default instance:

=== "Java"

    ```java
    SimpleDownloader downloader = SimpleDownloader.getInstance(context);
    ```

=== "Kotlin"

    ```kotlin
    val downloader = SimpleDownloader.getInstance(context)
    ```

Or create your own instance:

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

## 2. Start a download

SimpleDownloader supports three built-in storage modes.

### A. Download to a filesystem folder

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

### B. Download to a MediaStore collection

Available on Android 10 and newer.

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.from(
        MediaStore.Downloads.EXTERNAL_CONTENT_URI,
        FileName.AUTO,
        fileUrl
    );

    DownloadTask task = downloader.startDownload(request);
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.from(
        MediaStore.Downloads.EXTERNAL_CONTENT_URI,
        FileName.AUTO,
        fileUrl
    )

    val task = downloader.startDownload(request)
    ```

You can also use other MediaStore collections:

```java
MediaStore.Images.Media.EXTERNAL_CONTENT_URI
MediaStore.Video.Media.EXTERNAL_CONTENT_URI
MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
```

### C. Download to a selected folder using SAF

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.from(treeUri, FileName.AUTO, fileUrl);
    DownloadTask task = downloader.startDownload(request);
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.from(treeUri, FileName.AUTO, fileUrl)
    val task = downloader.startDownload(request)
    ```

Keep the URI permission:

=== "Java"

    ```java
    int flags = Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION;
    getContentResolver().takePersistableUriPermission(treeUri, flags);
    ```

=== "Kotlin"

    ```kotlin
    val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
    contentResolver.takePersistableUriPermission(treeUri, flags)
    ```

## 3. Use a custom file name

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.from(folderPath, "example.mp4", fileUrl
    );
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.from(folderPath, "example.mp4", fileUrl)
    ```

> SimpleDownloader creates a new file inside each output folder. If the same name already exists, it creates a unique name automatically.

## 4. Overwrite an existing file

### A. Using a DocumentFile URI or specific MediaStore item URI

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.fromOverwrite(fileUri, fileUrl);
    DownloadTask task = downloader.startDownload(request);
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.fromOverwrite(fileUri, fileUrl)
    val task = downloader.startDownload(request)
    ```

### B. Using a file path

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.fromOverwrite(file.getAbsolutePath(), fileUrl);
    DownloadTask task = downloader.startDownload(request);
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.fromOverwrite(file.absolutePath, fileUrl)
    val task = downloader.startDownload(request)
    ```

## 5. Start multiple downloads

=== "Java"

    ```java
    List<DownloadRequest> requests = new ArrayList<>();
    requests.add(DownloadRequest.from(folderUri, "one.mp4", url1));
    requests.add(DownloadRequest.from(folderUri, "two.mp4", url2));
    requests.add(DownloadRequest.from(folderUri, "three.mp4", url3));

    List<DownloadTask> tasks = downloader.startDownloads(requests);
    ```

=== "Kotlin"

    ```kotlin
    val requests = listOf(
        DownloadRequest.from(folderUri, "one.mp4", url1),
        DownloadRequest.from(folderUri, "two.mp4", url2),
        DownloadRequest.from(folderUri, "three.mp4", url3)
    )

    val tasks = downloader.startDownloads(requests)
    ```

## Related Documention:
- [Installation and Setup](getting-started/installation-and-setup.md)
- [SimpleDownloader](api-reference/simple-downloader)
- [DownloadRequest](api-reference/download-request.md)
- [DownloadTask](api-reference/download-task.md)
- [Listeners and Callbacks](api-reference/listeners-and-callbacks.md)
