package com.rodzicplaner.worker

import android.content.Context
import androidx.work.*
import com.rodzicplaner.helper.NotificationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import javax.inject.Inject

class AlarmWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val notificationHelper: NotificationHelper
) : Worker(context, workerParams) {

    @AssistedFactory
    interface Factory {
        fun create(context: Context, workerParams: WorkerParameters): AlarmWorker
    }

    override fun doWork(): Result {
        return try {
            val alarmId = inputData.getString("alarm_id")
            val taskId = inputData.getString("task_id")
            val title = inputData.getString("title")
            val message = inputData.getString("message")

            if (alarmId != null && taskId != null && title != null && message != null) {
                notificationHelper.showTaskAlarmNotification(
                    taskId = taskId,
                    title = title,
                    message = message,
                    alarmId = alarmId
                )
                Result.success()
            } else {
                Result.failure()
            }
        } catch (e: Exception) {
            Result.failure()
        }
    }

    companion object {
        fun scheduleAlarm(
            context: Context,
            alarmId: String,
            taskId: String,
            title: String,
            message: String,
            delayMillis: Long
        ) {
            val workManager = WorkManager.getInstance(context)
            
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .build()

            val alarmWork = OneTimeWorkRequestBuilder<AlarmWorker>()
                .setInputData(
                    Data.Builder()
                        .putString("alarm_id", alarmId)
                        .putString("task_id", taskId)
                        .putString("title", title)
                        .putString("message", message)
                        .build()
                )
                .setConstraints(constraints)
                .setInitialDelay(delayMillis, java.util.concurrent.TimeUnit.MILLISECONDS)
                .build()

            workManager.enqueueUniqueWork(
                "alarm_$alarmId",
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
