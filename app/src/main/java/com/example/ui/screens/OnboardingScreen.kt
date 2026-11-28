package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfileEntity
import com.example.ui.theme.DarkSlateBg
import com.example.ui.theme.DarkSlateBorder
import com.example.ui.theme.DarkSlateCard
import com.example.ui.theme.DarkSlateCardElevated
import com.example.ui.theme.ElectricCoral
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.ElectricVioletLight
import com.example.ui.theme.EmeraldGrowth
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.TextIceWhite
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.TextSubtleSlate

data class WorkRoleOption(
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector
)

data class IndustryOption(
    val title: String,
    val subtitle: String,
    val emoji: String
)

data class MissionOption(
    val title: String,
    val subtitle: String,
    val emoji: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialProfile: UserProfileEntity?,
    isEditMode: Boolean = false,
    onDismiss: () -> Unit,
    onCompleteOnboarding: (
        name: String,
        workType: String,
        industry: String,
        mission: String,
        interests: String,
        primaryChannels: String
    ) -> Unit
) {
    var currentStep by remember { mutableIntStateOf(0) }
    val totalSteps = 5

    // Step state values
    var name by remember { mutableStateOf(initialProfile?.userName ?: "") }
    var selectedWorkType by remember {
        mutableStateOf(initialProfile?.workType?.ifEmpty { null } ?: "Freelancer / Consultant")
    }
    var selectedIndustry by remember {
        mutableStateOf(initialProfile?.industry?.ifEmpty { null } ?: "Freelance & Services")
    }
    var customIndustry by remember { mutableStateOf("") }
    var isCustomIndustrySelected by remember { mutableStateOf(false) }

    var selectedMission by remember {
        mutableStateOf(initialProfile?.mission?.ifEmpty { null } ?: "Acquire High-Paying Clients & Retainers")
    }

    val selectedChannels = remember {
        mutableStateListOf<String>().apply {
            val initial = initialProfile?.primaryChannels?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }
            if (!initial.isNullOrEmpty()) {
                addAll(initial)
            } else {
                addAll(listOf("Meta", "TikTok", "Google Ads", "LinkedIn"))
            }
        }
    }

    val selectedInterests = remember {
        mutableStateListOf<String>().apply {
            val initial = initialProfile?.interests?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }
            if (!initial.isNullOrEmpty()) {
                addAll(initial)
            } else {
                addAll(listOf("Audience Psychology", "Video Hook Testing", "CRO & Retainers"))
            }
        }
    }

    // Role options: specifically highlighting Freelancers marketing services vs In-House companies
    val roleOptions = listOf(
        WorkRoleOption(
            title = "Freelancer / Consultant",
            subtitle = "Marketing my own services, consulting expertise, and winning high-ticket client retainers",
            badge = "Self-Marketing",
            icon = Icons.Default.Person
        ),
        WorkRoleOption(
            title = "Company / In-House Marketer",
            subtitle = "Growing our company brand, user acquisition, and optimizing paid ad CAC and blended ROAS",
            badge = "Brand Growth",
            icon = Icons.Default.Business
        ),
        WorkRoleOption(
            title = "Agency Owner / Media Buyer",
            subtitle = "Managing cross-platform ad campaigns and reporting for multiple client accounts",
            badge = "Multi-Client",
            icon = Icons.Default.Work
        ),
        WorkRoleOption(
            title = "Solopreneur / Creator",
            subtitle = "Promoting digital products, paid memberships, personal authority, and direct-response offers",
            badge = "Audience & Offers",
            icon = Icons.Default.Stars
        )
    )

    // Industry options
    val industryOptions = listOf(
        IndustryOption("Freelance & Services", "Consultants, designers, agencies, fractional CMOs, dev shops", "💼"),
        IndustryOption("E-commerce & DTC", "Shopify brands, apparel, consumer goods, Amazon, TikTok Shop", "🛒"),
        IndustryOption("B2B SaaS & Tech", "Software, enterprise apps, developer tools, B2B lead generation", "💻"),
        IndustryOption("Health & Wellness", "Supplements, fitness clinics, personal coaching, telehealth", "🧘"),
        IndustryOption("Education & Coaching", "Online courses, cohort programs, masterminds, books", "🎓"),
        IndustryOption("Creative & Media", "Podcasts, video creators, Substack newsletters, digital publishing", "🎬"),
        IndustryOption("Real Estate & Property", "Realtors, commercial brokerages, residential developments", "🏡"),
        IndustryOption("Finance & FinTech", "Wealth advisory, accounting, investment, legal services", "💳")
    )

    // Mission options
    val missionOptions = listOf(
        MissionOption("Acquire High-Paying Clients & Retainers", "Consistent inbound pipeline & positioning to command $3k-$10k/mo retainers", "🎯"),
        MissionOption("Maximize Blended ROAS & Reduce CPA", "Profitable ad spend scaling across Meta, Google, and TikTok feeds", "📈"),
        MissionOption("Build Authority & Personal Brand", "Establish category leadership, social proof, and organic inbound trust", "👑"),
        MissionOption("Launch & Validate a New Offer", "Fast iteration of creative angles, sales copy, and pricing experiments", "🚀"),
        MissionOption("Defeat Creative Ad Fatigue", "High-retention video hook testing to combat audience burnout", "🛡️")
    )

    val channelOptions = listOf("Meta (FB & IG)", "TikTok Ads", "Google Ads & PMax", "LinkedIn Ads", "YouTube Ads", "Email & CRM")
    val topicOptions = listOf(
        "Video Hook Psychology",
        "Automated Optimization Rules",
        "Audience Persona Modeling",
        "High-Converting Copywriting",
        "UGC Sourcing",
        "CRO & Funnel Diagnostics"
    )

    // Device back button navigation between steps
    BackHandler(enabled = currentStep > 0) {
        currentStep--
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkSlateBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        color = DarkSlateBg
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Navigation & Step Progress Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (currentStep > 0) {
                            IconButton(
                                onClick = { currentStep-- },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = TextIceWhite
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        }

                        Column {
                            Text(
                                text = "STEP ${currentStep + 1} OF $totalSteps",
                                color = ElectricCoral,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = when (currentStep) {
                                    0 -> "Role & Work Style"
                                    1 -> "Primary Industry"
                                    2 -> "Growth Mission"
                                    3 -> "Channels & Focus"
                                    else -> "Launch Workspace"
                                },
                                color = TextIceWhite,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (isEditMode) {
                        IconButton(onClick = onDismiss) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextMutedSlate)
                        }
                    } else {
                        // Quick skip button for first time users who want to jump straight in
                        Text(
                            text = "Skip to feed",
                            color = TextMutedSlate,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable {
                                    onCompleteOnboarding(
                                        name.ifBlank { "Marketer" },
                                        selectedWorkType,
                                        if (isCustomIndustrySelected && customIndustry.isNotBlank()) customIndustry else selectedIndustry,
                                        selectedMission,
                                        selectedInterests.joinToString(", "),
                                        selectedChannels.joinToString(", ")
                                    )
                                }
                                .padding(8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Progress Bar
                LinearProgressIndicator(
                    progress = { (currentStep + 1).toFloat() / totalSteps.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = ElectricCoral,
                    trackColor = DarkSlateCardElevated
                )
            }

            // Step Content Area with smooth animations
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally { width -> width } + fadeIn()).togetherWith(
                                slideOutHorizontally { width -> -width } + fadeOut()
                            )
                        } else {
                            (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(
                                slideOutHorizontally { width -> width } + fadeOut()
                            )
                        }
                    },
                    label = "onboarding_step_transition"
                ) { step ->
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        when (step) {
                            // STEP 1: ROLE & HOW YOU WORK (Freelancer vs Company)
                            0 -> {
                                item {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "How do you work and market yourself?",
                                        color = TextIceWhite,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Black,
                                        lineHeight = 28.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "AdVantage tailors real-world intelligence differently if you market yourself & your services as a freelancer versus driving brand campaigns for a company.",
                                        color = TextMutedSlate,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                }

                                items(roleOptions.size) { index ->
                                    val option = roleOptions[index]
                                    val isSelected = selectedWorkType == option.title

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(
                                                if (isSelected) ElectricViolet.copy(alpha = 0.22f) else DarkSlateCard
                                            )
                                            .border(
                                                width = if (isSelected) 1.5.dp else 1.dp,
                                                color = if (isSelected) ElectricViolet else DarkSlateBorder,
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                            .clickable { selectedWorkType = option.title }
                                            .padding(16.dp)
                                            .testTag("role_option_${option.title.replace(" ", "_").lowercase()}")
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(42.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(
                                                        if (isSelected) ElectricViolet else DarkSlateCardElevated
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = option.icon,
                                                    contentDescription = null,
                                                    tint = if (isSelected) Color.White else ElectricVioletLight,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(14.dp))

                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = option.title,
                                                        color = TextIceWhite,
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(
                                                                if (isSelected) ElectricCoral.copy(alpha = 0.25f) else DarkSlateCardElevated
                                                            )
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = option.badge,
                                                            color = if (isSelected) ElectricCoral else TextSubtleSlate,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = option.subtitle,
                                                    color = TextMutedSlate,
                                                    fontSize = 12.sp,
                                                    lineHeight = 16.sp
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(8.dp))

                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isSelected) ElectricCoral else DarkSlateCardElevated
                                                    )
                                                    .border(
                                                        1.dp,
                                                        if (isSelected) ElectricCoral else DarkSlateBorder,
                                                        CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isSelected) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // STEP 2: PRIMARY INDUSTRY FOCUS
                            1 -> {
                                item {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "What is your primary industry?",
                                        color = TextIceWhite,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Black,
                                        lineHeight = 28.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "We benchmark real-world platform shifts, CPA targets, and algorithm updates for your sector. You can explore all other industries anytime!",
                                        color = TextMutedSlate,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                }

                                items(industryOptions.size) { index ->
                                    val ind = industryOptions[index]
                                    val isSelected = !isCustomIndustrySelected && selectedIndustry == ind.title

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (isSelected) ElectricCoral.copy(alpha = 0.22f) else DarkSlateCard
                                            )
                                            .border(
                                                width = if (isSelected) 1.5.dp else 1.dp,
                                                color = if (isSelected) ElectricCoral else DarkSlateBorder,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable {
                                                isCustomIndustrySelected = false
                                                selectedIndustry = ind.title
                                            }
                                            .padding(14.dp)
                                            .testTag("industry_option_${ind.title.replace(" ", "_").lowercase()}")
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = ind.emoji, fontSize = 22.sp)
                                            Spacer(modifier = Modifier.width(12.dp))

                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = ind.title,
                                                    color = TextIceWhite,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = ind.subtitle,
                                                    color = TextMutedSlate,
                                                    fontSize = 11.sp,
                                                    lineHeight = 15.sp
                                                )
                                            }

                                            if (isSelected) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(22.dp)
                                                        .clip(CircleShape)
                                                        .background(ElectricCoral),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Custom industry option
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (isCustomIndustrySelected) ElectricViolet.copy(alpha = 0.2f) else DarkSlateCard
                                            )
                                            .border(
                                                width = if (isCustomIndustrySelected) 1.5.dp else 1.dp,
                                                color = if (isCustomIndustrySelected) ElectricViolet else DarkSlateBorder,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable { isCustomIndustrySelected = true }
                                            .padding(14.dp)
                                    ) {
                                        Column {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(text = "✨", fontSize = 20.sp)
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Text(
                                                    text = "Other / Custom Niche",
                                                    color = TextIceWhite,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            if (isCustomIndustrySelected) {
                                                Spacer(modifier = Modifier.height(10.dp))
                                                OutlinedTextField(
                                                    value = customIndustry,
                                                    onValueChange = { customIndustry = it },
                                                    placeholder = { Text("e.g. Sustainable Solar, B2B Logistics...") },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("custom_industry_input"),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedTextColor = TextIceWhite,
                                                        unfocusedTextColor = TextIceWhite,
                                                        focusedBorderColor = ElectricViolet,
                                                        unfocusedBorderColor = DarkSlateBorder
                                                    ),
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // STEP 3: GROWTH MISSION & OBJECTIVE
                            2 -> {
                                item {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "What is your #1 priority mission?",
                                        color = TextIceWhite,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Black,
                                        lineHeight = 28.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "We align automated optimization rules, audience persona hooks, and algorithm alerts with this north-star goal.",
                                        color = TextMutedSlate,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                }

                                items(missionOptions.size) { index ->
                                    val mis = missionOptions[index]
                                    val isSelected = selectedMission == mis.title

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (isSelected) EmeraldGrowth.copy(alpha = 0.2f) else DarkSlateCard
                                            )
                                            .border(
                                                width = if (isSelected) 1.5.dp else 1.dp,
                                                color = if (isSelected) EmeraldGrowth else DarkSlateBorder,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable { selectedMission = mis.title }
                                            .padding(14.dp)
                                            .testTag("mission_option_${mis.title.replace(" ", "_").lowercase()}")
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = mis.emoji, fontSize = 22.sp)
                                            Spacer(modifier = Modifier.width(12.dp))

                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = mis.title,
                                                    color = TextIceWhite,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = mis.subtitle,
                                                    color = TextMutedSlate,
                                                    fontSize = 11.sp,
                                                    lineHeight = 15.sp
                                                )
                                            }

                                            if (isSelected) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(22.dp)
                                                        .clip(CircleShape)
                                                        .background(EmeraldGrowth),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // STEP 4: CHANNELS & INTERESTS
                            3 -> {
                                item {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "What channels & topics interest you?",
                                        color = TextIceWhite,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Black,
                                        lineHeight = 28.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Select all ad platforms and marketing frameworks you want active in your intelligence workspace.",
                                        color = TextMutedSlate,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))

                                    Text(
                                        text = "PRIMARY PLATFORMS",
                                        color = ElectricVioletLight,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        channelOptions.forEach { ch ->
                                            val isSelected = selectedChannels.contains(ch)
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(
                                                        if (isSelected) SunsetAmber.copy(alpha = 0.25f) else DarkSlateCard
                                                    )
                                                    .border(
                                                        1.dp,
                                                        if (isSelected) SunsetAmber else DarkSlateBorder,
                                                        RoundedCornerShape(10.dp)
                                                    )
                                                    .clickable {
                                                        if (isSelected) selectedChannels.remove(ch) else selectedChannels.add(ch)
                                                    }
                                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    if (isSelected) {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = null,
                                                            tint = SunsetAmber,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                    }
                                                    Text(
                                                        text = ch,
                                                        color = if (isSelected) TextIceWhite else TextMutedSlate,
                                                        fontSize = 12.sp,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(20.dp))

                                    Text(
                                        text = "GROWTH TOPICS & STRATEGIES",
                                        color = ElectricCoral,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        topicOptions.forEach { topic ->
                                            val isSelected = selectedInterests.contains(topic)
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(
                                                        if (isSelected) ElectricViolet.copy(alpha = 0.25f) else DarkSlateCard
                                                    )
                                                    .border(
                                                        1.dp,
                                                        if (isSelected) ElectricViolet else DarkSlateBorder,
                                                        RoundedCornerShape(10.dp)
                                                    )
                                                    .clickable {
                                                        if (isSelected) selectedInterests.remove(topic) else selectedInterests.add(topic)
                                                    }
                                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    if (isSelected) {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = null,
                                                            tint = ElectricVioletLight,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                    }
                                                    Text(
                                                        text = topic,
                                                        color = if (isSelected) TextIceWhite else TextMutedSlate,
                                                        fontSize = 12.sp,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // STEP 5: NAME & WORKSPACE LAUNCH
                            4 -> {
                                item {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Ready to launch your marketing engine!",
                                        color = TextIceWhite,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Black,
                                        lineHeight = 28.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Enter your name or business name to personalize your diagnostic reports and AI workspaces.",
                                        color = TextMutedSlate,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))

                                    Text(
                                        text = "YOUR NAME OR BRAND",
                                        color = ElectricVioletLight,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedTextField(
                                        value = name,
                                        onValueChange = { name = it },
                                        placeholder = { Text("e.g. Alex Carter, Growth Studio, or Modern Goods") },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("onboarding_name_input"),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = TextIceWhite,
                                            unfocusedTextColor = TextIceWhite,
                                            focusedBorderColor = ElectricViolet,
                                            unfocusedBorderColor = DarkSlateBorder
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    )

                                    Spacer(modifier = Modifier.height(18.dp))

                                    // Profile Recap Box
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(
                                                        Color(0xFF1E1738),
                                                        Color(0xFF131A2F)
                                                    )
                                                )
                                            )
                                            .border(1.dp, ElectricViolet.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                            .padding(16.dp)
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(32.dp)
                                                        .clip(CircleShape)
                                                        .background(ElectricCoral.copy(alpha = 0.2f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.RocketLaunch,
                                                        contentDescription = null,
                                                        tint = ElectricCoral,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = "TAILORED WORKSPACE CONFIGURATION",
                                                    color = TextIceWhite,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    letterSpacing = 0.5.sp
                                                )
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("Role Style:", color = TextMutedSlate, fontSize = 12.sp)
                                                Text(selectedWorkType, color = ElectricVioletLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                val effectiveInd = if (isCustomIndustrySelected && customIndustry.isNotBlank()) customIndustry else selectedIndustry
                                                Text("Primary Industry:", color = TextMutedSlate, fontSize = 12.sp)
                                                Text(effectiveInd, color = ElectricCoral, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text("Core Mission:", color = TextMutedSlate, fontSize = 12.sp)
                                                Text(
                                                    text = selectedMission,
                                                    color = EmeraldGrowth,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(2.dp))

                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(DarkSlateCardElevated)
                                                    .padding(10.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Default.Radar,
                                                        contentDescription = null,
                                                        tint = ElectricCoral,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = "Next: You'll immediately see real-world updates in your industry, plus full access to explore other industries.",
                                                        color = TextIceWhite,
                                                        fontSize = 11.sp,
                                                        lineHeight = 15.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }

            // Bottom Sticky Navigation Bar
            Surface(
                color = DarkSlateCard,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(width = 0.5.dp, color = DarkSlateBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStep > 0) {
                        OutlinedButton(
                            onClick = { currentStep-- },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextIceWhite),
                            border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.linearGradient(listOf(DarkSlateBorder, DarkSlateBorder))),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Back", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    if (currentStep < totalSteps - 1) {
                        Button(
                            onClick = { currentStep++ },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("onboarding_continue_button")
                        ) {
                            Text("Continue", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Color.White
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                val finalIndustry = if (isCustomIndustrySelected && customIndustry.isNotBlank()) {
                                    customIndustry
                                } else {
                                    selectedIndustry
                                }
                                onCompleteOnboarding(
                                    name.ifBlank { "Marketer" },
                                    selectedWorkType,
                                    finalIndustry,
                                    selectedMission,
                                    selectedInterests.joinToString(", "),
                                    selectedChannels.joinToString(", ")
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCoral),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("submit_onboarding_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.RocketLaunch,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "View Real-World Updates",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
