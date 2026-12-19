# DownloadRequest

`DownloadRequest` describes a single download. It contains the information SimpleDownloader needs to download a file, including its source URL, output destination, filename, request headers, and other options. You can create a request using the shortcut factory methods or use the builder when you need additional configuration.

## 1. Creating a DownloadRequest

### Using Factory Methods

`DownloadRequest` provides shortcut methods for common download destinations.

| Method | Description |
|---|---|
| `from(Uri folderUri, String fileName, String fileUrl)` | Creates a request with a custom filename in a URI-based folder. |
| `from(Uri folderUri, FileName fileName, String fileUrl)` | Creates a request in a URI-based folder using a filename mode. |
| `from(String folderPath, String fileName, String fileUrl)` | Creates a request with a custom filename in a filesystem folder. |
| `from(String folderPath, FileName fileName, String fileUrl)` | Creates a request in a filesystem folder using a filename mode. |
| `fromOverwrite(Uri fileUri, String fileUrl)` | Creates a request to overwrite a specific URI. |
| `fromOverwrite(String filePath, String fileUrl)` | Creates a request to overwrite a specific filesystem path. |

### Filesystem Folder

Download a file into a filesystem folder.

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

### MediaStore Folder

You can use a MediaStore collection as the output destination. The following example uses the Downloads collection.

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

Other available MediaStore collections include:

```java
MediaStore.Images.Media.EXTERNAL_CONTENT_URI
MediaStore.Video.Media.EXTERNAL_CONTENT_URI
MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
```

### Storage Access Framework (SAF)

Use a selected document-tree URI to save downloads into a folder chosen by the user.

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

Keep the URI permission so the application can continue accessing the selected folder.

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

See the [Setup guide](../getting-started/installation-and-setup.md#setup) for storage-related setup information.

## 2. Custom Filename

You can provide a custom filename instead of using automatic filename resolution.

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.from(folderUri, "example.mp4", fileUrl);
    DownloadTask task = downloader.startDownload(request);
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.from(folderUri, "example.mp4", fileUrl)
    val task = downloader.startDownload(request)
    ```

SimpleDownloader creates a new file inside the output folder. If the same filename already exists, it creates a unique filename automatically.

## 3. Overwriting an Existing File

Use `fromOverwrite()` when you want to download directly into an existing file instead of creating a new one.

### Using a URI

This can be used with a DocumentFile URI or a specific MediaStore item URI.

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

### Using a Filesystem Path

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.fromOverwrite(filePath, fileUrl);
    DownloadTask task = downloader.startDownload(request);
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.fromOverwrite(filePath, fileUrl)
    val task = downloader.startDownload(request)
    ```

You can also configure overwrite behavior through the builder using `overwrite()`.

```java
.overwrite(String outputPath)
.overwrite(Uri fileUri)
```

## 4. Using the Builder

Use `DownloadRequest.builder()` when you need to configure additional request options.

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.builder()
        .setFileUrl(fileUrl)
        .setOutput(folderUri, FileName.AUTO)
        .addHeader("Authorization", "Bearer " + token)
        .setPriority(Priority.HIGH)
        .build();

    DownloadTask task = downloader.startDownload(request);
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.builder()
        .setFileUrl(fileUrl)
        .setOutput(folderUri, FileName.AUTO)
        .addHeader("Authorization", "Bearer $token")
        .setPriority(Priority.HIGH)
        .build()

    val task = downloader.startDownload(request)
    ```

### Available Builder Methods

| Method | Description |
|---|---|
| `setId(long id)` | Sets the request ID. |
| `setFileUrl(String fileUrl)` | Sets the download URL. |
| `setOutput(Uri folderUri, String fileName)` | Sets a URI-based output folder and filename. |
| `setOutput(Uri folderUri, FileName fileName)` | Sets a URI-based output folder and filename mode. |
| `setOutput(String folderPath, String fileName)` | Sets a filesystem output folder and filename. |
| `setOutput(String folderPath, FileName fileName)` | Sets a filesystem output folder and filename mode. |
| `overwrite(String outputPath)` | Sets an existing filesystem path to overwrite. |
| `overwrite(Uri fileUri)` | Sets an existing URI to overwrite. |
| `setSubFolder(String subFolder)` | Sets a subfolder inside the output folder. |
| `setMimeType(String mimeType)` | Sets the MIME type using a string. |
| `setMimeType(MimeType mimeType)` | Sets the MIME type using a `MimeType` option. |
| `setUserAgent(String userAgent)` | Sets the request user agent. |
| `addHeader(String key, String value)` | Adds a request header. |
| `setHeaders(Map<String, String> headers)` | Sets request headers. |
| `setCookies(String cookies)` | Sets request cookies. |
| `setChecksum(String algorithm, String checksum)` | Sets the checksum information. |
| `setPriority(Priority priority)` | Sets the download priority. |
| `setWifiOnly(boolean wifiOnly)` | Restricts the request to Wi-Fi. |
| `setLockedInQueue(boolean enable)` | Locks or unlocks the task in the queue. |
| `setDeleteOnRemoval(boolean enable)` | Configures output deletion when the task is removed. |

## 6. Subfolder

A subfolder is an optional folder inside the main output folder where you want the downloaded file to be saved.

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.builder()
        .setOutput(folderUri, FileName.AUTO)
        .setSubFolder("App")
        .setFileUrl(fileUrl)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.builder()
        .setOutput(folderUri, FileName.AUTO)
        .setSubFolder("App")
        .setFileUrl(fileUrl)
        .build()
    ```

Subfolders work with filesystem paths, SAF/document-tree output, and MediaStore output.

## 7. Headers, Cookies, and User Agent

If some download URLs require authorization or additional request information. You can configure headers, cookies, and a user agent directly on the request.

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.builder()
        .setOutput(folderUri, FileName.AUTO)
        .setFileUrl(fileUrl)
        .setUserAgent(userAgent)
        .addHeader("Authorization", "Bearer " + token)
        .addHeader("Referer", pageUrl)
        .setCookies("session=" + sessionId)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.builder()
        .setOutput(folderUri, FileName.AUTO)
        .setFileUrl(fileUrl)
        .setUserAgent(userAgent)
        .addHeader("Authorization", "Bearer $token")
        .addHeader("Referer", pageUrl)
        .setCookies("session=$sessionId")
        .build()
    ```

### Setting Multiple Headers

You can use `setHeaders()` to provide a map of request headers.

=== "Java"

    ```java
    Map<String, String> headers = new HashMap<>();
    headers.put("Authorization", "Bearer " + token);
    headers.put("Referer", pageUrl);

    DownloadRequest request = DownloadRequest.builder()
        .setFileUrl(fileUrl)
        .setOutput(folderUri, FileName.AUTO)
        .setHeaders(headers)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val headers = mapOf("Authorization" to "Bearer $token", "Referer" to pageUrl)

    val request = DownloadRequest.builder()
        .setFileUrl(fileUrl)
        .setOutput(folderUri, FileName.AUTO)
        .setHeaders(headers)
        .build()
    ```

### Request-Specific and Common Configuration

You can also configure common headers, cookies, and user-agent settings on the `SimpleDownloader` instance.
Request settings configured through `DownloadRequest.builder()` can override the corresponding common downloader settings for that request.
See [SimpleDownloader](simple-downloader.md) for common downloader configuration.

## Related Documentation
- [SimpleDownloader](simple-downloader.md)
- [DownloadTask](download-task.md)
- [Listeners and Callbacks](listeners-and-callbacks.md)
