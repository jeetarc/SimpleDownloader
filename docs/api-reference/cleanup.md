# Cleanup

SimpleDownloader provides cleanup methods to release callbacks and runtime resources when they are no longer needed.

## Release callbacks

When listeners and observers are owned by an Activity or Fragment, release them from the same downloader instance.
For example, in an Activity:

=== "Java"

    ```java
    @Override
    protected void onDestroy() {
        downloader.releaseAllCallbacks();
        super.onDestroy();
    }
    ```

=== "Kotlin"

    ```kotlin
    override fun onDestroy() {
        downloader.releaseAllCallbacks()
        super.onDestroy()
    }
    ```

`releaseAllCallbacks()` releases:
- `SimpleDownloader.Listener`
- `DownloadTask.Listener`
- `TaskListObserver`

## Remove specific listeners and observers

You can also remove individual listeners or observers when they are no longer needed.

=== "Java"

    ```java
    downloader.removeListener(listener);
    downloader.removeObserver(observer);
    ```

=== "Kotlin"

    ```kotlin
    downloader.removeListener(listener)
    downloader.removeObserver(observer)
    ```

Use these methods when you want to remove specific callbacks without releasing all callbacks registered with the downloader.

## Shut down the downloader

Call `shutdown()` only when you intentionally want to stop the downloader and release its runtime resources.

=== "Java"

    ```java
    downloader.shutdown();
    ```

=== "Kotlin"

    ```kotlin
    downloader.shutdown()
    ```

Shutdown releases resources such as:
- Workers
- Network callbacks
- HTTP resources
- Thumbnails
- Other runtime resources

## Shut down the default instance

For the default-owner instance created through `SimpleDownloader.getInstance(context)`, you can use:

=== "Java"

    ```java
    SimpleDownloader.shutdownDefault();
    ```

=== "Kotlin"

    ```kotlin
    SimpleDownloader.shutdownDefault()
    ```

**Important:**
- You do not normally need to call `shutdown()`.
- Do not call `shutdown()` just because an Activity or Fragment is destroyed. Use `releaseAllCallbacks()` for callback cleanup.
- Do not reuse a downloader instance after it has been shut down.
- Only shut down an instance when you intentionally want to stop it and release its runtime resources.

## Related documentation
- [SimpleDownloader](simple-downloader.md)
- [Listeners and Callbacks](listeners-and-callbacks.md)
- [Download Task](download-task.md)
