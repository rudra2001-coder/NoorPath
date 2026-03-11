package com.rudra.noorpath.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                PrayerScheduleWorker.schedulePeriodicWork(context)
            }
            Intent.ACTION_TIMEZONE_CHANGED -> {
                PrayerScheduleWorker.cancelWork(context)
                PrayerScheduleWorker.schedulePeriodicWork(context)
            }
            Intent.ACTION_TIME_CHANGED -> {
                PrayerScheduleWorker.cancelWork(context)
                PrayerScheduleWorker.schedulePeriodicWork(context)
            }
        }
    }
}
