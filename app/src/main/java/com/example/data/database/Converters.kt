package com.example.data.database

import androidx.room.TypeConverter
import com.example.data.model.AttachmentType
import com.example.data.model.ChannelType
import com.example.data.model.ScheduleStatus
import com.example.data.model.ScheduleType
import com.example.data.model.TargetMode

class Converters {
    @TypeConverter
    fun fromChannelType(value: ChannelType): String = value.name

    @TypeConverter
    fun toChannelType(value: String): ChannelType = try {
        ChannelType.valueOf(value)
    } catch (e: Exception) {
        ChannelType.WHATSAPP
    }

    @TypeConverter
    fun fromScheduleType(value: ScheduleType): String = value.name

    @TypeConverter
    fun toScheduleType(value: String): ScheduleType = try {
        ScheduleType.valueOf(value)
    } catch (e: Exception) {
        ScheduleType.ONE_TIME
    }

    @TypeConverter
    fun fromScheduleStatus(value: ScheduleStatus): String = value.name

    @TypeConverter
    fun toScheduleStatus(value: String): ScheduleStatus = try {
        ScheduleStatus.valueOf(value)
    } catch (e: Exception) {
        ScheduleStatus.SCHEDULED
    }

    @TypeConverter
    fun fromAttachmentType(value: AttachmentType): String = value.name

    @TypeConverter
    fun toAttachmentType(value: String): AttachmentType = try {
        AttachmentType.valueOf(value)
    } catch (e: Exception) {
        AttachmentType.NONE
    }

    @TypeConverter
    fun fromTargetMode(value: TargetMode): String = value.name

    @TypeConverter
    fun toTargetMode(value: String): TargetMode = try {
        TargetMode.valueOf(value)
    } catch (e: Exception) {
        TargetMode.DIRECT_CONTACT
    }
}
