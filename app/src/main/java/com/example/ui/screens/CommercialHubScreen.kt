package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.CommercialIntelligenceReport
import com.example.data.model.ClientEntity
import com.example.data.model.CommercialInvoice
import com.example.data.model.CommercialLicenseTier
import com.example.ui.AiTaskState
import com.example.ui.MarketingViewModel
import com.example.ui.components.AiEngineBadge
import com.example.ui.components.AiLoadingIndicator
import com.example.ui.components.CommercialLiveSyncTracker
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
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.TextIceWhite
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.TextSubtleSlate
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CommercialHubScreen(
    viewModel: MarketingViewModel,
    modifier: Modifier = Modifier
) {
    val allClients by viewModel.allClients.collectAsState()
    val payingClients by viewModel.payingClients.collectAsState()
    val longTermCustomers by viewModel.longTermCustomers.collectAsState()
    val commercialMetrics by viewModel.commercialMetrics.collectAsState()
    val sheetsSyncState by viewModel.sheetsSyncState.collectAsState()
    val commercialLicenseTier by viewModel.commercialLicenseTier.collectAsState()
    val commercialAuditState by viewModel.commercialAuditState.collectAsState()
    val activeAiEngine by viewModel.activeAiEngine.collectAsState()
    val isProQuotaExceeded by viewModel.isProQuotaExceeded.collectAsState()

    var selectedMainTab by remember { mutableIntStateOf(0) }
    var selectedClientFilter by remember { mutableStateOf("Paying") } // "Paying", "LongTerm", "All", "Trial"
    var searchQuery by remember { mutableStateOf("") }

    // Dialog States
    var showAddClientDialog by remember { mutableStateOf(false) }
    var editingClient by remember { mutableStateOf<ClientEntity?>(null) }
    var showConnectSheetDialog by remember { mutableStateOf(false) }
    var activeInvoice by remember { mutableStateOf<CommercialInvoice?>(null) }

    val currencyFormatter = remember { NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 } }

    val filteredClients = remember(allClients, selectedClientFilter, searchQuery) {
        val baseList = when (selectedClientFilter) {
            "Paying" -> allClients.filter { it.isPaying }
            "LongTerm" -> allClients.filter { it.isLongTerm }
            "Trial" -> allClients.filter { it.paymentStatus.equals("TRIAL", ignoreCase = true) }
            else -> allClients
        }
        if (searchQuery.isBlank()) {
            baseList
        } else {
            baseList.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                        it.company.contains(searchQuery, ignoreCase = true) ||
                        it.industry.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkSlateBg)
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            // Top Bar Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Commercial Hub",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextIceWhite
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(ElectricViolet.copy(alpha = 0.2f))
                                .border(1.dp, ElectricViolet, RoundedCornerShape(4.dp))
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "BACKEND & SHEETS",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = ElectricVioletLight
                            )
                        }
                    }
                    Text(
                        text = "Live Google Sheets sync, paying clients & long-term retention",
                        fontSize = 11.sp,
                        color = TextMutedSlate
                    )
                }

                AiEngineBadge(
                    activeEngine = activeAiEngine,
                    isQuotaExceeded = isProQuotaExceeded,
                    modifier = Modifier.testTag("commercial_ai_engine_badge")
                )
            }
        }

        // State of the Art Google Sheets & Revenue Live Tracker Bar
        item {
            CommercialLiveSyncTracker(
                modifier = Modifier.testTag("commercial_live_sync_tracker"),
                onForceRefresh = { viewModel.syncGoogleSheets() }
            )
        }

        // Google Sheets Integration Status Banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkSlateBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("google_sheets_sync_banner")
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f, fill = false),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(EmeraldGrowth.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TableChart,
                                    contentDescription = "Google Sheets",
                                    tint = EmeraldGrowthLight,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Google Sheets Backend",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.5.sp,
                                        color = TextIceWhite
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Verified OAuth",
                                        tint = CyanAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = "Scope: spreadsheets | Sheet: ${sheetsSyncState.sheetName}",
                                    fontSize = 10.sp,
                                    color = TextMutedSlate
                                )
                            }
                        }

                        // Sync / Export Button
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = { viewModel.exportToGoogleSheets() },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanAccent),
                                border = androidx.compose.foundation.BorderStroke(1.dp, CyanAccent.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .testTag("export_sheets_button")
                                    .height(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudUpload,
                                    contentDescription = "Export to Sheets",
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Export", fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Button(
                                onClick = { viewModel.syncGoogleSheets() },
                                enabled = !sheetsSyncState.isSyncing,
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGrowth),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .testTag("sync_sheets_button")
                                    .height(30.dp)
                            ) {
                                if (sheetsSyncState.isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(12.dp),
                                        color = TextIceWhite,
                                        strokeWidth = 1.8.dp
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Syncing...", fontSize = 11.sp, color = TextIceWhite)
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Sync Now",
                                        modifier = Modifier.size(13.dp),
                                        tint = TextIceWhite
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("Sync Live", fontSize = 11.sp, color = TextIceWhite)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(color = DarkSlateBorder.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = sheetsSyncState.lastSyncMessage,
                            fontSize = 10.sp,
                            color = TextSubtleSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = { showConnectSheetDialog = true },
                            modifier = Modifier.height(26.dp).testTag("configure_sheet_button")
                        ) {
                            Text("Configure Sheet ID", fontSize = 10.5.sp, color = ElectricVioletLight)
                        }
                    }
                }
            }
        }

        // Commercial Metrics Cards Grid (Compact & Clear)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // MRR Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldGrowth.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_mrr_card")
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Monthly Recurring (MRR)", fontSize = 10.sp, color = TextMutedSlate)
                                Icon(
                                    imageVector = Icons.Default.MonetizationOn,
                                    contentDescription = null,
                                    tint = EmeraldGrowth,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = currencyFormatter.format(commercialMetrics.totalMrr),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGrowthLight
                            )
                            Text(
                                text = "ARR: ${currencyFormatter.format(commercialMetrics.totalArr)}",
                                fontSize = 9.5.sp,
                                color = TextSubtleSlate
                            )
                        }
                    }

                    // Paying Clients Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_paying_clients_card")
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Paying Clients", fontSize = 10.sp, color = TextMutedSlate)
                                Icon(
                                    imageVector = Icons.Default.People,
                                    contentDescription = null,
                                    tint = ElectricViolet,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "${commercialMetrics.payingClientsCount} Active",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextIceWhite
                            )
                            Text(
                                text = "Avg LTV: ${currencyFormatter.format(commercialMetrics.avgLtv)}",
                                fontSize = 9.5.sp,
                                color = TextSubtleSlate
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Long-Term Customers Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCoral.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_long_term_card")
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Long-Term (6+ mo)", fontSize = 10.sp, color = TextMutedSlate)
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = ElectricCoral,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "${commercialMetrics.longTermCustomersCount} Clients",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = ElectricCoralLight
                            )
                            Text(
                                text = "Retention: ${String.format(Locale.US, "%.1f", commercialMetrics.retentionRatePercent)}%",
                                fontSize = 9.5.sp,
                                color = TextSubtleSlate
                            )
                        }
                    }

                    // Managed Ad Spend
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SunsetAmber.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("metric_ad_spend_card")
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Ad Spend Managed", fontSize = 10.sp, color = TextMutedSlate)
                                Icon(
                                    imageVector = Icons.Default.TrendingUp,
                                    contentDescription = null,
                                    tint = SunsetAmber,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = currencyFormatter.format(commercialMetrics.totalAdSpendManaged),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextIceWhite
                            )
                            Text(
                                text = "Avg Tenure: ${String.format(Locale.US, "%.1f", commercialMetrics.avgTenureMonths)} mo",
                                fontSize = 9.5.sp,
                                color = TextSubtleSlate
                            )
                        }
                    }
                }
            }
        }

        // Screen Navigation Tabs
        item {
            TabRow(
                selectedTabIndex = selectedMainTab,
                containerColor = DarkSlateSurface,
                contentColor = TextIceWhite,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedMainTab]),
                        color = ElectricViolet
                    )
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, DarkSlateBorder, RoundedCornerShape(12.dp))
            ) {
                Tab(
                    selected = selectedMainTab == 0,
                    onClick = { selectedMainTab = 0 },
                    text = { Text("Clients & Sync", fontSize = 13.sp, fontWeight = FontWeight.Medium) },
                    modifier = Modifier.testTag("tab_clients_sync")
                )
                Tab(
                    selected = selectedMainTab == 1,
                    onClick = { selectedMainTab = 1 },
                    text = { Text("Commercial Suite", fontSize = 13.sp, fontWeight = FontWeight.Medium) },
                    modifier = Modifier.testTag("tab_commercial_suite")
                )
                Tab(
                    selected = selectedMainTab == 2,
                    onClick = { selectedMainTab = 2 },
                    text = { Text("AI Advisor", fontSize = 13.sp, fontWeight = FontWeight.Medium) },
                    modifier = Modifier.testTag("tab_ai_advisor")
                )
            }
        }

        // ================= TAB 0: CLIENTS & SHEETS SYNC =================
        if (selectedMainTab == 0) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Filter Chips: Paying, Long-Term, All, Trial
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = selectedClientFilter == "Paying",
                            onClick = { selectedClientFilter = "Paying" },
                            label = { Text("Paying (${payingClients.size})", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldGrowth.copy(alpha = 0.2f),
                                selectedLabelColor = EmeraldGrowthLight
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedClientFilter == "Paying",
                                borderColor = DarkSlateBorder,
                                selectedBorderColor = EmeraldGrowth
                            ),
                            modifier = Modifier.testTag("filter_paying_clients")
                        )
                        FilterChip(
                            selected = selectedClientFilter == "LongTerm",
                            onClick = { selectedClientFilter = "LongTerm" },
                            label = { Text("Long-Term (${longTermCustomers.size})", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCoral.copy(alpha = 0.2f),
                                selectedLabelColor = ElectricCoralLight
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedClientFilter == "LongTerm",
                                borderColor = DarkSlateBorder,
                                selectedBorderColor = ElectricCoral
                            ),
                            modifier = Modifier.testTag("filter_long_term_clients")
                        )
                        FilterChip(
                            selected = selectedClientFilter == "All",
                            onClick = { selectedClientFilter = "All" },
                            label = { Text("All (${allClients.size})", fontSize = 11.sp) },
                            modifier = Modifier.testTag("filter_all_clients")
                        )
                    }

                    Button(
                        onClick = {
                            editingClient = null
                            showAddClientDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .testTag("add_client_button")
                            .height(36.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Client", fontSize = 12.sp)
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search clients by name, company, or industry...", fontSize = 12.sp, color = TextSubtleSlate) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = TextMutedSlate, modifier = Modifier.size(18.dp))
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Clear", tint = TextMutedSlate, modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DarkSlateCard,
                        unfocusedContainerColor = DarkSlateCard,
                        focusedBorderColor = ElectricViolet,
                        unfocusedBorderColor = DarkSlateBorder,
                        focusedTextColor = TextIceWhite,
                        unfocusedTextColor = TextIceWhite
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("client_search_input")
                )
            }

            // Client Cards List
            if (filteredClients.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, DarkSlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(imageVector = Icons.Default.People, contentDescription = null, tint = TextMutedSlate, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("No clients found matching filter", fontWeight = FontWeight.SemiBold, color = TextIceWhite)
                            Text("Add a new client or sync your Google Sheets to populate records.", fontSize = 12.sp, color = TextMutedSlate, textAlign = TextAlign.Center)
                        }
                    }
                }
            } else {
                items(filteredClients, key = { it.id }) { client ->
                    ClientRowCard(
                        client = client,
                        currencyFormatter = currencyFormatter,
                        onGenerateInvoice = { activeInvoice = viewModel.generateCommercialInvoice(client) },
                        onEdit = {
                            editingClient = client
                            showAddClientDialog = true
                        },
                        onDelete = { viewModel.deleteClient(client) }
                    )
                }
            }
        }

        // ================= TAB 1: COMMERCIAL SUITE & AGENCY TIERS =================
        if (selectedMainTab == 1) {
            item {
                Text(
                    text = "Commercial Monetization & Licensing",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextIceWhite
                )
                Text(
                    text = "Package AdVantage for commercial agency clients, retainers, and white-labeling.",
                    fontSize = 12.sp,
                    color = TextMutedSlate
                )
            }

            // Commercial License Tier Selection Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CommercialLicenseTier.entries.forEach { tier ->
                        val isCurrentTier = commercialLicenseTier == tier
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCurrentTier) DarkSlateCardElevated else DarkSlateCard
                            ),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.5.dp,
                                if (isCurrentTier) ElectricViolet else DarkSlateBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.setCommercialLicenseTier(tier) }
                                .testTag("commercial_tier_${tier.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = tier.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = TextIceWhite
                                        )
                                        if (isCurrentTier) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(ElectricViolet)
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text("ACTIVE PLAN", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextIceWhite)
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Max Clients: ${tier.maxClients} | Google Sheets Live Sync: ${if (tier.hasSheetsSync) "Included" else "No"} | White-Label Reports: ${if (tier.hasWhiteLabel) "Included" else "No"}",
                                        fontSize = 11.sp,
                                        color = TextMutedSlate
                                    )
                                }
                                Text(
                                    text = tier.priceMonthly,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCurrentTier) ElectricCoralLight else TextIceWhite
                                )
                            }
                        }
                    }
                }
            }

            // Interactive Commercial Retainer Calculator
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkSlateBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("commercial_retainer_calculator")
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Receipt, contentDescription = null, tint = CyanAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Agency Retainer & Pricing Calculator",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = TextIceWhite
                            )
                        }
                        Text(
                            text = "Calculate standard commercial agency pricing: Base Retainer + % of Managed Ad Spend.",
                            fontSize = 12.sp,
                            color = TextMutedSlate
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        var baseRetainerInput by remember { mutableStateOf("2500") }
                        var adSpendPercentInput by remember { mutableStateOf("10") }
                        var clientAdSpendInput by remember { mutableStateOf("45000") }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = baseRetainerInput,
                                onValueChange = { baseRetainerInput = it },
                                label = { Text("Base Retainer ($)", fontSize = 10.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = adSpendPercentInput,
                                onValueChange = { adSpendPercentInput = it },
                                label = { Text("% of Ad Spend", fontSize = 10.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = clientAdSpendInput,
                                onValueChange = { clientAdSpendInput = it },
                                label = { Text("Ad Spend ($)", fontSize = 10.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        val calculatedRetainer = remember(baseRetainerInput, adSpendPercentInput, clientAdSpendInput) {
                            val base = baseRetainerInput.toDoubleOrNull() ?: 2500.0
                            val pct = adSpendPercentInput.toDoubleOrNull() ?: 10.0
                            val spend = clientAdSpendInput.toDoubleOrNull() ?: 45000.0
                            viewModel.calculateCommercialRetainer(base, pct, spend)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(DarkSlateSurface)
                                .border(1.dp, CyanAccent.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Recommended Commercial Monthly Retainer", fontSize = 11.sp, color = TextMutedSlate)
                                    Text(
                                        text = currencyFormatter.format(calculatedRetainer) + " / mo",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CyanAccent
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(EmeraldGrowth.copy(alpha = 0.2f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("+15% Performance Target", fontSize = 10.sp, color = EmeraldGrowthLight, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // ================= TAB 2: AI COMMERCIAL ADVISOR =================
        if (selectedMainTab == 2) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "AI Commercial Strategy Advisor",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextIceWhite
                        )
                        Text(
                            text = "AI analysis of paying clients, renewals & commercial expansion.",
                            fontSize = 12.sp,
                            color = TextMutedSlate
                        )
                    }

                    Button(
                        onClick = { viewModel.runCommercialAiAudit() },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("run_commercial_ai_audit_button")
                    ) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Analyze Portfolio", fontSize = 12.sp)
                    }
                }
            }

            when (val state = commercialAuditState) {
                is AiTaskState.Idle -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, DarkSlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Analytics,
                                    contentDescription = null,
                                    tint = ElectricViolet,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Ready to analyze ${allClients.size} client accounts",
                                    fontWeight = FontWeight.Bold,
                                    color = TextIceWhite
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "AI will cross-reference paying retainers, tenure records, and managed ad spend to uncover upsells and protect renewals.",
                                    fontSize = 12.sp,
                                    color = TextMutedSlate,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = { viewModel.runCommercialAiAudit() },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Synthesize Portfolio Intelligence", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
                is AiTaskState.Loading -> {
                    item {
                        AiLoadingIndicator(
                            message = if (isProQuotaExceeded) "Synthesizing portfolio intelligence..." else "Auditing commercial retention with Deep Reasoning Engine...",
                            modifier = Modifier.testTag("commercial_ai_loading_indicator")
                        )
                    }
                }
                is AiTaskState.Error -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCoral),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Analysis Failed", color = ElectricCoral, fontWeight = FontWeight.Bold)
                                Text(state.message, fontSize = 12.sp, color = TextIceWhite)
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { viewModel.runCommercialAiAudit() },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCoral)
                                ) {
                                    Text("Retry Analysis")
                                }
                            }
                        }
                    }
                }
                is AiTaskState.Success -> {
                    item {
                        CommercialReportCard(report = state.data)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // ================= MODALS & DIALOGS =================

    // Add / Edit Client Dialog
    if (showAddClientDialog) {
        ClientFormDialog(
            client = editingClient,
            onDismiss = { showAddClientDialog = false },
            onSave = { name, email, company, industry, tier, status, retainer, spend, startDate, tenure, notes ->
                viewModel.saveClient(
                    id = editingClient?.id ?: 0L,
                    name = name,
                    email = email,
                    company = company,
                    industry = industry,
                    tier = tier,
                    paymentStatus = status,
                    monthlyRetainer = retainer,
                    adSpendManaged = spend,
                    startDate = startDate,
                    tenureMonths = tenure,
                    notes = notes
                )
                showAddClientDialog = false
            }
        )
    }

    // Connect / Configure Google Sheet ID Dialog
    if (showConnectSheetDialog) {
        var sheetIdInput by remember { mutableStateOf(sheetsSyncState.spreadsheetId) }
        AlertDialog(
            onDismissRequest = { showConnectSheetDialog = false },
            containerColor = DarkSlateCardElevated,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.TableChart, contentDescription = null, tint = EmeraldGrowth)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Connect Google Sheet", color = TextIceWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(
                        text = "Enter your Google Spreadsheet ID or URL. Google OAuth is authorized for https://www.googleapis.com/auth/spreadsheets.",
                        fontSize = 12.sp,
                        color = TextMutedSlate
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = sheetIdInput,
                        onValueChange = { sheetIdInput = it },
                        label = { Text("Spreadsheet ID", fontSize = 11.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextIceWhite,
                            unfocusedTextColor = TextIceWhite,
                            focusedBorderColor = EmeraldGrowth
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("sheet_id_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Default Verified ID: 1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs74OgvE2upms",
                        fontSize = 10.sp,
                        color = TextSubtleSlate
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanId = if (sheetIdInput.contains("/d/")) {
                            sheetIdInput.substringAfter("/d/").substringBefore("/")
                        } else {
                            sheetIdInput.trim()
                        }
                        viewModel.syncGoogleSheets(cleanId)
                        showConnectSheetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGrowth),
                    modifier = Modifier.testTag("confirm_sheet_connect_button")
                ) {
                    Text("Sync This Sheet", color = TextIceWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConnectSheetDialog = false }) {
                    Text("Cancel", color = TextMutedSlate)
                }
            }
        )
    }

    // Commercial Invoice Dialog
    activeInvoice?.let { invoice ->
        AlertDialog(
            onDismissRequest = { activeInvoice = null },
            containerColor = DarkSlateCardElevated,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Commercial Client Invoice", color = TextIceWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(EmeraldGrowth.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(invoice.status, color = EmeraldGrowthLight, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Invoice #: ${invoice.invoiceNumber}", fontSize = 12.sp, color = ElectricVioletLight, fontWeight = FontWeight.Bold)
                    Text("Client: ${invoice.clientName} (${invoice.company})", fontSize = 13.sp, color = TextIceWhite)
                    Text("Issue Date: ${invoice.issueDate} | Terms: ${invoice.dueDate}", fontSize = 11.sp, color = TextMutedSlate)
                    HorizontalDivider(color = DarkSlateBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Monthly Retainer Fee", color = TextIceWhite, fontSize = 13.sp)
                        Text(currencyFormatter.format(invoice.amount), color = EmeraldGrowthLight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Text(
                        text = "Services: ${invoice.servicesSummary}",
                        fontSize = 11.sp,
                        color = TextSubtleSlate
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { activeInvoice = null },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    modifier = Modifier.testTag("close_invoice_button")
                ) {
                    Text("Done")
                }
            }
        )
    }
}

@Composable
private fun ClientRowCard(
    client: ClientEntity,
    currencyFormatter: NumberFormat,
    onGenerateInvoice: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (client.isLongTerm) ElectricCoral.copy(alpha = 0.4f) else DarkSlateBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("client_card_${client.id}")
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Header Row: Company & Status Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = client.company,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = TextIceWhite
                        )
                        if (client.isLongTerm) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(ElectricCoral.copy(alpha = 0.2f))
                                    .border(1.dp, ElectricCoral, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 5.dp, vertical = 1.5.dp)
                            ) {
                                Text(
                                    text = "🏆 LONG-TERM (${client.tenureMonths} MO)",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ElectricCoralLight
                                )
                            }
                        }
                    }
                    Text(
                        text = "${client.name} • ${client.industry}",
                        fontSize = 10.5.sp,
                        color = TextMutedSlate
                    )
                }

                // Payment Status Badge
                val (badgeBg, badgeText, badgeColor) = when (client.paymentStatus.uppercase()) {
                    "PAYING" -> Triple(EmeraldGrowth.copy(alpha = 0.2f), "PAYING CLIENT", EmeraldGrowthLight)
                    "TRIAL" -> Triple(SunsetAmber.copy(alpha = 0.2f), "TRIAL", SunsetAmber)
                    else -> Triple(DarkSlateBorder, client.paymentStatus, TextMutedSlate)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(badgeBg)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = badgeText, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = badgeColor)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Metrics row: Monthly Retainer, LTV, Ad Spend Managed
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(DarkSlateSurface)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Monthly Retainer", fontSize = 9.5.sp, color = TextSubtleSlate)
                    Text(
                        currencyFormatter.format(client.monthlyRetainer),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = EmeraldGrowthLight
                    )
                }
                Column {
                    Text("Customer LTV", fontSize = 9.5.sp, color = TextSubtleSlate)
                    Text(
                        currencyFormatter.format(client.totalLtv),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = TextIceWhite
                    )
                }
                Column {
                    Text("Ad Spend Managed", fontSize = 9.5.sp, color = TextSubtleSlate)
                    Text(
                        currencyFormatter.format(client.adSpendManaged),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = CyanAccent
                    )
                }
                Column {
                    Text("Health", fontSize = 9.5.sp, color = TextSubtleSlate)
                    Text(
                        "${client.healthScore}/100",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (client.healthScore >= 90) EmeraldGrowthLight else SunsetAmber
                    )
                }
            }

            if (client.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = client.notes,
                    fontSize = 10.5.sp,
                    color = TextMutedSlate,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(color = DarkSlateBorder.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(4.dp))

            // Actions: Generate Invoice, Edit, Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Customer since ${client.startDate}",
                    fontSize = 9.5.sp,
                    color = TextSubtleSlate
                )

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = onGenerateInvoice, modifier = Modifier.height(28.dp)) {
                        Icon(imageVector = Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(13.dp), tint = CyanAccent)
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Invoice", fontSize = 10.5.sp, color = CyanAccent)
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(26.dp)) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Client", tint = TextMutedSlate, modifier = Modifier.size(14.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(26.dp)) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Client", tint = ElectricCoral, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CommercialReportCard(report: CommercialIntelligenceReport) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("commercial_intelligence_report_card")
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = ElectricVioletLight, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Commercial Intelligence Report", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextIceWhite)
            }

            // Executive Summary
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(DarkSlateSurface)
                    .padding(12.dp)
            ) {
                Column {
                    Text("Executive Assessment", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ElectricVioletLight)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(report.executiveSummary, fontSize = 12.sp, color = TextIceWhite, lineHeight = 18.sp)
                }
            }

            // Paying Clients & Long-Term Strategy
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Paying Clients & Churn Protection", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EmeraldGrowthLight)
                Text(report.payingClientsRetentionAnalysis, fontSize = 12.sp, color = TextMutedSlate, lineHeight = 17.sp)

                Spacer(modifier = Modifier.height(4.dp))
                Text("Long-Term Customer VIP Playbook", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ElectricCoralLight)
                Text(report.longTermCustomerStrategy, fontSize = 12.sp, color = TextMutedSlate, lineHeight = 17.sp)
            }

            // Upsell Opportunities
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Identified Upsell Opportunities", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CyanAccent)
                report.upsellOpportunities.forEach { item ->
                    Row(verticalAlignment = Alignment.Top) {
                        Text("• ", color = CyanAccent, fontWeight = FontWeight.Bold)
                        Text(item, fontSize = 12.sp, color = TextIceWhite)
                    }
                }
            }

            // Commercial Playbook
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Commercial Monetization Playbook", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SunsetAmber)
                report.commercialMonetizationPlaybook.forEach { item ->
                    Row(verticalAlignment = Alignment.Top) {
                        Text("• ", color = SunsetAmber, fontWeight = FontWeight.Bold)
                        Text(item, fontSize = 12.sp, color = TextIceWhite)
                    }
                }
            }

            // Projected Revenue Lift
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(EmeraldGrowth.copy(alpha = 0.15f))
                    .border(1.dp, EmeraldGrowth, RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Projected Commercial Expansion Lift", fontSize = 11.sp, color = EmeraldGrowthLight)
                        Text(report.projectedRevenueLift, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextIceWhite)
                    }
                    Icon(imageVector = Icons.Default.TrendingUp, contentDescription = null, tint = EmeraldGrowthLight)
                }
            }
        }
    }
}

@Composable
private fun ClientFormDialog(
    client: ClientEntity?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        email: String,
        company: String,
        industry: String,
        tier: String,
        status: String,
        retainer: Double,
        spend: Double,
        startDate: String,
        tenure: Int,
        notes: String
    ) -> Unit
) {
    var name by remember { mutableStateOf(client?.name ?: "") }
    var email by remember { mutableStateOf(client?.email ?: "") }
    var company by remember { mutableStateOf(client?.company ?: "") }
    var industry by remember { mutableStateOf(client?.industry ?: "E-commerce & DTC") }
    var tier by remember { mutableStateOf(client?.tier ?: "Growth Pro") }
    var paymentStatus by remember { mutableStateOf(client?.paymentStatus ?: "PAYING") }
    var retainerInput by remember { mutableStateOf(client?.monthlyRetainer?.toString() ?: "3500") }
    var adSpendInput by remember { mutableStateOf(client?.adSpendManaged?.toString() ?: "30000") }
    var startDate by remember { mutableStateOf(client?.startDate ?: "2024-06-01") }
    var tenureInput by remember { mutableStateOf(client?.tenureMonths?.toString() ?: "12") }
    var notes by remember { mutableStateOf(client?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSlateCardElevated,
        title = {
            Text(
                text = if (client == null) "Add New Client Record" else "Edit Client Record",
                color = TextIceWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = company,
                        onValueChange = { company = it },
                        label = { Text("Company Name", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("client_form_company")
                    )
                }
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Client Primary Contact", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("client_form_name")
                    )
                }
                item {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Contact Email", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("client_form_email")
                    )
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = paymentStatus,
                            onValueChange = { paymentStatus = it },
                            label = { Text("Status (PAYING / TRIAL)", fontSize = 10.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("client_form_status")
                        )
                        OutlinedTextField(
                            value = retainerInput,
                            onValueChange = { retainerInput = it },
                            label = { Text("Monthly Retainer ($)", fontSize = 10.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("client_form_retainer")
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = tenureInput,
                            onValueChange = { tenureInput = it },
                            label = { Text("Tenure (Months)", fontSize = 10.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("client_form_tenure")
                        )
                        OutlinedTextField(
                            value = adSpendInput,
                            onValueChange = { adSpendInput = it },
                            label = { Text("Ad Spend ($)", fontSize = 10.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("client_form_adspend")
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Commercial Notes & Strategy", fontSize = 11.sp) },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("client_form_notes")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name,
                        email,
                        company,
                        industry,
                        tier,
                        paymentStatus.uppercase(),
                        retainerInput.toDoubleOrNull() ?: 3500.0,
                        adSpendInput.toDoubleOrNull() ?: 30000.0,
                        startDate,
                        tenureInput.toIntOrNull() ?: 6,
                        notes
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                modifier = Modifier.testTag("save_client_button")
            ) {
                Text("Save Client")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMutedSlate)
            }
        }
    )
}
