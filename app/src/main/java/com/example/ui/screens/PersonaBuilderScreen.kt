package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.AudiencePersonaResult
import com.example.data.model.AudiencePersonaEntity
import com.example.ui.AiTaskState
import com.example.ui.MarketingViewModel
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiLoadingIndicator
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

import androidx.compose.material.icons.filled.Shield
import com.example.ui.components.ASSIGNABLE_DEMOGRAPHIC_CATEGORIES
import com.example.ui.components.AudiencePersonaDemographicsCategorizer
import com.example.ui.components.SwotAnalysisStudioSection
import com.example.ui.theme.CyanAccent

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PersonaBuilderScreen(
    viewModel: MarketingViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val personaAiState by viewModel.personaAiState.collectAsState()
    val filteredPersonas by viewModel.filteredPersonas.collectAsState()
    val selectedDemographicCategory by viewModel.selectedDemographicCategory.collectAsState()
    val swotAnalyses by viewModel.swotAnalyses.collectAsState()
    val swotAiState by viewModel.swotAiState.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    var studioSection by remember { mutableStateOf("PERSONAS") } // "PERSONAS" or "SWOT"
    var activeTab by remember { mutableStateOf("ONBOARDING") } // "ONBOARDING" or "CUSTOM"
    var showPrivacyModal by remember { mutableStateOf(false) }

    // Onboarding-based persona focus refinement
    var onboardingFocus by remember { mutableStateOf("") }

    // Custom form inputs
    var productNiche by remember { mutableStateOf("Enterprise B2B Analytics Platform") }
    var targetGoal by remember { mutableStateOf("Scale Purchases") }
    var pricePoint by remember { mutableStateOf("Mid-Market ($149)") }
    var keyDifferentiator by remember { mutableStateOf("Real-time behavioral cohort tracking with 15% ROAS lift guarantee") }

    val presetNiches = listOf(
        "B2B AI Productivity Suite",
        "Clean DTC Fitness Apparel",
        "Organic Skincare Routine",
        "Freelance Growth Agency",
        "Specialty Coffee Subscription"
    )

    val goalOptions = listOf("Scale Purchases", "Lower CPA", "Lead Gen", "App Installs")

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "$label copied to clipboard!", Toast.LENGTH_SHORT).show()
    }

    if (showPrivacyModal) {
        PrivacyAndScientificStandardsDialog(onDismiss = { showPrivacyModal = false })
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
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ElectricCoral.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (studioSection == "PERSONAS") Icons.Default.People else Icons.Default.Shield,
                            contentDescription = null,
                            tint = if (studioSection == "PERSONAS") ElectricCoral else EmeraldGrowth,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Personas & SWOT Strategy Hub",
                            color = TextIceWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Target demographic categorization & 4-quadrant SWOT intelligence",
                            color = TextMutedSlate,
                            fontSize = 10.5.sp
                        )
                    }
                }

                IconButton(
                    onClick = { showPrivacyModal = true },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Privacy & Scientific Standards",
                        tint = EmeraldGrowth,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Top-level Studio Switcher: Target Personas & Demographics vs. SWOT Analysis
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(DarkSlateCard)
                    .border(1.dp, DarkSlateBorder, RoundedCornerShape(10.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (studioSection == "PERSONAS") ElectricCoral.copy(alpha = 0.22f) else Color.Transparent
                        )
                        .border(
                            1.dp,
                            if (studioSection == "PERSONAS") ElectricCoral else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { studioSection = "PERSONAS" }
                        .padding(vertical = 8.dp)
                        .testTag("studio_tab_personas"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.People,
                            contentDescription = null,
                            tint = if (studioSection == "PERSONAS") ElectricCoral else TextMutedSlate,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Audience Personas",
                            color = if (studioSection == "PERSONAS") TextIceWhite else TextMutedSlate,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (studioSection == "SWOT") EmeraldGrowth.copy(alpha = 0.22f) else Color.Transparent
                        )
                        .border(
                            1.dp,
                            if (studioSection == "SWOT") EmeraldGrowth else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { studioSection = "SWOT" }
                        .padding(vertical = 8.dp)
                        .testTag("studio_tab_swot"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = if (studioSection == "SWOT") EmeraldGrowth else TextMutedSlate,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "SWOT Analysis (${swotAnalyses.size})",
                            color = if (studioSection == "SWOT") TextIceWhite else TextMutedSlate,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (studioSection == "SWOT") {
            item {
                SwotAnalysisStudioSection(
                    userBusinessName = userProfile?.userName?.ifBlank { "AdVantage Growth Practice" } ?: "AdVantage Growth Practice",
                    userIndustry = userProfile?.industry?.ifBlank { "Direct Response E-Commerce & SaaS" } ?: "Direct Response E-Commerce & SaaS",
                    userMission = userProfile?.mission?.ifBlank { "Full-Funnel Paid Acquisition, Video Hooks & Attribution" } ?: "Full-Funnel Paid Acquisition, Video Hooks & Attribution",
                    swotAiState = swotAiState,
                    savedSwotList = swotAnalyses,
                    onGenerateAiSwot = { businessName, industry, competitiveFocus ->
                        viewModel.generateSwotAnalysis(
                            businessName = businessName,
                            industry = industry,
                            competitiveFocus = competitiveFocus
                        )
                    },
                    onSaveAiSwot = { result ->
                        viewModel.saveGeneratedSwotAnalysis(result)
                    },
                    onSaveCustomSwot = { businessName, industry, competitiveFocus, strengths, weaknesses, opportunities, threats, strategicActionPlan, overallPositionScore ->
                        viewModel.saveCustomSwotAnalysis(
                            businessName = businessName,
                            industry = industry,
                            competitiveFocus = competitiveFocus,
                            strengths = strengths,
                            weaknesses = weaknesses,
                            opportunities = opportunities,
                            threats = threats,
                            strategicActionPlan = strategicActionPlan,
                            overallPositionScore = overallPositionScore
                        )
                    },
                    onDeleteSwot = { swot -> viewModel.deleteSwotAnalysis(swot) },
                    onCopyText = { label, text -> copyToClipboard(label, text) }
                )
            }
        } else {
            // Mode Switcher Tabs for AI Synthesis
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkSlateCardElevated)
                        .border(1.dp, DarkSlateBorder, RoundedCornerShape(10.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (activeTab == "ONBOARDING") ElectricViolet else Color.Transparent)
                            .clickable { activeTab = "ONBOARDING" }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (activeTab == "ONBOARDING") Color.White else TextMutedSlate,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "From Onboarding",
                                color = if (activeTab == "ONBOARDING") Color.White else TextMutedSlate,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (activeTab == "CUSTOM") ElectricViolet else Color.Transparent)
                            .clickable { activeTab = "CUSTOM" }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = if (activeTab == "CUSTOM") Color.White else TextMutedSlate,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Custom Offering",
                                color = if (activeTab == "CUSTOM") Color.White else TextMutedSlate,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Onboarding Persona Generation Component
            if (activeTab == "ONBOARDING") {
                item {
                    OnboardingPersonaGeneratorComponent(
                        userIndustry = userProfile?.industry?.ifBlank { "Freelance & Services" } ?: "Freelance & Services",
                        userMission = userProfile?.mission?.ifBlank { "Scale client acquisition and build retainers" } ?: "Scale client acquisition and build retainers",
                        userWorkType = userProfile?.workType?.ifBlank { "Freelancer / Consultant" } ?: "Freelancer / Consultant",
                        userChannels = userProfile?.primaryChannels?.ifBlank { "Meta, Google, TikTok" } ?: "Meta, Google, TikTok",
                        focusInput = onboardingFocus,
                        onFocusChange = { onboardingFocus = it },
                        onGenerate = {
                            viewModel.generatePersonaFromOnboarding(customFocus = onboardingFocus.trim())
                        },
                        onLearnPrivacy = { showPrivacyModal = true }
                    )
                }
            } else {
                // Manual Custom Formulation Card
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(DarkSlateCard)
                            .border(1.dp, DarkSlateBorder, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "1. TARGET NICHE OR PRODUCT",
                                color = ElectricVioletLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            OutlinedTextField(
                                value = productNiche,
                                onValueChange = { productNiche = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("persona_niche_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ElectricViolet,
                                    unfocusedBorderColor = DarkSlateBorder,
                                    focusedTextColor = TextIceWhite,
                                    unfocusedTextColor = TextIceWhite,
                                    focusedContainerColor = DarkSlateCardElevated,
                                    unfocusedContainerColor = DarkSlateCardElevated
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                presetNiches.forEach { preset ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (productNiche == preset) ElectricViolet.copy(alpha = 0.3f) else DarkSlateCardElevated
                                            )
                                            .border(
                                                1.dp,
                                                if (productNiche == preset) ElectricViolet else DarkSlateBorder,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable { productNiche = preset }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = preset,
                                            color = if (productNiche == preset) TextIceWhite else TextMutedSlate,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "2. CONVERSION OBJECTIVE",
                                color = ElectricVioletLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                goalOptions.forEach { goal ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (targetGoal == goal) ElectricCoral.copy(alpha = 0.25f) else DarkSlateCardElevated
                                            )
                                            .border(
                                                1.dp,
                                                if (targetGoal == goal) ElectricCoral else DarkSlateBorder,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable { targetGoal = goal }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = goal,
                                            color = if (targetGoal == goal) TextIceWhite else TextMutedSlate,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "3. CORE DIFFERENTIATOR",
                                color = ElectricVioletLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = keyDifferentiator,
                                onValueChange = { keyDifferentiator = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("persona_differentiator_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ElectricViolet,
                                    unfocusedBorderColor = DarkSlateBorder,
                                    focusedTextColor = TextIceWhite,
                                    unfocusedTextColor = TextIceWhite,
                                    focusedContainerColor = DarkSlateCardElevated,
                                    unfocusedContainerColor = DarkSlateCardElevated
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            Button(
                                onClick = {
                                    if (productNiche.isNotBlank()) {
                                        viewModel.generatePersona(
                                            niche = productNiche.trim(),
                                            goal = targetGoal,
                                            price = pricePoint,
                                            differentiator = keyDifferentiator.trim()
                                        )
                                    }
                                },
                                enabled = productNiche.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElectricViolet,
                                    disabledContainerColor = DarkSlateCardElevated
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("generate_persona_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Synthesize Evidence-Based Persona",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // AI Generation Output / Loading / Error
            when (val state = personaAiState) {
                is AiTaskState.Loading -> {
                    item {
                        AiLoadingIndicator(
                            message = "Synthesizing evidence-based buyer psychology, statistical benchmarks, and behavioral models..."
                        )
                    }
                }
                is AiTaskState.Error -> {
                    item {
                        AiErrorBanner(message = state.message)
                    }
                }
                is AiTaskState.Success -> {
                    item {
                        val activeIndustry = userProfile?.industry ?: "Target Industry"
                        val activeMission = userProfile?.mission ?: ""
                        val activeRole = userProfile?.workType ?: ""

                        PersonaDossierCard(
                            niche = if (activeTab == "ONBOARDING") "$activeIndustry • $activeRole" else productNiche,
                            result = state.data,
                            industry = activeIndustry,
                            mission = activeMission,
                            workType = activeRole,
                            onSave = { overrideCategory ->
                                viewModel.saveGeneratedPersona(
                                    niche = if (activeTab == "ONBOARDING") "$activeIndustry • $activeRole" else productNiche,
                                    result = state.data,
                                    industry = activeIndustry,
                                    mission = activeMission,
                                    workType = activeRole,
                                    demographicCategoryOverride = overrideCategory
                                )
                            },
                            onCopyHook = { label, text -> copyToClipboard(label, text) }
                        )
                    }
                }
                is AiTaskState.Idle -> Unit
            }

            // Dedicated Composable for Defining, Categorizing & Displaying User Audience Personas by Target Demographics
            item {
                AudiencePersonaDemographicsCategorizer(
                    personas = filteredPersonas,
                    selectedCategory = selectedDemographicCategory,
                    onSelectCategory = { category ->
                        viewModel.setDemographicCategoryFilter(category)
                    },
                    onSaveCustomPersona = { title, niche, demographicCategory, ageGroup, incomeBracket, locationRegion, buyingIntentStage, demographicsSummary, psychographics, corePainPoints, deepDesires, primaryObjections, metaHook, tikTokHook, googleSearchHook ->
                        viewModel.saveCustomDefinedPersona(
                            title = title,
                            niche = niche,
                            demographicCategory = demographicCategory,
                            ageGroup = ageGroup,
                            incomeBracket = incomeBracket,
                            locationRegion = locationRegion,
                            buyingIntentStage = buyingIntentStage,
                            demographicsSummary = demographicsSummary,
                            psychographics = psychographics,
                            corePainPoints = corePainPoints,
                            deepDesires = deepDesires,
                            primaryObjections = primaryObjections,
                            metaHook = metaHook,
                            tikTokHook = tikTokHook,
                            googleSearchHook = googleSearchHook
                        )
                    },
                    onUpdateCategory = { persona, newCategory ->
                        viewModel.updatePersonaDemographicCategory(persona, newCategory)
                    },
                    onDeletePersona = { persona ->
                        viewModel.deletePersona(persona)
                    },
                    onCopyHook = { label, text ->
                        copyToClipboard(label, text)
                    }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun OnboardingPersonaGeneratorComponent(
    userIndustry: String,
    userMission: String,
    userWorkType: String,
    userChannels: String,
    focusInput: String,
    onFocusChange: (String) -> Unit,
    onGenerate: () -> Unit,
    onLearnPrivacy: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF23173D),
                        Color(0xFF141933)
                    )
                )
            )
            .border(1.dp, ElectricViolet.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
            .padding(12.dp)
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
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ElectricViolet.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = ElectricVioletLight,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ONBOARDING MISSION & INDUSTRY",
                        color = ElectricVioletLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(EmeraldGrowth.copy(alpha = 0.15f))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "READY",
                        color = EmeraldGrowth,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Badges showing collected onboarding profile data
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ProfileDataPill(
                    label = "Industry",
                    value = userIndustry,
                    accent = ElectricCoral,
                    modifier = Modifier.weight(1f)
                )
                ProfileDataPill(
                    label = "Role",
                    value = userWorkType,
                    accent = SunsetAmber,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Mission Statement Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(DarkSlateCardElevated)
                    .border(1.dp, DarkSlateBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Column {
                    Text(
                        text = "Core Mission Collected:",
                        color = TextMutedSlate,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "\"$userMission\"",
                        color = TextIceWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Privacy, Unbiased, and Statistical Standards Guarantee Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0F1E24))
                    .border(1.dp, EmeraldGrowth.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .clickable { onLearnPrivacy() }
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = EmeraldGrowth,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Private • Unbiased • Scientific & Statistical",
                            color = EmeraldGrowth,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Aggregated cognitive modeling with peer-reviewed source citations",
                            color = TextMutedSlate,
                            fontSize = 10.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Details",
                        tint = EmeraldGrowth,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Optional Focus Refinement Field
            Text(
                text = "SPECIFIC PRODUCT FOCUS / ANGLE (OPTIONAL)",
                color = TextMutedSlate,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = focusInput,
                onValueChange = onFocusChange,
                placeholder = {
                    Text(
                        text = "e.g. High-ticket retainers, enterprise SaaS, DTC sustainable fashion...",
                        color = TextSubtleSlate,
                        fontSize = 11.sp
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_persona_focus_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricViolet,
                    unfocusedBorderColor = DarkSlateBorder,
                    focusedTextColor = TextIceWhite,
                    unfocusedTextColor = TextIceWhite,
                    focusedContainerColor = DarkSlateCardElevated,
                    unfocusedContainerColor = DarkSlateCardElevated
                ),
                shape = RoundedCornerShape(10.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onGenerate,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricViolet
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("generate_onboarding_persona_button")
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Generate Evidence-Based Persona for $userIndustry",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun ProfileDataPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(DarkSlateCardElevated)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Column {
            Text(
                text = label.uppercase(),
                color = accent,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = value,
                color = TextIceWhite,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PersonaDossierCard(
    niche: String,
    result: AudiencePersonaResult,
    industry: String = "",
    mission: String = "",
    workType: String = "",
    onSave: (String) -> Unit,
    onCopyHook: (String, String) -> Unit
) {
    var isSaved by remember { mutableStateOf(false) }
    var chosenCategory by remember(result.demographicCategory) {
        mutableStateOf(
            result.demographicCategory.takeIf { it.isNotBlank() }
                ?: ASSIGNABLE_DEMOGRAPHIC_CATEGORIES.first()
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF1B1B36),
                        Color(0xFF141829)
                    )
                )
            )
            .border(1.dp, ElectricViolet.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(ElectricViolet.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = null,
                            tint = ElectricVioletLight,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = result.personaTitle,
                            color = TextIceWhite,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = niche,
                            color = ElectricCoral,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Button(
                    onClick = {
                        if (!isSaved) {
                            onSave(chosenCategory)
                            isSaved = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSaved) EmeraldGrowth.copy(alpha = 0.2f) else ElectricViolet
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("save_persona_button")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = null,
                        tint = if (isSaved) EmeraldGrowth else Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isSaved) "Saved" else "Save",
                        color = if (isSaved) EmeraldGrowth else Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Target Demographic Category Assignment for Saving
            Text(
                text = "CATEGORIZE TARGET DEMOGRAPHIC SEGMENT:",
                color = CyanAccent,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ASSIGNABLE_DEMOGRAPHIC_CATEGORIES.forEach { cat ->
                    val selected = chosenCategory.equals(cat, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CyanAccent.copy(alpha = 0.22f) else DarkSlateCardElevated)
                            .border(1.dp, if (selected) CyanAccent else DarkSlateBorder, RoundedCornerShape(8.dp))
                            .clickable { chosenCategory = cat }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = cat,
                            color = if (selected) CyanAccent else TextMutedSlate,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Scientific & Statistical Callouts (Standout Feature)
            if (result.statisticalData.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF13222E))
                        .border(1.dp, TikTokCyan.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = null,
                                tint = TikTokCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "STATISTICAL & EMPIRICAL BENCHMARKS",
                                color = TikTokCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = result.statisticalData,
                            color = TextIceWhite,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (result.scientificFramework.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF241A30))
                        .border(1.dp, ElectricVioletLight.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Science,
                                contentDescription = null,
                                tint = ElectricVioletLight,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "BEHAVIORAL SCIENCE FRAMEWORK",
                                color = ElectricVioletLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = result.scientificFramework,
                            color = TextIceWhite,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (result.sourceMaterial.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF281F1A))
                        .border(1.dp, SunsetAmber.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = SunsetAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "RESEARCH SOURCE MATERIAL & CITATIONS",
                                color = SunsetAmber,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = result.sourceMaterial,
                            color = TextIceWhite,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Privacy & Ethics Verification Notice
            if (result.privacyAndEthicsNote.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkSlateCardElevated)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldGrowth,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = result.privacyAndEthicsNote,
                        color = TextMutedSlate,
                        fontSize = 10.sp,
                        lineHeight = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Demographics & Psychographics
            SectionBlock(title = "DEMOGRAPHICS (AGGREGATED & QUANTIFIED)", content = result.demographics, color = SunsetAmber)
            Spacer(modifier = Modifier.height(10.dp))
            SectionBlock(title = "PSYCHOGRAPHIC IDENTITY DRIVERS", content = result.psychographics, color = ElectricVioletLight)
            Spacer(modifier = Modifier.height(10.dp))

            // Burning Pain Points & Deep Desires
            SectionBlock(title = "CORE OPERATIONAL PAIN POINTS", content = result.corePainPoints, color = ElectricCoral)
            Spacer(modifier = Modifier.height(10.dp))
            SectionBlock(title = "DEEP ASPIRATIONAL TRANSFORMATION", content = result.deepDesires, color = EmeraldGrowth)
            Spacer(modifier = Modifier.height(10.dp))
            SectionBlock(title = "PURCHASE OBJECTIONS & RISK AVERSION", content = result.primaryObjections, color = SunsetAmber)

            Spacer(modifier = Modifier.height(16.dp))

            // Cross-channel hooks
            Text(
                text = "TAILORED CROSS-CHANNEL HOOK ANGLES",
                color = ElectricCoral,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            HookAngleCard(
                channel = "Meta Ads (Direct Response)",
                hookText = result.metaHook,
                color = MetaBlue,
                onCopy = { onCopyHook("Meta Hook", result.metaHook) }
            )
            Spacer(modifier = Modifier.height(8.dp))

            HookAngleCard(
                channel = "TikTok 3s Scroll Stopper",
                hookText = result.tikTokHook,
                color = TikTokCyan,
                onCopy = { onCopyHook("TikTok Hook", result.tikTokHook) }
            )
            Spacer(modifier = Modifier.height(8.dp))

            HookAngleCard(
                channel = "Google High-Intent Search",
                hookText = result.googleSearchHook,
                color = GoogleYellow,
                onCopy = { onCopyHook("Google Hook", result.googleSearchHook) }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Engagement Playbook
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSlateCardElevated)
                    .border(1.dp, EmeraldGrowth.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = EmeraldGrowth,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "AUTOMATED ENGAGEMENT PLAYBOOK",
                            color = EmeraldGrowth,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = result.engagementPlaybook,
                        color = TextIceWhite,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SectionBlock(title: String, content: String, color: Color) {
    Column {
        Text(
            text = title,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = content,
            color = TextIceWhite,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
    }
}

@Composable
fun HookAngleCard(
    channel: String,
    hookText: String,
    color: Color,
    onCopy: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkSlateCardElevated)
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = channel,
                    color = color,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "\"$hookText\"",
                    color = TextIceWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            IconButton(onClick = onCopy, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy Hook",
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun SavedPersonaCard(
    persona: AudiencePersonaEntity,
    onDelete: () -> Unit,
    onCopyHook: (String, String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = persona.title,
                        color = TextIceWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = persona.niche,
                        color = ElectricVioletLight,
                        fontSize = 12.sp
                    )
                    if (persona.industry.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(ElectricCoral.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(persona.industry, color = ElectricCoral, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                            if (persona.workType.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(SunsetAmber.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(persona.workType, color = SunsetAmber, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = ElectricCoral,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = { expanded = !expanded }, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Expand",
                            tint = TextMutedSlate,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))

                if (persona.statisticalData.isNotBlank()) {
                    SectionBlock(
                        title = "STATISTICAL BENCHMARKS",
                        content = persona.statisticalData,
                        color = TikTokCyan
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (persona.scientificFramework.isNotBlank()) {
                    SectionBlock(
                        title = "SCIENTIFIC FRAMEWORK",
                        content = persona.scientificFramework,
                        color = ElectricVioletLight
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (persona.sourceMaterial.isNotBlank()) {
                    SectionBlock(
                        title = "SOURCE MATERIAL",
                        content = persona.sourceMaterial,
                        color = SunsetAmber
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                SectionBlock(title = "CORE PAIN POINTS", content = persona.corePainPoints, color = ElectricCoral)
                Spacer(modifier = Modifier.height(8.dp))
                SectionBlock(title = "PRIMARY OBJECTIONS", content = persona.primaryObjections, color = SunsetAmber)
                Spacer(modifier = Modifier.height(10.dp))

                HookAngleCard(
                    channel = "Meta Hook",
                    hookText = persona.metaHook,
                    color = MetaBlue,
                    onCopy = { onCopyHook("Meta Hook", persona.metaHook) }
                )
                Spacer(modifier = Modifier.height(6.dp))
                HookAngleCard(
                    channel = "TikTok Hook",
                    hookText = persona.tikTokHook,
                    color = TikTokCyan,
                    onCopy = { onCopyHook("TikTok Hook", persona.tikTokHook) }
                )
            }
        }
    }
}

@Composable
fun PrivacyAndScientificStandardsDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = EmeraldGrowth,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Data Privacy & Scientific Rigor",
                    color = TextIceWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                StandardItem(
                    title = "🔒 Strict On-Device Privacy",
                    body = "Your mission, industry, and marketing data are persisted locally on your device in encrypted SQLite tables. No personal identity data is sold, harvested, or shared with data brokers."
                )
                StandardItem(
                    title = "⚖️ Unbiased Cognitive Modeling",
                    body = "Personas are formulated using objective behavioral economics and consumer utility models. Demographic stereotyping and racial or cultural bias are strictly prohibited by algorithmic system constraints."
                )
                StandardItem(
                    title = "📊 Statistical & Scientific Evidence",
                    body = "Whenever market benchmarks, conversion rates, or decision cycles are discussed, quantitative data is provided and anchored in respected sources (Meta Benchmarks, Harvard Business Review, Gartner, Journal of Consumer Research)."
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got It", color = EmeraldGrowth, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = DarkSlateCard,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
private fun StandardItem(title: String, body: String) {
    Column {
        Text(text = title, color = EmeraldGrowth, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = body, color = TextMutedSlate, fontSize = 11.sp, lineHeight = 15.sp)
    }
}
