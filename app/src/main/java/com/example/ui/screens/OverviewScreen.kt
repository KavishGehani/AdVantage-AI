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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.model.CampaignEntity
import com.example.ui.MarketingViewModel
import com.example.ui.components.AiEngineBadge
import com.example.ui.components.ChannelBadge
import com.example.ui.components.LivePerformanceTracker
import com.example.ui.components.MetricCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.DarkSlateBg
import com.example.ui.theme.DarkSlateBorder
import com.example.ui.theme.DarkSlateCard
import com.example.ui.theme.DarkSlateCardElevated
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ElectricCoralDark
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletDark
import com.example.ui.theme.ElectricVioletLight
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldGrowth
import com.example.ui.theme.EmeraldGrowthLight
import com.example.ui.theme.GoogleYellow
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Person
import com.example.ui.theme.MetaBlue
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.TextIceWhite
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.TextSubtleSlate
import com.example.ui.theme.TikTokCyan

import androidx.compose.material.icons.filled.Share

@Composable
fun OverviewScreen(
    viewModel: MarketingViewModel,
    onNavigateToAdvisor: () -> Unit = {},
    onNavigateToRadar: () -> Unit,
    onNavigateToPersonas: () -> Unit,
    onNavigateToCampaigns: () -> Unit,
    onNavigateToStudio: () -> Unit,
    onNavigateToCommercial: () -> Unit = {},
    onAuditCampaign: (CampaignEntity) -> Unit,
    onOpenProfile: () -> Unit,
    onShareApp: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val campaigns by viewModel.campaigns.collectAsState()
    val metrics by viewModel.metrics.collectAsState()
    val rules by viewModel.rules.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val industryUpdates by viewModel.filteredIndustryUpdates.collectAsState()
    val activeAiEngine by viewModel.activeAiEngine.collectAsState()
    val isProQuotaExceeded by viewModel.isProQuotaExceeded.collectAsState()
    val macroHealthScore by viewModel.macroHealthScore.collectAsState()
    val allEconomicIndicators by viewModel.allEconomicIndicators.collectAsState()

    var showEngineDialog by remember { mutableStateOf(false) }

    if (showEngineDialog) {
        AlertDialog(
            onDismissRequest = { showEngineDialog = false },
            title = {
                Text(
                    text = "AI Engine Status",
                    fontWeight = FontWeight.Bold,
                    color = TextIceWhite
                )
            },
            text = {
                Column {
                    Text(
                        text = if (isProQuotaExceeded) {
                            "⚡ Active: Adaptive Engine (High Speed Fallback Active)\n\nThe Deep Reasoning Engine reached its operational limit. The system has seamlessly routed all operations to the Adaptive Engine for zero downtime."
                        } else {
                            "✦ Active: Deep Reasoning Engine (Analytical Frontier)\n\nAdvanced cross-channel marketing reasoning and algorithmic attribution active."
                        },
                        color = TextMutedSlate,
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (isProQuotaExceeded) {
                            viewModel.resetQuotaState()
                        } else {
                            viewModel.simulateProQuotaExceeded()
                        }
                        showEngineDialog = false
                    }
                ) {
                    Text(
                        text = if (isProQuotaExceeded) "Reset Reasoning Engine" else "Test Fast Switch",
                        color = ElectricCoral,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showEngineDialog = false }) {
                    Text("Close", color = TextMutedSlate)
                }
            },
            containerColor = DarkSlateCardElevated
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkSlateBg)
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Top App Bar / Hero Branding
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "AdVantage",
                            color = TextIceWhite,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.5).sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        AiEngineBadge(
                            activeEngine = activeAiEngine,
                            isQuotaExceeded = isProQuotaExceeded,
                            onClick = { showEngineDialog = true }
                        )
                    }
                    Text(
                        text = if (userProfile?.workType?.isNotBlank() == true) {
                            "${userProfile?.workType} • ${userProfile?.industry}"
                        } else {
                            "Cross-Channel Marketing Intelligence & Diagnostics"
                        },
                        color = TextMutedSlate,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(DarkSlateCardElevated)
                            .border(1.dp, CyanAccent.copy(alpha = 0.6f), CircleShape)
                            .clickable { onShareApp() }
                            .testTag("share_app_link_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share App Link",
                            tint = CyanAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(DarkSlateCardElevated)
                            .border(1.dp, ElectricCoral.copy(alpha = 0.5f), CircleShape)
                            .clickable { onOpenProfile() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = ElectricCoral,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(DarkSlateCardElevated)
                            .border(1.dp, ElectricViolet.copy(alpha = 0.5f), CircleShape)
                            .clickable { onNavigateToStudio() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI Studio",
                            tint = ElectricVioletLight,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // State of the Art Live Telemetry Tracker Bar
        item {
            LivePerformanceTracker(
                modifier = Modifier.testTag("overview_live_telemetry_tracker")
            )
        }

        // AI Strategist & Grounded Intelligence Launch Card (Compact)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF1F1838),
                                Color(0xFF131D33)
                            )
                        )
                    )
                    .border(1.dp, ElectricViolet.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .clickable { onNavigateToAdvisor() }
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(ElectricViolet.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = ElectricViolet,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "AI STRATEGIST & REAL-TIME INTELLIGENCE",
                                    color = ElectricViolet,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(CyanAccent.copy(alpha = 0.2f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "SEARCH & MAPS",
                                        color = CyanAccent,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = "Ask anything about ROAS, ad copy, Google Search trends or local marketing venues.",
                                color = TextMutedSlate,
                                fontSize = 10.sp,
                                lineHeight = 13.sp
                            )
                        }
                    }

                    Icon(
                        Icons.Default.ArrowForward,
                        contentDescription = "Open Chat",
                        tint = TextMutedSlate,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Live Blended ROAS & Performance Pulse Hero Card (Refined Compact Layout)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF1E1736),
                                Color(0xFF13172D)
                            )
                        )
                    )
                    .border(1.dp, ElectricViolet.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldGrowth)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "CROSS-CHANNEL BLENDED PULSE",
                                color = ElectricVioletLight,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(EmeraldGrowth.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "HEALTHY",
                                color = EmeraldGrowth,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "Blended ROAS",
                                color = TextMutedSlate,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "${"%.2f".format(metrics.blendedRoas)}x",
                                color = TextIceWhite,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Total Revenue",
                                color = TextMutedSlate,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "$${"%,.0f".format(metrics.totalRevenue)}",
                                color = EmeraldGrowth,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "on $${"%,.0f".format(metrics.totalSpend)} spend",
                                color = TextSubtleSlate,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Multi-Channel Allocation Meter
                    Text(
                        text = "Ad Spend Distribution across Channels",
                        color = TextMutedSlate,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .weight((metrics.metaSpendShare.coerceAtLeast(5)).toFloat())
                                .fillMaxSize()
                                .background(MetaBlue)
                        )
                        Box(
                            modifier = Modifier
                                .weight((metrics.googleSpendShare.coerceAtLeast(5)).toFloat())
                                .fillMaxSize()
                                .background(GoogleYellow)
                        )
                        Box(
                            modifier = Modifier
                                .weight((metrics.tikTokSpendShare.coerceAtLeast(5)).toFloat())
                                .fillMaxSize()
                                .background(TikTokCyan)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(MetaBlue))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Meta: ${metrics.metaSpendShare}%", color = TextIceWhite, fontSize = 10.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(GoogleYellow))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Google: ${metrics.googleSpendShare}%", color = TextIceWhite, fontSize = 10.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(TikTokCyan))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("TikTok: ${metrics.tikTokSpendShare}%", color = TextIceWhite, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // Secondary Metrics Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricCard(
                    title = "Avg CTR",
                    value = "${"%.2f".format(metrics.blendedCtr)}%",
                    subValue = "+0.4% vs last cycle",
                    icon = Icons.Default.TrendingUp,
                    accentColor = ElectricCoral,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Total Orders",
                    value = "${metrics.totalConversions}",
                    subValue = "Avg CPA $${"%.1f".format(if (metrics.totalConversions > 0) metrics.totalSpend / metrics.totalConversions else 0.0)}",
                    icon = Icons.Default.MonetizationOn,
                    accentColor = ElectricViolet,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Industry Intelligence Spotlight Card (Compact)
        item {
            val topUpdate = industryUpdates.firstOrNull()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF221736),
                                Color(0xFF141A2D)
                            )
                        )
                    )
                    .border(1.dp, ElectricViolet.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .clickable { onNavigateToRadar() }
                    .padding(8.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ElectricViolet.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Radar,
                                    contentDescription = null,
                                    tint = ElectricCoral,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = "Industry Radar & Shifts",
                                    color = TextIceWhite,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Real-world updates in ${userProfile?.industry ?: "your industry"}",
                                    color = ElectricVioletLight,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Open Radar",
                            tint = ElectricCoral,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    if (topUpdate != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = topUpdate.headline,
                            color = TextIceWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 15.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "AI Takeaway: ${topUpdate.aiActionTakeaway}",
                            color = EmeraldGrowth,
                            fontSize = 10.sp,
                            lineHeight = 13.sp
                        )
                    }
                }
            }
        }

        // Live Economic Trends & Macroeconomic Spotlight Box
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF13222B),
                                Color(0xFF0F1824)
                            )
                        )
                    )
                    .border(1.dp, CyanAccent.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .clickable { onNavigateToRadar() }
                    .padding(10.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CyanAccent.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.TrendingUp,
                                    contentDescription = null,
                                    tint = CyanAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "LIVE ECONOMIC TRENDS & MACRO",
                                color = CyanAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(EmeraldGrowth.copy(alpha = 0.18f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "$macroHealthScore/100 HEALTH",
                                    color = EmeraldGrowth,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = TextMutedSlate,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val fedRate = allEconomicIndicators.find { it.code == "FED_RATE" }
                    val cpi = allEconomicIndicators.find { it.code == "CPI_INFLATION" }
                    val cpm = allEconomicIndicators.find { it.code == "AD_CPM_INDEX" }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(DarkSlateBg.copy(alpha = 0.8f))
                                .border(0.5.dp, DarkSlateBorder, RoundedCornerShape(8.dp))
                                .padding(6.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Fed Funds",
                                    color = TextMutedSlate,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = if (fedRate != null) "${fedRate.currentValue}%" else "4.75%",
                                    color = TextIceWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (fedRate != null) "${fedRate.changePercent}%" else "-0.25%",
                                    color = EmeraldGrowth,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(DarkSlateBg.copy(alpha = 0.8f))
                                .border(0.5.dp, DarkSlateBorder, RoundedCornerShape(8.dp))
                                .padding(6.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Core CPI",
                                    color = TextMutedSlate,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = if (cpi != null) "${cpi.currentValue}%" else "2.7%",
                                    color = TextIceWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (cpi != null) cpi.trendStatus else "Cooling",
                                    color = EmeraldGrowth,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(DarkSlateBg.copy(alpha = 0.8f))
                                .border(0.5.dp, DarkSlateBorder, RoundedCornerShape(8.dp))
                                .padding(6.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Ad CPM",
                                    color = TextMutedSlate,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = if (cpm != null) "$${cpm.currentValue}" else "$14.80",
                                    color = TextIceWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (cpm != null) "+${cpm.changePercent}%" else "+4.9%",
                                    color = SunsetAmber,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Real-time rates, inflation, ad CPM & consumer momentum live tracking. Tap to inspect trend trajectories & AI Macro Briefing.",
                        color = TextMutedSlate,
                        fontSize = 10.sp,
                        lineHeight = 13.sp
                    )
                }
            }
        }

        // Fast Action: Audience Persona Builder Spotlight (Compact)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF221634),
                                Color(0xFF141A2D)
                            )
                        )
                    )
                    .border(1.dp, ElectricCoral.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .clickable { onNavigateToPersonas() }
                    .padding(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(ElectricCoral.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.People,
                                contentDescription = null,
                                tint = ElectricCoral,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Personas & SWOT Strategy Hub",
                                    color = TextIceWhite,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(EmeraldGrowth.copy(alpha = 0.15f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text("DEMOGRAPHICS + SWOT", color = EmeraldGrowth, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            val industryText = userProfile?.industry?.takeIf { it.isNotBlank() } ?: "your industry"
                            Text(
                                text = "Define & categorize target demographics and run 4-quadrant SWOT Analysis for $industryText",
                                color = TextMutedSlate,
                                fontSize = 10.sp,
                                lineHeight = 13.sp
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Open Personas & SWOT",
                        tint = ElectricCoral,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        // Fast Action: Commercial Clients & Google Sheets Spotlight (Compact)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF13281E),
                                Color(0xFF141A2D)
                            )
                        )
                    )
                    .border(1.dp, EmeraldGrowth.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .clickable { onNavigateToCommercial() }
                    .padding(8.dp)
                    .testTag("overview_commercial_hub_banner")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(EmeraldGrowth.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = null,
                                tint = EmeraldGrowthLight,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Paying Clients & Sheets Backend",
                                    color = TextIceWhite,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(CyanAccent.copy(alpha = 0.15f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text("LIVE SYNC", color = CyanAccent, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text(
                                text = "Track paying accounts, long-term customer cohorts, and commercial agency retainers",
                                color = TextMutedSlate,
                                fontSize = 10.sp,
                                lineHeight = 13.sp
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Open Commercial Hub",
                        tint = EmeraldGrowthLight,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        // Active Campaigns & Quick Pro Audit Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Active Ad Campaigns",
                    color = TextIceWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "See All (${campaigns.size})",
                    color = ElectricVioletLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clickable { onNavigateToCampaigns() }
                        .padding(2.dp)
                        .testTag("see_all_campaigns_button")
                )
            }
        }

        // List of Active Campaigns with 1-Tap Audit (Compact)
        items(campaigns.take(4)) { campaign ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(DarkSlateCard)
                    .border(1.dp, DarkSlateBorder, RoundedCornerShape(10.dp))
                    .padding(8.dp)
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
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                        StatusPill(status = campaign.status)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Spend", color = TextMutedSlate, fontSize = 9.5.sp)
                            Text("$${"%,.0f".format(campaign.spend)}", color = TextIceWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("ROAS", color = TextMutedSlate, fontSize = 9.5.sp)
                            Text("${"%.2f".format(campaign.roas)}x", color = EmeraldGrowth, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("CTR", color = TextMutedSlate, fontSize = 9.5.sp)
                            Text("${"%.2f".format(campaign.ctr)}%", color = ElectricCoral, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("CPA", color = TextMutedSlate, fontSize = 9.5.sp)
                            Text("$${"%.1f".format(campaign.cpa)}", color = TextIceWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Button(
                        onClick = { onAuditCampaign(campaign) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricViolet.copy(alpha = 0.2f),
                            contentColor = ElectricVioletLight
                        ),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .testTag("audit_campaign_${campaign.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = ElectricCoral,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Run Pro AI Campaign Doctor",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Active Automation Rules Section
        item {
            Text(
                text = "Automated Optimization Playbooks",
                color = TextIceWhite,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        items(rules.take(3)) { rule ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(DarkSlateCard)
                    .border(1.dp, DarkSlateBorder, RoundedCornerShape(10.dp))
                    .padding(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = rule.title,
                                color = TextIceWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            ChannelBadge(channel = rule.channel)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = rule.conditionText,
                            color = TextMutedSlate,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "→ ${rule.actionText}",
                            color = ElectricVioletLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (rule.isEnabled) EmeraldGrowth.copy(alpha = 0.2f) else DarkSlateCardElevated
                            )
                            .clickable { viewModel.toggleRule(rule) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("toggle_rule_${rule.id}")
                    ) {
                        Text(
                            text = if (rule.isEnabled) "ACTIVE" else "PAUSED",
                            color = if (rule.isEnabled) EmeraldGrowth else TextSubtleSlate,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
