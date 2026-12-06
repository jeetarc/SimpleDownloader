package com.jeetarc.simpledownloader;

/*
* Copyright (c) 2026 Jeet / Jeetarc.
*
* This source code is part of SimpleDownloader.
*/

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

final class SlotManager {
    private final SimpleDownloader downloader;
    private DownloadExecutor executor;
    private final List<DownloadTask> heldQueue = new ArrayList<DownloadTask>();
    private final HashSet<DownloadTask> occupiedSlots = new HashSet<DownloadTask>();
    private final HashSet<DownloadTask> forcedTasks = new HashSet<DownloadTask>();
    private final AtomicLong sequence = new AtomicLong(0);

    private static final Comparator<DownloadTask> QUEUE_ORDER = new Comparator<DownloadTask>() {
        @Override
        public int compare(DownloadTask a, DownloadTask b) {
            int priorityCompare = b.getPriority().getWeight() - a.getPriority().getWeight();
            if (priorityCompare != 0) return priorityCompare;
            return Long.compare(a.getCreatedAt(), b.getCreatedAt());
        }
    };

    SlotManager(SimpleDownloader downloader) {
        this.downloader = downloader;
    }

    int getQueuedCount() {
        synchronized (downloader.mLock) {
            return heldQueue.size() + (executor != null ? executor.getQueuedCount() : 0);
        }
    }

    int getOccupiedCount() {
        synchronized (downloader.mLock) {
            return occupiedSlots.size();
        }
    }

    boolean hasWork() {
        synchronized (downloader.mLock) {
            return !heldQueue.isEmpty() || !occupiedSlots.isEmpty()
                || (executor != null && (executor.getActiveCount() > 0 || executor.getQueuedCount() > 0));
        }
    }

    boolean hasFreeSlotLocked() {
        if (occupiedSlots.size() >= downloader.getEffectiveMaxConcurrentLocked()) return false;
        return DownloaderRegistry.INSTANCE.tryOccupySlot(downloader);
    }

    int getOccupiedCountLocked() {
        return occupiedSlots.size();
    }

    void onConcurrencyModeChangedLocked(boolean oldAuto, boolean newAuto) {
        if (oldAuto == newAuto) return;
        DownloaderRegistry.INSTANCE.rebalanceOccupiedCountersLocked(occupiedSlots.size(), oldAuto, newAuto);
    }

    boolean occupySlotLocked(DownloadTask task) {
        if (task == null) return false;

        if (occupiedSlots.contains(task)) return true;
        if (occupiedSlots.size() >= downloader.getEffectiveMaxConcurrentLocked()) return false;
        if (!DownloaderRegistry.INSTANCE.tryOccupySlot(downloader)) return false;

        occupiedSlots.add(task);
        downloader.taskManager.sortTasksLocked();

        return true;
    }

    void releaseSlotLocked(DownloadTask task) {
        if (task != null && occupiedSlots.remove(task)) {
            DownloaderRegistry.INSTANCE.onSlotReleased(downloader);
            downloader.taskManager.sortTasksLocked();
        }
    }

    boolean isOccupiedSlot(DownloadTask task) {
        synchronized (downloader.mLock) {
            return hasOccupiedSlotLocked(task);
        }
    }

    boolean hasOccupiedSlotLocked(DownloadTask task) {
        return task != null && occupiedSlots.contains(task);
    }

    void dispatchReadyTasks() {
        synchronized (downloader.mLock) {
            submitReadyHeldTasksLocked();
        }
    }

    void submitReadyHeldTasksLocked() {
        if (downloader.mRestoreAutoDispatchBlocked) {
            downloader.taskManager.sortTasksLocked();
            return;
        }

        if (!downloader.networkManager.getWaitingForPreferredNetwork().isEmpty()) {
            for (int i = 0; i < downloader.networkManager.getWaitingForPreferredNetwork().size(); i++) {
                DownloadTask task = downloader.networkManager.getWaitingForPreferredNetwork().get(i);

                if (task == null) {
                    downloader.networkManager.getWaitingForPreferredNetwork().remove(i);
                    i--;
                    continue;
                }

                if (!downloader.networkManager.canRunNow(task)) continue;
                if (!task.mForceDownload && !hasFreeSlotLocked() && !hasOccupiedSlotLocked(task)) continue;
                downloader.networkManager.getWaitingForPreferredNetwork().remove(i);
                i--;
                enqueueOrSubmitLocked(task, true);
            }
        }

        if (!downloader.mDownloadOnSlotFree) {
            downloader.taskManager.sortTasksLocked();
            return;
        }

        for (int i = 0; i < heldQueue.size(); i++) {
            DownloadTask task = heldQueue.get(i);
            if (task == null || task.mStatus == Status.CANCELLED || task.mStatus == Status.COMPLETED || task.mStatus == Status.FAILED) {
                heldQueue.remove(i);
                i--;
                continue;
            }

            if (!task.mLockedInQueue && (task.mForceDownload || hasFreeSlotLocked() || hasOccupiedSlotLocked(task))) {
                heldQueue.remove(i);
                i--;
                submitTaskLocked(task);
            }
        }

        downloader.taskManager.sortTasksLocked();
    }

    void enqueueOrSubmit(DownloadTask task, boolean force) {
        synchronized (downloader.mLock) {
            enqueueOrSubmitLocked(task, force);
        }
    }

    void enqueueOrSubmitLocked(DownloadTask task, boolean force) {
        if (task == null) return;
        downloader.networkManager.getWaitingForPreferredNetwork().remove(task);

        if (!force && (task.mLockedInQueue || !downloader.mDownloadOnSlotFree)) {
            holdTaskLocked(task);
            return;
        }

        heldQueue.remove(task);
        submitTaskLocked(task);
    }

    void holdTaskLocked(final DownloadTask task) {
        if (task == null) return;
        boolean wasAlreadyQueued = task.mStatus == Status.QUEUED;
        removeFromExecutorQueueLocked(task);
        releaseSlotLocked(task);

        if (!heldQueue.contains(task)) heldQueue.add(task);
        task.setStatus(Status.QUEUED);
        sortHeldQueueLocked();
        if (!wasAlreadyQueued) EventDispatcher.onQueued(task);
    }

    boolean pauseRestoredTaskLocked(DownloadTask task) {
        if (task == null) return false;

        removeFromExecutorQueueLocked(task);
        downloader.networkManager.getWaitingForPreferredNetwork().remove(task);
        heldQueue.remove(task);

        if (downloader.mHoldSlotOnPause) occupySlotLocked(task);
        else
            releaseSlotLocked(task);

        task.setStatusRestored(Status.PAUSED);
        return true;
    }

    void restoreQueuedTaskLocked(DownloadTask task) {
        if (task == null) return;
        removeFromExecutorQueueLocked(task);
        downloader.networkManager.getWaitingForPreferredNetwork().remove(task);
        releaseSlotLocked(task);

        if (!heldQueue.contains(task)) heldQueue.add(task);
        task.setStatusRestored(Status.QUEUED);
        sortHeldQueueLocked();
    }

    void submitTask(DownloadTask task, boolean force) {
        synchronized (downloader.mLock) {
            enqueueOrSubmitLocked(task, force);
        }
    }

    void submitTaskLocked(DownloadTask task) {
        if (task == null || task.mStatus == Status.CONNECTING || task.mStatus == Status.DOWNLOADING) return;
        removeFromExecutorQueueLocked(task);
        task.clearFuture();

        if (task.mForceDownload) {
            forcedTasks.add(task);

        } else if (!occupySlotLocked(task)) {
            holdTaskLocked(task);
            return;
        }

        ensureExecutorLocked();
        startPendingManualRetryLocked(task);
        task.setFuture(executor.submitTask(task, sequence.incrementAndGet()));
    }

    void resumeOccupiedTask(DownloadTask task) {
        synchronized (downloader.mLock) {
            if (task == null || task.mStatus != Status.PAUSED) return;
            removeFromExecutorQueueLocked(task);
            heldQueue.remove(task);
            task.clearFuture();

            if (task.mForceDownload) {
                forcedTasks.add(task);

            } else if (!hasOccupiedSlotLocked(task) && !occupySlotLocked(task)) {
                holdTaskLocked(task);
                return;
            }

            ensureExecutorLocked();
            startPendingManualRetryLocked(task);
            task.setFuture(executor.submitTask(task, sequence.incrementAndGet()));
            EventDispatcher.onResumed(task);
        }
    }

    private void startPendingManualRetryLocked(DownloadTask task) {
        if (task == null || !task.mManualRetryPending) return;
        task.mManualRetryPending = false;
        task.mLifecycleStarted = false;
        task.mLifecycleEnded = false;
        task.setStatus(Status.RETRYING);
        EventDispatcher.onRetry(task, 0);
    }

    void resumeOccupiedWaiting(DownloadTask task) {
        synchronized (downloader.mLock) {
            if (task == null || task.mStatus != Status.WAITING_FOR_NETWORK) return;
            task.resetStopFlags();
            submitTaskLocked(task);
        }
    }

    void removeQueuedTask(DownloadTask task) {
        if (task == null) return;

        synchronized (downloader.mLock) {
            heldQueue.remove(task);
            downloader.networkManager.getWaitingForPreferredNetwork().remove(task);
            removeFromExecutorQueueLocked(task);
        }
    }

    boolean removeFromExecutorQueueLocked(DownloadTask task) {
        if (task == null || executor == null) return false;
        if (!executor.removeTask(task)) return false;

        task.clearFuture();
        releaseSlotLocked(task);
        boolean removedForced = forcedTasks.remove(task);
        if (removedForced && !executor.isShutdown()) ensureExecutorLocked();

        return true;
    }

    void reorderQueuedTask(DownloadTask task) {
        synchronized (downloader.mLock) {
            if (heldQueue.contains(task)) {
                sortHeldQueueLocked();
                EventDispatcher.onQueued(task);
                return;
            }

            if (task != null && task.mStatus == Status.QUEUED && executor != null && executor.removeTask(task)) {
                submitTaskLocked(task);
            }
        }
    }

    void onLockedStateChanged(DownloadTask task) {
        synchronized (downloader.mLock) {
            if (task == null || task.mStatus != Status.QUEUED) return;
            if (task.mLockedInQueue) {
                holdTaskLocked(task);
            } else {
                heldQueue.remove(task);
                enqueueOrSubmitLocked(task, false);
            }
        }
    }

    void ensureExecutorLocked() {
        int normalThreads = downloader.isAutoConcurrentLocked() ? DownloaderRegistry.AUTO_MAX_SLOT : downloader.getEffectiveMaxConcurrentLocked();
        int maxThreads = normalThreads + forcedTasks.size();

        if (executor == null || executor.isShutdown()) {
            executor = new DownloadExecutor(maxThreads);
            return;
        }

        executor.setMaxThreads(maxThreads);
    }

    void sortHeldQueueLocked() {
        Collections.sort(heldQueue, QUEUE_ORDER);
    }

    boolean hasRunnableQueuedTaskLocked() {
        for (DownloadTask task : heldQueue) {
            if (task == null) continue;
            if (task.mStatus == Status.CANCELLED || task.mStatus == Status.COMPLETED || task.mStatus == Status.FAILED) continue;
            if (task.mLockedInQueue) continue;
            if (downloader.networkManager.canRunNow(task)) return true;
        }

        if (executor != null && executor.hasRunnableQueuedTask()) return true;
        return false;
    }

    int getQueuePosition(DownloadTask task) {
        synchronized (downloader.mLock) {
            int heldIndex = heldQueue.indexOf(task);
            if (heldIndex >= 0) return heldIndex + 1;
            int executorPos = executor != null ? executor.getQueuePosition(task) : 0;
            return executorPos > 0 ? heldQueue.size() + executorPos : 0;
        }
    }

    DownloadExecutor shutdownLocked() {
        heldQueue.clear();
        for (DownloadTask task : occupiedSlots)
            DownloaderRegistry.INSTANCE.onSlotReleased(downloader);
        occupiedSlots.clear();
        forcedTasks.clear();
        DownloadExecutor oldExecutor = executor;

        if (oldExecutor != null) {
            oldExecutor.shutdownNow();
            executor = null;
        }

        return oldExecutor;
    }

    void finishTask(DownloadTask task, boolean removeTask, boolean releaseSlot) {
        if (task == null) return;

        synchronized (downloader.mLock) {
            task.clearFuture();
            boolean forcedTaskStopped = forcedTasks.remove(task);
            downloader.taskManager.clearAutoSpeedLocked(task);
            if (task.isFinished()) task.clearFinishedRuntimeData();
            heldQueue.remove(task);
            downloader.networkManager.getWaitingForPreferredNetwork().remove(task);

            if (releaseSlot) releaseSlotLocked(task);
            if (forcedTaskStopped && executor != null && !executor.isShutdown()) ensureExecutorLocked();

            if (removeTask) {
                if (downloader.taskManager.isCurrentTaskLocked(task)) {

                    if (!downloader.mEnableHistory) {
                        if (downloader.taskDatabase != null) downloader.taskDatabase.removeTask(task.mId);

                    } else if (downloader.taskDatabase != null && (task.mStatus == Status.COMPLETED || task.mStatus == Status.CANCELLED)) {
                        downloader.taskDatabase.clearFinishedInternalData(task.mId);
                    }
                }
            }

            if (downloader.isAutoConcurrentLocked()) {
                DownloaderRegistry.INSTANCE.autoConcurrencyController().evaluateAfterTaskFinishedLocked();
            }

            submitReadyHeldTasksLocked();

            if (downloader.isAutoConcurrentLocked() && occupiedSlots.isEmpty() && heldQueue.isEmpty()
                && downloader.networkManager.getWaitingForPreferredNetwork().isEmpty() && DownloaderRegistry.INSTANCE.getGlobalAutoOccupiedLocked() == 0) {
                DownloaderRegistry.INSTANCE.autoConcurrencyController().resetLocked();
            }
        }
    }

}

// AUTO CONCURRENCY //

final class AutoConcurrencyController {
    private static final long SPEED_SAMPLE_INTERVAL_MS = 500L;
    private static final long FIRST_ALLOCATION_DELAY_MS = 2500L;
    private static final long SAMPLE_MAX_AGE_MS = 15_000L;

    private boolean initialized;
    private boolean firstAllocationDone;
    private boolean recordingSample;
    private long lastRecordTime;
    private long firstSampleTime;
    private long lastSampleTime;
    private long smoothedTotalSpeed;
    private int targetSlots = DownloaderRegistry.AUTO_MIN_SLOT;

    void resetLocked() {
        synchronized (this) {
            initialized = false;
            firstAllocationDone = false;
            firstSampleTime = 0;
            lastRecordTime = 0;
            lastSampleTime = 0;
            smoothedTotalSpeed = 0;
            targetSlots = DownloaderRegistry.AUTO_MIN_SLOT;
        }
    }

    void onInstanceRemovedLocked() {
        if (DownloaderRegistry.INSTANCE.getGlobalAutoActiveCountLocked() == 0) resetLocked();
    }

    void ensureInitializedLocked() {
        synchronized (this) {
            if (initialized) return;
            targetSlots = DownloaderRegistry.AUTO_MIN_SLOT;
            initialized = true;
            firstAllocationDone = false;
            firstSampleTime = 0;
            lastRecordTime = 0;
            lastSampleTime = 0;
            smoothedTotalSpeed = 0;
        }
    }

    int getTargetSlotsLocked() {
        ensureInitializedLocked();
        synchronized (this) {
            return targetSlots;
        }
    }

    void recordSpeedSampleLocked() {
        DownloaderRegistry registry = DownloaderRegistry.INSTANCE;
        int activeCount = registry.getGlobalAutoActiveCountLocked();
        if (activeCount <= 0) return;
        ensureInitializedLocked();
        long now = System.currentTimeMillis();

        synchronized (this) {
            if (recordingSample || now - lastRecordTime < SPEED_SAMPLE_INTERVAL_MS) return;
            lastRecordTime = now;
            recordingSample = true;
        }

        boolean changed = false;

        try {
            long totalSpeed = registry.getGlobalAutoSpeedLocked();
            activeCount = registry.getGlobalAutoActiveCountLocked();
            if (totalSpeed <= 0 || activeCount <= 0) return;

            synchronized (this) {
                if (!initialized) return;

                if (smoothedTotalSpeed <= 0) smoothedTotalSpeed = totalSpeed;
                else
                    smoothedTotalSpeed = smoothSpeed(smoothedTotalSpeed, totalSpeed);

                lastSampleTime = now;
                if (!firstAllocationDone && firstSampleTime <= 0) firstSampleTime = now;

                if (!firstAllocationDone && firstSampleTime > 0 && now - firstSampleTime >= FIRST_ALLOCATION_DELAY_MS) {
                    targetSlots = calculateSlotFromSpeed(smoothedTotalSpeed);
                    firstAllocationDone = true;
                    changed = true;
                }
            }

        } finally {
            synchronized (this) {
                recordingSample = false;
            }
        }

        if (changed) registry.onAdaptiveStateChangedLocked();
    }

    void evaluateAfterTaskFinishedLocked() {
        if (DownloaderRegistry.INSTANCE.getGlobalAutoActiveCountLocked() <= 0) return;
        ensureInitializedLocked();
        boolean changed = false;

        synchronized (this) {
            if (!firstAllocationDone) return;
            long now = System.currentTimeMillis();
            if (lastSampleTime <= 0 || now - lastSampleTime > SAMPLE_MAX_AGE_MS) return;
            int next = calculateSlotFromSpeed(smoothedTotalSpeed);
            if (next != targetSlots) {
                targetSlots = next;
                changed = true;
            }
        }

        if (changed) DownloaderRegistry.INSTANCE.onAdaptiveStateChangedLocked();
    }

    private int calculateSlotFromSpeed(long bytesPerSecond) {
        if (bytesPerSecond <= 0) return 1;
        double mbps = (bytesPerSecond * 8.0) / 1_000_000.0;
        int roundedMbps = (int)(Math.round(mbps / 10.0) * 10);
        int slots = roundedMbps / 10;
        return Math.max(DownloaderRegistry.AUTO_MIN_SLOT, Math.min(DownloaderRegistry.AUTO_MAX_SLOT, slots));
    }

    private long smoothSpeed(long oldSpeed, long newSpeed) {
        if (oldSpeed <= 0) return newSpeed;
        return (long)((oldSpeed * 0.65f) + (newSpeed * 0.35f));
    }
}
