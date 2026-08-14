package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AutoReplyRuleEntity
import com.example.data.model.CampaignEntity
import com.example.data.model.CampaignStepEntity
import com.example.data.model.ExecutionLogEntity
import com.example.data.model.LabelEntity
import com.example.data.model.MessageTemplateEntity
import com.example.data.model.RecipientEntity
import com.example.data.model.RecipientListEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipientDao {
    @Query("SELECT * FROM recipients ORDER BY name ASC")
    fun getAllRecipients(): Flow<List<RecipientEntity>>

    @Query("SELECT * FROM recipients WHERE listCategory = :category ORDER BY name ASC")
    fun getRecipientsByCategory(category: String): Flow<List<RecipientEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipient(recipient: RecipientEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipients(recipients: List<RecipientEntity>)

    @Update
    suspend fun updateRecipient(recipient: RecipientEntity)

    @Delete
    suspend fun deleteRecipient(recipient: RecipientEntity)

    @Query("DELETE FROM recipients WHERE id = :id")
    suspend fun deleteRecipientById(id: Long)

    @Query("SELECT * FROM recipient_lists ORDER BY listName ASC")
    fun getAllRecipientLists(): Flow<List<RecipientListEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipientList(list: RecipientListEntity): Long

    @Delete
    suspend fun deleteRecipientList(list: RecipientListEntity)
}

@Dao
interface TemplateDao {
    @Query("SELECT * FROM message_templates ORDER BY usageCount DESC, name ASC")
    fun getAllTemplates(): Flow<List<MessageTemplateEntity>>

    @Query("SELECT * FROM message_templates WHERE category = :category ORDER BY name ASC")
    fun getTemplatesByCategory(category: String): Flow<List<MessageTemplateEntity>>

    @Query("SELECT * FROM message_templates WHERE id = :id")
    suspend fun getTemplateById(id: Long): MessageTemplateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplate(template: MessageTemplateEntity): Long

    @Update
    suspend fun updateTemplate(template: MessageTemplateEntity)

    @Delete
    suspend fun deleteTemplate(template: MessageTemplateEntity)

    @Query("UPDATE message_templates SET usageCount = usageCount + 1 WHERE id = :id")
    suspend fun incrementUsage(id: Long)
}

@Dao
interface CampaignDao {
    @Query("SELECT * FROM campaigns ORDER BY createdAtMillis DESC")
    fun getAllCampaigns(): Flow<List<CampaignEntity>>

    @Query("SELECT * FROM campaign_steps WHERE campaignId = :campaignId ORDER BY stepOrder ASC")
    fun getStepsForCampaign(campaignId: Long): Flow<List<CampaignStepEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaign(campaign: CampaignEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaignSteps(steps: List<CampaignStepEntity>)

    @Update
    suspend fun updateCampaign(campaign: CampaignEntity)

    @Delete
    suspend fun deleteCampaign(campaign: CampaignEntity)
}

@Dao
interface ExecutionLogDao {
    @Query("SELECT * FROM execution_logs ORDER BY executionTimeMillis DESC LIMIT 100")
    fun getRecentLogs(): Flow<List<ExecutionLogEntity>>

    @Query("SELECT * FROM execution_logs WHERE scheduleId = :scheduleId ORDER BY executionTimeMillis DESC")
    fun getLogsForSchedule(scheduleId: Long): Flow<List<ExecutionLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ExecutionLogEntity): Long

    @Query("DELETE FROM execution_logs")
    suspend fun clearAllLogs()

    @Query("SELECT COUNT(*) FROM execution_logs WHERE status = 'SUCCESS'")
    fun getSuccessCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM execution_logs WHERE status = 'FAILED'")
    fun getFailedCount(): Flow<Int>
}

@Dao
interface AutoReplyDao {
    @Query("SELECT * FROM auto_reply_rules ORDER BY priority ASC")
    fun getAllRules(): Flow<List<AutoReplyRuleEntity>>

    @Query("SELECT * FROM auto_reply_rules WHERE isEnabled = 1 ORDER BY priority ASC")
    fun getActiveRules(): Flow<List<AutoReplyRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: AutoReplyRuleEntity): Long

    @Update
    suspend fun updateRule(rule: AutoReplyRuleEntity)

    @Delete
    suspend fun deleteRule(rule: AutoReplyRuleEntity)
}

@Dao
interface LabelDao {
    @Query("SELECT * FROM labels ORDER BY name ASC")
    fun getAllLabels(): Flow<List<LabelEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLabel(label: LabelEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLabels(labels: List<LabelEntity>)
}
