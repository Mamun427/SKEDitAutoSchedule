package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.AutoReplyDao
import com.example.data.dao.CampaignDao
import com.example.data.dao.ExecutionLogDao
import com.example.data.dao.LabelDao
import com.example.data.dao.RecipientDao
import com.example.data.dao.ScheduleDao
import com.example.data.dao.TemplateDao
import com.example.data.model.AttachmentType
import com.example.data.model.AutoReplyRuleEntity
import com.example.data.model.CampaignEntity
import com.example.data.model.CampaignStepEntity
import com.example.data.model.ChannelType
import com.example.data.model.ExecutionLogEntity
import com.example.data.model.LabelEntity
import com.example.data.model.MessageTemplateEntity
import com.example.data.model.RecipientEntity
import com.example.data.model.RecipientListEntity
import com.example.data.model.ScheduleEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ScheduleEntity::class,
        RecipientEntity::class,
        RecipientListEntity::class,
        MessageTemplateEntity::class,
        CampaignEntity::class,
        CampaignStepEntity::class,
        ExecutionLogEntity::class,
        AutoReplyRuleEntity::class,
        LabelEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun scheduleDao(): ScheduleDao
    abstract fun recipientDao(): RecipientDao
    abstract fun templateDao(): TemplateDao
    abstract fun campaignDao(): CampaignDao
    abstract fun executionLogDao(): ExecutionLogDao
    abstract fun autoReplyDao(): AutoReplyDao
    abstract fun labelDao(): LabelDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "autoschedule_database.db"
                )
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun populateInitialData(db: AppDatabase) {
            // Pre-populate labels
            val labels = listOf(
                LabelEntity(name = "Personal", colorHex = "#4CAF50", isDefault = true),
                LabelEntity(name = "Work", colorHex = "#2196F3", isDefault = true),
                LabelEntity(name = "Customer", colorHex = "#FF9800", isDefault = true),
                LabelEntity(name = "VIP", colorHex = "#9C27B0", isDefault = true),
                LabelEntity(name = "Important", colorHex = "#E91E63", isDefault = true)
            )
            db.labelDao().insertLabels(labels)

            // Pre-populate starter templates
            val templates = listOf(
                MessageTemplateEntity(
                    name = "Appointment Reminder",
                    channel = ChannelType.WHATSAPP,
                    category = "Meeting",
                    messageContent = "Hi @recipient_firstname, this is a friendly reminder of your appointment on @current_date at @current_time. Please let us know if you need to reschedule!"
                ),
                MessageTemplateEntity(
                    name = "Birthday Greeting",
                    channel = ChannelType.WHATSAPP,
                    category = "Greeting",
                    messageContent = "Happy Birthday @recipient_firstname! 🎉 Wishing you a fantastic year filled with joy and success!"
                ),
                MessageTemplateEntity(
                    name = "Weekly Status Follow-up",
                    channel = ChannelType.EMAIL,
                    category = "Follow-up",
                    emailSubject = "Weekly Project Check-in - @current_date",
                    messageContent = "Hi @recipient_name,\n\nFollowing up on our weekly goals for @current_dayofweek. Please let me know your latest status updates.\n\nBest regards,"
                ),
                MessageTemplateEntity(
                    name = "Payment Reminder",
                    channel = ChannelType.WHATSAPP,
                    category = "Billing",
                    messageContent = "Dear @recipient_name, friendly reminder that invoice payment is due by @tomorrow_date. Thank you for your business!"
                )
            )
            templates.forEach { db.templateDao().insertTemplate(it) }

            // Pre-populate starter recipient lists
            val sampleLists = listOf(
                RecipientListEntity(listName = "VIP Clients", description = "High-priority business accounts", colorHex = "#9C27B0", memberCount = 2),
                RecipientListEntity(listName = "Team Members", description = "Internal core development team", colorHex = "#2196F3", memberCount = 3),
                RecipientListEntity(listName = "Family & Friends", description = "Personal group", colorHex = "#4CAF50", memberCount = 1)
            )
            sampleLists.forEach { db.recipientDao().insertRecipientList(it) }

            // Pre-populate sample recipients
            val sampleRecipients = listOf(
                RecipientEntity(name = "Alice Johnson", phoneNumber = "+1 (555) 234-5678", email = "alice@example.com", listCategory = "VIP Clients"),
                RecipientEntity(name = "Bob Smith", phoneNumber = "+1 (555) 345-6789", email = "bob@example.com", listCategory = "Team Members"),
                RecipientEntity(name = "Charlie Davis", phoneNumber = "+1 (555) 456-7890", email = "charlie@example.com", listCategory = "Team Members"),
                RecipientEntity(name = "Diana Prince", phoneNumber = "+1 (555) 567-8901", email = "diana@example.com", listCategory = "Family & Friends")
            )
            db.recipientDao().insertRecipients(sampleRecipients)

            // Pre-populate starter Auto Reply rule
            val sampleAutoReply = AutoReplyRuleEntity(
                ruleName = "Price & Quote Inquiry",
                isEnabled = true,
                channel = ChannelType.WHATSAPP,
                matchKeywords = "price,pricing,cost,quote,catalog",
                replyMessage = "Hello @recipient_firstname! Thank you for inquiring about pricing. I will share our full catalog and price breakdown shortly."
            )
            db.autoReplyDao().insertRule(sampleAutoReply)
        }

        private class DatabaseCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database)
                    }
                }
            }
        }
    }
}
