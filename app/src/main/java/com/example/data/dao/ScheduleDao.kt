package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ChannelType
import com.example.data.model.ScheduleEntity
import com.example.data.model.ScheduleStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM schedules ORDER BY triggerTimeMillis ASC")
    fun getAllSchedules(): Flow<List<ScheduleEntity>>

    @Query("SELECT * FROM schedules WHERE status = :status ORDER BY triggerTimeMillis ASC")
    fun getSchedulesByStatus(status: ScheduleStatus): Flow<List<ScheduleEntity>>

    @Query("SELECT * FROM schedules WHERE channel = :channel ORDER BY triggerTimeMillis ASC")
    fun getSchedulesByChannel(channel: ChannelType): Flow<List<ScheduleEntity>>

    @Query("SELECT * FROM schedules WHERE id = :id")
    suspend fun getScheduleById(id: Long): ScheduleEntity?

    @Query("SELECT * FROM schedules WHERE id = :id")
    fun getScheduleFlowById(id: Long): Flow<ScheduleEntity?>

    @Query("SELECT * FROM schedules WHERE status = 'SCHEDULED' AND triggerTimeMillis > :now ORDER BY triggerTimeMillis ASC")
    suspend fun getPendingActiveSchedules(now: Long): List<ScheduleEntity>

    @Query("SELECT * FROM schedules WHERE triggerTimeMillis BETWEEN :startMillis AND :endMillis ORDER BY triggerTimeMillis ASC")
    fun getSchedulesBetween(startMillis: Long, endMillis: Long): Flow<List<ScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: ScheduleEntity): Long

    @Update
    suspend fun updateSchedule(schedule: ScheduleEntity)

    @Delete
    suspend fun deleteSchedule(schedule: ScheduleEntity)

    @Query("DELETE FROM schedules WHERE id = :id")
    suspend fun deleteScheduleById(id: Long)

    @Query("UPDATE schedules SET status = :status, failureReason = :reason, updatedAtMillis = :now WHERE id = :id")
    suspend fun updateStatus(id: Long, status: ScheduleStatus, reason: String? = null, now: Long = System.currentTimeMillis())

    @Query("UPDATE schedules SET triggerTimeMillis = :nextTime, repetitionExecutedCount = repetitionExecutedCount + 1, status = :status, updatedAtMillis = :now WHERE id = :id")
    suspend fun updateNextTrigger(id: Long, nextTime: Long, status: ScheduleStatus, now: Long = System.currentTimeMillis())

    @Query("SELECT COUNT(*) FROM schedules")
    fun getTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM schedules WHERE status = :status")
    fun getCountByStatus(status: ScheduleStatus): Flow<Int>
}
