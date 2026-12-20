# Authorization

SimpleDownloader supports authenticated downloads using HTTP headers, cookies, and a custom User-Agent.
You can configure authorization separately for each `DownloadRequest` or set common authorization options on the `SimpleDownloader` instance.

## Authorization through headers

Use `addHeader()` to add an HTTP header to a download request. For example, use a Bearer token:

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.builder()
        .setOutput(folderUri, FileName.AUTO)
        .setFileUrl(fileUrl)
        .addHeader("Authorization", "Bearer " + token)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.builder()
        .setOutput(folderUri, FileName.AUTO)
        .setFileUrl(fileUrl)
        .addHeader("Authorization", "Bearer $token")
        .build()
    ```

## Add multiple headers

You can add multiple headers using `addHeader()`.

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.builder()
        .setOutput(folderUri, FileName.AUTO)
        .setFileUrl(fileUrl)
        .addHeader("Authorization", "Bearer " + token)
        .addHeader("Referer", pageUrl)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.builder()
        .setOutput(folderUri, FileName.AUTO)
        .setFileUrl(fileUrl)
        .addHeader("Authorization", "Bearer $token")
        .addHeader("Referer", pageUrl)
        .build()
    ```

## Set headers using a Map

If you already have headers stored in a `Map<String, String>`, use `setHeaders()`.

=== "Java"

    ```java
    Map<String, String> headers = new HashMap<>();
    headers.put("Authorization", "Bearer " + token);
    headers.put("Referer", pageUrl);

    DownloadRequest request = DownloadRequest.builder()
        .setOutput(folderUri, FileName.AUTO)
        .setFileUrl(fileUrl)
        .setHeaders(headers)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val headers = mapOf(
        "Authorization" to "Bearer $token",
        "Referer" to pageUrl
    )

    val request = DownloadRequest.builder()
        .setOutput(folderUri, FileName.AUTO)
        .setFileUrl(fileUrl)
        .setHeaders(headers)
        .build()
    ```

## Set cookies

Use `setCookies()` to provide cookies for an authenticated request.

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.builder()
        .setOutput(folderUri, FileName.AUTO)
        .setFileUrl(fileUrl)
        .setCookies("session=" + sessionId)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.builder()
        .setOutput(folderUri, FileName.AUTO)
        .setFileUrl(fileUrl)
        .setCookies("session=$sessionId")
        .build()
    ```

You can provide multiple cookies in the cookie string:

```text
session=abc123; userid=12345678
```

## Set a custom User-Agent

Use `setUserAgent()` to specify the User-Agent header.

=== "Java"

    ```java
    DownloadRequest request = DownloadRequest.builder()
        .setOutput(folderUri, FileName.AUTO)
        .setFileUrl(fileUrl)
        .setUserAgent(userAgent)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val request = DownloadRequest.builder()
        .setOutput(folderUri, FileName.AUTO)
        .setFileUrl(fileUrl)
        .setUserAgent(userAgent)
        .build()
    ```

## Set common authorization on SimpleDownloader

If multiple downloads use the same authorization information, configure it directly on the downloader instead of repeating it for every request.

### Set common headers

=== "Java"

    ```java
    Map<String, String> headers = new HashMap<>();
    headers.put("Authorization", "Bearer " + token);
    headers.put("Referer", pageUrl);

    downloader.setHeaders(headers);
    ```

=== "Kotlin"

    ```kotlin
    val headers = mapOf(
        "Authorization" to "Bearer $token",
        "Referer" to pageUrl
    )

    downloader.setHeaders(headers)
    ```

### Add a common header

You can also add one common header directly:

=== "Java"

    ```java
    downloader.addHeader("Authorization", "Bearer " + token);
    ```

=== "Kotlin"

    ```kotlin
    downloader.addHeader("Authorization", "Bearer $token")
    ```

### Set common cookies and User-Agent

=== "Java"

    ```java
    downloader.setUserAgent(userAgent);
    downloader.setCookies(cookies);
    ```

=== "Kotlin"

    ```kotlin
    downloader.setUserAgent(userAgent)
    downloader.setCookies(cookies)
    ```

You can overwrite common request fields by setting them again on an individual `DownloadRequest.Builder`. This is useful when most downloads share the same authorization settings but a particular download requires different values.

## Related documentation
- [DownloadRequest](download-request.md)
- [SimpleDownloader](simple-downloader.md)
- [Custom HTTP Client](custom-http-client.md)
- [Error Handling](error-handling.md)
