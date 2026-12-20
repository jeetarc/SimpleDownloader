# FileName and MIME Type

SimpleDownloader can automatically determine a downloaded file's name and MIME type. You can also choose a filename mode or explicitly specify the MIME type.

## FileName modes

SimpleDownloader provides two filename modes:

| Mode | Description |
|---|---|
| `FileName.AUTO` | Automatically resolves the filename using the URL, response headers, file extension, and content type. |
| `FileName.TIME_BASED` | Generates a time-based filename. |

### Automatic filename

Use `FileName.AUTO` to let SimpleDownloader determine the filename.

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.from(folderPath, FileName.AUTO, fileUrl);
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.from(folderPath, FileName.AUTO, fileUrl)
    ```

### Time-based filename

Use `FileName.TIME_BASED` to generate a filename based on time.

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.from(folderPath, FileName.TIME_BASED, fileUrl);
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.from(folderPath, FileName.TIME_BASED, fileUrl)
    ```
### Set a custom filename

You can provide a filename directly instead of using an automatic mode.

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.from(folderPath, "example.mp4", fileUrl);
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.from(folderPath, "example.mp4", fileUrl)
    ```

## MIME type modes

SimpleDownloader provides two MIME type modes:

| Mode | Description |
|---|---|
| `MimeType.AUTO` | Automatically resolves the MIME type using the URL, response headers, file extension, and content type. |
| `MimeType.FROM_NAME` | Resolves the MIME type from the final filename. |

### Automatic MIME type resolution
Use `MimeType.AUTO` to let SimpleDownloader determine the MIME type.

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.builder()
        .setOutput(folderUri, FileName.AUTO)
        .setMimeType(MimeType.AUTO)
        .setFileUrl(fileUrl)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.builder()
        .setOutput(folderUri, FileName.AUTO)
        .setMimeType(MimeType.AUTO)
        .setFileUrl(fileUrl)
        .build()
    ```

### Resolve MIME type from filename

Use `MimeType.FROM_NAME` when you want the MIME type to be determined from the final filename.

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.builder()
        .setOutput(folderUri, "example.pdf")
        .setMimeType(MimeType.FROM_NAME)
        .setFileUrl(fileUrl)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.builder()
        .setOutput(folderUri, "example.pdf")
        .setMimeType(MimeType.FROM_NAME)
        .setFileUrl(fileUrl)
        .build()
    ```

## Set a custom MIME type
You can explicitly specify a MIME type using a string. For example, to specify a PDF file:

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.builder()
        .setOutput(folderUri, "manual.pdf")
        .setMimeType("application/pdf")
        .setFileUrl(fileUrl)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.builder()
        .setOutput(folderUri, "manual.pdf")
        .setMimeType("application/pdf")
        .setFileUrl(fileUrl)
        .build()
    ```

## Related documentation
- [DownloadRequest](download-request.md)
