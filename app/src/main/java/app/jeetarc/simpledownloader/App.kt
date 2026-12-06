package app.jeetarc.simpledownloader

/*
* Copyright (c) 2026 Jeet / Jeetarc.
*
* This source code is part of SimpleDownloader.
*/

import android.app.Application
import android.content.Context
import android.content.Intent
import android.app.PendingIntent
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast

import com.jeetarc.simpledownloader.SimpleDownloader
import com.jeetarc.simpledownloader.DownloadNotification;


class App : Application() {
    private lateinit var downloader: SimpleDownloader

    override fun onCreate() {
        super.onCreate()
        mAppContext = applicationContext
        
        val intent = Intent(this, MainActivity::class.java).apply {
			putExtra("page_index", 1)
			flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
		}
		
		val pendingIntent = PendingIntent.getActivity(this, 101, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
		val notification = DownloadNotification.getInstance()
		notification.setClickIntent(pendingIntent);

            downloader = SimpleDownloader.Builder(applicationContext)
                .setMaxConcurrent(3)
                .enableForeground(true)
                .enableNotifications(true)
                .setNotification(notification)
                .enableHistory(true)
                .setConnectTimeout(15000)
                .setReadTimeout(15000)
                .setRetryCount(3)
                .setHoldSlotOnPause(true)
                .setResumeActiveOnRestore(false)
                .enableSorting(true)
                .build()

            downloader.setDeleteOnRemoval(true)
    }

    fun getDownloader(): SimpleDownloader {
        return downloader
    }

    companion object {
        private lateinit var mAppContext: Context
        fun getContext(): Context = mAppContext

        fun showToast(msg: String) {
            Toast.makeText(mAppContext, msg, Toast.LENGTH_SHORT).show()
        }
    }
}
