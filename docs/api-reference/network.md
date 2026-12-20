# Network

SimpleDownloader provides methods to check network availability and identify the current network type. It also handles tasks waiting for a network connection.

## Check network availability

Use `isNetworkAvailable()` to check whether a network connection is available.
Use `getNetworkType()` to identify the current network type.

=== "Java"

    ```java
    boolean available = downloader.isNetworkAvailable();
    int networkType = downloader.getNetworkType();
    ```

=== "Kotlin"

    ```kotlin
    val available = downloader.isNetworkAvailable()
    val networkType = downloader.getNetworkType()
    ```

## Network type constants

`getNetworkType()` returns an integer representing the current network type. Use the constants provided by `SimpleDownloader` to identify it:

| Constant | Description |
|---|---|
| `NETWORK_TYPE_NONE` | No network |
| `NETWORK_TYPE_UNKNOWN` | Unknown network type |
| `NETWORK_TYPE_WIFI` | Wi-Fi |
| `NETWORK_TYPE_CELLULAR` | Cellular network |
| `NETWORK_TYPE_ETHERNET` | Ethernet |
| `NETWORK_TYPE_BLUETOOTH` | Bluetooth |
| `NETWORK_TYPE_VPN` | VPN |
| `NETWORK_TYPE_USB` | USB |
| `NETWORK_TYPE_ROAMING` | Roaming |

For example:

=== "Java"

    ```java
    int networkType = downloader.getNetworkType();

    if (networkType == SimpleDownloader.NETWORK_TYPE_WIFI) {
        // Connected through Wi-Fi.
    } else if (networkType == SimpleDownloader.NETWORK_TYPE_CELLULAR) {
        // Connected through cellular data.
    } else if (networkType == SimpleDownloader.NETWORK_TYPE_NONE) {
        // No network connection.
    }
    ```

=== "Kotlin"

    ```kotlin
    val networkType = downloader.getNetworkType()

    when (networkType) {
        SimpleDownloader.NETWORK_TYPE_WIFI -> {
            // Connected through Wi-Fi.
        }

        SimpleDownloader.NETWORK_TYPE_CELLULAR -> {
            // Connected through cellular data.
        }

        SimpleDownloader.NETWORK_TYPE_NONE -> {
            // No network connection.
        }
    }
    ```

## Resume tasks when the network returns

By default, tasks waiting for a network connection automatically resume when the network becomes available. You can disable this:

=== "Java"

    ```java
    SimpleDownloader downloader = new SimpleDownloader.Builder(context)
        .enableResumeOnNetworkGain(false)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val downloader = SimpleDownloader.Builder(context)
        .enableResumeOnNetworkGain(false)
        .build()
    ```
This setting is also available through the Simpledownloader instance.

## Wi-Fi-only downloads

You can configure the downloader to use Wi-Fi-only downloads.

=== "Java"

    ```java
    downloader.setWifiOnly(true);
    ```

=== "Kotlin"

    ```kotlin
    downloader.setWifiOnly(true)
    ```

You can also configure the default Wi-Fi-only behavior through `DownloadRequest` when you need per-request settings.

## Related documentation
- [Download Request](download-request.md)
- [Queue and Concurrency](queue-and-concurrency.md)
- [Listeners and Callbacks](listeners-and-callbacks.md)
- [SimpleDownloader](simple-downloader.md)
