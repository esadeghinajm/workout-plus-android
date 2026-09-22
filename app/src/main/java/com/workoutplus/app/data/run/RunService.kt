package com.workoutplus.app.data.run

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.workoutplus.app.MainActivity
import com.workoutplus.app.R

object RunNotification {
    const val ID = 2001
    const val CHANNEL = "run_tracking"

    @Volatile
    var state: RunState = RunState()

    @Volatile
    var running: Boolean = false

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(CHANNEL) == null) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL, "Run tracking", NotificationManager.IMPORTANCE_LOW).apply {
                    description = "Shows your live run distance and time."
                    setShowBadge(false)
                }
            )
        }
    }

    fun build(context: Context): Notification {
        val s = state
        val contentIntent = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val body = "${formatDistance(s.totalDistanceMeters)} · ${formatClock(s.elapsedSec)} · ${formatPace(s.paceSecPerKm)}"
        return NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Running")
            .setContentText(body)
            .setContentIntent(contentIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_WORKOUT)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    fun start(context: Context, s: RunState) {
        state = s
        ensureChannel(context)
        try {
            ContextCompat.startForegroundService(context, Intent(context, RunService::class.java))
        } catch (e: Exception) {
            // ignore
        }
    }

    fun update(context: Context, s: RunState) {
        state = s
        if (running) {
            try {
                NotificationManagerCompat.from(context).notify(ID, build(context))
            } catch (e: Exception) {
                // ignore
            }
        } else {
            start(context, s)
        }
    }

    fun stop(context: Context) {
        context.stopService(Intent(context, RunService::class.java))
        state = RunState()
        try {
            NotificationManagerCompat.from(context).cancel(ID)
        } catch (e: Exception) {
            // ignore
        }
    }

    fun formatDistance(meters: Double): String {
        val km = meters / 1000.0
        return if (km >= 1.0) String.format("%.2f km", km)
        else "${meters.toInt()} m"
    }

    fun formatClock(totalSeconds: Int): String {
        val h = totalSeconds / 3600
        val m = (totalSeconds % 3600) / 60
        val s = totalSeconds % 60
        return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
    }

    fun formatPace(secPerKm: Double): String {
        if (secPerKm <= 0) return "—"
        val m = (secPerKm / 60).toInt()
        val s = (secPerKm % 60).toInt()
        return "%d:%02d /km".format(m, s)
    }
}

class RunService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            try {
                NotificationManagerCompat.from(this@RunService)
                    .notify(RunNotification.ID, RunNotification.build(this@RunService))
            } catch (e: Exception) {
                // ignore
            }
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate() {
        super.onCreate()
        RunNotification.ensureChannel(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            startForeground(RunNotification.ID, RunNotification.build(this))
        } catch (e: Exception) {
            try {
                NotificationManagerCompat.from(this).notify(RunNotification.ID, RunNotification.build(this))
            } catch (_: Exception) {
            }
            stopSelf()
            return START_NOT_STICKY
        }
        RunNotification.running = true
        handler.removeCallbacks(tick)
        handler.postDelayed(tick, 1000)
        return START_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacks(tick)
        RunNotification.running = false
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
