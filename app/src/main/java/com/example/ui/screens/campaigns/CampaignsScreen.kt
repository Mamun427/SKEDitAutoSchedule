package com.example.ui.screens.campaigns

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.CampaignEntity
import com.example.data.model.CampaignStepEntity
import com.example.data.model.ChannelType
import com.example.ui.components.ChannelBadge
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CampaignsScreen(
    viewModel: CampaignsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteConfirm by remember { mutableStateOf<CampaignEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.startCreate() },
                modifier = Modifier.testTag("create_campaign_fab"),
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Drip Campaign")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.campaigns.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Campaign,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No drip campaigns active",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Set up multi-step drip communication sequences (e.g. Welcome sequence on Day 0, Day 3, Day 7)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    items(uiState.campaigns, key = { it.id }) { campaign ->
                        CampaignCard(
                            campaign = campaign,
                            onToggle = { viewModel.toggleCampaign(campaign, it) },
                            onDelete = { showDeleteConfirm = campaign }
                        )
                    }
                }
            }
        }
    }

    if (uiState.isCreatingCampaign) {
        CreateCampaignDialog(
            onDismiss = { viewModel.dismissCreate() },
            onCreate = { title, description, channel, targetGroup, steps ->
                viewModel.createCampaign(title, description, channel, targetGroup, steps)
            }
        )
    }

    showDeleteConfirm?.let { campaign ->
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = null },
            title = { Text("Delete Campaign") },
            text = { Text("Are you sure you want to delete '${campaign.title}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCampaign(campaign)
                        showDeleteConfirm = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun CampaignCard(
    campaign: CampaignEntity,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val progress = if (campaign.totalSteps > 0) {
        campaign.currentStepIndex.toFloat() / campaign.totalSteps.toFloat()
    } else 0f

    val dateFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ChannelBadge(channel = campaign.channel)
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = "Target: ${campaign.targetRecipientGroup}",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Switch(
                    checked = campaign.isActive,
                    onCheckedChange = onToggle
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = campaign.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (campaign.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = campaign.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Step Progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Drip Sequence (${campaign.totalSteps} steps)",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = if (campaign.isActive) "Active Sequence" else "Paused",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = if (campaign.isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { if (campaign.isActive) 0.5f else 0.1f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Created ${dateFormat.format(Date(campaign.createdAtMillis))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCampaignDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, ChannelType, String, List<CampaignStepEntity>) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var channel by remember { mutableStateOf(ChannelType.WHATSAPP) }
    var targetGroup by remember { mutableStateOf("VIP Clients") }

    val channelOptions = listOf(
        ChannelType.WHATSAPP,
        ChannelType.WHATSAPP_BUSINESS,
        ChannelType.TELEGRAM,
        ChannelType.EMAIL
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Launch Drip Sequence Campaign") },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Campaign Title") },
                        placeholder = { Text("e.g. VIP Customer Onboarding") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        placeholder = { Text("e.g. 3-part sequence sent to new VIP contacts") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Text("Select Channel", style = MaterialTheme.typography.labelMedium)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(channelOptions) { ch ->
                            FilterChip(
                                selected = channel == ch,
                                onClick = { channel = ch },
                                label = { Text(ch.displayName) }
                            )
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = targetGroup,
                        onValueChange = { targetGroup = it },
                        label = { Text("Target Contact Group") },
                        placeholder = { Text("VIP Clients, Team, Customers") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val defaultSteps = listOf(
                        CampaignStepEntity(
                            campaignId = 0,
                            stepOrder = 1,
                            delayDaysFromPrevious = 0,
                            title = "Step 1: Welcome & Intro",
                            messageContent = "Hi @recipient_firstname! Welcome aboard. Let us know if you need anything to get started.",
                            channel = channel
                        ),
                        CampaignStepEntity(
                            campaignId = 0,
                            stepOrder = 2,
                            delayDaysFromPrevious = 3,
                            title = "Step 2: Tips & Guidance",
                            messageContent = "Hi @recipient_firstname! Just checking in with a few helpful tips to boost your productivity.",
                            channel = channel
                        ),
                        CampaignStepEntity(
                            campaignId = 0,
                            stepOrder = 3,
                            delayDaysFromPrevious = 7,
                            title = "Step 3: Feedback & Review",
                            messageContent = "Hello @recipient_firstname, how has your experience been so far? We'd love your thoughts!",
                            channel = channel
                        )
                    )
                    onCreate(title, description, channel, targetGroup, defaultSteps)
                },
                enabled = title.isNotBlank()
            ) {
                Text("Create Campaign")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
