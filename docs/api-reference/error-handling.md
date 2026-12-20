# Error Handling

SimpleDownloader reports download failures through the `onError()` callback.
When the library can classify a failure, it reports it as a `DownloadException`. This allows you to identify the failure type, inspect its error code, and determine whether it is retryable.

## Handle download errors

Both `SimpleDownloader.Listener` and `DownloadTask.Listener` provide the `onError()` callback.

The callback receives:

| Parameter | Description |
|---|---|
| `outputUri` | URI associated with the download output. |
| `error` | Exception describing the failure. |
| `task` | The failed download task. |

### Java

```java
@Override
public void onError(Uri outputUri, Exception error, DownloadTask task) {
    if (!(error instanceof DownloadException)) {
        return;
    }

    DownloadException failure = (DownloadException) error;

    DownloadException.Type type = failure.getType();
    int httpCode = failure.getCode();
    boolean retryable = failure.isRetryable();
    Throwable cause = failure.getCause();
}
```

### Kotlin

```kotlin
override fun onError(outputUri: Uri?, error: Exception, task: DownloadTask) {
    val failure = error as? DownloadException ?: return

    val type = failure.getType()
    val httpCode = failure.getCode()
    val retryable = failure.isRetryable()
    val cause = failure.cause
}
```

## DownloadException

`DownloadException` represents a classified download failure. You can inspect the following information:

| Method | Description |
|---|---|
| `getType()` | Returns the type of failure. |
| `getCode()` | Returns the associated error code. |
| `isRetryable()` | Indicates whether the failure is retryable. |
| `getCause()` | Returns the underlying cause, when available. |

## Error types

SimpleDownloader provides the following error types through `DownloadException.Type`.

| Error type | Description |
|---|---|
| `NETWORK_LOST` | Network connection was lost. |
| `TIMEOUT` | A network operation timed out. |
| `DNS_ERROR` | A DNS resolution error occurred. |
| `SSL_ERROR` | An SSL/TLS error occurred. |
| `HTTP_ERROR` | The server returned an HTTP error. |
| `ENOSPC` | Insufficient storage space. |
| `FILE_ERROR` | A file operation failed. |
| `STORAGE_PERMISSION_DENIED` | Required storage permission was denied. |
| `OUTPUT_INVALID` | The configured output is invalid. |
| `RANGE_NOT_SUPPORTED` | The server does not support the required range request. |
| `EMPTY_RESPONSE` | The server returned an empty response. |
| `CHECKSUM_FAILED` | The downloaded file failed checksum verification. |
| `CANCELLED` | The download was cancelled. |
| `UNKNOWN` | The failure could not be classified. |

## Inspect the error type

Use `getType()` to determine why a download failed.

### Java

```java
@Override
public void onError(Uri outputUri, Exception error, DownloadTask task) {
    if (!(error instanceof DownloadException)) {
        return;
    }

    DownloadException failure = (DownloadException) error;

    switch (failure.getType()) {
        case NETWORK_LOST:
            // Handle network loss.
            break;

        case TIMEOUT:
            // Handle timeout.
            break;

        case HTTP_ERROR:
            // Handle HTTP failure.
            break;

        case ENOSPC:
            // Handle insufficient storage.
            break;

        case CHECKSUM_FAILED:
            // Handle checksum verification failure.
            break;

        default:
            // Handle other failures.
            break;
    }
}
```

### Kotlin

```kotlin
override fun onError(outputUri: Uri?, error: Exception, task: DownloadTask) {
    val failure = error as? DownloadException ?: return

    when (failure.getType()) {
        DownloadException.Type.NETWORK_LOST -> {
            // Handle network loss.
        }

        DownloadException.Type.TIMEOUT -> {
            // Handle timeout.
        }

        DownloadException.Type.HTTP_ERROR -> {
            // Handle HTTP failure.
        }

        DownloadException.Type.ENOSPC -> {
            // Handle insufficient storage.
        }

        DownloadException.Type.CHECKSUM_FAILED -> {
            // Handle checksum verification failure.
        }

        else -> {
            // Handle other failures.
        }
    }
}
```

## HTTP error codes

For `HTTP_ERROR`, `getCode()` contains the HTTP status code returned by the server.

### Java

```java
if (failure.getType() == DownloadException.Type.HTTP_ERROR) {
    int httpCode = failure.getCode();

    if (httpCode == 404) {
        // Resource not found.
    } else if (httpCode == 401 || httpCode == 403) {
        // Authorization or access issue.
    }
}
```

### Kotlin

```kotlin
if (failure.getType() == DownloadException.Type.HTTP_ERROR) {
    when (failure.getCode()) {
        404 -> {
            // Resource not found.
        }

        401, 403 -> {
            // Authorization or access issue.
        }
    }
}
```

**Important:** For errors that do not represent HTTP failures, `getCode()` is not an HTTP status code. Check `getType()` before interpreting the code.

## Check whether an error is retryable

Use `isRetryable()` to determine whether the failure is marked as retryable.

### Java

```java
if (failure.isRetryable()) {
    task.retry();
}
```

### Kotlin

```kotlin
if (failure.isRetryable()) {
    task.retry()
}
```

You can also configure automatic retry behavior using `RetryPolicy`.
See [Retry Policy](retry-policy.md) for retry configuration and retry delays.

## Inspect the underlying cause

Use `getCause()` to inspect the original exception when available.

### Java

```java
Throwable cause = failure.getCause();

if (cause != null) {
    String message = cause.getMessage();
}
```

### Kotlin

```kotlin
val cause = failure.cause

cause?.let {
    val message = it.message
}
```

## Enable logging

If something does not work as expected, enable SimpleDownloader logging to investigate internal failures.

### Java

```java
SimpleDownloader.enableLogging(true);
```

### Kotlin

```kotlin
SimpleDownloader.enableLogging(true)
```

You can disable logging for production releases `SimpleDownloader.enableLogging(false);`

## Related documentation
- [DownloadTask](download-task.md)
- [Listeners and Callbacks](listeners-and-callbacks.md)
- [Retry Policy](retry-policy.md)
- [Task Status and Priority](task-status-and-priority.md)
- [Foreground and Notifications](foreground-and-notifications.md)
