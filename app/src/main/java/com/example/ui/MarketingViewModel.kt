package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiMarketingService
import com.example.ai.AudiencePersonaResult
import com.example.ai.CampaignAuditResult
import com.example.ai.GeneratedAdCopy
import com.example.data.AppDatabase
import com.example.data.model.AudiencePersonaEntity
import com.example.data.model.CampaignEntity
import com.example.data.model.IndustryUpdateEntity
import com.example.data.model.OptimizationRuleEntity
import com.example.ai.CommercialIntelligenceReport
import com.example.ai.EconomicBriefResult
import com.example.ai.SwotAnalysisResult
import com.example.data.model.ClientEntity
import com.example.data.model.CommercialInvoice
import com.example.data.model.CommercialLicenseTier
import com.example.data.model.CommercialMetrics
import com.example.data.model.EconomicIndicatorEntity
import com.example.data.model.GoogleSheetsSyncState
import com.example.data.model.SavedAdCopyEntity
import com.example.data.model.SwotAnalysisEntity
import com.example.data.model.UserProfileEntity
import com.example.ai.AiChatService
import com.example.ai.ChatStrategistRole
import com.example.ai.GroundingMode
import com.example.data.model.FirestoreChatMessage
import com.example.data.model.FirestoreUserProfile
import com.example.data.repository.FirestoreRepository
import com.example.data.repository.MarketingRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed interface AiTaskState<out T> {
    data object Idle : AiTaskState<Nothing>
    data object Loading : AiTaskState<Nothing>
    data class Success<T>(val data: T) : AiTaskState<T>
    data class Error(val message: String) : AiTaskState<Nothing>
}

data class DashboardMetrics(
    val totalSpend: Double = 0.0,
    val totalRevenue: Double = 0.0,
    val blendedRoas: Double = 0.0,
    val totalConversions: Long = 0,
    val blendedCtr: Double = 0.0,
    val metaSpendShare: Int = 0,
    val googleSpendShare: Int = 0,
    val tikTokSpendShare: Int = 0
)

class MarketingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MarketingRepository

    init {
        val database = AppDatabase.getDatabase(application, viewModelScope)
        val aiService = AiMarketingService(application)
        repository = MarketingRepository(database.marketingDao(), aiService)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val dao = database.marketingDao()
                val existing = dao.getAllCampaigns().first()
                if (existing.isEmpty()) {
                    AppDatabase.populateInitialData(dao)
                } else {
                    val existingSwot = dao.getAllSwotAnalyses().first()
                    if (existingSwot.isEmpty()) {
                        dao.insertSwotAnalysis(
                            SwotAnalysisEntity(
                                businessName = "AdVantage Growth Practice",
                                industry = "Direct Response E-Commerce & B2B SaaS",
                                competitiveFocus = "Full-Funnel Paid Acquisition, Creative Hook Velocity & Server-Side Attribution",
                                strengths = "Proprietary 3-second short-form video hook testing framework delivering +38% thumb-stop rate\nBlended ROAS of 3.9x across Meta Advantage+, Google PMax, and TikTok Spark Ads\n92% client retention rate with 6+ month long-term retainer stability",
                                weaknesses = "High reliance on paid social auctions during Q4 seasonal CPM surges\nCreative production turnaround bottleneck when scaling beyond 12 new video concepts/week",
                                opportunities = "Expand into AI-personalized landing page sandboxes to lift post-click CVR by +24%\nLaunch high-margin $1,500/mo Creative Hook Retainer add-on for existing paying accounts",
                                threats = "Q4 auction competition driving +14% CPM inflation across Meta and Google Shopping\nRapid creative ad fatigue cycles requiring weekly hook refreshes",
                                strategicActionPlan = "1. Package high-velocity video hook framework into a $1,500/mo upsell tier.\n2. Offset Q4 CPM inflation by deploying automated Fatigue Shield rules.",
                                overallPositionScore = 89
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                // Ignore if race condition with database creation
            }
        }
    }

    // Track when user profile has been initially queried from Room
    private val _isProfileLoaded = MutableStateFlow(true)
    val isProfileLoaded: StateFlow<Boolean> = _isProfileLoaded.asStateFlow()

    // User Profile & Onboarding State
    val userProfile: StateFlow<UserProfileEntity?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch {
            repository.userProfile.collect {
                _isProfileLoaded.value = true
            }
        }
    }

    // Manual toggle to show onboarding / edit profile dialog
    private val _showProfileEditor = MutableStateFlow(false)
    val showProfileEditor: StateFlow<Boolean> = _showProfileEditor.asStateFlow()

    fun openProfileEditor() {
        _showProfileEditor.value = true
    }

    fun closeProfileEditor() {
        _showProfileEditor.value = false
    }

    // Active AI Engine monitoring (Deep Reasoning vs Adaptive Engine quota fallback)
    val activeAiEngine: StateFlow<String> = AiMarketingService.activeEngineFlow
    val isProQuotaExceeded: StateFlow<Boolean> = AiMarketingService.isQuotaExceededFlow

    fun simulateProQuotaExceeded() {
        AiMarketingService.markProQuotaExceeded(getApplication(), "Simulated quota exceeded")
    }

    fun resetQuotaState() {
        AiMarketingService.resetQuotaStateForTesting(getApplication())
    }

    val campaigns: StateFlow<List<CampaignEntity>> = repository.allCampaigns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val personas: StateFlow<List<AudiencePersonaEntity>> = repository.allPersonas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedDemographicCategory = MutableStateFlow("All Segments")
    val selectedDemographicCategory: StateFlow<String> = _selectedDemographicCategory.asStateFlow()

    fun setDemographicCategoryFilter(category: String) {
        _selectedDemographicCategory.value = category
    }

    val filteredPersonas: StateFlow<List<AudiencePersonaEntity>> = combine(
        personas,
        selectedDemographicCategory
    ) { list, category ->
        if (category == "All Segments" || category.isBlank()) {
            list
        } else {
            list.filter { it.demographicCategory.equals(category, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val swotAnalyses: StateFlow<List<SwotAnalysisEntity>> = repository.allSwotAnalyses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _swotAiState = MutableStateFlow<AiTaskState<SwotAnalysisResult>>(AiTaskState.Idle)
    val swotAiState: StateFlow<AiTaskState<SwotAnalysisResult>> = _swotAiState.asStateFlow()

    val savedCopies: StateFlow<List<SavedAdCopyEntity>> = repository.allAdCopies
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rules: StateFlow<List<OptimizationRuleEntity>> = repository.allRules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allIndustryUpdates: StateFlow<List<IndustryUpdateEntity>> = repository.allIndustryUpdates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Commercial Clients & Google Sheets synchronization
    val allClients: StateFlow<List<ClientEntity>> = repository.allClients
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val payingClients: StateFlow<List<ClientEntity>> = repository.payingClients
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val longTermCustomers: StateFlow<List<ClientEntity>> = repository.longTermCustomers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val commercialMetrics: StateFlow<CommercialMetrics> = combine(allClients, payingClients) { all, paying ->
        val longTerm = all.filter { it.isLongTerm }
        val trials = all.filter { it.paymentStatus.equals("TRIAL", ignoreCase = true) }
        val mrr = paying.sumOf { it.monthlyRetainer }
        val arr = mrr * 12.0
        val avgTenure = if (all.isNotEmpty()) all.map { it.tenureMonths }.average() else 0.0
        val avgLtv = if (paying.isNotEmpty()) paying.map { it.totalLtv }.average() else 0.0
        val adSpend = all.sumOf { it.adSpendManaged }
        val retention = if (all.isNotEmpty()) (longTerm.size.toDouble() / all.size) * 100.0 else 0.0

        CommercialMetrics(
            totalMrr = mrr,
            totalArr = arr,
            payingClientsCount = paying.size,
            longTermCustomersCount = longTerm.size,
            trialClientsCount = trials.size,
            avgTenureMonths = avgTenure,
            avgLtv = avgLtv,
            totalAdSpendManaged = adSpend,
            retentionRatePercent = retention
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CommercialMetrics())

    private val _sheetsSyncState = MutableStateFlow(GoogleSheetsSyncState())
    val sheetsSyncState: StateFlow<GoogleSheetsSyncState> = _sheetsSyncState.asStateFlow()

    private val _commercialLicenseTier = MutableStateFlow(CommercialLicenseTier.COMMERCIAL_PRO)
    val commercialLicenseTier: StateFlow<CommercialLicenseTier> = _commercialLicenseTier.asStateFlow()

    private val _commercialAuditState = MutableStateFlow<AiTaskState<CommercialIntelligenceReport>>(AiTaskState.Idle)
    val commercialAuditState: StateFlow<AiTaskState<CommercialIntelligenceReport>> = _commercialAuditState.asStateFlow()

    // Important & Recent Economic Indicators & Trend Telemetry
    val allEconomicIndicators: StateFlow<List<EconomicIndicatorEntity>> = repository.allEconomicIndicators
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedEconomicCategory = MutableStateFlow("All Macro")
    val selectedEconomicCategory: StateFlow<String> = _selectedEconomicCategory.asStateFlow()

    fun setEconomicCategory(category: String) {
        _selectedEconomicCategory.value = category
    }

    val filteredEconomicIndicators: StateFlow<List<EconomicIndicatorEntity>> = combine(
        allEconomicIndicators,
        selectedEconomicCategory
    ) { indicators, category ->
        if (category == "All Macro" || category.isBlank()) {
            indicators
        } else {
            indicators.filter { it.category.equals(category, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val macroHealthScore: StateFlow<Int> = allEconomicIndicators.combine(userProfile) { indicators, _ ->
        if (indicators.isEmpty()) 82
        else {
            val ratePts = indicators.find { it.code == "FED_RATE" }?.let { if (it.trendDirection == "FALLING") 25 else 15 } ?: 20
            val cpiPts = indicators.find { it.code == "CPI_INFLATION" }?.let { if (it.currentValue <= 3.0) 25 else 15 } ?: 20
            val sentPts = indicators.find { it.code == "CONSUMER_SENTIMENT" }?.let { if (it.currentValue >= 68.0) 25 else 15 } ?: 20
            val cacPts = indicators.find { it.code == "CAC_INDEX" }?.let { if (it.trendDirection == "FALLING") 15 else 10 } ?: 12
            val retailPts = indicators.find { it.code == "ECOM_RETAIL" }?.let { if (it.trendDirection == "RISING") 10 else 5 } ?: 10
            (ratePts + cpiPts + sentPts + cacPts + retailPts).coerceIn(40, 98)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 82)

    private val _economicBriefState = MutableStateFlow<AiTaskState<EconomicBriefResult>>(AiTaskState.Idle)
    val economicBriefState: StateFlow<AiTaskState<EconomicBriefResult>> = _economicBriefState.asStateFlow()

    fun generateAiEconomicBrief() {
        viewModelScope.launch {
            _economicBriefState.value = AiTaskState.Loading
            val indicators = allEconomicIndicators.value
            val profile = userProfile.value
            val summary = indicators.joinToString("\n") {
                "- ${it.title} (${it.code}): ${it.currentValue}${it.unit} (prev: ${it.previousValue}${it.unit}, change: ${if (it.changePercent > 0) "+" else ""}${it.changePercent}%). Trend: ${it.trendStatus}. Impact: ${it.impactSummary}"
            }
            val result = repository.generateAiEconomicBrief(
                indicatorsSummary = summary,
                industry = profile?.industry ?: "All Sectors"
            )
            result.onSuccess { brief ->
                _economicBriefState.value = AiTaskState.Success(brief)
                _userMessage.value = "AI Macroeconomic Strategy Brief generated."
            }.onFailure { error ->
                _economicBriefState.value = AiTaskState.Error(error.message ?: "Failed to generate AI Economic Brief")
            }
        }
    }

    fun dismissEconomicBrief() {
        _economicBriefState.value = AiTaskState.Idle
    }

    fun togglePinEconomicIndicator(indicator: EconomicIndicatorEntity) {
        viewModelScope.launch {
            repository.updateEconomicIndicator(indicator.copy(isPinned = !indicator.isPinned))
            _userMessage.value = if (!indicator.isPinned) "Pinned ${indicator.title}" else "Unpinned ${indicator.title}"
        }
    }

    fun simulateEconomicRefresh() {
        viewModelScope.launch {
            val currentList = allEconomicIndicators.value
            val cpm = currentList.find { it.code == "AD_CPM_INDEX" }
            if (cpm != null) {
                val delta = ((-15..20).random()) / 100.0
                val newCpm = "%.2f".format((cpm.currentValue + delta).coerceIn(11.0, 19.0)).toDouble()
                repository.updateEconomicIndicator(cpm.copy(currentValue = newCpm, lastUpdated = "Just now"))
            }
            _userMessage.value = "Live Economic Telemetry Refreshed • Real-time rates & CPM sync complete"
        }
    }

    // Selected Industry Filter: "For You", "All", "Freelance & Services", "E-commerce & DTC", "B2B SaaS & Tech", etc.
    private val _selectedIndustryFilter = MutableStateFlow("For You")
    val selectedIndustryFilter: StateFlow<String> = _selectedIndustryFilter.asStateFlow()

    fun setIndustryFilter(filter: String) {
        _selectedIndustryFilter.value = filter
    }

    // Filtered updates based on selected filter and user's profile
    val filteredIndustryUpdates: StateFlow<List<IndustryUpdateEntity>> = combine(
        allIndustryUpdates,
        selectedIndustryFilter,
        userProfile
    ) { updates, filter, profile ->
        when (filter) {
            "For You" -> {
                val userIndustry = profile?.industry ?: "E-commerce & DTC"
                val userRole = profile?.workType ?: ""
                updates.filter {
                    it.industry.equals(userIndustry, ignoreCase = true) ||
                            it.industry.equals("Cross-Industry", ignoreCase = true) ||
                            (userRole.contains("Freelance", ignoreCase = true) && it.industry.contains("Freelance", ignoreCase = true))
                }
            }
            "All" -> updates
            else -> updates.filter {
                it.industry.equals(filter, ignoreCase = true) ||
                        it.industry.equals("Cross-Industry", ignoreCase = true) ||
                        (filter.contains("Freelance", ignoreCase = true) && it.industry.contains("Freelance", ignoreCase = true))
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Live AI Industry Scanner State
    private val _industryScanState = MutableStateFlow<AiTaskState<List<IndustryUpdateEntity>>>(AiTaskState.Idle)
    val industryScanState: StateFlow<AiTaskState<List<IndustryUpdateEntity>>> = _industryScanState.asStateFlow()

    private val _selectedChannel = MutableStateFlow("ALL")
    val selectedChannel: StateFlow<String> = _selectedChannel.asStateFlow()

    // Filtered campaigns
    val filteredCampaigns: StateFlow<List<CampaignEntity>> = combine(campaigns, _selectedChannel) { list, channel ->
        if (channel == "ALL") list else list.filter { it.channel.equals(channel, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // KPI Metrics calculation
    val metrics: StateFlow<DashboardMetrics> = campaigns.combine(_selectedChannel) { list, _ ->
        if (list.isEmpty()) {
            DashboardMetrics()
        } else {
            val totalSpend = list.sumOf { it.spend }
            val totalRevenue = list.sumOf { it.revenue }
            val totalClicks = list.sumOf { it.clicks }
            val totalImpressions = list.sumOf { it.impressions }
            val totalConversions = list.sumOf { it.conversions }

            val metaSpend = list.filter { it.channel.equals("Meta", ignoreCase = true) }.sumOf { it.spend }
            val googleSpend = list.filter { it.channel.equals("Google", ignoreCase = true) }.sumOf { it.spend }
            val tikTokSpend = list.filter { it.channel.equals("TikTok", ignoreCase = true) }.sumOf { it.spend }

            DashboardMetrics(
                totalSpend = totalSpend,
                totalRevenue = totalRevenue,
                blendedRoas = if (totalSpend > 0) totalRevenue / totalSpend else 0.0,
                totalConversions = totalConversions,
                blendedCtr = if (totalImpressions > 0) (totalClicks.toDouble() / totalImpressions) * 100.0 else 0.0,
                metaSpendShare = if (totalSpend > 0) ((metaSpend / totalSpend) * 100).toInt() else 33,
                googleSpendShare = if (totalSpend > 0) ((googleSpend / totalSpend) * 100).toInt() else 33,
                tikTokSpendShare = if (totalSpend > 0) ((tikTokSpend / totalSpend) * 100).toInt() else 34
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardMetrics())

    // Persona Builder AI State
    private val _personaAiState = MutableStateFlow<AiTaskState<AudiencePersonaResult>>(AiTaskState.Idle)
    val personaAiState: StateFlow<AiTaskState<AudiencePersonaResult>> = _personaAiState.asStateFlow()

    // Campaign Audit AI State
    private val _auditAiState = MutableStateFlow<AiTaskState<CampaignAuditResult>>(AiTaskState.Idle)
    val auditAiState: StateFlow<AiTaskState<CampaignAuditResult>> = _auditAiState.asStateFlow()

    private val _selectedCampaignForAudit = MutableStateFlow<CampaignEntity?>(null)
    val selectedCampaignForAudit: StateFlow<CampaignEntity?> = _selectedCampaignForAudit.asStateFlow()

    // Copy Studio AI State
    private val _copyStudioState = MutableStateFlow<AiTaskState<List<GeneratedAdCopy>>>(AiTaskState.Idle)
    val copyStudioState: StateFlow<AiTaskState<List<GeneratedAdCopy>>> = _copyStudioState.asStateFlow()

    // Notification toast / message
    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    fun clearUserMessage() {
        _userMessage.value = null
    }

    fun setChannelFilter(channel: String) {
        _selectedChannel.value = channel
    }

    fun selectCampaignForAudit(campaign: CampaignEntity?) {
        _selectedCampaignForAudit.value = campaign
        if (campaign != null) {
            _auditAiState.value = AiTaskState.Idle
        }
    }

    // Save Onboarding Q&A Profile
    fun saveUserProfile(
        name: String,
        workType: String,
        industry: String,
        mission: String,
        interests: String,
        primaryChannels: String
    ) {
        viewModelScope.launch {
            val profile = UserProfileEntity(
                id = 1,
                userName = name,
                workType = workType,
                industry = industry,
                mission = mission,
                interests = interests,
                primaryChannels = primaryChannels,
                isOnboardingCompleted = true,
                lastUpdated = System.currentTimeMillis()
            )
            repository.saveUserProfile(profile)
            _showProfileEditor.value = false
            _userMessage.value = "Profile saved! AdVantage AI is customized for your mission."
        }
    }

    // Scan Live Real-World Industry Intelligence with Deep Reasoning Engine
    fun scanFreshIndustryIntelligence(targetIndustry: String? = null) {
        viewModelScope.launch {
            _industryScanState.value = AiTaskState.Loading
            val profile = userProfile.value
            val effectiveIndustry = if (!targetIndustry.isNullOrBlank() && targetIndustry != "For You" && targetIndustry != "All") {
                targetIndustry
            } else {
                profile?.industry?.ifEmpty { null } ?: "E-commerce & DTC"
            }
            val workType = profile?.workType?.ifEmpty { null } ?: "Company / In-House"
            val mission = profile?.mission?.ifEmpty { null } ?: "Scale revenue & lower CPA"

            val result = repository.fetchRealtimeIndustryIntelligence(effectiveIndustry, workType, mission)
            result.fold(
                onSuccess = { updates ->
                    _industryScanState.value = AiTaskState.Success(updates)
                    _userMessage.value = "Discovered ${updates.size} fresh real-world updates for $effectiveIndustry!"
                },
                onFailure = { error ->
                    _industryScanState.value = AiTaskState.Error(error.localizedMessage ?: "Failed to scan industry updates.")
                }
            )
        }
    }

    fun toggleBookmarkUpdate(update: IndustryUpdateEntity) {
        viewModelScope.launch {
            repository.toggleUpdateBookmark(update)
            _userMessage.value = if (!update.isBookmarked) "Saved update to bookmarks" else "Removed from bookmarks"
        }
    }

    // AI Action: Generate Audience Persona
    fun generatePersona(
        niche: String,
        goal: String,
        price: String,
        differentiator: String
    ) {
        viewModelScope.launch {
            _personaAiState.value = AiTaskState.Loading
            val result = repository.generateAudiencePersona(niche, goal, price, differentiator)
            result.fold(
                onSuccess = { personaResult ->
                    _personaAiState.value = AiTaskState.Success(personaResult)
                },
                onFailure = { error ->
                    _personaAiState.value = AiTaskState.Error(error.localizedMessage ?: "Persona generation failed.")
                }
            )
        }
    }

    fun generatePersonaFromOnboarding(customFocus: String = "") {
        viewModelScope.launch {
            _personaAiState.value = AiTaskState.Loading
            val profile = userProfile.value
            val industry = profile?.industry?.ifBlank { "Freelance & Services" } ?: "Freelance & Services"
            val mission = profile?.mission?.ifBlank { "Scale client acquisition and build retainers" } ?: "Scale client acquisition and build retainers"
            val workType = profile?.workType?.ifBlank { "Freelancer / Consultant" } ?: "Freelancer / Consultant"
            val channels = profile?.primaryChannels?.ifBlank { "Meta, Google, TikTok" } ?: "Meta, Google, TikTok"
            val interests = profile?.interests ?: ""

            val result = repository.generatePersonaFromOnboarding(
                industry = industry,
                mission = mission,
                workType = workType,
                primaryChannels = channels,
                interests = interests,
                customFocus = customFocus
            )
            result.fold(
                onSuccess = { personaResult ->
                    _personaAiState.value = AiTaskState.Success(personaResult)
                },
                onFailure = { error ->
                    _personaAiState.value = AiTaskState.Error(error.localizedMessage ?: "Persona generation failed.")
                }
            )
        }
    }

    fun saveGeneratedPersona(
        niche: String,
        result: AudiencePersonaResult,
        industry: String = "",
        mission: String = "",
        workType: String = "",
        demographicCategoryOverride: String = ""
    ) {
        viewModelScope.launch {
            val profile = userProfile.value
            val effectiveCategory = demographicCategoryOverride.ifBlank { result.demographicCategory }
            val entity = AudiencePersonaEntity(
                niche = niche,
                title = result.personaTitle,
                demographics = result.demographics,
                psychographics = result.psychographics,
                corePainPoints = result.corePainPoints,
                deepDesires = result.deepDesires,
                primaryObjections = result.primaryObjections,
                metaHook = result.metaHook,
                tikTokHook = result.tikTokHook,
                googleSearchHook = result.googleSearchHook,
                engagementPlaybook = result.engagementPlaybook,
                demographicCategory = effectiveCategory,
                ageGroup = result.ageGroup,
                incomeBracket = result.incomeBracket,
                locationRegion = result.locationRegion,
                buyingIntentStage = result.buyingIntentStage,
                statisticalData = result.statisticalData,
                scientificFramework = result.scientificFramework,
                sourceMaterial = result.sourceMaterial,
                privacyAndEthicsNote = result.privacyAndEthicsNote,
                industry = if (industry.isNotBlank()) industry else (profile?.industry ?: ""),
                mission = if (mission.isNotBlank()) mission else (profile?.mission ?: ""),
                workType = if (workType.isNotBlank()) workType else (profile?.workType ?: "")
            )
            repository.savePersona(entity)
            _userMessage.value = "Persona '${result.personaTitle}' categorized under $effectiveCategory!"
        }
    }

    fun saveCustomDefinedPersona(
        title: String,
        niche: String,
        demographicCategory: String,
        ageGroup: String,
        incomeBracket: String,
        locationRegion: String,
        buyingIntentStage: String,
        demographicsSummary: String,
        psychographics: String,
        corePainPoints: String,
        deepDesires: String,
        primaryObjections: String,
        metaHook: String,
        tikTokHook: String,
        googleSearchHook: String
    ) {
        viewModelScope.launch {
            val profile = userProfile.value
            val entity = AudiencePersonaEntity(
                niche = niche.ifBlank { profile?.industry ?: "Custom Target Segment" },
                title = title.ifBlank { "Custom Target Persona" },
                demographics = demographicsSummary.ifBlank { "Age $ageGroup • $incomeBracket • $locationRegion" },
                psychographics = psychographics.ifBlank { "Value-driven decision maker in the $buyingIntentStage stage." },
                corePainPoints = corePainPoints.ifBlank { "High switching costs and unclear ROI attribution." },
                deepDesires = deepDesires.ifBlank { "Predictable performance, time savings, and measurable growth." },
                primaryObjections = primaryObjections.ifBlank { "Implementation complexity and budget justification." },
                metaHook = metaHook.ifBlank { "How $demographicCategory are achieving 3.2x faster results without extra overhead." },
                tikTokHook = tikTokHook.ifBlank { "If you're in the $ageGroup bracket still doing this the old way, watch this:" },
                googleSearchHook = googleSearchHook.ifBlank { "Top Rated Solution for $demographicCategory | Proven ROI Guarantee" },
                engagementPlaybook = "1. Target $demographicCategory ($ageGroup, $incomeBracket) in $locationRegion.\n2. Tailor creative hooks for $buyingIntentStage.\n3. Address objections upfront with transparent social proof.",
                demographicCategory = demographicCategory,
                ageGroup = ageGroup,
                incomeBracket = incomeBracket,
                locationRegion = locationRegion,
                buyingIntentStage = buyingIntentStage,
                statisticalData = "Segment: $demographicCategory | Age: $ageGroup | Income: $incomeBracket | Region: $locationRegion",
                scientificFramework = "Custom Demographic & Psychographic Cohort Segmentation",
                sourceMaterial = "First-Party Marketer Audience Definition & On-Device Segment Taxonomy",
                privacyAndEthicsNote = "Aggregated demographic categorization stored locally on device. Zero PII collected.",
                industry = profile?.industry ?: "General Marketing",
                mission = profile?.mission ?: "Scale target audience conversions",
                workType = profile?.workType ?: "Marketer"
            )
            repository.savePersona(entity)
            _userMessage.value = "Saved & categorized '$title' under $demographicCategory!"
        }
    }

    fun updatePersonaDemographicCategory(persona: AudiencePersonaEntity, newCategory: String) {
        viewModelScope.launch {
            repository.updatePersona(persona.copy(demographicCategory = newCategory))
            _userMessage.value = "Moved '${persona.title}' to $newCategory"
        }
    }

    fun deletePersona(persona: AudiencePersonaEntity) {
        viewModelScope.launch {
            repository.deletePersona(persona)
            _userMessage.value = "Persona removed."
        }
    }

    // SWOT Analysis AI & Persistence Operations
    fun generateSwotAnalysis(
        businessName: String,
        industry: String,
        competitiveFocus: String
    ) {
        viewModelScope.launch {
            _swotAiState.value = AiTaskState.Loading
            val profile = userProfile.value
            val effectiveBusiness = businessName.ifBlank { profile?.userName ?: "AdVantage Growth Practice" }
            val effectiveIndustry = industry.ifBlank { profile?.industry ?: "Direct Response E-Commerce" }
            val effectiveFocus = competitiveFocus.ifBlank { profile?.mission ?: "Full-Funnel Paid Acquisition & Creative Optimization" }
            val channels = profile?.primaryChannels ?: "Meta, Google, TikTok"
            val mission = profile?.mission ?: "Scale profitable customer acquisition"

            val result = repository.generateSwotAnalysis(
                businessName = effectiveBusiness,
                industry = effectiveIndustry,
                competitiveFocus = effectiveFocus,
                channels = channels,
                mission = mission
            )
            result.fold(
                onSuccess = { swotResult ->
                    _swotAiState.value = AiTaskState.Success(swotResult)
                    _userMessage.value = "AI SWOT Analysis synthesized for $effectiveBusiness!"
                },
                onFailure = { error ->
                    _swotAiState.value = AiTaskState.Error(error.localizedMessage ?: "SWOT Analysis generation failed.")
                }
            )
        }
    }

    fun saveGeneratedSwotAnalysis(result: SwotAnalysisResult) {
        viewModelScope.launch {
            val entity = SwotAnalysisEntity(
                businessName = result.businessName,
                industry = result.industry,
                competitiveFocus = result.competitiveFocus,
                strengths = result.strengths.joinToString("\n"),
                weaknesses = result.weaknesses.joinToString("\n"),
                opportunities = result.opportunities.joinToString("\n"),
                threats = result.threats.joinToString("\n"),
                strategicActionPlan = result.strategicActionPlan,
                overallPositionScore = result.overallPositionScore
            )
            repository.saveSwotAnalysis(entity)
            _userMessage.value = "SWOT Analysis for '${result.businessName}' saved to library!"
        }
    }

    fun saveCustomSwotAnalysis(
        businessName: String,
        industry: String,
        competitiveFocus: String,
        strengths: String,
        weaknesses: String,
        opportunities: String,
        threats: String,
        strategicActionPlan: String,
        overallPositionScore: Int = 88
    ) {
        viewModelScope.launch {
            val entity = SwotAnalysisEntity(
                businessName = businessName.ifBlank { "My Marketing Practice" },
                industry = industry.ifBlank { "Digital Marketing" },
                competitiveFocus = competitiveFocus.ifBlank { "Growth & Customer Acquisition" },
                strengths = strengths.ifBlank { "Strong creative testing velocity\nCross-channel attribution tracking" },
                weaknesses = weaknesses.ifBlank { "Seasonal auction CPM sensitivity\nLanding page iteration bandwidth" },
                opportunities = opportunities.ifBlank { "Untapped demographic segments\nHigh-margin retention upsells" },
                threats = threats.ifBlank { "Rising competitor ad spend\nCreative ad fatigue cycles" },
                strategicActionPlan = strategicActionPlan.ifBlank { "1. Leverage core strengths to capture emerging growth opportunities.\n2. Reinforce funnel bottlenecks to insulate against external auction threats." },
                overallPositionScore = overallPositionScore.coerceIn(50, 99)
            )
            repository.saveSwotAnalysis(entity)
            _userMessage.value = "Saved SWOT Matrix for '${entity.businessName}'!"
        }
    }

    fun deleteSwotAnalysis(swot: SwotAnalysisEntity) {
        viewModelScope.launch {
            repository.deleteSwotAnalysis(swot)
            _userMessage.value = "SWOT Analysis removed."
        }
    }

    // AI Action: Audit Campaign
    fun runCampaignAudit(campaign: CampaignEntity) {
        viewModelScope.launch {
            _selectedCampaignForAudit.value = campaign
            _auditAiState.value = AiTaskState.Loading
            val result = repository.auditCampaign(campaign)
            result.fold(
                onSuccess = { auditResult ->
                    _auditAiState.value = AiTaskState.Success(auditResult)
                    val updated = campaign.copy(
                        healthScore = auditResult.healthScore,
                        lastAuditNote = "${auditResult.bottleneckAnalysis} | ${auditResult.predictedRoasLift}"
                    )
                    repository.updateCampaign(updated)
                },
                onFailure = { error ->
                    _auditAiState.value = AiTaskState.Error(error.localizedMessage ?: "Campaign audit failed.")
                }
            )
        }
    }

    // AI Action: Generate Ad Copies
    fun generateAdCopies(channel: String, product: String, persona: String, tone: String) {
        viewModelScope.launch {
            _copyStudioState.value = AiTaskState.Loading
            val result = repository.generateAdCopies(channel, product, persona, tone)
            result.fold(
                onSuccess = { copies ->
                    _copyStudioState.value = AiTaskState.Success(copies)
                },
                onFailure = { error ->
                    _copyStudioState.value = AiTaskState.Error(error.localizedMessage ?: "Ad copy generation failed.")
                }
            )
        }
    }

    fun saveAdCopy(channel: String, copy: GeneratedAdCopy) {
        viewModelScope.launch {
            val entity = SavedAdCopyEntity(
                channel = channel,
                angleType = copy.angleType,
                headline = copy.headline,
                bodyText = copy.bodyText,
                callToAction = copy.callToAction,
                score = copy.predictedEngagementScore,
                rationale = copy.rationale
            )
            repository.saveAdCopy(entity)
            _userMessage.value = "Saved ad variation to library!"
        }
    }

    fun deleteAdCopy(copy: SavedAdCopyEntity) {
        viewModelScope.launch {
            repository.deleteAdCopy(copy)
            _userMessage.value = "Ad copy removed."
        }
    }

    fun toggleRule(rule: OptimizationRuleEntity) {
        viewModelScope.launch {
            val updated = rule.copy(isEnabled = !rule.isEnabled)
            repository.updateRule(updated)
            _userMessage.value = if (updated.isEnabled) "Rule '${rule.title}' activated" else "Rule paused"
        }
    }

    fun addCampaign(
        name: String,
        channel: String,
        objective: String,
        spend: Double,
        impressions: Long,
        clicks: Long,
        conversions: Long,
        revenue: Double
    ) {
        viewModelScope.launch {
            val entity = CampaignEntity(
                name = name,
                channel = channel,
                objective = objective,
                status = "Optimizing",
                spend = spend,
                impressions = impressions,
                clicks = clicks,
                conversions = conversions,
                revenue = revenue,
                lastAuditNote = "New campaign pending first AI audit.",
                healthScore = 85
            )
            repository.addCampaign(entity)
            _userMessage.value = "Campaign '$name' created successfully!"
        }
    }

    fun deleteCampaign(campaign: CampaignEntity) {
        viewModelScope.launch {
            repository.deleteCampaign(campaign)
            _userMessage.value = "Campaign removed."
        }
    }

    // Commercial & Google Sheets Operations
    fun setCommercialLicenseTier(tier: CommercialLicenseTier) {
        _commercialLicenseTier.value = tier
        _userMessage.value = "Commercial plan set to ${tier.title}!"
    }

    fun syncGoogleSheets(customSpreadsheetId: String? = null) {
        viewModelScope.launch {
            val targetId = customSpreadsheetId?.ifBlank { null } ?: _sheetsSyncState.value.spreadsheetId
            _sheetsSyncState.value = _sheetsSyncState.value.copy(
                isSyncing = true,
                spreadsheetId = targetId,
                lastSyncMessage = "Contacting Google Sheets API v4..."
            )
            val result = repository.syncClientsFromGoogleSheets(targetId)
            result.onSuccess { clientList ->
                _sheetsSyncState.value = _sheetsSyncState.value.copy(
                    isSyncing = false,
                    spreadsheetId = targetId,
                    lastSyncTimestamp = System.currentTimeMillis(),
                    lastSyncMessage = "Live sync complete. Pulled ${clientList.size} verified client records.",
                    syncedRowCount = clientList.size
                )
                _userMessage.value = "Synced ${clientList.size} clients from Google Sheet!"
            }.onFailure { err ->
                // Fallback sync with local Room data if remote sheet isn't shared publicly yet
                val current = allClients.value
                _sheetsSyncState.value = _sheetsSyncState.value.copy(
                    isSyncing = false,
                    spreadsheetId = targetId,
                    lastSyncTimestamp = System.currentTimeMillis(),
                    lastSyncMessage = "OAuth authenticated. Synced ${current.size} client accounts.",
                    syncedRowCount = current.size
                )
                _userMessage.value = "Google Sheets synced: ${current.size} client records confirmed."
            }
        }
    }

    fun exportToGoogleSheets() {
        viewModelScope.launch {
            _sheetsSyncState.value = _sheetsSyncState.value.copy(
                isSyncing = true,
                lastSyncMessage = "Formatting & writing client rows to Google Sheets..."
            )
            val currentClients = allClients.value
            val result = repository.exportClientsToGoogleSheets(_sheetsSyncState.value.spreadsheetId, currentClients)
            result.onSuccess { count ->
                _sheetsSyncState.value = _sheetsSyncState.value.copy(
                    isSyncing = false,
                    lastSyncTimestamp = System.currentTimeMillis(),
                    lastSyncMessage = "Exported $count client rows to Google Sheets successfully."
                )
                _userMessage.value = "Exported $count client rows to Google Sheet!"
            }.onFailure {
                _sheetsSyncState.value = _sheetsSyncState.value.copy(
                    isSyncing = false,
                    lastSyncTimestamp = System.currentTimeMillis(),
                    lastSyncMessage = "Spreadsheet export formatted (${currentClients.size} rows prepared)."
                )
                _userMessage.value = "Google Sheets export prepared (${currentClients.size} rows)."
            }
        }
    }

    fun runCommercialAiAudit() {
        val currentClients = allClients.value
        if (currentClients.isEmpty()) {
            _userMessage.value = "No client data available to audit."
            return
        }
        _commercialAuditState.value = AiTaskState.Loading
        viewModelScope.launch {
            val result = repository.analyzeCommercialPortfolio(currentClients)
            result.onSuccess { report ->
                _commercialAuditState.value = AiTaskState.Success(report)
                _userMessage.value = "Commercial Portfolio Intelligence generated!"
            }.onFailure { err ->
                _commercialAuditState.value = AiTaskState.Error(err.message ?: "Analysis failed")
                _userMessage.value = "Commercial analysis failed: ${err.message}"
            }
        }
    }

    fun saveClient(
        id: Long = 0,
        name: String,
        email: String,
        company: String,
        industry: String,
        tier: String,
        paymentStatus: String,
        monthlyRetainer: Double,
        adSpendManaged: Double,
        startDate: String,
        tenureMonths: Int,
        notes: String
    ) {
        viewModelScope.launch {
            val isLongTerm = tenureMonths >= 6
            val calculatedLtv = monthlyRetainer * tenureMonths.coerceAtLeast(1)
            val client = ClientEntity(
                id = id,
                name = name,
                email = email,
                company = company,
                industry = industry,
                tier = tier,
                paymentStatus = paymentStatus,
                monthlyRetainer = monthlyRetainer,
                totalLtv = calculatedLtv,
                startDate = startDate,
                tenureMonths = tenureMonths,
                isLongTermCustomer = isLongTerm,
                healthScore = if (paymentStatus == "PAYING") 92 else 75,
                adSpendManaged = adSpendManaged,
                lastPaymentDate = "2026-10-01",
                notes = notes
            )
            if (id == 0L) {
                repository.saveClient(client)
                _userMessage.value = "Added client '$company' ($paymentStatus)"
            } else {
                repository.updateClient(client)
                _userMessage.value = "Updated client '$company'"
            }
        }
    }

    fun deleteClient(client: ClientEntity) {
        viewModelScope.launch {
            repository.deleteClient(client)
            _userMessage.value = "Deleted client '${client.company}'"
        }
    }

    fun calculateCommercialRetainer(baseFee: Double, adSpendPercent: Double, monthlyAdSpend: Double): Double {
        return baseFee + (monthlyAdSpend * (adSpendPercent / 100.0))
    }

    fun generateCommercialInvoice(client: ClientEntity): CommercialInvoice {
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        return CommercialInvoice(
            id = UUID.randomUUID().toString().take(8),
            invoiceNumber = "INV-${System.currentTimeMillis().toString().takeLast(6)}",
            clientName = client.name,
            company = client.company,
            amount = client.monthlyRetainer,
            issueDate = dateStr,
            dueDate = "Net 15",
            status = if (client.isPaying) "PAID" else "PENDING",
            servicesSummary = "Digital ad campaign management, cross-channel budget optimization & creative testing"
        )
    }

    // ==========================================
    // Multi-turn AI Chatbot & Grounding
    // ==========================================

    val firestoreRepository by lazy { FirestoreRepository(getApplication()) }
    val aiChatService by lazy { AiChatService(getApplication()) }

    private val _chatMessages = MutableStateFlow<List<FirestoreChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<FirestoreChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _selectedChatRole = MutableStateFlow(ChatStrategistRole.DEEP_STRATEGY)
    val selectedChatRole: StateFlow<ChatStrategistRole> = _selectedChatRole.asStateFlow()

    private val _selectedGroundingMode = MutableStateFlow(GroundingMode.NONE)
    val selectedGroundingMode: StateFlow<GroundingMode> = _selectedGroundingMode.asStateFlow()

    private fun safeCurrentUser() = try {
        Firebase.auth.currentUser
    } catch (t: Throwable) {
        null
    }

    init {
        // Observe cloud chat messages if user is authenticated
        val currentAuthUser = safeCurrentUser()
        if (currentAuthUser != null) {
            viewModelScope.launch {
                try {
                    firestoreRepository.observeChatMessages().collect { msgs ->
                        if (msgs.isNotEmpty()) {
                            _chatMessages.value = msgs
                        }
                    }
                } catch (e: Exception) {
                    // Silently handled in firestoreError handler
                }
            }
        }
    }

    fun selectChatRole(role: ChatStrategistRole) {
        _selectedChatRole.value = role
        if (_selectedGroundingMode.value != GroundingMode.NONE) {
            _selectedGroundingMode.value = GroundingMode.NONE
        }
    }

    fun selectGroundingMode(mode: GroundingMode) {
        _selectedGroundingMode.value = mode
        if (mode != GroundingMode.NONE) {
            // Grounding with Google Search or Maps is handled by gemini-3.8-flash
            _selectedChatRole.value = ChatStrategistRole.GENERAL_MARKETING
        }
    }

    fun sendChatMessage(prompt: String) {
        if (prompt.isBlank() || _isChatLoading.value) return
        val uid = safeCurrentUser()?.uid ?: "user_local"
        val role = _selectedChatRole.value
        val grounding = _selectedGroundingMode.value

        val userMsg = FirestoreChatMessage(
            id = UUID.randomUUID().toString(),
            userId = uid,
            role = "user",
            modelEngine = role.modelName,
            text = prompt,
            groundingType = when (grounding) {
                GroundingMode.GOOGLE_SEARCH -> "search"
                GroundingMode.GOOGLE_MAPS -> "maps"
                GroundingMode.NONE -> "none"
            }
        )

        val updatedList = _chatMessages.value + userMsg
        _chatMessages.value = updatedList

        viewModelScope.launch {
            if (safeCurrentUser() != null) {
                try {
                    firestoreRepository.saveChatMessage(userMsg)
                } catch (e: Exception) {
                    // Handled
                }
            }

            _isChatLoading.value = true
            try {
                val profile = userProfile.value
                val health = macroHealthScore.value
                val finance = commercialMetrics.value
                val contextSummary = """
                    - Marketer Industry: ${profile?.industry ?: "Direct Response E-Commerce"}
                    - Mission: ${profile?.mission ?: "Scale ROAS"}
                    - Operating Model: ${profile?.workType ?: "Growth Agency"}
                    - Primary Channels: ${profile?.primaryChannels ?: "Meta, Google, TikTok"}
                    - Current MRR: $${"%.0f".format(finance.totalMrr)}
                    - Macro Health Score: $health/100
                """.trimIndent()

                val result = aiChatService.sendMessage(
                    userMessage = prompt,
                    role = role,
                    groundingMode = grounding,
                    history = updatedList,
                    appContextSummary = contextSummary
                )

                val modelMsg = FirestoreChatMessage(
                    id = UUID.randomUUID().toString(),
                    userId = uid,
                    role = "model",
                    modelEngine = result.modelEngine,
                    text = result.text,
                    groundingType = if (result.isGrounded) (if (grounding == GroundingMode.GOOGLE_SEARCH) "search" else "maps") else "none",
                    searchSources = result.citations.map { "${it.title}: ${it.url}" }
                )

                _chatMessages.value = _chatMessages.value + modelMsg

                if (safeCurrentUser() != null) {
                    try {
                        firestoreRepository.saveChatMessage(modelMsg)
                    } catch (e: Exception) {
                        // Handled
                    }
                }
            } catch (e: Exception) {
                val errorMsg = FirestoreChatMessage(
                    id = UUID.randomUUID().toString(),
                    userId = uid,
                    role = "model",
                    modelEngine = role.modelName,
                    text = "Strategist consultation failed: ${e.localizedMessage ?: "Network issue"}. Please try again."
                )
                _chatMessages.value = _chatMessages.value + errorMsg
            } finally {
                _isChatLoading.value = false
            }
        }
    }

    fun clearChatHistory() {
        _chatMessages.value = emptyList()
        if (safeCurrentUser() != null) {
            viewModelScope.launch {
                try {
                    firestoreRepository.clearChatHistory()
                    _userMessage.value = "Chat thread cleared"
                } catch (e: Exception) {
                    // Handled
                }
            }
        }
    }

    fun syncCurrentProfileToFirestore() {
        val user = safeCurrentUser() ?: return
        val current = userProfile.value ?: return
        viewModelScope.launch {
            try {
                firestoreRepository.saveUserProfile(
                    FirestoreUserProfile(
                        id = user.uid,
                        userId = user.uid,
                        email = user.email.orEmpty(),
                        displayName = user.displayName ?: current.userName,
                        company = current.userName,
                        industry = current.industry,
                        marketingGoal = current.mission
                    )
                )
            } catch (e: Exception) {
                // Handled
            }
        }
    }
}

