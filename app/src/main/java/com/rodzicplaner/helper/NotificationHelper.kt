package com.rodzicplaner.helper

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.rodzicplaner.MainActivity
import com.rodzicplaner.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Task alarms channel
            val taskAlarmsChannel = NotificationChannel(
                "task_alarms",
                "Alarmy zadań",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Powiadomienia o zadaniach do wykonania"
                enableVibration(true)
                enableLights(true)
                setShowBadge(true)
            }

            // General notifications channel
            val generalChannel = NotificationChannel(
                "general_notifications",
                "Ogólne powiadomienia",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Ogólne powiadomienia aplikacji"
                enableVibration(false)
                enableLights(false)
            }

            // Sync notifications channel
            val syncChannel = NotificationChannel(
                "sync_notifications",
                "Synchronizacja",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Powiadomienia o synchronizacji danych"
                enableVibration(false)
                enableLights(false)
            }

            notificationManager.createNotificationChannels(
                listOf(taskAlarmsChannel, generalChannel, syncChannel)
            )
        }
    }

    fun showTaskAlarmNotification(
        taskId: String,
        title: String,
        message: String,
        alarmId: String
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("task_id", taskId)
            putExtra("alarm_id", alarmId)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            alarmId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, "task_alarms")
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .build()

        notificationManager.notify(alarmId.hashCode(), notification)
    }

    fun showSyncNotification(
        title: String,
        message: String,
        isSuccess: Boolean
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("open_sync", true)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            "sync".hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, "sync_notifications")
            .setSmallIcon(if (isSuccess) R.drawable.ic_sync_success else R.drawable.ic_sync_error)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify("sync".hashCode(), notification)
    }

    fun showGeneralNotification(
        title: String,
        message: String,
        notificationId: String = "general"
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, "general_notifications")
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(notificationId.hashCode(), notification)
    }

    fun cancelNotification(notificationId: Int) {
        notificationManager.cancel(notificationId)
    }

    fun cancelAllNotifications() {
        notificationManager.cancelAll()
    }
}
