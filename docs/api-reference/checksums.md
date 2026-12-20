# Checksums

SimpleDownloader supports checksum verification to help ensure that a downloaded file matches the expected content.
It uses algorithms supported by Java's `MessageDigest`, such as:
- SHA-256
- SHA-1
- MD5

## Configure checksum verification

Use `setChecksum(...)` in the `DownloadRequest` builder.

Two arguments:
- `algorithm` — the checksum algorithm name.
- `checksum` — the expected checksum value.

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.builder()
        .setChecksum("SHA-256", expectedChecksum)
        .setOutput(folderUri, FileName.AUTO)
        .setFileUrl(fileUrl)
        .build();

    DownloadTask task = downloader.startDownload(request);
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.builder()
        .setChecksum("SHA-256", expectedChecksum)
        .setOutput(folderUri, FileName.AUTO)
        .setFileUrl(fileUrl)
        .build()

    val task = downloader.startDownload(request)
    ```

You can use algorithms supported by `MessageDigest`. The expected checksum should uses the same algorithm as the one configured in the request.

## Handling checksum failures
If checksum verification fails, the download reports a `DownloadException` with the type `CHECKSUM_FAILED`.
You can handle it through the error callback:

=== "Java"

    ```java
    @Override
    public void onError(Uri outputUri, Exception error, DownloadTask task) {
        if (error instanceof DownloadException) {
            DownloadException exception = (DownloadException) error;

            if (exception.getType() == DownloadException.Type.CHECKSUM_FAILED) {
                // Checksum verification failed.
            }
        }
    }
    ```

=== "Kotlin"

    ```kotlin
    override fun onError(outputUri: Uri?, error: Exception, task: DownloadTask) {
        if (error is DownloadException && error.type == DownloadException.Type.CHECKSUM_FAILED) {
            // Checksum verification failed.
        }
    }
    ```

## Related documentation
- [Download Request](download-request.md)
- [Error Handling](error-handling.md)
- [Listeners and Callbacks](listeners-and-callbacks.md)
