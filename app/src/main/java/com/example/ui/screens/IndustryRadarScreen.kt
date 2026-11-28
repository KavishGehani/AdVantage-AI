package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.IndustryUpdateEntity
import com.example.ui.AiTaskState
import com.example.ui.MarketingViewModel
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiLoadingIndicator
import com.example.ui.components.ChannelBadge
import com.example.ui.components.EconomicLiveTrendsTracker
import com.example.ui.components.EconomicTrendsTrackerView
import com.example.ui.components.IndustryRadarLiveTracker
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
import com.example.ui.theme.TextIceWhite
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.TextSubtleSlate
import com.example.ui.theme.TikTokCyan

@Composable
fun IndustryRadarScreen(
    viewModel: MarketingViewModel,
    onOpenProfileEditor: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val userProfile by viewModel.userProfile.collectAsState()
    val updates by viewModel.filteredIndustryUpdates.collectAsState()
    val selectedFilter by viewModel.selectedIndustryFilter.collectAsState()
    val scanState by viewModel.industryScanState.collectAsState()
    val isProQuotaExceeded by viewModel.isProQuotaExceeded.collectAsState()

    // Economic Indicators & Macro Trends
    var activeRadarMode by remember { mutableStateOf("ECONOMIC") } // "ECONOMIC" or "INDUSTRY"
    val economicIndicators by viewModel.filteredEconomicIndicators.collectAsState()
    val selectedCategory by viewModel.selectedEconomicCategory.collectAsState()
    val macroHealthScore by viewModel.macroHealthScore.collectAsState()
    val briefState by viewModel.economicBriefState.collectAsState()

    val industryFilters = listOf(
        "For You",
        "All",
        "Freelance & Services",
        "E-commerce & DTC",
        "B2B SaaS & Tech",
        "Health & Wellness",
        "Education & Coaching",
        "Creative & Media",
        "Real Estate"
    )

    fun copyUpdate(update: IndustryUpdateEntity) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val text = "${update.headline}\n\nSource: ${update.source}\n${update.summary}\n\nAI Takeaway: ${update.aiActionTakeaway}"
        val clip = ClipData.newPlainText("Industry Update", text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Update copied to clipboard!", Toast.LENGTH_SHORT).show()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkSlateBg)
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ElectricViolet.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (activeRadarMode == "ECONOMIC") Icons.Default.TrendingUp else Icons.Default.Radar,
                            contentDescription = null,
                            tint = if (activeRadarMode == "ECONOMIC") EmeraldGrowth else ElectricCoral,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (activeRadarMode == "ECONOMIC") "Market & Macro Radar" else "Industry Intelligence",
                            color = TextIceWhite,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (activeRadarMode == "ECONOMIC") "Live economic indicators, trends & Fed policy" else "Real-world platform shifts & algorithm alerts",
                            color = TextMutedSlate,
                            fontSize = 11.sp
                        )
                    }
                }

                if (activeRadarMode == "ECONOMIC") {
                    Button(
                        onClick = { viewModel.generateAiEconomicBrief() },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(30.dp).testTag("scan_macro_brief_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Macro AI",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Button(
                        onClick = { viewModel.scanFreshIndustryIntelligence(selectedFilter) },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(30.dp).testTag("scan_industry_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (selectedFilter != "For You" && selectedFilter != "All") "Scan $selectedFilter" else "Scan AI",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Top Radar Mode Switcher: Economic Trends vs Industry Intelligence
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkSlateCardElevated)
                    .border(1.dp, DarkSlateBorder, RoundedCornerShape(8.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (activeRadarMode == "ECONOMIC") ElectricViolet else Color.Transparent)
                        .clickable { activeRadarMode = "ECONOMIC" }
                        .padding(vertical = 6.dp)
                        .testTag("radar_tab_economic"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = if (activeRadarMode == "ECONOMIC") Color.White else TextMutedSlate,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Live Economic Trends",
                            color = if (activeRadarMode == "ECONOMIC") Color.White else TextMutedSlate,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (activeRadarMode == "INDUSTRY") ElectricViolet else Color.Transparent)
                        .clickable { activeRadarMode = "INDUSTRY" }
                        .padding(vertical = 6.dp)
                        .testTag("radar_tab_industry"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Radar,
                            contentDescription = null,
                            tint = if (activeRadarMode == "INDUSTRY") Color.White else TextMutedSlate,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Industry Intelligence",
                            color = if (activeRadarMode == "INDUSTRY") Color.White else TextMutedSlate,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (activeRadarMode == "ECONOMIC") {
            // Dedicated State of the Art Live Economic Trends Tracker Bar
            item {
                EconomicLiveTrendsTracker(
                    modifier = Modifier.testTag("economic_live_trends_tracker"),
                    onForceRefresh = { viewModel.simulateEconomicRefresh() }
                )
            }

            // Full Interactive Economic Trends & Macro Indicator View
            item {
                EconomicTrendsTrackerView(
                    indicators = economicIndicators,
                    selectedCategory = selectedCategory,
                    macroHealthScore = macroHealthScore,
                    briefState = briefState,
                    onSelectCategory = { viewModel.setEconomicCategory(it) },
                    onTogglePin = { viewModel.togglePinEconomicIndicator(it) },
                    onForceRefresh = { viewModel.simulateEconomicRefresh() },
                    onGenerateAiBrief = { viewModel.generateAiEconomicBrief() },
                    onDismissBrief = { viewModel.dismissEconomicBrief() },
                    modifier = Modifier.testTag("economic_trends_tracker_view")
                )
            }
        } else {
            // State of the Art Market Radar & Signals Live Tracker Bar
            item {
                IndustryRadarLiveTracker(
                    modifier = Modifier.testTag("industry_radar_live_tracker"),
                    onForceRefresh = { viewModel.scanFreshIndustryIntelligence(selectedFilter) }
                )
            }

        // Personalized Profile Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF1E1736),
                                Color(0xFF14192F)
                            )
                        )
                    )
                    .border(1.dp, ElectricViolet.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "TAILORED FOR",
                                color = ElectricCoral,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "• ${userProfile?.workType?.ifEmpty { "Marketer" } ?: "Marketer"}",
                                color = TextIceWhite,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Industry: ${userProfile?.industry?.ifEmpty { "E-commerce & DTC" } ?: "E-commerce & DTC"}",
                            color = ElectricVioletLight,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Mission: ${userProfile?.mission?.ifEmpty { "Scale High-Paying Clients" } ?: "Scale High-Paying Clients"}",
                            color = TextMutedSlate,
                            fontSize = 10.5.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(DarkSlateCardElevated)
                            .clickable { onOpenProfileEditor() }
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                            .testTag("edit_profile_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = TextIceWhite, modifier = Modifier.size(11.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit", color = TextIceWhite, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Industry Filter Pills Carousel
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(industryFilters) { filter ->
                    val isSelected = selectedFilter == filter
                    val label = when (filter) {
                        "For You" -> "⭐ For You"
                        "All" -> "🌐 All Industries"
                        else -> filter
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) ElectricViolet.copy(alpha = 0.35f) else DarkSlateCard
                            )
                            .border(
                                1.dp,
                                if (isSelected) ElectricCoral else DarkSlateBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { viewModel.setIndustryFilter(filter) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("filter_pill_${filter.replace(" ", "_").lowercase()}")
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) TextIceWhite else TextMutedSlate,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Cross-Industry Benchmarking Tip
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSlateCardElevated)
                    .border(0.5.dp, DarkSlateBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = ElectricVioletLight,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (selectedFilter == "For You") {
                            "Showing tailored updates for ${userProfile?.industry ?: "your industry"}. Tap any tab above to explore benchmarks from other sectors!"
                        } else {
                            "Exploring $selectedFilter. Gain an edge by adapting tactics from outside your primary niche."
                        },
                        color = TextMutedSlate,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        // Live Scanner Loading / Error
        when (val state = scanState) {
            is AiTaskState.Loading -> {
                item {
                    AiLoadingIndicator(
                        message = if (isProQuotaExceeded) {
                            "AI is scouting real-world platform shifts and benchmarking reports..."
                        } else {
                            "Deep Reasoning Engine is scouting real-world platform shifts and benchmarking reports..."
                        }
                    )
                }
            }
            is AiTaskState.Error -> {
                item {
                    AiErrorBanner(message = state.message)
                }
            }
            else -> Unit
        }

        // Updates List
        if (updates.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkSlateCard)
                        .padding(30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No cached updates found for $selectedFilter.",
                            color = TextMutedSlate,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { viewModel.scanFreshIndustryIntelligence(selectedFilter) },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Run Live AI Scan for $selectedFilter")
                        }
                    }
                }
            }
        } else {
            items(updates) { update ->
                IndustryUpdateCard(
                    update = update,
                    onBookmark = { viewModel.toggleBookmarkUpdate(update) },
                    onCopy = { copyUpdate(update) }
                )
            }
        }
        } // close outer else

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun IndustryUpdateCard(
    update: IndustryUpdateEntity,
    onBookmark: () -> Unit,
    onCopy: () -> Unit
) {
    val (badgeBg, badgeText) = when (update.impactBadge.lowercase()) {
        "algorithm shift" -> Pair(ElectricCoral.copy(alpha = 0.2f), ElectricCoral)
        "high impact" -> Pair(SunsetAmber.copy(alpha = 0.2f), SunsetAmber)
        "policy alert" -> Pair(GoogleYellow.copy(alpha = 0.2f), GoogleYellow)
        else -> Pair(EmeraldGrowth.copy(alpha = 0.2f), EmeraldGrowth)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(DarkSlateCard)
            .border(1.dp, DarkSlateBorder, RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Column {
            // Badges row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(badgeBg)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = update.impactBadge.uppercase(),
                            color = badgeText,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))
                    ChannelBadge(channel = update.channelTag)

                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = update.industry,
                        color = TextSubtleSlate,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = update.publishedAgo,
                    color = TextSubtleSlate,
                    fontSize = 10.5.sp
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Headline
            Text(
                text = update.headline,
                color = TextIceWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = "Source: ${update.source}",
                color = ElectricVioletLight,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(5.dp))

            // Summary
            Text(
                text = update.summary,
                color = TextMutedSlate,
                fontSize = 11.5.sp,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // AI Action Takeaway Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkSlateCardElevated)
                    .border(1.dp, EmeraldGrowth.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = EmeraldGrowth,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "AI ACTION TAKEAWAY",
                            color = EmeraldGrowth,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = update.aiActionTakeaway,
                        color = TextIceWhite,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Bottom actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onCopy, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Update",
                        tint = TextMutedSlate,
                        modifier = Modifier.size(16.dp)
                    )
                }

                IconButton(onClick = onBookmark, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = if (update.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (update.isBookmarked) EmeraldGrowth else TextMutedSlate,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
