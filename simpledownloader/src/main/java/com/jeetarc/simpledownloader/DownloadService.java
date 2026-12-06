package com.jeetarc.simpledownloader;

/*
* Copyright (c) 2026 Jeet / Jeetarc.
*
* This source code is part of SimpleDownloader.
*/

import android.app.Notification;
import android.app.NotificationManager;
import android.app.Service;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.IBinder;
import androidx.core.app.ServiceCompat;

import com.jeetarc.simpledownloader.util.Formatter;
import com.jeetarc.simpledownloader.util.Logs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;

/**
* DownloadService is used internally for notifications and foreground execution.
*
* <p>Applications should not start or control this service directly.</p>
*/
public class DownloadService extends Service {
    static final String ACTION_ATTACH_LIFECYCLE = "com.jeetarc.simpledownloader.action.ATTACH_LIFECYCLE";
    static final String ACTION_ATTACH_RESUME = "com.jeetarc.simpledownloader.action.ATTACH_RESUME";
    static final String ACTION_DELETE = "com.jeetarc.simpledownloader.action.DELETE";
    
    public static final String EXTRA_TASK_ID = "SimpleDownloader_task_id";
    public static final String ACTION_PAUSE = "com.jeetarc.simpledownloader.action.PAUSE";
    public static final String ACTION_RESUME = "com.jeetarc.simpledownloader.action.RESUME";
    public static final String ACTION_CANCEL = "com.jeetarc.simpledownloader.action.CANCEL";
    public static final String ACTION_RETRY = "com.jeetarc.simpledownloader.action.RETRY";
    public static final String ACTION_DISMISS = "com.jeetarc.simpledownloader.action.DISMISS";
    public static final String ACTION_REMOVE = "com.jeetarc.simpledownloader.action.REMOVE";

    private static volatile DownloadService runningService;
    private final ExecutorService notificationExecutor = Executors.newSingleThreadExecutor();
    private NotificationManager notificationManager;
    private NotificationBuilder notificationBuilder;
    private boolean foregroundStarted;

    private final Set<Long> groupTasks = Collections.synchronizedSet(new HashSet<Long>());
    private final Set<Long> foregroundTasks = Collections.synchronizedSet(new HashSet<Long>());
    private final Map<Long, Bitmap> thumbnails = new LinkedHashMap<Long, Bitmap>();
    private final Map<Long, NotificationBuilder> taskNotificationBuilders = new LinkedHashMap<Long, NotificationBuilder>();
    
    public static PendingIntent performAction(String action, DownloadTask task) {
        Intent intent = new Intent(task.mContext, DownloadService.class);
        intent.setAction(action);
        intent.putExtra(DownloadService.EXTRA_TASK_ID, task.mId);
        return PendingIntent.getService(task.mContext, (int)(task.mId + action.hashCode()), intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void onTaskLifecycleStarted(DownloadTask task) {
        if (task == null || task.mContext == null || !task.mDownloader.areNotificationsEnabled()) return;
        task.mNotificationDismissed = false;
        DownloadService service = runningService;

        if (service != null) service.handleLifecycleStarted(task);
        else startServiceForTask(task, ACTION_ATTACH_LIFECYCLE);
    }

    static void onTaskProgress(final DownloadTask task) {
        final DownloadService service = runningService;
        if (service == null || task == null) return;
        if (runningService != service) return;
        service.handleProgress(task);
    }

    static void onTaskPaused(DownloadTask task) {
        DownloadService service = runningService;
        if (service != null) service.handlePaused(task);
    }

    static void onTaskResumed(DownloadTask task) {
        if (task == null || task.mContext == null || !task.mDownloader.areNotificationsEnabled()) return;
        task.mNotificationDismissed = false;
        DownloadService service = runningService;

        if (service != null) service.handleResumed(task);
        else
            startServiceForTask(task, ACTION_ATTACH_RESUME);
    }

    static void onTaskWaitingForNetwork(DownloadTask task) {
        DownloadService service = runningService;
        if (service != null) service.handleWaitingForNetwork(task);
    }

    static void onTaskRetry(DownloadTask task, int attempt) {
        if (task == null) return;

        if (task.mContext != null) {
            try {
                Context app = task.mContext.getApplicationContext();
                NotificationManager manager = (NotificationManager)app.getSystemService(Context.NOTIFICATION_SERVICE);
                if (manager != null) {
                    DownloadNotification notification = task.mNotification == null ? DownloadNotification.getInstance() : task.mNotification;
                    NotificationBuilder builder = new NotificationBuilder(app, notification);
                    manager.cancel(builder.finishedNotificationId(task.mId));
                }

            } catch (Throwable thr) {
                Logs.err("Unable to perform retry.", thr);
            }
        }

        DownloadService service = runningService;
        if (service != null) service.handleRetry(task, attempt);
    }

    static void onTaskComplete(DownloadTask task) {
        DownloadService service = runningService;
        if (service != null) service.handleComplete(task);
    }

    static void onTaskError(DownloadTask task, Throwable error) {
        DownloadService service = runningService;
        if (service != null) service.handleError(task, error);
    }

    static void onTaskLifecycleEnded(DownloadTask task) {
        DownloadService service = runningService;
        if (service != null) service.handleLifecycleEnded(task);
    }

    static void onThumbnailReady(DownloadTask task, Bitmap bitmap) {
        if (task == null || bitmap == null) return;
        DownloadService service = runningService;

        if (service != null) {
            service.handleThumbnailReady(task, bitmap);
            return;
        }

        if (task.mNotificationDismissed || (task.mStatus != Status.COMPLETED && task.mStatus != Status.FAILED)) {
            if (!bitmap.isRecycled()) bitmap.recycle();
            return;
        }

        postFinishedThumbnail(task, bitmap);
    }

    static void shutdownServiceIfRunning() {
        DownloadService service = runningService;
        if (service != null) {
            service.tryStopForeground(true);
            service.stopSelf();
        }
    }

    static void onDownloaderShutdown(SimpleDownloader downloader) {
        DownloadService service = runningService;
        if (service == null || downloader == null) return;
        service.handleDownloaderShutdown(downloader);
    }

    private static void startServiceForTask(DownloadTask task, String action) {
        if (task == null || task.mContext == null || !task.mDownloader.areNotificationsEnabled()) return;
        Context app = task.mContext.getApplicationContext();
        Intent intent = new Intent(app, DownloadService.class);
        intent.setAction(action);
        intent.putExtra(EXTRA_TASK_ID, task.mId);
        boolean foreground = task.mDownloader.isForegroundEnabled() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O;

        try {
            if (foreground) app.startForegroundService(intent);
            else
                app.startService(intent);

        } catch (RuntimeException error) {
            Logs.err("Unable to start DownloadService.", error);
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        runningService = this;
        notificationManager = (NotificationManager)getSystemService(NOTIFICATION_SERVICE);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) return START_NOT_STICKY;
        String action = intent.getAction();
        long taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L);

        if (ACTION_PAUSE.equals(action)) {
            DownloadTask task = findTask(taskId);
            if (task != null) task.pause();
            return START_NOT_STICKY;
        }

        if (ACTION_RESUME.equals(action)) {
            DownloadTask task = findTask(taskId);
            if (task != null) {
                task.mNotificationDismissed = false;
                task.resume();
            }
            return START_NOT_STICKY;
        }

        if (ACTION_CANCEL.equals(action)) {
            DownloadTask task = findTask(taskId);
            if (task != null) task.cancel();
            return START_NOT_STICKY;
        }

        if (ACTION_RETRY.equals(action)) {
            DownloadTask task = findTask(taskId);
            if (task != null) {
                task.mNotificationDismissed = false;
                task.retry();
            }
            return START_NOT_STICKY;
        }

        if (ACTION_DISMISS.equals(action)) {
            handleDismiss(taskId);
            return START_NOT_STICKY;
        }

        if (ACTION_REMOVE.equals(action)) {
            DownloadTask task = findTask(taskId);
            if (task != null) task.remove();
            return START_NOT_STICKY;
        }

        if (ACTION_DELETE.equals(action)) {
            handleDismiss(taskId);
            return START_NOT_STICKY;
        }

        if (ACTION_ATTACH_LIFECYCLE.equals(action)) {
            DownloadTask task = findTask(taskId);
            if (task != null) handleLifecycleStarted(task);
            return START_NOT_STICKY;
        }

        if (ACTION_ATTACH_RESUME.equals(action)) {
            DownloadTask task = findTask(taskId);
            if (task != null) handleResumed(task);
            return START_NOT_STICKY;
        }

        return START_NOT_STICKY;
    }

    @Override
    public void onTimeout(int startId, int fgsType) {
        handleForegroundTimeout(startId);
    }

    @Override
    public void onDestroy() {
        runningService = null;
        foregroundStarted = false;
        notificationBuilder = null;
        groupTasks.clear();
        foregroundTasks.clear();
        notificationExecutor.shutdownNow();

        synchronized (thumbnails) {
            thumbnails.clear();
        }

        synchronized (taskNotificationBuilders) {
            taskNotificationBuilders.clear();
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private DownloadTask findTask(long taskId) {
       return SimpleDownloader.findTask(taskId);
    }

    private void handleDownloaderShutdown(SimpleDownloader downloader) {
        if (downloader == null) return;
        for (Long id : new ArrayList<Long>(foregroundTasks)) {
            DownloadTask task = findTask(id.longValue());
            if (task == null || task.mDownloader == downloader) foregroundTasks.remove(id);
        }

        for (Long id : new ArrayList<Long>(groupTasks)) {
            DownloadTask task = findTask(id.longValue());
            if (task == null || task.mDownloader == downloader) groupTasks.remove(id);
        }

        refreshSummary();
    }

    private NotificationBuilder createBuilder(DownloadTask task) {
        DownloadNotification notification = DownloadNotification.getInstance();
        if (task != null && task.mNotification != null) notification = task.mNotification;
        NotificationBuilder builder = new NotificationBuilder(this, notification);
        builder.createChannel();
        return builder;
    }

    private NotificationBuilder taskBuilder(DownloadTask task) {
        if (task == null) return null;

        synchronized (taskNotificationBuilders) {
            NotificationBuilder builder = taskNotificationBuilders.get(task.mId);

            if (builder == null) {
                builder = createBuilder(task);
                taskNotificationBuilders.put(task.mId, builder);
            }

            return builder;
        }
    }

    private NotificationBuilder idBuilder() {
        NotificationBuilder builder = notificationBuilder;
        return builder != null ? builder : new NotificationBuilder(this, DownloadNotification.getInstance());
    }

    private void clearTaskNotificationBuilder(long taskId) {
        synchronized (taskNotificationBuilders) {
            taskNotificationBuilders.remove(taskId);
        }
    }

    private void ensureActiveTaskInGroup(DownloadTask task) {
        if (task == null || !isNotificationAllowed(task)) return;

        if (!groupTasks.contains(task.mId)) {
            addToGroup(task);
            return;
        }

        if (task.mDownloader.isForegroundEnabled() && foregroundTasks.add(task.mId)) {
            refreshSummary();
        }
    }

    private void handleLifecycleStarted(DownloadTask task) {
        if (task == null || !isNotificationAllowed(task)) return;
        task.mNotificationDismissed = false;
        addToGroup(task);
        postProgressNotification(task, "Download starting...", null, true, true);
    }

    private void handleProgress(DownloadTask task) {
        if (task == null || !task.isActive()) return;
        if (!isNotificationAllowed(task)) return;
        if (task.mNotificationDismissed) return;
        postProgressNotification(task, resolveProgressText(task), speedSubText(task), false, true);
    }

    private void handlePaused(DownloadTask task) {
        if (task == null || !isNotificationAllowed(task)) return;
        if (task.mNotificationDismissed) return;
        if (!groupTasks.contains(task.mId)) return;
        if (!task.mDownloader.mHoldSlotOnPause) foregroundTasks.remove(task.mId);
        String text = "Paused • " + formatBytesRatio(task.mBytesDownloaded, task.mTotalBytes);
        postProgressNotification(task, text, null, false, true);
        refreshSummary();
    }

    private void handleResumed(DownloadTask task) {
        if (task == null || !isNotificationAllowed(task)) return;
        task.mNotificationDismissed = false;
        ensureActiveTaskInGroup(task);
        String text = "Resuming • " + formatBytesRatio(task.mBytesDownloaded, task.mTotalBytes);
        postProgressNotification(task, text, speedSubText(task), false, true);
    }

    private void handleWaitingForNetwork(DownloadTask task) {
        if (task == null || !isNotificationAllowed(task)) return;
        if (task.mNotificationDismissed) return;
        if (!groupTasks.contains(task.mId)) addToGroup(task);
        String text = "Waiting for network • " + formatBytesRatio(task.mBytesDownloaded, task.mTotalBytes);
        postProgressNotification(task, text, null, false, true);
    }

    private void handleRetry(DownloadTask task, int attempt) {
        if (task == null || !isNotificationAllowed(task)) return;
        cancelFinished(task.mId);
        if (task.mNotificationDismissed) return;
        if (!groupTasks.contains(task.mId)) addToGroup(task);

        String text = "Retrying..";
        int maxRetry = task.mMaxRetryCount;
        if (attempt > 0 && maxRetry > 0) text = "Retrying.. (" + attempt + " / " + maxRetry + ")";
        postProgressNotification(task, text, null, false, true);
    }

    private void handleComplete(DownloadTask task) {
        if (task == null) return;
        NotificationBuilder builder = taskBuilder(task);
        Bitmap thumb = getThumbnail(task);

        if (task.mDownloader.areNotificationsEnabled() && builder != null && builder.getConfig().showCompleteNotification) {
            Notification notification = builder.buildComplete(task, task.mOutputUri, thumb);
            postNotification(builder.finishedNotificationId(task.mId), notification);
        }
    }

    private void handleError(DownloadTask task, Throwable error) {
        if (task == null) return;
        NotificationBuilder builder = taskBuilder(task);
        Bitmap thumb = getThumbnail(task);

        if (task.mDownloader.areNotificationsEnabled() && builder != null && builder.getConfig().showErrorNotification) {
            Notification notification = builder.buildError(task, error, thumb);
            postNotification(builder.finishedNotificationId(task.mId), notification);
        }
    }

    private void handleLifecycleEnded(DownloadTask task) {
        if (task == null) return;
        task.mNotificationDismissed = false;
        cancelProgress(task.mId);
        removeFromGroup(task.mId);
        clearThumbnail(task.mId);
        clearTaskNotificationBuilder(task.mId);
    }

    private void handleDismiss(long taskId) {
        DownloadTask task = findTask(taskId);

        if (task != null && !task.mNotificationDismissed) {
            task.cancelThumbnailRequest();
            task.mNotificationDismissed = true;
            task.pause();
        }

        cancelProgress(taskId);
        removeFromGroup(taskId);
        clearThumbnail(taskId);
        clearTaskNotificationBuilder(taskId);
    }

    private void handleThumbnailReady(DownloadTask task, Bitmap bitmap) {
        if (task == null || bitmap == null) return;

        if (task.mStatus == Status.CANCELLED) {
            if (!bitmap.isRecycled()) bitmap.recycle();
            return;
        }

        synchronized (thumbnails) {
            thumbnails.put(task.mId, bitmap);
        }

        NotificationBuilder builder = taskBuilder(task);

        if (task.mStatus == Status.COMPLETED) {
            if (task.mDownloader.areNotificationsEnabled() && builder != null && builder.getConfig().showCompleteNotification) {
                Notification notification = builder.buildComplete(task, task.mOutputUri, bitmap);
                postNotification(builder.finishedNotificationId(task.mId), notification);
            }

            clearThumbnail(task.mId);
            clearTaskNotificationBuilder(task.mId);

        } else if (task.mStatus == Status.FAILED) {
            if (task.mDownloader.areNotificationsEnabled() && builder != null && builder.getConfig().showErrorNotification) {
                Notification notification = builder.buildError(task, task.mLastError, bitmap);
                postNotification(builder.finishedNotificationId(task.mId), notification);
            }

            clearThumbnail(task.mId);
            clearTaskNotificationBuilder(task.mId);

        } else if (groupTasks.contains(task.mId)) {
            postProgressNotification(task, resolveProgressText(task), speedSubText(task), false, true);
        }
    }

    private void handleForegroundTimeout(int startId) {
        ArrayList<Long> ids = new ArrayList<Long>();
        synchronized (groupTasks) {
            ids.addAll(groupTasks);
        }

        for (Long taskIdObj : ids) {
            if (taskIdObj == null) continue;
            handleDismiss(taskIdObj.longValue());
        }

        stopSelf(startId);
    }

    private boolean isNotificationAllowed(DownloadTask task) {
        return task != null && task.mDownloader.areNotificationsEnabled();
    }

    private String resolveProgressText(DownloadTask task) {
        if (task.mStatus == Status.WAITING_FOR_NETWORK) return "Waiting for network • " + formatBytesRatio(task.mBytesDownloaded, task.mTotalBytes);
        if (task.mStatus == Status.RETRYING) return "Retrying..";
        if (task.mStatus == Status.PAUSED) return "Paused • " + formatBytesRatio(task.mBytesDownloaded, task.mTotalBytes);
        return getEtaText(task.mEta) + formatBytesRatio(task.mBytesDownloaded, task.mTotalBytes);
    }

    private String speedSubText(DownloadTask t) {
        if (!t.mStatus.isDownloading()) return null;
        return Formatter.formatSpeed(t.mSpeed);
    }

    private String getEtaText(long eta) {
        if (eta < 0L) return "";
        return Formatter.formatEta(eta) + " left • ";
    }

    private void postProgressNotification(DownloadTask task, String text, String subText, boolean indeterminate, boolean allowPost) {
        if (!allowPost || task.mNotificationDismissed || !groupTasks.contains(task.mId)) return;
        NotificationBuilder builder = taskBuilder(task);
        if (builder == null) return;
        Notification notification = builder.buildTask(task, getThumbnail(task), text, subText, indeterminate);
        postNotification(builder.progressNotificationId(task.mId), notification);
    }

    private static void postFinishedThumbnail(DownloadTask task, Bitmap bitmap) {
        try {
            Context app = task.mContext.getApplicationContext();
            NotificationManager manager = (NotificationManager)app.getSystemService(Context.NOTIFICATION_SERVICE);

            if (manager == null) return;
            DownloadNotification config = task.mNotification == null ? DownloadNotification.getInstance() : task.mNotification;
            NotificationBuilder builder = new NotificationBuilder(app, config);
            builder.createChannel();
            Notification notification;

            if (task.mStatus == Status.COMPLETED) {
                if (!builder.getConfig().showCompleteNotification) return;
                notification = builder.buildComplete(task, task.mOutputUri, bitmap);

            } else {
                if (!builder.getConfig().showErrorNotification) return;
                notification = builder.buildError(task, task.mLastError, bitmap);
            }

            manager.notify(builder.finishedNotificationId(task.mId), notification);
        } catch (Throwable thr) {
            Logs.err("Failed to post finished thumbnail.", thr);
        }
    }

    private Bitmap getThumbnail(DownloadTask task) {
        if (task == null) return null;
        Bitmap bitmap;

        synchronized (thumbnails) {
            bitmap = thumbnails.get(task.mId);
        }

        if (bitmap != null) return bitmap;
        DownloadNotification notification = task.mNotification;
        if (notification == null || !notification.showThumbnail) return null;
        return notification.thumbnail;
    }

    private void clearThumbnail(long taskId) {
        synchronized (thumbnails) {
            thumbnails.remove(taskId);
        }
    }

    private void addToGroup(DownloadTask task) {
        if (task == null || !task.mDownloader.areNotificationsEnabled()) return;
        if (!groupTasks.add(task.mId)) return;
        if (task.mDownloader.isForegroundEnabled()) foregroundTasks.add(task.mId);
        if (notificationBuilder == null) notificationBuilder = createBuilder(task);
        refreshSummary();
    }

    private void removeFromGroup(long taskId) {
        boolean removed = groupTasks.remove(taskId);
        foregroundTasks.remove(taskId);
        if (removed) refreshSummary();
    }

    private void refreshSummary() {
        int count = groupTasks.size();

        if (count <= 0) {
            cancelSummary();
            tryStopForeground(true);
            notificationBuilder = null;
            stopSelf();
            return;
        }

        if (notificationBuilder == null) notificationBuilder = createBuilder(null);

        if (!foregroundTasks.isEmpty()) {
            Notification summary = notificationBuilder.buildSummary(count, true);
            tryStartForeground(summary);

        } else {
            tryStopForeground(false);
            Notification summary = notificationBuilder.buildSummary(count, false);
            postNotification(notificationBuilder.summaryNotificationId(), summary);
        }
    }

    private void tryStartForeground(Notification summary) {
        if (summary == null || notificationBuilder == null) return;
        if (foregroundStarted) {
            postNotification(notificationBuilder.summaryNotificationId(), summary);
            return;
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
                startForeground(notificationBuilder.summaryNotificationId(), summary, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
            else
                startForeground(notificationBuilder.summaryNotificationId(), summary);
            foregroundStarted = true;

        } catch (RuntimeException error) {
            foregroundStarted = false;
            Logs.err("Unable to start foreground service.", error);
            stopSelf();
        }
    }

    private void tryStopForeground(boolean removeNotification) {
        if (!foregroundStarted) return;

        try {
            int flag = removeNotification ? ServiceCompat.STOP_FOREGROUND_REMOVE : ServiceCompat.STOP_FOREGROUND_DETACH;
            ServiceCompat.stopForeground(this, flag);

        } catch (Throwable thr) {
            Logs.err("Unable to stop foreground service.", thr);
        }

        foregroundStarted = false;
    }

    private void cancelSummary() {
        if (notificationManager == null) return;
        NotificationBuilder builder = idBuilder();
        notificationManager.cancel(builder.summaryNotificationId());
    }

    private void cancelProgress(long taskId) {
        if (notificationManager == null) return;
        NotificationBuilder builder = idBuilder();
        notificationManager.cancel(builder.progressNotificationId(taskId));
    }

    private void cancelFinished(long taskId) {
        if (notificationManager == null) return;
        NotificationBuilder builder = idBuilder();
        notificationManager.cancel(builder.finishedNotificationId(taskId));
    }

    private void postNotification(int id, Notification notification) {
        if (notificationManager == null || notification == null) return;

        try {
            notificationManager.notify(id, notification);
        } catch (RuntimeException error) {
            Logs.err("Unable to post notifications.", error);
        }
    }

    static String formatBytesRatio(long downloaded, long total) {
        return Formatter.formatRatio(Formatter.formatBytes(downloaded), Formatter.formatBytes(total), " / ");
    }

    private void executeNotificationWork(Runnable work) {
        if (work == null || notificationExecutor.isShutdown()) return;

        try {
            notificationExecutor.execute(work);
        } catch (RejectedExecutionException e) {
            Logs.err("Notification execution rejected.", e);
        }
    }
}
