package com.rudra.noorpath.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra(PrayerNotificationManager.EXTRA_PRAYER_NAME) ?: return
        val prayerTime = intent.getLongExtra(PrayerNotificationManager.EXTRA_PRAYER_TIME, 0)
        val isReminder = intent.getBooleanExtra(PrayerNotificationManager.EXTRA_IS_REMINDER, false)

        val notificationManager = PrayerNotificationManager(context)
        
        val timeString = formatTime(prayerTime)
        
        if (isReminder) {
            notificationManager.showReminderNotification(prayerName, 10)
        } else {
            notificationManager.showPrayerNotification(prayerName, timeString)
        }
    }

    private fun formatTime(timeInMillis: Long): String {
        val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
        return sdf.format(Date(timeInMillis))
    }
}
