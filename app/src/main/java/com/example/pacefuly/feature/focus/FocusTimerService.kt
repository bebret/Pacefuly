package com.example.pacefuly.feature.focus

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.pacefuly.MainActivity
import com.example.pacefuly.R

/**
 * Foreground service selama sesi fokus berjalan supaya timer tidak dimatikan
 * sistem saat layar mati atau app di background. Hitungan mundur di notifikasi
 * memakai chronometer (tanpa loop update); logika sesi tetap di FocusViewModel.
 */
class FocusTimerService : Service() {

    private val handler = Handler(Looper.getMainLooper())

    private val stopRunnable = Runnable {
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val endAtMillis = intent?.getLongExtra(EXTRA_END_AT, 0L) ?: 0L
        val minutes = intent?.getIntExtra(EXTRA_MINUTES, 0) ?: 0
        val remainingSeconds = ((endAtMillis - System.currentTimeMillis()) / 1000L)
            .coerceAtLeast(0L)
            .toInt()

        val notification = buildNotification(endAtMillis = endAtMillis, minutes = minutes)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        handler.removeCallbacks(stopRunnable)
        handler.postDelayed(stopRunnable, remainingSeconds * 1000L + 1_500L)
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacks(stopRunnable)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.focus_notification_channel),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = getString(R.string.focus_notification_channel_desc)
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(endAtMillis: Long, minutes: Int): Notification {
        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val text = if (minutes > 0) {
            getString(R.string.focus_notification_text, minutes)
        } else {
            getString(R.string.focus_notification_text_generic)
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_focus)
            .setContentTitle(getString(R.string.focus_notification_title))
            .setContentText(text)
            .setOngoing(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setContentIntent(openApp)
            .setShowWhen(true)
            .setWhen(endAtMillis)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "focus_timer"
        private const val NOTIFICATION_ID = 2401
        private const val EXTRA_END_AT = "end_at_ms"
        private const val EXTRA_MINUTES = "minutes"

        fun start(context: Context, endAtMillis: Long, minutes: Int) {
            val intent = Intent(context, FocusTimerService::class.java).apply {
                putExtra(EXTRA_END_AT, endAtMillis)
                putExtra(EXTRA_MINUTES, minutes)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, FocusTimerService::class.java))
        }
    }
}
