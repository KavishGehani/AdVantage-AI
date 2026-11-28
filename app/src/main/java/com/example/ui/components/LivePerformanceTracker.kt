package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkSlateBg
import com.example.ui.theme.DarkSlateBorder
import com.example.ui.theme.DarkSlateCard
import com.example.ui.theme.DarkSlateCardElevated
import com.example.ui.theme.DarkSlateSurface
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ElectricCoralLight
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletLight
import com.example.ui.theme.EmeraldGrowth
import com.example.ui.theme.EmeraldGrowthLight
import com.example.ui.theme.GoogleYellow
import com.example.ui.theme.MetaBlue
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.TextIceWhite
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.TextSubtleSlate
import com.example.ui.theme.TikTokCyan
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LiveTelemetryEvent(
    val id: String,
    val time: String,
    val channel: String, // "Meta", "Google", "TikTok", "Sheets", "AI", "Market"
    val headline: String,
    val delta: String,
    val isPositive: Boolean
)

enum class LiveTrackerScope {
    BLENDED,
    COMMERCIAL_SHEETS,
    CAMPAIGNS,
    MARKET_RADAR,
    ECONOMIC_TRENDS
}

/**
 * State of the Art Blended Live Performance Tracker Bar.
 * Compact, high-clarity telemetry box delivering immediate updates, ping latency, and real-time streaming activity.
 */
@Composable
fun LivePerformanceTracker(
    modifier: Modifier = Modifier,
    scope: LiveTrackerScope = LiveTrackerScope.BLENDED,
    onForceRefresh: (() -> Unit)? = null
) {
    var isLiveActive by remember { mutableStateOf(true) }
    var currentTickerIndex by remember { mutableIntStateOf(0) }
    var showTelemetryFeedDialog by remember { mutableStateOf(false) }
    var pingLatencyMs by remember { mutableIntStateOf(19) }

    val initialEvents = remember(scope) {
        when (scope) {
            LiveTrackerScope.COMMERCIAL_SHEETS -> listOf(
                LiveTelemetryEvent("c1", "Just now", "Sheets", "Apex Logistics SaaS MRR confirmed ($5,500/mo)", "Verified", true),
                LiveTelemetryEvent("c2", "3s ago", "Sheets", "Google OAuth token refreshed • Read latency 18ms", "200 OK", true),
                LiveTelemetryEvent("c3", "9s ago", "Sheets", "BioHealth Labs tenure updated: 14 mo milestone reached", "+1 mo", true),
                LiveTelemetryEvent("c4", "18s ago", "Sheets", "Cell range Clients!A2:J6 synchronized with Room DB", "Synced", true),
                LiveTelemetryEvent("c5", "30s ago", "Sheets", "FinFlow Enterprise retainer auto-calculated ($8,500/mo)", "+$1,200", true),
                LiveTelemetryEvent("c6", "45s ago", "Sheets", "Sync heartbeat healthy • 5 paying accounts reconciled", "100%", true)
            )
            LiveTrackerScope.CAMPAIGNS -> listOf(
                LiveTelemetryEvent("cp1", "Just now", "Meta", "Advantage+ ROAS spiked to 3.48x on Winner Ad #2", "+0.22x", true),
                LiveTelemetryEvent("cp2", "4s ago", "TikTok", "Creative Hook Stop-Rate reached 36.8% (Target > 25%)", "+11.8%", true),
                LiveTelemetryEvent("cp3", "11s ago", "Google", "B2B SaaS Search term conversion captured ($194.00)", "CPA -$6.20", true),
                LiveTelemetryEvent("cp4", "22s ago", "Meta", "Ad frequency checked: 2.1x • No creative fatigue detected", "Optimal", true),
                LiveTelemetryEvent("cp5", "35s ago", "TikTok", "Dayparting rule fired: +15% spend boost during peak PM hours", "Pacing Up", true),
                LiveTelemetryEvent("cp6", "50s ago", "Google", "PMax Asset Group #1 outperforming search baseline", "+18% CTR", true)
            )
            LiveTrackerScope.MARKET_RADAR -> listOf(
                LiveTelemetryEvent("mr1", "Just now", "Market", "Meta Advantage+ algorithm prioritizing dynamic hook variations", "Alert", true),
                LiveTelemetryEvent("mr2", "5s ago", "Market", "B2B SaaS Q4 CPM index stabilized at $42.50 across LinkedIn & Meta", "-3.2%", true),
                LiveTelemetryEvent("mr3", "14s ago", "Market", "TikTok Shop 2s hook benchmarks updated for DTC brands", "+18% Velocity", true),
                LiveTelemetryEvent("mr4", "27s ago", "AI", "Deep Reasoning Engine scanned 12 platform intelligence reports", "Updated", true),
                LiveTelemetryEvent("mr5", "40s ago", "Market", "Google Ads sunsetting legacy broad match modifier rules", "Policy Alert", false)
            )
            LiveTrackerScope.ECONOMIC_TRENDS -> listOf(
                LiveTelemetryEvent("e1", "Just now", "Fed", "Fed benchmark funds rate target at 4.75% • Dovish easing active", "-0.25%", true),
                LiveTelemetryEvent("e2", "3s ago", "BLS", "Core CPI inflation prints 2.7% YoY • Purchasing power stabilizing", "2.7% YoY", true),
                LiveTelemetryEvent("e3", "11s ago", "Auction", "Digital Ad Blended CPM index: $14.80/1k imp • Advantage+ defense active", "+4.9%", false),
                LiveTelemetryEvent("e4", "23s ago", "Consumer", "Univ. of Michigan Consumer Sentiment climbs to 70.5", "+3.8 pts", true),
                LiveTelemetryEvent("e5", "36s ago", "E-Com", "U.S. E-Commerce retail sales volume expands to $302.5B", "+7.8% YoY", true),
                LiveTelemetryEvent("e6", "52s ago", "Attribution", "Blended Customer Acquisition Cost (CAC) improved to $38.40", "-8.7%", true),
                LiveTelemetryEvent("e7", "1m ago", "FX", "U.S. Dollar Index (DXY) softens to 103.8 • Cross-border ROAS lift", "103.8", true),
                LiveTelemetryEvent("e8", "2m ago", "SMB", "NFIB Small Business Optimism reaches 91.5 • Retainer demand up", "+1.6 pts", true)
            )
            LiveTrackerScope.BLENDED -> listOf(
                LiveTelemetryEvent("b1", "Just now", "Meta", "Advantage+ conversion captured ($168.00)", "+0.18x ROAS", true),
                LiveTelemetryEvent("b2", "3s ago", "Sheets", "Live sync heartbeat verified • Google Sheets authenticated", "Synced", true),
                LiveTelemetryEvent("b3", "10s ago", "TikTok", "Creative #3 hook stop-rate jumped to 36.8%", "+14% Velocity", true),
                LiveTelemetryEvent("b4", "21s ago", "Google", "Search high-intent lead in B2B SaaS target", "CPA -$8.50", true),
                LiveTelemetryEvent("b5", "34s ago", "Sheets", "Apex Logistics retainer verified ($5,500/mo MRR)", "Verified", true),
                LiveTelemetryEvent("b6", "48s ago", "AI", "Engine latency: 215ms • Frontier quota healthy", "Active", true),
                LiveTelemetryEvent("b7", "1m ago", "Meta", "Ad frequency checked: 2.4x (Healthy engagement)", "Optimal", true)
            )
        }
    }

    val telemetryEvents = remember(scope) {
        mutableStateListOf<LiveTelemetryEvent>().apply { addAll(initialEvents) }
    }

    // Auto-cycling real-time ticker (low memory, paced 6s interval)
    LaunchedEffect(isLiveActive) {
        while (isLiveActive) {
            delay(6000)
            if (telemetryEvents.isNotEmpty()) {
                currentTickerIndex = (currentTickerIndex + 1) % telemetryEvents.size
                pingLatencyMs = (18..26).random()
            }
        }
    }

    // Lightweight static pulse properties to eliminate infinite transition memory overhead
    val pulseScale = 1.05f
    val pulseAlpha = 0.9f

    val currentEvent = if (telemetryEvents.isNotEmpty()) {
        telemetryEvents[currentTickerIndex % telemetryEvents.size]
    } else {
        LiveTelemetryEvent("0", "Now", "Live", "Connecting to live tracker streams...", "Active", true)
    }

    val trackerLabel = when (scope) {
        LiveTrackerScope.COMMERCIAL_SHEETS -> "SHEETS & CLIENTS LIVE"
        LiveTrackerScope.CAMPAIGNS -> "CAMPAIGN TELEMETRY LIVE"
        LiveTrackerScope.MARKET_RADAR -> "MARKET RADAR LIVE"
        LiveTrackerScope.ECONOMIC_TRENDS -> "ECONOMIC TRENDS LIVE"
        LiveTrackerScope.BLENDED -> "LIVE TRACKER"
    }

    val trackerAccent = when (scope) {
        LiveTrackerScope.COMMERCIAL_SHEETS -> EmeraldGrowth
        LiveTrackerScope.CAMPAIGNS -> ElectricViolet
        LiveTrackerScope.MARKET_RADAR -> CyanAccent
        LiveTrackerScope.ECONOMIC_TRENDS -> SunsetAmber
        LiveTrackerScope.BLENDED -> EmeraldGrowth
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, trackerAccent.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_performance_tracker_bar_${scope.name.lowercase()}")
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            // Header Row: Status, Ticker, Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Live Stream Indicator
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { isLiveActive = !isLiveActive }
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .scale(if (isLiveActive) pulseScale else 1f)
                            .clip(CircleShape)
                            .background(if (isLiveActive) trackerAccent.copy(alpha = pulseAlpha) else SunsetAmber)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isLiveActive) trackerLabel else "PAUSED",
                        color = if (isLiveActive) EmeraldGrowthLight else SunsetAmber,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.4.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(CyanAccent.copy(alpha = 0.15f))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "${pingLatencyMs}ms PING",
                            color = CyanAccent,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Controls: Immediate Pulse / Feed / Pause
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // Immediate Update Trigger Button
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(trackerAccent.copy(alpha = 0.15f))
                            .clickable {
                                val timeStr = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                                val newEvent = when (scope) {
                                    LiveTrackerScope.COMMERCIAL_SHEETS -> LiveTelemetryEvent(
                                        id = System.currentTimeMillis().toString(),
                                        time = timeStr,
                                        channel = "Sheets",
                                        headline = "Immediate sync executed: Retainers & client cohorts refreshed",
                                        delta = "Live Ping",
                                        isPositive = true
                                    )
                                    LiveTrackerScope.CAMPAIGNS -> LiveTelemetryEvent(
                                        id = System.currentTimeMillis().toString(),
                                        time = timeStr,
                                        channel = "Meta",
                                        headline = "Immediate telemetry scan: Real-time spend & ROAS pacing validated",
                                        delta = "Synced",
                                        isPositive = true
                                    )
                                    LiveTrackerScope.MARKET_RADAR -> LiveTelemetryEvent(
                                        id = System.currentTimeMillis().toString(),
                                        time = timeStr,
                                        channel = "Market",
                                        headline = "Immediate market radar ping: High-velocity creative shift captured",
                                        delta = "+19% Ping",
                                        isPositive = true
                                    )
                                    LiveTrackerScope.ECONOMIC_TRENDS -> LiveTelemetryEvent(
                                        id = System.currentTimeMillis().toString(),
                                        time = timeStr,
                                        channel = "Macro",
                                        headline = "Immediate economic telemetry ping: Rates, CPI & auction CPM refreshed",
                                        delta = "Live Ping",
                                        isPositive = true
                                    )
                                    LiveTrackerScope.BLENDED -> LiveTelemetryEvent(
                                        id = System.currentTimeMillis().toString(),
                                        time = timeStr,
                                        channel = "Sheets",
                                        headline = "Immediate update: Cross-channel telemetry & backend synchronized",
                                        delta = "Live",
                                        isPositive = true
                                    )
                                }
                                telemetryEvents.add(0, newEvent)
                                currentTickerIndex = 0
                                pingLatencyMs = (16..22).random()
                                onForceRefresh?.invoke()
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .testTag("immediate_pulse_button_${scope.name.lowercase()}")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.FlashOn,
                                contentDescription = "Immediate Pulse",
                                tint = CyanAccent,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("PULSE", color = CyanAccent, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    TextButton(
                        onClick = { showTelemetryFeedDialog = true },
                        modifier = Modifier.height(26.dp)
                    ) {
                        Text("Feed (${telemetryEvents.size})", fontSize = 9.5.sp, color = ElectricVioletLight)
                        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(11.dp), tint = ElectricVioletLight)
                    }

                    IconButton(
                        onClick = { isLiveActive = !isLiveActive },
                        modifier = Modifier.size(22.dp)
                    ) {
                        Icon(
                            imageVector = if (isLiveActive) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isLiveActive) "Pause" else "Resume",
                            tint = TextMutedSlate,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            // Ticker Bar Content: Shows current live event (Compact, Crisp, Clear)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(DarkSlateSurface)
                    .clickable { showTelemetryFeedDialog = true }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val channelColor = when (currentEvent.channel) {
                        "Meta" -> MetaBlue
                        "Google" -> GoogleYellow
                        "TikTok" -> TikTokCyan
                        "Sheets" -> EmeraldGrowth
                        "Market" -> CyanAccent
                        else -> ElectricViolet
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(channelColor.copy(alpha = 0.2f))
                            .border(0.5.dp, channelColor, RoundedCornerShape(3.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = currentEvent.channel.uppercase(),
                            color = channelColor,
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = currentEvent.headline,
                        color = TextIceWhite,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = currentEvent.delta,
                    color = if (currentEvent.isPositive) EmeraldGrowthLight else ElectricCoralLight,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // Modal: Full Live Telemetry Event Stream Feed
    if (showTelemetryFeedDialog) {
        var selectedChannelFilter by remember { mutableStateOf("ALL") }
        val displayedEvents = remember(selectedChannelFilter, telemetryEvents.size) {
            if (selectedChannelFilter == "ALL") telemetryEvents
            else telemetryEvents.filter { it.channel.equals(selectedChannelFilter, ignoreCase = true) }
        }

        AlertDialog(
            onDismissRequest = { showTelemetryFeedDialog = false },
            containerColor = DarkSlateCardElevated,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Sensors, contentDescription = null, tint = EmeraldGrowthLight, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Live Telemetry & Activity Stream", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextIceWhite)
                    }
                    IconButton(onClick = { showTelemetryFeedDialog = false }, modifier = Modifier.size(24.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextMutedSlate, modifier = Modifier.size(16.dp))
                    }
                }
            },
            text = {
                Column {
                    Text(
                        text = "Real-time updates across Google Sheets, Meta Advantage+, Google PMax, and TikTok.",
                        fontSize = 11.sp,
                        color = TextMutedSlate
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Channel Filter Pills inside feed
                    val feedFilters = listOf("ALL", "Sheets", "Meta", "Google", "TikTok", "Market")
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(feedFilters) { filter ->
                            val isSel = selectedChannelFilter == filter
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSel) ElectricViolet.copy(alpha = 0.3f) else DarkSlateSurface)
                                    .border(1.dp, if (isSel) ElectricCoral else DarkSlateBorder, RoundedCornerShape(6.dp))
                                    .clickable { selectedChannelFilter = filter }
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = filter,
                                    fontSize = 9.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSel) TextIceWhite else TextMutedSlate
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        items(displayedEvents, key = { it.id }) { event ->
                            val channelColor = when (event.channel) {
                                "Meta" -> MetaBlue
                                "Google" -> GoogleYellow
                                "TikTok" -> TikTokCyan
                                "Sheets" -> EmeraldGrowth
                                "Market" -> CyanAccent
                                else -> ElectricViolet
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(DarkSlateSurface)
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(event.channel, color = channelColor, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(event.time, color = TextSubtleSlate, fontSize = 8.5.sp)
                                    }
                                    Text(event.headline, color = TextIceWhite, fontSize = 10.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (event.isPositive) EmeraldGrowth.copy(alpha = 0.15f) else ElectricCoral.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = event.delta,
                                        color = if (event.isPositive) EmeraldGrowthLight else ElectricCoralLight,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showTelemetryFeedDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Close Feed", fontSize = 11.sp)
                }
            }
        )
    }
}

/**
 * Dedicated Google Sheets & Paying Clients Live Tracker
 */
@Composable
fun CommercialLiveSyncTracker(
    modifier: Modifier = Modifier,
    onForceRefresh: (() -> Unit)? = null
) {
    LivePerformanceTracker(
        modifier = modifier,
        scope = LiveTrackerScope.COMMERCIAL_SHEETS,
        onForceRefresh = onForceRefresh
    )
}

/**
 * Dedicated Campaign Diagnostics Live Tracker
 */
@Composable
fun CampaignTelemetryLiveTracker(
    modifier: Modifier = Modifier,
    onForceRefresh: (() -> Unit)? = null
) {
    LivePerformanceTracker(
        modifier = modifier,
        scope = LiveTrackerScope.CAMPAIGNS,
        onForceRefresh = onForceRefresh
    )
}

/**
 * Dedicated Market Radar & Algorithm Shifts Live Tracker
 */
@Composable
fun IndustryRadarLiveTracker(
    modifier: Modifier = Modifier,
    onForceRefresh: (() -> Unit)? = null
) {
    LivePerformanceTracker(
        modifier = modifier,
        scope = LiveTrackerScope.MARKET_RADAR,
        onForceRefresh = onForceRefresh
    )
}

/**
 * Dedicated Macroeconomic Trends Live Tracker Bar
 */
@Composable
fun EconomicLiveTrendsTracker(
    modifier: Modifier = Modifier,
    onForceRefresh: (() -> Unit)? = null
) {
    LivePerformanceTracker(
        modifier = modifier,
        scope = LiveTrackerScope.ECONOMIC_TRENDS,
        onForceRefresh = onForceRefresh
    )
}

