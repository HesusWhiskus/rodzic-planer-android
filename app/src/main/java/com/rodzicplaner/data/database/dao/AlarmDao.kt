package com.rodzicplaner.data.database.dao

import androidx.room.*
import com.rodzicplaner.data.database.entities.Alarm
import kotlinx.coroutines.flow.Flow

@Dao
interface AlarmDao {
    @Query("SELECT * FROM alarms WHERE taskId = :taskId")
    suspend fun getAlarmByTaskId(taskId: String): Alarm?

    @Query("SELECT * FROM alarms WHERE taskId = :taskId")
    fun getAlarmByTaskIdFlow(taskId: String): Flow<Alarm?>

    @Query("SELECT * FROM alarms WHERE childId = :childId AND isEnabled = 1")
    fun getEnabledAlarmsForChild(childId: String): Flow<List<Alarm>>

    @Query("SELECT * FROM alarms WHERE isEnabled = 1")
    fun getAllEnabledAlarms(): Flow<List<Alarm>>

    @Query("SELECT * FROM alarms WHERE alarmType = :alarmType AND isEnabled = 1")
    fun getAlarmsByType(alarmType: String): Flow<List<Alarm>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlarm(alarm: Alarm)

    @Update
    suspend fun updateAlarm(alarm: Alarm)

    @Query("UPDATE alarms SET isEnabled = :isEnabled, updatedAt = :updatedAt WHERE id = :alarmId")
    suspend fun updateAlarmStatus(alarmId: String, isEnabled: Boolean, updatedAt: java.util.Date)

    @Query("DELETE FROM alarms WHERE id = :alarmId")
    suspend fun deleteAlarm(alarmId: String)

    @Query("DELETE FROM alarms WHERE taskId = :taskId")
    suspend fun deleteAlarmsForTask(taskId: String)

    @Query("SELECT COUNT(*) FROM alarms WHERE childId = :childId AND isEnabled = 1")
    suspend fun getEnabledAlarmsCountForChild(childId: String): Int

    @Query("SELECT * FROM alarms ORDER BY createdAt DESC")
    fun getAllAlarms(): Flow<List<Alarm>>
}
