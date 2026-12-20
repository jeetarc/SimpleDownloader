# Custom Task List Order

SimpleDownloader allows you to customize the default order of tasks displayed in the task list using a Java `Comparator<DownloadTask>`.
You can define your own sorting logic based on task properties such as priority, creation time, status, or file name.

## Enable sorting

Sorting is disabled by default. Enable it on the downloader:

=== "Java"

    ```java
    SimpleDownloader downloader = new SimpleDownloader.Builder(context)
        .enableSorting(true)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val downloader = SimpleDownloader.Builder(context)
        .enableSorting(true)
        .build()
    ```

A built-in default comparator is used when sorting is enabled. You can provide your own custom comparator by using `setTaskComparator()`.

## Set a custom comparator

Use `setTaskComparator()` when building a downloader.

=== "Java"

    ```java
    Comparator<DownloadTask> myComparator = (task1, task2) -> {
        return Long.compare(task1.getCreatedAt(), task2.getCreatedAt());
    };

    SimpleDownloader downloader = SimpleDownloader.builder(context)
        .setTaskComparator(myComparator)
        .build();
    ```

=== "Kotlin"

    ```kotlin
    val myComparator = Comparator<DownloadTask> { task1, task2 ->
        task1.getCreatedAt().compareTo(task2.getCreatedAt())
    }

    val downloader = SimpleDownloader.builder(context)
        .setTaskComparator(myComparator)
        .build()
    ```

## Example: Sort by task priority

You can use task priority to define a custom order.

=== "Java"

    ```java
    Comparator<DownloadTask> priorityComparator = (task1, task2) -> {
        return task1.getPriority().compareTo(task2.getPriority());
    };

    SimpleDownloader downloader = SimpleDownloader.builder(context)
        .setTaskComparator(priorityComparator)
        .build();

    downloader.enableSorting(true);
    ```

=== "Kotlin"

    ```kotlin
    val priorityComparator = Comparator<DownloadTask> { task1, task2 ->
        task1.getPriority().compareTo(task2.getPriority())
    }

    val downloader = SimpleDownloaderbuilder(context)
        .setTaskComparator(priorityComparator)
        .build()

    downloader.enableSorting(true)
    ```

**Note:** The exact order depends on the natural ordering of the `Priority` values. If you need a specific order, define the comparison explicitly.

## Observe task list changes

If your application displays downloads in a list or RecyclerView, use [TaskListObserver](listeners-and-callbacks.md#TaskListObserver) to receive task-list updates.

## Related APIs

| API | Description |
|---|---|
| `setTaskComparator(Comparator<DownloadTask>)` | Configures the task comparator. |
| `enableSorting(boolean)` | Enables or disables task sorting. |
| `DownloadTask.getCreatedAt()` | Gets the task creation time. |
| `DownloadTask.getPriority()` | Gets the task priority. |

## Related documentation

- [SimpleDownloader](simple-downloader.md)
- [DownloadTask](download-task.md)
- [Task Status and Priority](task-status-and-priority.md)
- [Listeners and Callbacks](listeners-and-callbacks.md)
