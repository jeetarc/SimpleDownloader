package com.jeetarc.simpledownloader;

/*
* Copyright (c) 2026 Jeet / Jeetarc.
*
* This source code is part of SimpleDownloader and licenced under SimpleDownloader Licence - v1.0.
*/

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.graphics.Bitmap;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Configures the notification channel, appearance, actions, and update
 * behavior used by download notifications.
 */
public final class DownloadNotification {
    final NotificationChannel channel;
    final String channelId;
    final String channelName;
    final String channelDescription;
    final int channelImportance;
    final boolean soundEnabled;
    final Uri soundUri;
    final boolean vibrationEnabled;
    final long[] vibrationPattern;
    final int foregroundNotificationId;

    String groupKey = "simpledownloader_download_group";
    int smallIcon = android.R.drawable.stat_sys_download;
    int completeIcon = android.R.drawable.stat_sys_download_done;
    int errorIcon = android.R.drawable.stat_notify_error;
    int lockscreenVisibility = Notification.VISIBILITY_PUBLIC;
    boolean colorAccentEnabled = false;
    int colorAccent = 0;
    boolean colorized = false;
    boolean autoCancel = true;
    PendingIntent clickIntent = null;
    Bitmap thumbnail;
    boolean showThumbnail = true;
    boolean showPauseAction = true;
    boolean showCancelAction = true;
    boolean showRetryAction = true;
    boolean showCompleteNotification = true;
    boolean showErrorNotification = true;
    long notificationUpdateIntervalMs = 1000L;
    Factory factory;
    private static final DownloadNotification DEFAULT_INSTANCE = new DownloadNotification.Builder().build();

    private DownloadNotification(Builder builder) {
        this.channel = builder.channel;
        this.channelId = builder.channelId;
        this.channelName = builder.channelName;
        this.channelDescription = builder.channelDescription;
        this.channelImportance = builder.channelImportance;
        this.soundEnabled = builder.soundEnabled;
        this.soundUri = builder.soundUri;
        this.vibrationEnabled = builder.vibrationEnabled;
        this.vibrationPattern = builder.vibrationPattern == null ? null : builder.vibrationPattern.clone();
        this.foregroundNotificationId = builder.foregroundNotificationId;
    }

    DownloadNotification(DownloadNotification source) {
        if (source == null) throw new IllegalArgumentException("Notification source cannot be null.");
        
        channel = source.channel;
        channelId = source.channelId;
        channelName = source.channelName;
        channelDescription = source.channelDescription;
        channelImportance = source.channelImportance;
        foregroundNotificationId = source.foregroundNotificationId;
        groupKey = source.groupKey;
        smallIcon = source.smallIcon;
        completeIcon = source.completeIcon;
        errorIcon = source.errorIcon;
        lockscreenVisibility = source.lockscreenVisibility;
        colorAccentEnabled = source.colorAccentEnabled;
        colorAccent = source.colorAccent;
        colorized = source.colorized;
        soundEnabled = source.soundEnabled;
        soundUri = source.soundUri;
        vibrationEnabled = source.vibrationEnabled;
        vibrationPattern = source.vibrationPattern == null ? null : source.vibrationPattern.clone();
        showThumbnail = source.showThumbnail;
        thumbnail = source.thumbnail;
        autoCancel = source.autoCancel;
        clickIntent = source.clickIntent;
        showPauseAction = source.showPauseAction;
        showCancelAction = source.showCancelAction;
        showRetryAction = source.showRetryAction;
        showCompleteNotification = source.showCompleteNotification;
        showErrorNotification = source.showErrorNotification;
        notificationUpdateIntervalMs = source.notificationUpdateIntervalMs;
        factory = source.factory;
    }

    public static final class Builder {
        private NotificationChannel channel = null;
        private String channelId = "simpledownloader_downloads";
        private String channelName = "Downloads";
        private String channelDescription = null;
        private int channelImportance = NotificationManager.IMPORTANCE_DEFAULT;
        private boolean soundEnabled = false;
        private Uri soundUri = null;
        private boolean vibrationEnabled = false;
        private long[] vibrationPattern = null;
        private int foregroundNotificationId = 7001;
        private boolean channelConfigSet = false;

        public Builder() {}
        
        public Builder setChannel(NotificationChannel channel) {
            this.channel = channel;
            return this;
        }

        public Builder setChannelId(String channelId) {
            if (channelId != null && channelId.trim().length() > 0) this.channelId = channelId.trim();
            this.channelConfigSet = true;
            return this;
        }

        public Builder setChannelName(String channelName) {
            if (channelName != null && channelName.trim().length() > 0) this.channelName = channelName.trim();
            this.channelConfigSet = true;
            return this;
        }

        public Builder setChannelDescription(String channelDescription) {
            this.channelDescription = channelDescription;
            this.channelConfigSet = true;
            return this;
        }

        public Builder setChannelImportance(int channelImportance) {
            this.channelImportance = channelImportance;
            this.channelConfigSet = true;
            return this;
        }

        public Builder setSoundEnabled(boolean soundEnabled) {
            this.soundEnabled = soundEnabled;
            if (!soundEnabled) this.soundUri = null;
            this.channelConfigSet = true;
            return this;
        }

        public Builder setSound(Uri soundUri) {
            this.soundUri = soundUri;
            this.soundEnabled = soundUri != null;
            this.channelConfigSet = true;
            return this;
        }

        public Builder setVibrationEnabled(boolean vibrationEnabled) {
            this.vibrationEnabled = vibrationEnabled;
            if (!vibrationEnabled) this.vibrationPattern = null;
            this.channelConfigSet = true;
            return this;
        }

        public Builder setVibrationPattern(long[] vibrationPattern) {
            this.vibrationPattern = vibrationPattern;
            this.vibrationEnabled = vibrationPattern != null && vibrationPattern.length > 0;
            this.channelConfigSet = true;
            return this;
        }
        
        public Builder setForegroundId(int foregroundNotificationId) {
            if (foregroundNotificationId <= 0) throw new IllegalArgumentException("Foreground ID must be greater than 0.");
            this.foregroundNotificationId = foregroundNotificationId;
            return this;
        }

        public DownloadNotification build() {
            if (channel != null && channelConfigSet) {
                throw new IllegalStateException("Cannot use .setChannel(...) together with individual channel configuration. Pass a NotificationChannel object or set individual channel properties.");
            }
            
            return new DownloadNotification(this);
        }
    }
    
    public static Builder builder() {
        return new Builder();
    }

    public static DownloadNotification getInstance() {
        return new DownloadNotification(DEFAULT_INSTANCE);
    }

    public DownloadNotification setSmallIcon(int smallIcon) {
        if (smallIcon != 0) this.smallIcon = smallIcon;
        return this;
    }

    public DownloadNotification setCompleteIcon(int completeIcon) {
        if (completeIcon != 0) this.completeIcon = completeIcon;
        return this;
    }

    public DownloadNotification setErrorIcon(int errorIcon) {
        if (errorIcon != 0) this.errorIcon = errorIcon;
        return this;
    }

    /** Pass a 32-bit ARGB color value (int), (Example: 0xFF2196F3 or Color.BLUE). */
    public DownloadNotification setColorAccent(int colorAccent) {
        this.colorAccent = colorAccent;
        this.colorAccentEnabled = true;
        return this;
    }

    public DownloadNotification clearColorAccent() {
        this.colorAccent = 0;
        this.colorAccentEnabled = false;
        this.colorized = false;
        return this;
    }

    public DownloadNotification setColorized(boolean colorized) {
        this.colorized = colorized;
        return this;
    }

    public DownloadNotification setLockscreenVisibility(int visibility) {
        this.lockscreenVisibility = visibility;
        return this;
    }
    
    public DownloadNotification setAutoCancel(boolean enable) {
        this.autoCancel = enable;
        return this;
    }
    
    public DownloadNotification setClickIntent(PendingIntent pendingIntent) {
        this.clickIntent = pendingIntent;
        return this;
    }

    public DownloadNotification setGroupKey(String key) {
        if (key != null && !key.trim().isEmpty()) this.groupKey = key;
        return this;
    }

    public DownloadNotification setThumbnail(Bitmap bitmap) {
        this.thumbnail = bitmap;
        return this;
    }

    public DownloadNotification clearThumbnail() {
        this.thumbnail = null;
        return this;
    }

    public DownloadNotification setShowThumbnail(boolean showThumbnail) {
        this.showThumbnail = showThumbnail;
        return this;
    }

    public DownloadNotification setShowPauseAction(boolean showPauseAction) {
        this.showPauseAction = showPauseAction;
        return this;
    }

    public DownloadNotification setShowCancelAction(boolean showCancelAction) {
        this.showCancelAction = showCancelAction;
        return this;
    }

    public DownloadNotification setShowRetryAction(boolean showRetryAction) {
        this.showRetryAction = showRetryAction;
        return this;
    }

    public DownloadNotification setShowCompleteNotification(boolean showCompleteNotification) {
        this.showCompleteNotification = showCompleteNotification;
        return this;
    }

    public DownloadNotification setShowErrorNotification(boolean showErrorNotification) {
        this.showErrorNotification = showErrorNotification;
        return this;
    }

    public DownloadNotification setNotificationUpdateInterval(long millis) {
        if (millis > 0) this.notificationUpdateIntervalMs = millis;
        return this;
    }

    /**
    * Sets a factory for building custom download notifications.
    * Override the methods you want to customize and return a {@code Notification} object.
    * {@code null} means library default.
    *
    * @param factory custom factory, or {@code null} to restore defaults.
    */
    public DownloadNotification setFactory(Factory factory) {
        this.factory = factory;
        return this;
    }

    public DownloadNotification clearFactory() {
        this.factory = null;
        return this;
    }

    public abstract static class Factory {

        /** 
        * Builds a group summary notification that holds all download task notifications.
        * Override this method only if you want to customize the summary notification.
        */
        public Notification buildSummary(@NonNull Notification.Builder builder, int count, boolean foregroundMode) {
            return null;
        }

        public Notification buildProgress(@NonNull Notification.Builder builder, @NonNull DownloadTask task, @Nullable Bitmap thumbnail,
            @NonNull String message, @Nullable String subText, boolean indeterminate) {
            return null;
        }

        public Notification buildComplete(@NonNull Notification.Builder builder, @NonNull DownloadTask task, @Nullable Uri fileUri,
            @Nullable Bitmap thumbnail) {
            return null;
        }

        public Notification buildFailed(@NonNull Notification.Builder builder, @NonNull DownloadTask task, @Nullable Throwable error,
            @Nullable Bitmap thumbnail) {
            return null;
        }
    }

    @NonNull
    public String getChannelId() {
        return channelId;
    }

    @NonNull
    public String getChannelName() {
        return channelName;
    }

    @Nullable
    public String getChannelDescription() {
        return channelDescription;
    }

    public int getChannelImportance() {
        return channelImportance;
    }

    public int getForegroundId() {
        return foregroundNotificationId;
    }

    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    @Nullable
    public Uri getSoundUri() {
        return soundUri;
    }

    public boolean isVibrationEnabled() {
        return vibrationEnabled;
    }

    @Nullable
    public long[] getVibrationPattern() {
        return vibrationPattern == null ? null : vibrationPattern.clone();
    }

    @NonNull
    public String getGroupKey() {
        return groupKey;
    }

    public int getSmallIcon() {
        return smallIcon;
    }

    public int getCompleteIcon() {
        return completeIcon;
    }

    public int getErrorIcon() {
        return errorIcon;
    }

    public int getLockscreenVisibility() {
        return lockscreenVisibility;
    }

    public boolean isColorAccentEnabled() {
        return colorAccentEnabled;
    }

    public int getColorAccent() {
        return colorAccent;
    }

    public boolean isColorized() {
        return colorized;
    }
    
    public boolean isAutoCancel() {
        return autoCancel;
    }
    
    @Nullable
    public PendingIntent getClickIntent() {
        return clickIntent;
    }

    @Nullable
    public Bitmap getThumbnail() {
        return thumbnail;
    }

    public boolean isShowThumbnail() {
        return showThumbnail;
    }

    public boolean isShowPauseAction() {
        return showPauseAction;
    }

    public boolean isShowCancelAction() {
        return showCancelAction;
    }

    public boolean isShowRetryAction() {
        return showRetryAction;
    }

    public boolean isShowCompleteNotification() {
        return showCompleteNotification;
    }

    public boolean isShowErrorNotification() {
        return showErrorNotification;
    }

    public long getNotificationUpdateInterval() {
        return notificationUpdateIntervalMs;
    }

    @Nullable
    public Factory getFactory() {
        return factory;
    }
}
