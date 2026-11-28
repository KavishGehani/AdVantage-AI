package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.MonetizationOn
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.AiStrategistChatScreen
import com.example.ui.screens.CampaignsScreen
import com.example.ui.screens.CommercialHubScreen
import com.example.ui.screens.CopyStudioScreen
import com.example.ui.screens.IndustryRadarScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.PersonaBuilderScreen
import com.example.ui.theme.DarkSlateBg
import com.example.ui.theme.DarkSlateBorder
import com.example.ui.theme.DarkSlateCard
import com.example.ui.theme.DarkSlateCardElevated
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldGrowth
import com.example.ui.theme.TextIceWhite
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.TextSubtleSlate

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.draw.clip
import com.example.ui.theme.CyanAccent

const val PUBLIC_SHARE_APP_URL = "https://ais-pre-55u4yjy33rqhhhhsouxx3n-518684450503.europe-west2.run.app"

sealed class NavTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    data object Overview : NavTab("Overview", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "tab_overview")
    data object Advisor : NavTab("Advisor", Icons.Filled.Psychology, Icons.Outlined.Psychology, "tab_advisor")
    data object Commercial : NavTab("Clients", Icons.Filled.MonetizationOn, Icons.Outlined.MonetizationOn, "tab_commercial")
    data object Radar : NavTab("Economy", Icons.Filled.TrendingUp, Icons.Outlined.TrendingUp, "tab_radar")
    data object Personas : NavTab("Personas", Icons.Filled.People, Icons.Outlined.People, "tab_personas")
    data object Campaigns : NavTab("Campaigns", Icons.Filled.Campaign, Icons.Outlined.Campaign, "tab_campaigns")
    data object Studio : NavTab("Studio", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "tab_studio")
}

fun resolveDeepLinkTabIndex(tabParam: String?): Int {
    return when (tabParam?.lowercase()) {
        "advisor", "chat" -> 1
        "clients", "commercial" -> 2
        "economy", "radar" -> 3
        "personas", "swot" -> 4
        "campaigns" -> 5
        "studio", "copy" -> 6
        else -> 0
    }
}

@Composable
fun MainScreen(
    viewModel: MarketingViewModel,
    initialDeepLinkTab: String? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var selectedTabIndex by remember(initialDeepLinkTab) {
        mutableIntStateOf(resolveDeepLinkTabIndex(initialDeepLinkTab))
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val userMessage by viewModel.userMessage.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val isProfileLoaded by viewModel.isProfileLoaded.collectAsState()
    val showProfileEditor by viewModel.showProfileEditor.collectAsState()

    var showAccountDialog by remember { mutableStateOf(false) }
    var showShareAppDialog by remember { mutableStateOf(false) }

    val tabs = listOf(
        NavTab.Overview,
        NavTab.Advisor,
        NavTab.Commercial,
        NavTab.Radar,
        NavTab.Personas,
        NavTab.Campaigns,
        NavTab.Studio
    )

    // Handle back button when on sub-tabs
    BackHandler(enabled = selectedTabIndex != 0) {
        selectedTabIndex = 0
    }

    LaunchedEffect(userMessage) {
        userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUserMessage()
        }
    }

    if (showShareAppDialog) {
        ShareAppLinkDialog(
            onDismiss = { showShareAppDialog = false }
        )
    }

    // Workspace Profile & Privacy Dialog
    if (showAccountDialog) {
        AlertDialog(
            onDismissRequest = { showAccountDialog = false },
            title = {
                Text(
                    text = "Workspace Profile & Privacy",
                    fontWeight = FontWeight.Bold,
                    color = TextIceWhite
                )
            },
            text = {
                Column {
                    Text(
                        text = "Marketer: ${userProfile?.userName ?: "AdVantage Marketer"}",
                        color = TextIceWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Focus: ${userProfile?.industry ?: "Direct Response E-Commerce"}",
                        color = ElectricCoral,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "• Storage: Private On-Device Persistence\n• Engine: Anonymous Deep Reasoning & Adaptive Strategy\n• Grounding: Real-Time Web & Geospatial Intelligence\n• Privacy: Zero personal account login required\n• Shareable URL: $PUBLIC_SHARE_APP_URL",
                        color = TextMutedSlate,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            },
            confirmButton = {
                Row {
                    TextButton(
                        onClick = {
                            showAccountDialog = false
                            showShareAppDialog = true
                        }
                    ) {
                        Text("Share Link", color = CyanAccent, fontWeight = FontWeight.Bold)
                    }

                    TextButton(
                        onClick = {
                            viewModel.openProfileEditor()
                            showAccountDialog = false
                        }
                    ) {
                        Text("Edit Profile", color = EmeraldGrowth)
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Button(
                        onClick = { showAccountDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet)
                    ) {
                        Text("Done", color = TextIceWhite, fontSize = 12.sp)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showAccountDialog = false }) {
                    Text("Close", color = TextMutedSlate)
                }
            },
            containerColor = DarkSlateCardElevated
        )
    }

    // Wait for initial Room database load to prevent screen flash
    if (!isProfileLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkSlateBg),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = ElectricViolet)
        }
        return
    }

    // Manual profile edit when requested from top bar
    if (showProfileEditor) {
        OnboardingScreen(
            initialProfile = userProfile,
            isEditMode = true,
            onDismiss = { viewModel.closeProfileEditor() },
            onCompleteOnboarding = { name, workType, industry, mission, interests, channels ->
                viewModel.saveUserProfile(name, workType, industry, mission, interests, channels)
                viewModel.closeProfileEditor()
            }
        )
        return
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DarkSlateBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = DarkSlateCard,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(width = 0.5.dp, color = DarkSlateBorder)
            ) {
                tabs.forEachIndexed { index, tab ->
                    val isSelected = selectedTabIndex == index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTabIndex = index },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.title,
                                modifier = Modifier.size(19.dp)
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 9.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ElectricCoral,
                            selectedTextColor = TextIceWhite,
                            indicatorColor = ElectricViolet.copy(alpha = 0.25f),
                            unselectedIconColor = TextMutedSlate,
                            unselectedTextColor = TextSubtleSlate
                        ),
                        modifier = Modifier.testTag(tab.testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTabIndex) {
                0 -> OverviewScreen(
                    viewModel = viewModel,
                    onNavigateToAdvisor = { selectedTabIndex = 1 },
                    onNavigateToCommercial = { selectedTabIndex = 2 },
                    onNavigateToRadar = { selectedTabIndex = 3 },
                    onNavigateToPersonas = { selectedTabIndex = 4 },
                    onNavigateToCampaigns = { selectedTabIndex = 5 },
                    onNavigateToStudio = { selectedTabIndex = 6 },
                    onAuditCampaign = { campaign ->
                        viewModel.selectCampaignForAudit(campaign)
                        selectedTabIndex = 5
                    },
                    onOpenProfile = { showAccountDialog = true },
                    onShareApp = { showShareAppDialog = true }
                )
                1 -> AiStrategistChatScreen(viewModel = viewModel)
                2 -> CommercialHubScreen(viewModel = viewModel)
                3 -> IndustryRadarScreen(
                    viewModel = viewModel,
                    onOpenProfileEditor = { viewModel.openProfileEditor() }
                )
                4 -> PersonaBuilderScreen(viewModel = viewModel)
                5 -> CampaignsScreen(viewModel = viewModel)
                6 -> CopyStudioScreen(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShareAppLinkDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val linkTargets = listOf(
        "Full App" to "",
        "Personas & SWOT" to "?tab=personas",
        "AI Advisor" to "?tab=advisor",
        "Campaigns" to "?tab=campaigns",
        "Macro Economy" to "?tab=economy"
    )
    var selectedTarget by remember { mutableStateOf(linkTargets.first()) }
    val activeShareUrl = "$PUBLIC_SHARE_APP_URL${selectedTarget.second}"

    fun copyShareUrl(url: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("AdVantage Shareable Link", url))
        Toast.makeText(context, "Shareable link copied to clipboard!", Toast.LENGTH_SHORT).show()
    }

    fun launchSystemShareSheet(url: String, sectionName: String) {
        val shareText = buildString {
            appendLine("Explore AdVantage ($sectionName) — Cross-Channel Marketing Intelligence, Target Demographic Personas & 4-Quadrant SWOT Analysis:")
            append(url)
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "AdVantage Marketing Intelligence App")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        val chooser = Intent.createChooser(sendIntent, "Share AdVantage App Link")
        context.startActivity(chooser)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Link,
                    contentDescription = null,
                    tint = CyanAccent,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Share App via Public Link",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextIceWhite
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Anyone with this link can open and access AdVantage directly without needing to sign in:",
                    color = TextMutedSlate,
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp
                )

                Text(
                    text = "CHOOSE DESTINATION TAB LINK:",
                    color = CyanAccent,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    linkTargets.forEach { target ->
                        val isSelected = selectedTarget.first == target.first
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) CyanAccent.copy(alpha = 0.22f) else DarkSlateCard
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) CyanAccent else DarkSlateBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedTarget = target }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = target.first,
                                color = if (isSelected) TextIceWhite else TextMutedSlate,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                // Shareable Link Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkSlateBg)
                        .border(1.dp, CyanAccent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .clickable { copyShareUrl(activeShareUrl) }
                        .padding(10.dp)
                        .testTag("shareable_app_url_box")
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "PUBLIC ACCESS LINK",
                                color = EmeraldGrowth,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "TAP TO COPY",
                                color = CyanAccent,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeShareUrl,
                            color = TextIceWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = { copyShareUrl(activeShareUrl) },
                    colors = ButtonDefaults.buttonColors(containerColor = DarkSlateCard),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("copy_shareable_link_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = "Copy Link",
                        tint = CyanAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy Link", color = CyanAccent, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { launchSystemShareSheet(activeShareUrl, selectedTarget.first) },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("system_share_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "Share via",
                        tint = TextIceWhite,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share via...", color = TextIceWhite, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextMutedSlate)
            }
        },
        containerColor = DarkSlateCardElevated,
        shape = RoundedCornerShape(14.dp)
    )
}

