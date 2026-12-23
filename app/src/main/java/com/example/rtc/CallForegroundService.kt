package com.example.rtc

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Android 14+ compliant foreground service for active WebRTC audio/video calls
 * and MediaProjection screen sharing with a ready barrier to prevent SecurityException races.
 */
class CallForegroundService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            _mediaProjectionReady.value = false
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val title = intent?.getStringExtra(EXTRA_TITLE).orEmpty().ifBlank { "Bangla Master Call" }
        val isVideo = intent?.getBooleanExtra(EXTRA_VIDEO, false) == true
        val isScreenShare = intent?.getBooleanExtra(EXTRA_SCREEN_SHARE, false) == true

        if (!isScreenShare) {
            _mediaProjectionReady.value = false
        }

        ensureChannel()
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.sym_call_outgoing)
            .setContentTitle(title)
            .setContentText(
                when {
                    isScreenShare -> "স্ক্রিন শেয়ারিং চলছে..."
                    isVideo -> "ভিডিও কল চালু আছে..."
                    else -> "অডিও কল চালু আছে..."
                }
            )
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(openIntent)
            .build()

        val hasMic = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        val hasCam = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                var types = 0
                if (hasMic) {
                    types = types or ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
                }
                if (isVideo && hasCam && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    types = types or ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA
                }
                if (isScreenShare) {
                    types = types or ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
                }
                if (types != 0) {
                    startForeground(NOTIFICATION_ID, notification, types)
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
            if (isScreenShare) {
                _mediaProjectionReady.value = true
            }
        }.onFailure { err ->
            Log.e(TAG, "startForeground failed (video=$isVideo, share=$isScreenShare)", err)
            if (isScreenShare) {
                _mediaProjectionReady.value = false
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        _mediaProjectionReady.value = false
        super.onDestroy()
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                manager.createNotificationChannel(
                    NotificationChannel(CHANNEL_ID, "Active Calls", NotificationManager.IMPORTANCE_LOW)
                )
            }
        }
    }

    companion object {
        private const val TAG = "CallFgService"
        private const val CHANNEL_ID = "bm_active_calls"
        private const val NOTIFICATION_ID = 7021
        private const val ACTION_STOP = "com.example.rtc.STOP"
        private const val EXTRA_TITLE = "title"
        private const val EXTRA_VIDEO = "video"
        private const val EXTRA_SCREEN_SHARE = "screen_share"

        private val _mediaProjectionReady = MutableStateFlow(false)
        val mediaProjectionReady: StateFlow<Boolean> = _mediaProjectionReady.asStateFlow()

        fun resetMediaProjectionReady() {
            _mediaProjectionReady.value = false
        }

        fun start(context: Context, title: String, isVideo: Boolean, isScreenShare: Boolean = false) {
            if (isScreenShare) {
                _mediaProjectionReady.value = false
            }
            val intent = Intent(context, CallForegroundService::class.java).apply {
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_VIDEO, isVideo)
                putExtra(EXTRA_SCREEN_SHARE, isScreenShare)
            }
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            }.onFailure { err ->
                Log.e(TAG, "Failed to launch CallForegroundService", err)
            }
        }

        fun stop(context: Context) {
            _mediaProjectionReady.value = false
            runCatching {
                context.stopService(Intent(context, CallForegroundService::class.java))
            }
        }
    }
}
