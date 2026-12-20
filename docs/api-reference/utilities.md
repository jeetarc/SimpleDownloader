# Utilities

Package: `com.jeetarc.simpledownloader.util`
- `Formatter` — formats download-related values for display.
- `TypeResolver` — resolves file extensions and MIME types.

The methods and can be used independently of the downloader.

## Formatter

`Formatter` provides methods for formatting byte sizes, download speeds, estimated remaining time, timestamps, ratios, and decimal values.

### Format byte sizes

Use `formatBytes(long bytes)` to convert a byte count into a human-readable size.

=== "Java"

    ```java
    String size = Formatter.formatBytes(1536000);
    // Example: 1.5 MB
    ```

=== "Kotlin"

    ```kotlin
    val size = Formatter.formatBytes(1536000)
    // Example: 1.5 MB
    ```

- Negative values return `"0 B"`.
- Values below 1 KB are displayed in bytes.
- KB values are displayed without decimal places.
- MB values use one decimal place.
- GB values use two decimal places.

### Format download speed

Use `formatSpeed(long bytesPerSec)` to format a download speed.

=== "Java"

    ```java
    String speed = Formatter.formatSpeed(102400);
    // Example: 100 KB/s
    ```

=== "Kotlin"

    ```kotlin
    val speed = Formatter.formatSpeed(102400)
    // Example: 100 KB/s
    ```

Values less than or equal to zero return `"0 B/s"`.

### Format estimated time remaining

Use `formatEta(long etaMs)` to format an estimated time remaining in milliseconds.

=== "Java"

    ```java
    String eta = Formatter.formatEta(125000);
    // Example: 2m 5s
    ```

=== "Kotlin"

    ```kotlin
    val eta = Formatter.formatEta(125000)
    // Example: 2m 5s
    ```

The output format depends on the duration:

| Duration | Example output |
|---|---|
| Less than 1 minute | `45s` |
| Less than 1 hour | `12m 30s` |
| 1 hour or more | `2h 15m` |
| Negative value | `...` |

### Format timestamps

Use `formatTime(long timeMillis, String format)` to format a timestamp. The method uses the device's default time zone and locale.

=== "Java"

    ```java
    String formattedTime = Formatter.formatTime(System.currentTimeMillis(), "dd MMM yyyy, hh:mm a");
    ```

=== "Kotlin"

    ```kotlin
    val formattedTime = Formatter.formatTime(System.currentTimeMillis(), "dd MMM yyyy, hh:mm a")
    ```

The format string follows Java date/time pattern conventions.

Common patterns:

| Pattern | Meaning |
|---|---|
| `dd` | Day of month |
| `MM` | Month |
| `MMM` | Short month name |
| `yyyy` | Year |
| `HH` | Hour in 24-hour format |
| `hh` | Hour in 12-hour format |
| `mm` | Minutes |
| `ss` | Seconds |
| `a` | AM/PM marker |

On Android API 26 and above, the method uses `java.time`. On older versions, it uses `SimpleDateFormat`.

### Format ratios

Use `formatRatio()` to combine two values with a separator. The default separator is `" / "`.

=== "Java"

    ```java
    String ratio = Formatter.formatRatio("25", "100"); // Result: 25 / 100
    String customRatio = Formatter.formatRatio("25", "100", " of "); // Result: 25 of 100
    ```

=== "Kotlin"

    ```kotlin
    val ratio = Formatter.formatRatio("25", "100") // Result: 25 / 100
    val customRatio = Formatter.formatRatio("25", "100", " of ") // Result: 25 of 100
    ```

If `part`, `total`, or the custom separator is `null`, it is replaced with an empty string, empty string, or `" / "` respectively.

### Format decimal values

Use `formatDecimal(long bytes, long unit, int decimals)` to format a value relative to a unit.

=== "Java"

    ```java
    String value = Formatter.formatDecimal(1536L, 1024L, 2); // Result: 1.50
    ```

=== "Kotlin"

    ```kotlin
    val value = Formatter.formatDecimal(1536L, 1024L, 2) // Result: 1.50
    ```

The `decimals` argument controls the fractional scale:
- `2` uses two decimal places.
- Other values use a one-decimal scale.

The method performs integer-based rounding and returns the formatted number as a string.

---

## TypeResolver

`TypeResolver` resolves file extensions and MIME types using built-in mappings and Android's `MimeTypeMap`.

### Default MIME type

The class exposes a default MIME type constant:

=== "Java"

    ```java
    String mimeType = TypeResolver.DEFAULT_MIME; // application/octet-stream
    ```

=== "Kotlin"

    ```kotlin
    val mimeType = TypeResolver.DEFAULT_MIME // application/octet-stream
    ```

### Get file extension

Use `getExtension(String name)` to extract a lowercase file extension without the dot.

=== "Java"

    ```java
    String extension = TypeResolver.getExtension("my_document.pdf"); // Result: pdf
    ```

=== "Kotlin"

    ```kotlin
    val extension = TypeResolver.getExtension("my_document.pdf") // Result: pdf
    ```

### Get extension from URL

Use `getExtensionFromUrl(String url)` to extract an extension from a URL.

=== "Java"

    ```java
    String extension = TypeResolver.getExtensionFromUrl("https://example.com/files/document.pdf");
    // Result: pdf
    ```

=== "Kotlin"

    ```kotlin
    val extension = TypeResolver.getExtensionFromUrl("https://example.com/files/document.pdf")
    // Result: pdf
    ```

### Get MIME type from extension

Use `getMimeFromExtension(String extension)` to resolve a MIME type from a file extension.

=== "Java"

    ```java
    String mimeType = TypeResolver.getMimeFromExtension("pdf");
    // Result: application/pdf
    ```

=== "Kotlin"

    ```kotlin
    val mimeType = TypeResolver.getMimeFromExtension("pdf")
    // Result: application/pdf
    ```

### Check whether an extension is supported

Use `hasExtension(String extension)` to check whether an extension is recognized by the built-in mappings or Android's MIME type map.

=== "Java"

    ```java
    boolean supported = TypeResolver.hasExtension("pdf");
    ```

=== "Kotlin"

    ```kotlin
    val supported = TypeResolver.hasExtension("pdf")
    ```

The method returns `true` when the extension is recognized and `false` otherwise.

### Check whether a MIME type is supported

Use `hasMime(String mime)` to check whether a MIME type is recognized.

=== "Java"

    ```java
    boolean supported = TypeResolver.hasMime("application/pdf");
    ```

=== "Kotlin"

    ```kotlin
    val supported = TypeResolver.hasMime("application/pdf")
    ```

The method returns `true` when the MIME type is recognized and `false` otherwise.

---

## Method reference

### Formatter

| Method | Description |
|---|---|
| `formatBytes(long bytes)` | Formats a byte count. |
| `formatSpeed(long bytesPerSec)` | Formats a download speed. |
| `formatEta(long etaMs)` | Formats estimated remaining time. |
| `formatTime(long timeMillis, String format)` | Formats a timestamp. |
| `formatRatio(String part, String total)` | Formats a ratio using the default separator. |
| `formatRatio(String part, String total, String separator)` | Formats a ratio using a custom separator. |
| `formatDecimal(long bytes, long unit, int decimals)` | Formats a decimal value relative to a unit. |

### TypeResolver

| Method or constant | Description |
|---|---|
| `DEFAULT_MIME` | Default MIME type: `application/octet-stream`. |
| `getExtension(String name)` | Extracts an extension from a name or path. |
| `getExtensionFromUrl(String url)` | Extracts an extension from a URL. |
| `getExtensionFromMime(String mime)` | Resolves an extension from a MIME type. |
| `getMimeFromExtension(String extension)` | Resolves a MIME type from an extension. |
| `getMimeFromName(String name)` | Resolves a MIME type from a file name. |
| `getMimeFromUrl(String url)` | Resolves a MIME type from a URL. |
| `hasExtension(String extension)` | Checks whether an extension is recognized. |
| `hasMime(String mime)` | Checks whether a MIME type is recognized. |

**The mathods Returns an empty string if no valid extension or MIME type is resolved.**

## Related Documention:
- [Installation and Setup](../getting-started/installation-and-setup.md)
- [SimpleDownloader](simple-downloader.md)
- [DownloadRequest](download-request.md)
- [DownloadTask](download-task.md)
- [Listeners and Callbacks](listeners-and-callbacks.md)
- [FileName and MIME Type](file-name-and-mime-type.md)
