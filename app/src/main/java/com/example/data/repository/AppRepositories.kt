package com.example.data.repository

import com.example.data.dao.AutoReplyDao
import com.example.data.dao.CampaignDao
import com.example.data.dao.ExecutionLogDao
import com.example.data.dao.LabelDao
import com.example.data.dao.RecipientDao
import com.example.data.dao.TemplateDao
import com.example.data.model.AutoReplyRuleEntity
import com.example.data.model.CampaignEntity
import com.example.data.model.CampaignStepEntity
import com.example.data.model.ExecutionLogEntity
import com.example.data.model.LabelEntity
import com.example.data.model.MessageTemplateEntity
import com.example.data.model.RecipientEntity
import com.example.data.model.RecipientListEntity
import kotlinx.coroutines.flow.Flow

class RecipientRepository(private val recipientDao: RecipientDao) {
    val allRecipients: Flow<List<RecipientEntity>> = recipientDao.getAllRecipients()
    val allRecipientLists: Flow<List<RecipientListEntity>> = recipientDao.getAllRecipientLists()

    fun getRecipientsByCategory(category: String): Flow<List<RecipientEntity>> =
        recipientDao.getRecipientsByCategory(category)

    suspend fun insertRecipient(recipient: RecipientEntity): Long =
        recipientDao.insertRecipient(recipient)

    suspend fun insertRecipients(recipients: List<RecipientEntity>) =
        recipientDao.insertRecipients(recipients)

    suspend fun updateRecipient(recipient: RecipientEntity) =
        recipientDao.updateRecipient(recipient)

    suspend fun deleteRecipient(recipient: RecipientEntity) =
        recipientDao.deleteRecipient(recipient)

    suspend fun deleteRecipientById(id: Long) =
        recipientDao.deleteRecipientById(id)

    suspend fun insertRecipientList(list: RecipientListEntity): Long =
        recipientDao.insertRecipientList(list)

    suspend fun deleteRecipientList(list: RecipientListEntity) =
        recipientDao.deleteRecipientList(list)
}

class TemplateRepository(private val templateDao: TemplateDao) {
    val allTemplates: Flow<List<MessageTemplateEntity>> = templateDao.getAllTemplates()

    fun getTemplatesByCategory(category: String): Flow<List<MessageTemplateEntity>> =
        templateDao.getTemplatesByCategory(category)

    suspend fun getTemplateById(id: Long): MessageTemplateEntity? =
        templateDao.getTemplateById(id)

    suspend fun insertTemplate(template: MessageTemplateEntity): Long =
        templateDao.insertTemplate(template)

    suspend fun updateTemplate(template: MessageTemplateEntity) =
        templateDao.updateTemplate(template)

    suspend fun deleteTemplate(template: MessageTemplateEntity) =
        templateDao.deleteTemplate(template)

    suspend fun incrementUsage(id: Long) =
        templateDao.incrementUsage(id)
}

class CampaignRepository(private val campaignDao: CampaignDao) {
    val allCampaigns: Flow<List<CampaignEntity>> = campaignDao.getAllCampaigns()

    fun getStepsForCampaign(campaignId: Long): Flow<List<CampaignStepEntity>> =
        campaignDao.getStepsForCampaign(campaignId)

    suspend fun insertCampaignWithSteps(campaign: CampaignEntity, steps: List<CampaignStepEntity>): Long {
        val id = campaignDao.insertCampaign(campaign)
        val stepsWithId = steps.map { it.copy(campaignId = id) }
        campaignDao.insertCampaignSteps(stepsWithId)
        return id
    }

    suspend fun updateCampaign(campaign: CampaignEntity) =
        campaignDao.updateCampaign(campaign)

    suspend fun deleteCampaign(campaign: CampaignEntity) =
        campaignDao.deleteCampaign(campaign)
}

class ExecutionLogRepository(private val logDao: ExecutionLogDao) {
    val recentLogs: Flow<List<ExecutionLogEntity>> = logDao.getRecentLogs()
    val successCount: Flow<Int> = logDao.getSuccessCount()
    val failedCount: Flow<Int> = logDao.getFailedCount()

    fun getLogsForSchedule(scheduleId: Long): Flow<List<ExecutionLogEntity>> =
        logDao.getLogsForSchedule(scheduleId)

    suspend fun insertLog(log: ExecutionLogEntity): Long =
        logDao.insertLog(log)

    suspend fun clearAllLogs() =
        logDao.clearAllLogs()
}

class AutoReplyRepository(private val autoReplyDao: AutoReplyDao) {
    val allRules: Flow<List<AutoReplyRuleEntity>> = autoReplyDao.getAllRules()
    val activeRules: Flow<List<AutoReplyRuleEntity>> = autoReplyDao.getActiveRules()

    suspend fun insertRule(rule: AutoReplyRuleEntity): Long =
        autoReplyDao.insertRule(rule)

    suspend fun updateRule(rule: AutoReplyRuleEntity) =
        autoReplyDao.updateRule(rule)

    suspend fun deleteRule(rule: AutoReplyRuleEntity) =
        autoReplyDao.deleteRule(rule)
}

class LabelRepository(private val labelDao: LabelDao) {
    val allLabels: Flow<List<LabelEntity>> = labelDao.getAllLabels()

    suspend fun insertLabel(label: LabelEntity): Long =
        labelDao.insertLabel(label)
}
