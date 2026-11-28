package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.CampaignAuditResult
import com.example.data.model.CampaignEntity
import com.example.ui.AiTaskState
import com.example.ui.MarketingViewModel
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiLoadingIndicator
import com.example.ui.components.CampaignTelemetryLiveTracker
import com.example.ui.components.ChannelBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.DarkSlateBg
import com.example.ui.theme.DarkSlateBorder
import com.example.ui.theme.DarkSlateCard
import com.example.ui.theme.DarkSlateCardElevated
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletLight
import com.example.ui.theme.EmeraldGrowth
import com.example.ui.theme.GoogleYellow
import com.example.ui.theme.MetaBlue
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.TextIceWhite
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.TextSubtleSlate
import com.example.ui.theme.TikTokCyan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampaignsScreen(
    viewModel: MarketingViewModel,
    modifier: Modifier = Modifier
) {
    val campaigns by viewModel.filteredCampaigns.collectAsState()
    val selectedChannel by viewModel.selectedChannel.collectAsState()
    val auditState by viewModel.auditAiState.collectAsState()
    val auditedCampaign by viewModel.selectedCampaignForAudit.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var showAuditSheet by remember { mutableStateOf(false) }

    val channelFilters = listOf("ALL", "Meta", "Google", "TikTok")

    Box(modifier = modifier.fillMaxSize().background(DarkSlateBg)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Campaign Diagnostics",
                            color = TextIceWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Track, audit & optimize cross-channel performance",
                            color = TextMutedSlate,
                            fontSize = 11.sp
                        )
                    }

                    Button(
                        onClick = { showAddDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(32.dp).testTag("add_campaign_top_button")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Add", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // State of the Art Campaign Telemetry & Spend Live Tracker Bar
            item {
                CampaignTelemetryLiveTracker(
                    modifier = Modifier.testTag("campaigns_live_telemetry_tracker"),
                    onForceRefresh = { /* triggers live event stream */ }
                )
            }

            // Channel Filter Chips
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    channelFilters.forEach { channel ->
                        val isSelected = selectedChannel == channel
                        val badgeColor = when (channel) {
                            "Meta" -> MetaBlue
                            "Google" -> GoogleYellow
                            "TikTok" -> TikTokCyan
                            else -> ElectricViolet
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) badgeColor.copy(alpha = 0.25f) else DarkSlateCard
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) badgeColor else DarkSlateBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { viewModel.setChannelFilter(channel) }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = channel,
                                color = if (isSelected) TextIceWhite else TextMutedSlate,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Campaigns List
            if (campaigns.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(DarkSlateCard)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No campaigns found for $selectedChannel. Add one to start auditing!",
                            color = TextMutedSlate,
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                items(campaigns) { campaign ->
                    CampaignDetailCard(
                        campaign = campaign,
                        onAudit = {
                            viewModel.runCampaignAudit(campaign)
                            showAuditSheet = true
                        },
                        onDelete = { viewModel.deleteCampaign(campaign) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(30.dp))
            }
        }

        // Add Campaign Dialog
        if (showAddDialog) {
            AddCampaignDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { name, channel, obj, spend, imp, clicks, conv, rev ->
                    viewModel.addCampaign(name, channel, obj, spend, imp, clicks, conv, rev)
                    showAddDialog = false
                }
            )
        }

        // AI Campaign Doctor Bottom Sheet
        if (showAuditSheet && auditedCampaign != null) {
            ModalBottomSheet(
                onDismissRequest = { showAuditSheet = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = DarkSlateCard
            ) {
                CampaignAuditSheetContent(
                    campaign = auditedCampaign!!,
                    auditState = auditState,
                    onClose = { showAuditSheet = false },
                    onReAudit = { viewModel.runCampaignAudit(auditedCampaign!!) }
                )
            }
        }
    }
}

@Composable
fun CampaignDetailCard(
    campaign: CampaignEntity,
    onAudit: () -> Unit,
    onDelete: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(DarkSlateCard)
            .border(1.dp, DarkSlateBorder, RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ChannelBadge(channel = campaign.channel)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = campaign.name,
                        color = TextIceWhite,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(status = campaign.status)
                    IconButton(onClick = onDelete, modifier = Modifier.size(26.dp)) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = ElectricCoral,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Metrics row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Spend", color = TextMutedSlate, fontSize = 9.5.sp)
                    Text("$${"%,.0f".format(campaign.spend)}", color = TextIceWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("ROAS", color = TextMutedSlate, fontSize = 9.5.sp)
                    Text("${"%.2f".format(campaign.roas)}x", color = EmeraldGrowth, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("CTR", color = TextMutedSlate, fontSize = 9.5.sp)
                    Text("${"%.2f".format(campaign.ctr)}%", color = ElectricCoral, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("CPA", color = TextMutedSlate, fontSize = 9.5.sp)
                    Text("$${"%.1f".format(campaign.cpa)}", color = TextIceWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("Orders", color = TextMutedSlate, fontSize = 9.5.sp)
                    Text("${campaign.conversions}", color = TextIceWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (campaign.lastAuditNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkSlateCardElevated)
                        .padding(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.Insights,
                            contentDescription = null,
                            tint = SunsetAmber,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = campaign.lastAuditNote,
                            color = TextMutedSlate,
                            fontSize = 10.5.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onAudit,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricViolet
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .testTag("audit_button_${campaign.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Pro AI Campaign Doctor",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun CampaignAuditSheetContent(
    campaign: CampaignEntity,
    auditState: AiTaskState<CampaignAuditResult>,
    onClose: () -> Unit,
    onReAudit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 36.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ChannelBadge(channel = campaign.channel)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = campaign.name,
                        color = TextIceWhite,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = if (com.example.ai.AiMarketingService.isProQuotaExceeded.get()) {
                        "Algorithmic Diagnostic powered by Adaptive Intelligence"
                    } else {
                        "Algorithmic Diagnostic powered by Deep Reasoning Engine"
                    },
                    color = ElectricVioletLight,
                    fontSize = 11.sp
                )
            }

            IconButton(onClick = onClose) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextMutedSlate)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (auditState) {
            is AiTaskState.Loading -> {
                AiLoadingIndicator(message = "Analyzing multi-tier funnels (Hook CTR -> Landing CVR -> CPA)...")
            }
            is AiTaskState.Error -> {
                AiErrorBanner(message = auditState.message)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onReAudit,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Retry Pro Audit")
                }
            }
            is AiTaskState.Success -> {
                val data = auditState.data

                // Health Score Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(DarkSlateCardElevated)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "CAMPAIGN HEALTH SCORE",
                            color = TextMutedSlate,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${data.healthScore} / 100",
                            color = if (data.healthScore > 80) EmeraldGrowth else SunsetAmber,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(EmeraldGrowth.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "EST. LIFT: ${data.predictedRoasLift}",
                            color = EmeraldGrowth,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bottleneck analysis
                Text(
                    text = "PRIMARY BOTTLENECK DIAGNOSIS",
                    color = ElectricCoral,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = data.bottleneckAnalysis,
                    color = TextIceWhite,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Recommendations
                Text(
                    text = "PRESCRIPTIVE ACTION ITEMS",
                    color = ElectricVioletLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                data.keyRecommendations.forEachIndexed { index, rec ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "${index + 1}.",
                            color = ElectricViolet,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = rec,
                            color = TextIceWhite,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Budget Advice & Experiment
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SunsetAmber.copy(alpha = 0.12f))
                        .border(1.dp, SunsetAmber.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "BUDGET REALLOCATION ADVICE",
                            color = SunsetAmber,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = data.budgetShiftAdvice,
                            color = TextIceWhite,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSlateCardElevated)
                        .padding(12.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Science,
                                contentDescription = null,
                                tint = CyanAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "RECOMMENDED NEXT EXPERIMENT",
                                color = CyanAccent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = data.testingExperiment,
                            color = TextIceWhite,
                            fontSize = 12.sp
                        )
                    }
                }
            }
            is AiTaskState.Idle -> {
                Button(
                    onClick = onReAudit,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Run Pro Diagnostic Now")
                }
            }
        }
    }
}

@Composable
fun AddCampaignDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        channel: String,
        objective: String,
        spend: Double,
        impressions: Long,
        clicks: Long,
        conversions: Long,
        revenue: Double
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var channel by remember { mutableStateOf("Meta") }
    var objective by remember { mutableStateOf("Conversions") }
    var spend by remember { mutableStateOf("1200") }
    var revenue by remember { mutableStateOf("4500") }
    var impressions by remember { mutableStateOf("80000") }
    var clicks by remember { mutableStateOf("2400") }
    var conversions by remember { mutableStateOf("95") }
    var hasError by remember { mutableStateOf(false) }

    val channels = listOf("Meta", "Google", "TikTok")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSlateCard,
        title = {
            Text(text = "Add New Ad Campaign", color = TextIceWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (it.isNotBlank()) hasError = false
                    },
                    isError = hasError,
                    label = { Text(if (hasError) "Campaign Name (Required)" else "Campaign Name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextIceWhite,
                        unfocusedTextColor = TextIceWhite,
                        errorBorderColor = ElectricCoral,
                        errorLabelColor = ElectricCoral
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("add_campaign_name_input")
                )

                Text("Channel", color = TextMutedSlate, fontSize = 12.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    channels.forEach { ch ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (channel == ch) ElectricViolet.copy(alpha = 0.3f) else DarkSlateCardElevated)
                                .border(1.dp, if (channel == ch) ElectricViolet else DarkSlateBorder, RoundedCornerShape(8.dp))
                                .clickable { channel = ch }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = ch, color = TextIceWhite, fontSize = 12.sp)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = spend,
                        onValueChange = { spend = it },
                        label = { Text("Spend ($)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextIceWhite, unfocusedTextColor = TextIceWhite),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = revenue,
                        onValueChange = { revenue = it },
                        label = { Text("Revenue ($)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextIceWhite, unfocusedTextColor = TextIceWhite),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = clicks,
                        onValueChange = { clicks = it },
                        label = { Text("Clicks") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextIceWhite, unfocusedTextColor = TextIceWhite),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = conversions,
                        onValueChange = { conversions = it },
                        label = { Text("Conversions") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextIceWhite, unfocusedTextColor = TextIceWhite),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(
                            name.trim(),
                            channel,
                            objective,
                            spend.toDoubleOrNull() ?: 0.0,
                            impressions.toLongOrNull() ?: 1000,
                            clicks.toLongOrNull() ?: 10,
                            conversions.toLongOrNull() ?: 1,
                            revenue.toDoubleOrNull() ?: 0.0
                        )
                    } else {
                        hasError = true
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                modifier = Modifier.testTag("confirm_add_campaign_button")
            ) {
                Text("Save Campaign")
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = DarkSlateCardElevated)
            ) {
                Text("Cancel")
            }
        }
    )
}
