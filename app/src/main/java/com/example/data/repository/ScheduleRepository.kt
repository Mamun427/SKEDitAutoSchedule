package com.example.data.repository

import com.example.data.dao.ScheduleDao
import com.example.data.model.ChannelType
import com.example.data.model.ScheduleEntity
import com.example.data.model.ScheduleStatus
import kotlinx.coroutines.flow.Flow

class ScheduleRepository(private val scheduleDao: ScheduleDao) {

    val allSchedules: Flow<List<ScheduleEntity>> = scheduleDao.getAllSchedules()

    fun getSchedulesByStatus(status: ScheduleStatus): Flow<List<ScheduleEntity>> =
        scheduleDao.getSchedulesByStatus(status)

    fun getSchedulesByChannel(channel: ChannelType): Flow<List<ScheduleEntity>> =
        scheduleDao.getSchedulesByChannel(channel)

    fun getScheduleFlowById(id: Long): Flow<ScheduleEntity?> =
        scheduleDao.getScheduleFlowById(id)

    suspend fun getScheduleById(id: Long): ScheduleEntity? =
        scheduleDao.getScheduleById(id)

    fun getSchedulesBetween(start: Long, end: Long): Flow<List<ScheduleEntity>> =
        scheduleDao.getSchedulesBetween(start, end)

    suspend fun insertSchedule(schedule: ScheduleEntity): Long =
        scheduleDao.insertSchedule(schedule)

    suspend fun updateSchedule(schedule: ScheduleEntity) =
        scheduleDao.updateSchedule(schedule)

    suspend fun deleteSchedule(schedule: ScheduleEntity) =
        scheduleDao.deleteSchedule(schedule)

    suspend fun deleteScheduleById(id: Long) =
        scheduleDao.deleteScheduleById(id)

    suspend fun updateStatus(id: Long, status: ScheduleStatus, reason: String? = null) =
        scheduleDao.updateStatus(id, status, reason)

    suspend fun updateNextTrigger(id: Long, nextTime: Long, status: ScheduleStatus) =
        scheduleDao.updateNextTrigger(id, nextTime, status)

    val totalCount: Flow<Int> = scheduleDao.getTotalCount()
    fun getCountByStatus(status: ScheduleStatus): Flow<Int> = scheduleDao.getCountByStatus(status)
}
