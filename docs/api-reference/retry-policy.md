# Retry Policy

SimpleDownloader can automatically retry failed downloads. You can configure how many times a task should retry and how long it should wait between attempts.

## Default retry behavior

The default retry policy allows **one automatic retry**. You can customize this using `RetryPolicy`.

## Create a custom retry policy

Use `RetryPolicy.builder()` to configure the retry behavior.

=== "Java"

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

=== "Kotlin"

    ```kotlin
    val retryPolicy = RetryPolicy.builder()
        .retryCount(3)
        .initialDelayMs(750)
        .multiplier(2.0)
        .maxDelayMs(30_000)
        .build()

    val downloader = SimpleDownloader.builder(context)
        .setRetryPolicy(retryPolicy)
        .build()
    ```

## Retry policy options

| Option | Description | Example |
|---|---|---:|
| `retryCount(int)` | Maximum number of automatic retry attempts | `3` |
| `initialDelayMs(long)` | Initial delay before retrying | `750` |
| `multiplier(double)` | Multiplier used to increase the delay between attempts | `2.0` |
| `maxDelayMs(long)` | Maximum retry delay | `30000` |

### Understanding retry delays

The `multiplier` increases the delay between successive retry attempts.

For example, with an initial delay of 750 ms and a multiplier of 2.0, the delay increases exponentially until it reaches the configured maximum delay.

The maximum delay is controlled by `maxDelayMs`.

## Set retry count directly

If you only need to change the number of retry attempts, use `setRetryCount()` on the downloader builder.

=== "Java"

    ```java
    SimpleDownloader downloader = SimpleDownloader.builder(context)
        .setRetryCount(3)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val downloader = SimpleDownloader.builder(context)
        .setRetryCount(3)
        .build()
    ```

## Create a policy using ofAttempts()

You can also create a retry policy using `RetryPolicy.ofAttempts()`.

=== "Java"

    ```java
    RetryPolicy retryPolicy = RetryPolicy.ofAttempts(3);
    ```

=== "Kotlin"

    ```kotlin
    val retryPolicy = RetryPolicy.ofAttempts(3)
    ```

Apply it to the downloader:

=== "Java"

    ```java
    SimpleDownloader downloader = SimpleDownloader.builder(context)
        .setRetryPolicy(retryPolicy)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val downloader = SimpleDownloader.builder(context)
        .setRetryPolicy(retryPolicy)
        .build()
    ```

## Read retry policy configuration

You can read the configured values from a `RetryPolicy` instance.

=== "Java"

    ```java
    int retryCount = retryPolicy.getRetryCount();
    long initialDelay = retryPolicy.getInitialDelayMs();
    long maxDelay = retryPolicy.getMaxDelayMs();
    double multiplier = retryPolicy.getMultiplier();
    ```

=== "Kotlin"

    ```kotlin
    val retryCount = retryPolicy.getRetryCount()
    val initialDelay = retryPolicy.getInitialDelayMs()
    val maxDelay = retryPolicy.getMaxDelayMs()
    val multiplier = retryPolicy.getMultiplier()
    ```

## Manual retry

You can also retry a failed task manually through `DownloadTask`:

=== "Java"

    ```java
    task.retry();
    ```

=== "Kotlin"

    ```kotlin
    task.retry()
    ```

To retry a task using its ID:

=== "Java"

    ```java
    downloader.retry(taskId);
    ```

=== "Kotlin"

    ```kotlin
    downloader.retry(taskId)
    ```

To retry all eligible tasks:

=== "Java"

    ```java
    downloader.retryAll();
    ```

=== "Kotlin"

    ```kotlin
    downloader.retryAll()
    ```

## Monitor retry attempts

Use the `onRetry()` callback to observe retry attempts.

=== "Java"

    ```java
    @Override
    public void onRetry(int attempt, DownloadTask task) {
        // A retry attempt has started.
    }
    ```

=== "Kotlin"

    ```kotlin
    override fun onRetry(attempt: Int, task: DownloadTask) {
        // A retry attempt has started.
    }
    ```

The `attempt` parameter identifies the retry attempt.

See [Listeners and Callbacks](listeners-and-callbacks.md) for complete listener examples.

## Related APIs

| API | Purpose |
|---|---|
| `RetryPolicy.builder()` | Create a configurable retry policy |
| `retryCount(int)` | Configure retry attempts |
| `initialDelayMs(long)` | Configure the initial retry delay |
| `multiplier(double)` | Configure delay multiplication |
| `maxDelayMs(long)` | Configure the maximum retry delay |
| `RetryPolicy.ofAttempts(int)` | Create a policy using a retry count |
| `setRetryPolicy(RetryPolicy)` | Apply a policy to the downloader |
| `setRetryCount(int)` | Set retry count through the downloader builder |
| `getRetryCount()` | Read the retry count |
| `getInitialDelayMs()` | Read the initial delay |
| `getMaxDelayMs()` | Read the maximum delay |
| `getMultiplier()` | Read the multiplier |

## Related documentation

- [SimpleDownloader](simple-downloader.md)
- [DownloadTask](download-task.md)
- [Listeners and Callbacks](listeners-and-callbacks.md)
- [Error Handling](error-handling.md)