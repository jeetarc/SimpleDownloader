# Custom HTTP Client

SimpleDownloader uses OkHttp for network operations. You can provide your own `OkHttpClient` to customize HTTP behavior.

## Provide a custom OkHttpClient

Create an `OkHttpClient` instance and pass it to the downloader using `setHttpClient()`.

=== "Java"

    ```java
    OkHttpClient client = new OkHttpClient.Builder()
        .followRedirects(true)
        .build();

    SimpleDownloader downloader = SimpleDownloader.builder(context)
        .setHttpClient(client)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val client = OkHttpClient.Builder()
        .followRedirects(true)
        .build()

    val downloader = SimpleDownloader.builder(context)
        .setHttpClient(client)
        .build()
    ```

You can use other supported OkHttp configuration options according to your application's requirements.

**Important:** The HTTP client cannot be replaced while a worker is running or already scheduled. Configure your custom client before starting downloads.

## Related documentation
- [SimpleDownloader](simple-downloader.md)
- [DownloadRequest](download-request.md)
- [Authorization](authorization.md)
- [Error Handling](error-handling.md)
