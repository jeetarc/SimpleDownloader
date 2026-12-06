package com.jeetarc.simpledownloader;

/*
* Copyright (c) 2026 Jeet / Jeetarc.
*
* This source code is part of SimpleDownloader.
*/

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.documentfile.provider.DocumentFile;

import com.jeetarc.simpledownloader.thumbnail.ThumbLoader;
import com.jeetarc.simpledownloader.thumbnail.ThumbRequest;

import java.io.File;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Future;
import okhttp3.Call;


/**
* {@code DownloadTask} is a live task object and provides access to it's state, output,
* configuration, listeners, controls, etc.
*
* <p>Task values may continue changing while the download is running.</p>
*/
public class DownloadTask {
	public static final int LIFECYCLE_ENDED = 0;
	public static final int LIFECYCLE_STARTED = 1;
	
	final SimpleDownloader mDownloader;
	final String mOwnerId;
	final long mId;
	final Context mContext;
	final Uri mTreeUri;
	final String mOutputFolderPath;
	final String mOverwritePath;
	String mOutputPath;
	File mOutputFile;
	final Uri mOverwriteUri;
	final Uri mMediaStoreUri;
	final String mSubFolderPath;
	volatile String mFileName;
	volatile String mMimeType;
	volatile FileName mFileNameMode;
	volatile MimeType mMimeTypeMode;
	DocumentFile mOutputDocFile;
	volatile Uri mOutputUri;
	volatile String mOutputName;
	final String mFileUrl;
	final String mUserAgent;
	final Map<String,String> mHeaders;
	final String mCookies;
	final String mChecksumAlgorithm;
	final String mChecksumValue;
	int mMaxRetryCount;
	volatile Priority mPriority;
	volatile boolean mWifiOnly;
	volatile long mCreatedAt = System.currentTimeMillis();
	volatile Status mStatus = Status.STARTING;
	volatile long mBytesDownloaded = 0;
	volatile long mTotalBytes = -1;
	volatile long mSpeed = 0;
	volatile int mProgress = 0;
	volatile long mEta = -1;
	volatile String mETag;
	volatile String mLastModified;
	volatile Exception mLastError;
	final List<Listener> mListeners = new CopyOnWriteArrayList<Listener>();
	volatile boolean mLockedInQueue = false;
	volatile boolean mDeleteOnRemoval = false;
	volatile boolean mLifecycleStarted = false;
	volatile boolean mLifecycleEnded = false;
	volatile boolean mIgnoredRange = false;
	volatile boolean mPauseRequested = false;
	volatile boolean mRemoveRequested = false;
	volatile boolean mCancelRequested = false;
	volatile boolean mRefreshRequested = false;
	volatile boolean mRequeueRequested = false;
	volatile boolean mNetworkPaused = false;
	volatile boolean mShutdownRequested = false;
	volatile boolean mForceDownload = false;
	volatile boolean mManualRetryPending = false;
	volatile boolean mProgressPending = false;
    volatile boolean mTaskUpdatePending = false; 
	private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
	private volatile Future<?> mFuture;
	volatile boolean mWorkerRunning = false;
	volatile Call mCurrentCall;
	volatile ThumbRequest mThumbRequest;
	long mLastSyncTime = 0;
	long mLastSyncBytes = 0;
	long mLastSpeedForAutoConcurrency;
	final DownloadNotification mNotification;
	volatile boolean mNotificationDismissed = false;
	volatile boolean mChecksumFailed = false;
	volatile boolean mThumbnailUrlAttempted;
	
	/** Receives updates only for the tasks it attached to. */
	public interface Listener {
		default void onStart(DownloadTask task) {}
		default void onQueued(int position, DownloadTask task) {}
		default void onProgress(int progress, long speed, long etaMs, DownloadTask task) {}
		default void onPaused(DownloadTask task) {}
		default void onResumed(DownloadTask task) {}
		default void onCancelled(DownloadTask task) {}
		default void onComplete(@Nullable Uri outputUri, DownloadTask task) {}
		default void onError(@Nullable Uri outputUri, Exception error, DownloadTask task) {}
		default void onRemoved(boolean outputDeleted, DownloadTask task) {}
		default void onRetry(int attempt, DownloadTask task) {}
		default void onWaitingForNetwork(int networkType, DownloadTask task) {}
		default void onStatusChanged(Status status, DownloadTask task) {}
		default void onActiveChanged(boolean isActive, DownloadTask task) {}
		default void onLifecycleChanged(int lifecycle, DownloadTask task) {}
	}
	
	DownloadTask(SimpleDownloader downloader, DownloadRequest request) {
		// used for new tasks
		
		mDownloader = downloader;
		mOwnerId = downloader.getOwnerId();
		mContext = downloader.mContext;
		mNotification = new DownloadNotification(downloader.mNotification);
		mTreeUri = request.treeUri;
		mOutputFolderPath = request.outputFolderPath;
		mOverwritePath = request.overwritePath;
		mOverwriteUri = request.overwriteUri;
		mOutputUri = request.overwriteUri;
		mMediaStoreUri = request.mediaStoreUri;
		mSubFolderPath = request.hasSubFolder ? request.subFolderPath : downloader.getSubFolder();
		mFileName = request.fileName;
		mFileNameMode = request.fileNameMode;
		mMimeTypeMode = request.mimeTypeMode;
		mMimeType = request.mimeType;
		mFileUrl = request.fileUrl;
		mUserAgent = request.hasUserAgent ? request.userAgent : downloader.getUserAgent();
		Map<String,String> mergedHeaders = new HashMap<String,String>(downloader.getHeaders());
		if (request.hasHeaders) mergedHeaders.putAll(request.headers);
		mHeaders = mergedHeaders.isEmpty() ? Collections.<String,String>emptyMap() : Collections.unmodifiableMap(mergedHeaders);
		mCookies = request.hasCookies ? request.cookies : downloader.getCookies();
		mChecksumAlgorithm = request.checksumAlgorithm;
		mChecksumValue = request.checksumValue;
		mId = request.id;
		mPriority = request.priority == null ? Priority.NORMAL : request.priority;
		mWifiOnly = request.hasWifiOnly ? request.wifiOnly : downloader.isWifiOnlyDefault();
		mDeleteOnRemoval = request.hasDeleteOnRemoval ? request.deleteOnRemoval : downloader.isDeleteOnRemovalDefault();
		mLockedInQueue = request.lockedInQueue;
		mMaxRetryCount = downloader.mRetryPolicy.getRetryCount();
	}
	
	private DownloadTask(SimpleDownloader downloader, TaskState state) {
		// used for restored tasks
		
		mDownloader = downloader;
		mOwnerId = state.ownerId;
		mContext = downloader.mContext;
		mNotification = new DownloadNotification(downloader.mNotification);
		mTreeUri = parseUri(state.treeUri);
		mOutputFolderPath = state.outputFolderPath;
		mOverwritePath = state.overwritePath;
		mOutputPath = state.outputPath;
		if (mOutputPath != null && mOutputPath.length() > 0) mOutputFile = new File(mOutputPath);
		mOverwriteUri = parseUri(state.overwriteUri);
		mOutputUri = parseUri(state.outputUri);
		mMediaStoreUri = parseUri(state.mediaStoreUri);
		mSubFolderPath = state.subFolderPath;
		if (mOutputUri == null && mOverwriteUri != null) mOutputUri = mOverwriteUri;
		
		if (mOutputPath == null && mMediaStoreUri == null && mOutputUri != null && "content".equals(mOutputUri.getScheme())) {
			mOutputDocFile = DocumentFile.fromSingleUri(mContext, mOutputUri);
		}
		
		mOutputName = state.outputName;
		mFileName = state.fileName;
		mMimeType = state.mimeType;
		mMimeTypeMode = state.mimeTypeMode;
		mFileNameMode = state.fileNameMode;
		mFileUrl = state.fileUrl;
		mUserAgent = state.userAgent;
		
		if (state.headers == null || state.headers.isEmpty()) mHeaders = Collections.emptyMap();
		else mHeaders = Collections.unmodifiableMap(new HashMap<String, String>(state.headers));
		
		mCookies = state.cookies;
		mChecksumAlgorithm = state.checksumAlgorithm;
		mChecksumValue = state.checksumValue;
		mId = state.id;
		mMaxRetryCount = downloader.mRetryPolicy.getRetryCount();
		mPriority = state.priority == null ? Priority.NORMAL : state.priority;
		mWifiOnly = state.wifiOnly;
		mDeleteOnRemoval = state.deleteOnRemoval;
		mLockedInQueue = state.lockedInQueue;
		mBytesDownloaded = state.bytesDownloaded;
		mTotalBytes = state.totalBytes;
		mProgress = state.progress;
		mCreatedAt = state.createdAt > 0 ? state.createdAt : System.currentTimeMillis();
		mETag = state.eTag;
		mLastModified = state.lastModified;
		mStatus = state.status == null ? Status.PAUSED : state.status;
		mLastSyncBytes = state.bytesDownloaded;
		mLastSyncTime = System.currentTimeMillis();
		mChecksumFailed = state.checksumFailed;
	}
	
	public void pause() {
		if (mStatus.isActive()) {
			mPauseRequested = true;
			cancelRunningCall();
			return;
		}
		
		if (mStatus.isQueued() || mStatus.isWaitingForNetwork()) {
			synchronized (mDownloader.mLock) {
				mDownloader.slotManager.removeQueuedTask(this);
				setStatus(Status.PAUSED);
			}
			
			EventDispatcher.onPaused(this);
			mDownloader.slotManager.finishTask(this, false, !mDownloader.mHoldSlotOnPause);
			return;
		}
	}
	
	public void resume() {
		if (!mStatus.isPaused()) return;
		mNotificationDismissed = false;
		resetStopFlags();
		
		synchronized (mDownloader.mLock) {
			mDownloader.mRestoreAutoDispatchBlocked = false;
		}
		
		mDownloader.slotManager.resumeOccupiedTask(this);
	}
	
	public void cancel() {
		if (mStatus.isFinished()) return;
		
		if (mStatus.isQueued() || mStatus.isPaused() || mStatus.isWaitingForNetwork()) {
			mDownloader.slotManager.removeQueuedTask(this);
			setStatus(Status.CANCELLED);
			OutputResolver.deleteOutput(this);
			EventDispatcher.onCancelled(this);
			mDownloader.slotManager.finishTask(this, true, true);
			return;
		}
		
		if (mStatus.isActive()) {
			mCancelRequested = true;
			cancelRunningCall();
		}
	}
	
	public void remove() {
		if (mStatus.isActive()) {
			mRemoveRequested = true;
			cancelRunningCall();
			return;
		}
		
		boolean deleted = false;
		if (mDeleteOnRemoval) deleted = OutputResolver.deleteOutput(this);
		
		synchronized (mDownloader.mLock) {
			mDownloader.taskManager.clearAutoSpeedLocked(this);
			mDownloader.slotManager.removeQueuedTask(this);
			mDownloader.networkManager.getWaitingForPreferredNetwork().remove(this);
			
			synchronized (DownloaderRegistry.LOCK) {
				mDownloader.taskManager.removeTaskCompletelyLocked(this);
			}
			
			if (mDownloader.taskDatabase != null) mDownloader.taskDatabase.removeTask(mId);
		}
		
		EventDispatcher.onRemoved(this, deleted);
		mDownloader.slotManager.finishTask(this, false, true);
	}
	
	public void retry() {
		if (!mStatus.isFailed()) return;
		cancelThumbnailRequest();
		mThumbnailUrlAttempted = false;
		
		synchronized (mDownloader.mLock) {
			mNotificationDismissed = false;
			mSpeed = 0;
			mEta = -1;
			mLastError = null;
			resetStopFlags();
			mManualRetryPending = true;
			mDownloader.slotManager.enqueueOrSubmitLocked(this, false);
		}
	}
	
	public void requeue() {
		if (mStatus.isFinished() || mStatus.isQueued()) return;
		
		if (mStatus.isActive()) {
			mRequeueRequested = true;
			cancelRunningCall();
			return;
		}
		
		if (mStatus.isPaused() || mStatus.isWaitingForNetwork()) {
			synchronized (mDownloader.mLock) {
				mDownloader.networkManager.getWaitingForPreferredNetwork().remove(this);
				mDownloader.slotManager.finishTask(this, false, true);
				mDownloader.mRestoreAutoDispatchBlocked = false;
				mDownloader.slotManager.enqueueOrSubmitLocked(this, false);
			}
		}
	}
	
	public DownloadTask setWifiOnly(boolean enable) {
		mWifiOnly = enable;
		if (mDownloader.taskDatabase != null) mDownloader.taskDatabase.updateWifiOnly(mId, enable);
		
		if (!enable && mStatus == Status.WAITING_FOR_NETWORK) {
			synchronized (mDownloader.mLock) {
				mDownloader.networkManager.getWaitingForPreferredNetwork().remove(this);
				resetStopFlags();
				mDownloader.slotManager.enqueueOrSubmitLocked(this, false);
			}
			return this;
		}
		
		if (enable && mStatus.isActive() && mDownloader.networkManager.isNetworkAvailable() && mDownloader.networkManager.getNetworkType() != SimpleDownloader.NETWORK_TYPE_WIFI) {
			mNetworkPaused = true;
			cancelRunningCall();
		}
		return this;
	}
	
	public DownloadTask setDeleteOnRemoval(boolean enable) {
		mDeleteOnRemoval = enable;
		if (mDownloader.taskDatabase != null) mDownloader.taskDatabase.updateDeleteOnRemoval(mId, enable);
		return this;
	}
	
	public DownloadTask setLockedInQueue(boolean enable) {
		if (mLockedInQueue == enable) return this;
		mLockedInQueue = enable;
		mDownloader.taskManager.sortTasks();
		if (mDownloader.taskDatabase != null) mDownloader.taskDatabase.updateLockedInQueue(mId, enable);
		if (mStatus == Status.QUEUED) mDownloader.slotManager.onLockedStateChanged(this);
		return this;
	}
	
	public void forceDownload() {
		if (!isQueued()) return;
		mForceDownload = true;
		resetStopFlags();
		
		synchronized (mDownloader.mLock) {
			mDownloader.mRestoreAutoDispatchBlocked = false;
		}
		
		mDownloader.slotManager.submitTask(this, true);
	}
	
	public DownloadTask addListener(Listener listener) {
		if (listener != null && !mListeners.contains(listener)) mListeners.add(listener);
		return this;
	}
	
	public boolean hasListeners() {
		return !mListeners.isEmpty();
	}
	
	public boolean hasListener(Listener listener) {
		return listener != null && mListeners.contains(listener);
	}
	
	public DownloadTask removeListener(Listener listener) {
		if (listener != null) mListeners.remove(listener);
		return this;
	}
	
	public DownloadTask removeAllListeners() {
		mListeners.clear();
		return this;
	}
	
	public long getId() { return mId; }
	@NonNull    
	public String getFileUrl() { return mFileUrl; }
	@NonNull
	public String getFileName() { return mOutputName == null || mOutputName.isEmpty() ? mFileName : mOutputName; }
	@NonNull
	public String getMimeType() { return mMimeType; }
	public long getTotalBytes() { return mTotalBytes; }
	public long getDownloadedBytes() { return mBytesDownloaded; }
	public long getSpeed() { return mSpeed; }
	public int getProgress() { return mProgress; }
	public long getEtaMs() { return mEta; }
	public long getCreatedAt() { return mCreatedAt; }
	public String getUserAgent() { return mUserAgent; }
	public Map<String,String> getHeaders() { return mHeaders; }
	public String getCookies() { return mCookies; }
	public boolean isWifiOnly() { return mWifiOnly; }
	@NonNull
	public Priority getPriority() { return mPriority; }
	@NonNull
	public Status getStatus() { return mStatus; }
	@Nullable
	public Exception getError() { return mLastError; }
	@NonNull
	public SimpleDownloader getDownloader() { return mDownloader; }
	public int getRetryCount() { return mMaxRetryCount; }
	@Nullable
	public Uri getOutputUri() { return mOutputUri; }
	@Nullable
	public String getOutputPath() { return mOutputPath; }
	@Nullable
	public Uri getOutputFolderUri() { return mTreeUri; }
	@Nullable
	public String getOutputFolderPath() { return mOutputFolderPath; }
	@Nullable
	public String getSubFolderPath() { return mSubFolderPath; }    
	@Nullable
	public File getOutputFile() { return mOutputFile; }
	@Nullable
	public DocumentFile getOutputDocumentFile() { return mOutputDocFile; }
	@Nullable
	public Uri getOverwriteUri() { return mOverwriteUri; }
	@Nullable
	public String getOverwritePath() { return mOverwritePath; }
	public boolean canPause() { return mStatus.isActive() || mStatus.isQueued() || mStatus.isWaitingForNetwork(); }
	public boolean canResume() { return mStatus.isPaused(); }
	public boolean canRetry() { return mStatus.isFailed(); }
	public boolean isQueued() { return mStatus.isQueued(); }
	public boolean isDownloading() { return mStatus.isDownloading(); }
	public boolean isPaused() { return mStatus.isPaused(); }
	public boolean isComplete() { return mStatus.isComplete(); }
	public boolean isActive() { return mStatus.isActive(); }
	public boolean isFailed() { return mStatus.isFailed(); }
	public boolean isCancelled() { return mStatus.isCancelled(); }
	public boolean isWaitingForNetwork() { return mStatus.isWaitingForNetwork(); }
	public boolean isFinished() { return mStatus.isFinished(); }    
	public boolean isOccupiedSlot() { return mDownloader.slotManager.isOccupiedSlot(this); }
	public boolean isDeleteOnRemoval() { return mDeleteOnRemoval; }
	public boolean isLockedInQueue() { return mLockedInQueue; }
	
	static DownloadTask restore(SimpleDownloader downloader, TaskState state) {
		return state == null ? null : new DownloadTask(downloader, state);
	}
	
	private static Uri parseUri(String value) {
		return value == null || value.length() == 0 ? null : Uri.parse(value);
	}
	
	DownloadTask clearListeners() {
		mListeners.clear();
		return this;
	}
	
	void setStatus(final Status newStatus) {
		final Status oldStatus = mStatus;
		if (newStatus == null || oldStatus == newStatus) return;
		final boolean wasActive = oldStatus.isActive();
		final boolean isNowActive = newStatus.isActive();
		final boolean activeChanged = wasActive != isNowActive;
		mStatus = newStatus;
		
		if (mDownloader.taskDatabase != null) mDownloader.taskDatabase.updateStatus(mId, newStatus, mBytesDownloaded, mProgress);
		mDownloader.taskManager.sortTasks();
		EventDispatcher.onTaskUpdated(this);
		EventDispatcher.onStatusFlow(this, newStatus, activeChanged, isNowActive);
	}
	
	void setStatusRestored(Status newStatus) {
		Status oldStatus = mStatus;
		if (oldStatus == newStatus) return;
		boolean wasActive = oldStatus.isActive();
		boolean isNowActive = newStatus.isActive();
		boolean activeChanged = wasActive != isNowActive;
		mStatus = newStatus;
		EventDispatcher.onStatusFlow(this, newStatus, activeChanged, isNowActive);
	}
	
	void postToMain(Runnable r) {
		if (r != null) MAIN_HANDLER.post(r);
	}
	
	final Runnable mProgressRunnable = new Runnable() {
		@Override
		public void run() {
			mProgressPending = false;
            mTaskUpdatePending = false;
			EventDispatcher.dispatchProgress(mProgress, mSpeed, mEta, DownloadTask.this);
			EventDispatcher.dispatchTaskUpdated(mDownloader.taskManager, DownloadTask.this);
		}
	};
	
	final Runnable mTaskUpdateRunnable = new Runnable() {
		@Override
		public void run() {
            mTaskUpdatePending = false;
			EventDispatcher.dispatchTaskUpdated(mDownloader.taskManager, DownloadTask.this);
		}
	};
	
	void setFuture(Future<?> future) {
		mFuture = future;
	}
	
	void clearFuture() {
		mFuture = null;
	}
	
	private void cancelFuture() {
		Future<?> future = mFuture;
		if (future != null) future.cancel(true);
	}
	
	void cancelRunningCall() {
		Call call = mCurrentCall;
		if (call != null) call.cancel(); else if (stopRequested()) cancelFuture();
	}
	
	void stopForShutdown() {
		mShutdownRequested = true;
		mPauseRequested = false;
		mCancelRequested = false;
		mRemoveRequested = false;
		mRequeueRequested = false;
		mNetworkPaused = false;
		mRefreshRequested = false;
		
		cancelRunningCall();
		cancelFuture();
		clearFuture();
		
		if (isActive() || mStatus == Status.WAITING_FOR_NETWORK || mStatus == Status.STARTING) {
			mStatus = Status.PAUSED;
			mSpeed = 0;
			mEta = -1;
		}
	}
	
	boolean stopRequested() {
		return mPauseRequested || mCancelRequested || mRemoveRequested || mNetworkPaused || mRefreshRequested || mShutdownRequested || mRequeueRequested;
	}
	
	void resetStopFlags() {
		mPauseRequested = false;
		mCancelRequested = false;
		mNetworkPaused = false;
		mRemoveRequested = false;
		mRefreshRequested = false;
		mShutdownRequested = false;
		mRequeueRequested = false;
	}
	
	void clearFinishedRuntimeData() {
		mCurrentCall = null;
		resetStopFlags();
		mIgnoredRange = false;
		mLastSyncTime = 0L;
		mLastSyncBytes = 0L;
		mLastSpeedForAutoConcurrency = 0L;
		
		if (mStatus != Status.FAILED) {
			// Completed and cancelled tasks cannot be retry.
			mETag = null;
			mLastModified = null;
			mChecksumFailed = false;
			mManualRetryPending = false;
		}
	}
	
	void cancelThumbnailRequest() {
		ThumbRequest request;
		
		synchronized (this) {
			request = mThumbRequest;
			mThumbRequest = null;
		}
		
		ThumbLoader loader = mDownloader.thumbLoader;
		if (request != null && loader != null) loader.cancel(request);
	}
	
	boolean cannotBeReplaced() {
		Future<?> future = mFuture;
		return !isFinished() || mWorkerRunning || (future != null && !future.isDone());
	}
	
	void removeForReplacement() {
		synchronized (mDownloader.mLock) {
			mDownloader.taskManager.clearAutoSpeedLocked(this);
			mDownloader.slotManager.removeQueuedTask(this);
			mDownloader.networkManager.getWaitingForPreferredNetwork().remove(this);
			synchronized (DownloaderRegistry.LOCK) {
				mDownloader.taskManager.removeTaskCompletelyLocked(this);
			}
			if (mDownloader.taskDatabase != null) mDownloader.taskDatabase.removeTask(mId);
		}
	}
	
	String getOverwriteKey() {
		if (mOverwritePath != null && !mOverwritePath.trim().isEmpty()) return "path:" + mOverwritePath;
		if (mOverwriteUri != null) return "uri:" + mOverwriteUri.toString();
		return null;
	}
}
