package com.rodzicplaner.manager

import android.content.Context
import com.rodzicplaner.data.database.entities.Alarm
import com.rodzicplaner.data.database.entities.Task
import com.rodzicplaner.service.AlarmService
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlarmManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    fun scheduleAlarm(alarm: Alarm, task: Task) {
        AlarmService.scheduleAlarm(context, alarm, task)
    }

    fun cancelAlarm(alarmId: String) {
        AlarmService.cancelAlarm(context, alarmId)
    }

    fun rescheduleAlarm(alarm: Alarm, task: Task) {
        cancelAlarm(alarm.id)
        scheduleAlarm(alarm, task)
    }

    fun cancelAllAlarmsForTask(taskId: String) {
        // This would need to be implemented based on how alarms are stored
        // For now, we'll implement a simple approach
        // In a real implementation, you'd query the database for all alarms for this task
    }

    fun cancelAllAlarms() {
        // This would cancel all scheduled alarms
        // Implementation depends on how alarms are tracked
    }
}
