package com.sarotech.studyorganiser.reminders

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.sarotech.studyorganiser.MainActivity
import com.sarotech.studyorganiser.R

class ChimeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "daily_chime"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Daily Chime", NotificationManager.IMPORTANCE_DEFAULT)
            channel.description = "Your scheduled study reminder"
            channel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), null)
            manager.createNotificationChannel(channel)
        }
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Study Organiser")
            .setContentText("Your scheduled study reminder is here. Start your planned task.")
            .setAutoCancel(true)
            .setContentIntent(android.app.PendingIntent.getActivity(
                context, 0, Intent(context, MainActivity::class.java),
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            ))
            .build()
        if (androidx.core.app.NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            manager.notify(8401, notification)
        }
        // Exact alarms are one-shot; schedule the next local-day occurrence.
        val prefs = context.getSharedPreferences("study_prefs", Context.MODE_PRIVATE)
        if (prefs.getBoolean("chime_enabled", false)) {
            ChimeScheduler.scheduleDaily(context, prefs.getInt("chime_hour", 8), prefs.getInt("chime_minute", 0))
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefs = context.getSharedPreferences("study_prefs", Context.MODE_PRIVATE)
            if (prefs.getBoolean("chime_enabled", false)) {
                ChimeScheduler.scheduleDaily(
                    context, prefs.getInt("chime_hour", 8), prefs.getInt("chime_minute", 0)
                )
            }
        }
    }
}
