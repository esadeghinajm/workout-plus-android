package com.workoutplus.app.data.notifications

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.workoutplus.app.MainActivity
import com.workoutplus.app.R

data class NotificationState(
    val workoutName: String = "",
    val progress: String = "",
    val startDate: Long = 0L,
    val restEndsAt: Long? = null,
    val restingFor: String? = null,
    val upNext: String? = null,
)

object WorkoutNotifications {
    const val ACTIVE_ID = 1001
    const val REST_ID = 1002
    const val ACTIVE_CHANNEL = "active_workout"
    const val REST_CHANNEL = "rest_timer"

    @Volatile
    var state: NotificationState = NotificationState()

    @Volatile
    var running: Boolean = false

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(ACTIVE_CHANNEL) == null) {
            manager.createNotificationChannel(
                NotificationChannel(ACTIVE_CHANNEL, "Active workout", NotificationManager.IMPORTANCE_LOW).apply {
                    description = "Shows the workout in progress and the rest timer."
                    setShowBadge(false)
                }
            )
        }
        if (manager.getNotificationChannel(REST_CHANNEL) == null) {
            manager.createNotificationChannel(
                NotificationChannel(REST_CHANNEL, "Rest timer", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Tells you when rest is over."
                }
            )
        }
    }

    private fun contentIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    fun buildActive(context: Context): Notification {
        val s = state
        val builder = NotificationCompat.Builder(context, ACTIVE_CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(s.workoutName.ifEmpty { context.getString(R.string.app_name) })
            .setContentIntent(contentIntent(context))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_WORKOUT)
            .setPriority(NotificationCompat.PRIORITY_LOW)

        val body = StringBuilder()
        if (s.progress.isNotEmpty()) body.append(s.progress).append(" · ")
        val restEnd = s.restEndsAt
        if (restEnd != null && restEnd > System.currentTimeMillis()) {
            val remaining = ((restEnd - System.currentTimeMillis()) / 1000).toInt()
            body.append(context.getString(R.string.rest_label)).append(" ").append(formatClock(remaining))
            s.upNext?.let { body.append(" · ").append(context.getString(R.string.up_next, it)) }
        } else {
            body.append(context.getString(R.string.tab_workouts))
        }
        builder.setContentText(body.toString())
        builder.setWhen(s.startDate)
        builder.setUsesChronometer(true)
        builder.setChronometerCountDown(false)
        return builder.build()
    }

    fun start(context: Context, s: NotificationState) {
        state = s
        ensureChannels(context)
        val intent = Intent(context, ActiveWorkoutService::class.java)
        try {
            ContextCompat.startForegroundService(context, intent)
        } catch (e: Exception) {
            // Notification permission / background start not allowed; ignore.
        }
    }

    fun update(context: Context, s: NotificationState) {
        state = s
        if (running) {
            try {
                NotificationManagerCompat.from(context).notify(ACTIVE_ID, buildActive(context))
            } catch (e: Exception) {
                // ignore
            }
        } else {
            start(context, s)
        }
    }

    fun stop(context: Context) {
        context.stopService(Intent(context, ActiveWorkoutService::class.java))
        state = NotificationState()
        try {
            NotificationManagerCompat.from(context).cancel(ACTIVE_ID)
        } catch (e: Exception) {
            // ignore
        }
    }

    fun formatClock(totalSeconds: Int): String {
        val m = totalSeconds / 60
        val s = totalSeconds % 60
        return "%d:%02d".format(m, s)
    }
}

class ActiveWorkoutService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            try {
                NotificationManagerCompat.from(this@ActiveWorkoutService)
                    .notify(WorkoutNotifications.ACTIVE_ID, WorkoutNotifications.buildActive(this@ActiveWorkoutService))
            } catch (e: Exception) {
                // ignore
            }
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate() {
        super.onCreate()
        WorkoutNotifications.ensureChannels(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            startForeground(WorkoutNotifications.ACTIVE_ID, WorkoutNotifications.buildActive(this))
        } catch (e: Exception) {
            // Some OEMs / permission states refuse the foreground service; fall
            // back to an ordinary ongoing notification rather than crashing.
            try {
                NotificationManagerCompat.from(this)
                    .notify(WorkoutNotifications.ACTIVE_ID, WorkoutNotifications.buildActive(this))
            } catch (_: Exception) {
                // ignore
            }
            stopSelf()
            return START_NOT_STICKY
        }
        WorkoutNotifications.running = true
        handler.removeCallbacks(tick)
        handler.postDelayed(tick, 1000)
        return START_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacks(tick)
        WorkoutNotifications.running = false
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

object RestAlarm {
    private const val REQUEST = 42

    private fun pendingIntent(context: Context, exercise: String?): PendingIntent {
        val intent = Intent(context, RestAlarmReceiver::class.java).putExtra("exercise", exercise)
        return PendingIntent.getBroadcast(
            context, REQUEST, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun schedule(context: Context, endAt: Long, exercise: String?) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = pendingIntent(context, exercise)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, endAt, pi)
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, endAt, pi)
            }
        } catch (e: SecurityException) {
            am.set(AlarmManager.RTC_WAKEUP, endAt, pi)
        }
    }

    fun cancel(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pendingIntent(context, null))
    }
}

class RestAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        WorkoutNotifications.ensureChannels(context)
        val exercise = intent.getStringExtra("exercise")
        val builder = NotificationCompat.Builder(context, WorkoutNotifications.REST_CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Rest is up")
            .setContentText(if (exercise != null) "Next set: $exercise" else "Back to it.")
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(
                PendingIntent.getActivity(
                    context, 0,
                    Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            .setDefaults(NotificationCompat.DEFAULT_ALL)
        try {
            NotificationManagerCompat.from(context).notify(WorkoutNotifications.REST_ID, builder.build())
        } catch (e: SecurityException) {
            // permission missing
        }
    }
}
