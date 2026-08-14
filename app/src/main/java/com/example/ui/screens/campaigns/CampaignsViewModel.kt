package com.example.ui.screens.campaigns

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AutoScheduleApp
import com.example.data.model.CampaignEntity
import com.example.data.model.CampaignStepEntity
import com.example.data.model.ChannelType
import com.example.data.repository.CampaignRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CampaignsUiState(
    val campaigns: List<CampaignEntity> = emptyList(),
    val isCreatingCampaign: Boolean = false,
    val selectedCampaign: CampaignEntity? = null
)

class CampaignsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = (application as AutoScheduleApp).database
    private val campaignRepo = CampaignRepository(db.campaignDao())

    private val _isCreatingCampaign = MutableStateFlow(false)
    private val _selectedCampaign = MutableStateFlow<CampaignEntity?>(null)

    val uiState: StateFlow<CampaignsUiState> = combine(
        campaignRepo.allCampaigns,
        _isCreatingCampaign,
        _selectedCampaign
    ) { campaigns, isCreating, selected ->
        CampaignsUiState(
            campaigns = campaigns,
            isCreatingCampaign = isCreating,
            selectedCampaign = selected
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CampaignsUiState()
    )

    fun startCreate() {
        _isCreatingCampaign.value = true
    }

    fun dismissCreate() {
        _isCreatingCampaign.value = false
    }

    fun createCampaign(
        title: String,
        description: String,
        channel: ChannelType,
        targetGroup: String,
        steps: List<CampaignStepEntity>
    ) {
        viewModelScope.launch {
            val campaign = CampaignEntity(
                title = title,
                description = description,
                channel = channel,
                targetRecipientGroup = targetGroup,
                isActive = true,
                totalSteps = steps.size,
                currentStepIndex = 0,
                createdAtMillis = System.currentTimeMillis()
            )
            campaignRepo.insertCampaignWithSteps(campaign, steps)
            _isCreatingCampaign.value = false
        }
    }

    fun deleteCampaign(campaign: CampaignEntity) {
        viewModelScope.launch {
            campaignRepo.deleteCampaign(campaign)
        }
    }

    fun toggleCampaign(campaign: CampaignEntity, isActive: Boolean) {
        viewModelScope.launch {
            campaignRepo.updateCampaign(campaign.copy(isActive = isActive))
        }
    }
}
