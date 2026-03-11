package com.rudra.noorpath.notification

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.rudra.noorpath.MainActivity
import com.rudra.noorpath.R

class PrayerNotificationManager(private val context: Context) {

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    companion object {
        const val CHANNEL_PRAYER = "prayer_channel"
        const val CHANNEL_REMINDER = "reminder_channel"
        const val PRAYER_NOTIFICATION_ID = 1001
        const val REMINDER_NOTIFICATION_ID = 1002
        
        const val EXTRA_PRAYER_NAME = "prayer_name"
        const val EXTRA_PRAYER_TIME = "prayer_time"
        const val EXTRA_IS_REMINDER = "is_reminder"
        
        const val REQUEST_CODE_BASE = 1000
        
        val prayerNames = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val prayerChannel = NotificationChannel(
            CHANNEL_PRAYER,
            "Prayer Times",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifications for prayer times"
            enableVibration(true)
            enableLights(true)
        }

        val reminderChannel = NotificationChannel(
            CHANNEL_REMINDER,
            "Prayer Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Reminders before prayer times"
        }

        notificationManager.createNotificationChannel(prayerChannel)
        notificationManager.createNotificationChannel(reminderChannel)
    }

    fun showPrayerNotification(prayerName: String, time: String) {
        if (!hasNotificationPermission()) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_PRAYER)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Time for $prayerName")
            .setContentText("The prayer time for $prayerName has arrived: $time")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setVibrate(longArrayOf(0, 500, 250, 500))
            .build()

        notificationManager.notify(getNotificationId(prayerName), notification)
    }

    fun showReminderNotification(prayerName: String, minutesBefore: Int) {
        if (!hasNotificationPermission()) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDER)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("$prayerName in $minutesBefore minutes")
            .setContentText("Prepare for $prayerName prayer")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(getReminderId(prayerName), notification)
    }

    fun schedulePrayerAlarm(prayerName: String, timeInMillis: Long, isReminder: Boolean = false) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_NAME, prayerName)
            putExtra(EXTRA_PRAYER_TIME, timeInMillis)
            putExtra(EXTRA_IS_REMINDER, isReminder)
        }
        
        val requestCode = getRequestCode(prayerName, isReminder)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (isReminder) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    timeInMillis,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                timeInMillis,
                pendingIntent
            )
        }
    }

    fun cancelPrayerAlarm(prayerName: String, isReminder: Boolean = false) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        
        val intent = Intent(context, PrayerAlarmReceiver::class.java)
        val requestCode = getRequestCode(prayerName, isReminder)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        alarmManager.cancel(pendingIntent)
    }

    fun cancelAllAlarms() {
        val prayerNames = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")
        prayerNames.forEach { name ->
            cancelPrayerAlarm(name, false)
            cancelPrayerAlarm(name, true)
        }
    }

    private fun getNotificationId(prayerName: String): Int {
        return PRAYER_NOTIFICATION_ID + prayerNames.indexOf(prayerName)
    }

    private fun getReminderId(prayerName: String): Int {
        return REMINDER_NOTIFICATION_ID + prayerNames.indexOf(prayerName)
    }

    private fun getRequestCode(prayerName: String, isReminder: Boolean): Int {
        val base = prayerNames.indexOf(prayerName) * 2
        return REQUEST_CODE_BASE + if (isReminder) base + 1 else base
    }

    private fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
}
