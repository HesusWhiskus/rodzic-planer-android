package com.rodzicplaner.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.*
import com.rodzicplaner.MainActivity
import com.rodzicplaner.R
import com.rodzicplaner.data.database.entities.Alarm
import com.rodzicplaner.data.database.entities.Task
import com.rodzicplaner.domain.usecase.TaskUseCase
import kotlinx.coroutines.flow.first
import java.util.*
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class AlarmService : Worker {
    constructor(context: Context, workerParams: WorkerParameters) : super(context, workerParams)

    override fun doWork(): Result {
        return try {
            val alarmId = inputData.getString("alarm_id")
            val taskId = inputData.getString("task_id")
            val title = inputData.getString("title")
            val message = inputData.getString("message")

            if (alarmId != null && taskId != null && title != null && message != null) {
                showNotification(title, message, alarmId, taskId)
                Result.success()
            } else {
                Result.failure()
            }
        } catch (e: Exception) {
            Result.failure()
        }
    }

    private fun showNotification(title: String, message: String, alarmId: String, taskId: String) {
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create notification channel for Android 8.0+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "task_alarms",
                "Alarmy zadań",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Powiadomienia o zadaniach do wykonania"
                enableVibration(true)
                enableLights(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Create intent for when notification is tapped
        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("task_id", taskId)
        }

        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            alarmId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Build notification
        val notification = NotificationCompat.Builder(applicationContext, "task_alarms")
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        // Show notification
        notificationManager.notify(alarmId.hashCode(), notification)
    }

    companion object {
        fun scheduleAlarm(
            context: Context,
            alarm: Alarm,
            task: Task
        ) {
            val workManager = WorkManager.getInstance(context)
            
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .build()

            val alarmWork = OneTimeWorkRequestBuilder<AlarmService>()
                .setInputData(
                    Data.Builder()
                        .putString("alarm_id", alarm.id)
                        .putString("task_id", task.id)
                        .putString("title", "Zadanie do wykonania: ${task.title}")
                        .putString("message", task.description ?: "Czas na wykonanie zadania!")
                        .build()
                )
                .setConstraints(constraints)
                .setInitialDelay(
                    alarm.alarmTime.time - System.currentTimeMillis(),
                    TimeUnit.MILLISECONDS
                )
                .build()

            workManager.enqueueUniqueWork(
                "alarm_${alarm.id}",
                ExistingWorkPolicy.REPLACE,
                alarmWork
            )
        }

        fun cancelAlarm(context: Context, alarmId: String) {
            val workManager = WorkManager.getInstance(context)
            workManager.cancelUniqueWork("alarm_$alarmId")
        }
    }
}
