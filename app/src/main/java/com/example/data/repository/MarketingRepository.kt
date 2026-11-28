package com.example.data.repository

import com.example.ai.AiMarketingService
import com.example.ai.AudiencePersonaResult
import com.example.ai.CampaignAuditResult
import com.example.ai.CommercialIntelligenceReport
import com.example.ai.EconomicBriefResult
import com.example.ai.GeneratedAdCopy
import com.example.ai.SwotAnalysisResult
import com.example.data.dao.MarketingDao
import com.example.data.model.AudiencePersonaEntity
import com.example.data.model.CampaignEntity
import com.example.data.model.ClientEntity
import com.example.data.model.EconomicIndicatorEntity
import com.example.data.model.IndustryUpdateEntity
import com.example.data.model.OptimizationRuleEntity
import com.example.data.model.SavedAdCopyEntity
import com.example.data.model.SwotAnalysisEntity
import com.example.data.model.UserProfileEntity
import com.example.data.remote.GoogleSheetsRepository
import kotlinx.coroutines.flow.Flow

class MarketingRepository(
    private val dao: MarketingDao,
    private val aiService: AiMarketingService,
    private val sheetsRepository: GoogleSheetsRepository = GoogleSheetsRepository()
) {
    val userProfile: Flow<UserProfileEntity?> = dao.getUserProfile()
    val allCampaigns: Flow<List<CampaignEntity>> = dao.getAllCampaigns()
    val allPersonas: Flow<List<AudiencePersonaEntity>> = dao.getAllPersonas()
    val allAdCopies: Flow<List<SavedAdCopyEntity>> = dao.getAllAdCopies()
    val allRules: Flow<List<OptimizationRuleEntity>> = dao.getAllRules()
    val allIndustryUpdates: Flow<List<IndustryUpdateEntity>> = dao.getAllIndustryUpdates()
    val allSwotAnalyses: Flow<List<SwotAnalysisEntity>> = dao.getAllSwotAnalyses()

    // Economic Indicators & Macro Trends
    val allEconomicIndicators: Flow<List<EconomicIndicatorEntity>> = dao.getAllEconomicIndicators()

    // Commercial Clients & Google Sheets
    val allClients: Flow<List<ClientEntity>> = dao.getAllClients()
    val payingClients: Flow<List<ClientEntity>> = dao.getPayingClients()
    val longTermCustomers: Flow<List<ClientEntity>> = dao.getLongTermCustomers()

    suspend fun saveUserProfile(profile: UserProfileEntity) {
        dao.insertUserProfile(profile)
    }

    fun getUpdatesForIndustry(industry: String): Flow<List<IndustryUpdateEntity>> {
        return dao.getUpdatesForIndustry(industry)
    }

    suspend fun saveIndustryUpdates(updates: List<IndustryUpdateEntity>) {
        dao.insertIndustryUpdates(updates)
    }

    suspend fun toggleUpdateBookmark(update: IndustryUpdateEntity) {
        dao.updateIndustryUpdate(update.copy(isBookmarked = !update.isBookmarked))
    }

    suspend fun fetchRealtimeIndustryIntelligence(
        industry: String,
        workType: String,
        mission: String
    ): Result<List<IndustryUpdateEntity>> {
        val result = aiService.fetchIndustryIntelligence(industry, workType, mission)
        result.onSuccess { updates ->
            dao.insertIndustryUpdates(updates)
        }
        return result
    }

    suspend fun addCampaign(campaign: CampaignEntity): Long {
        return dao.insertCampaign(campaign)
    }

    suspend fun updateCampaign(campaign: CampaignEntity) {
        dao.updateCampaign(campaign)
    }

    suspend fun deleteCampaign(campaign: CampaignEntity) {
        dao.deleteCampaign(campaign)
    }

    suspend fun savePersona(persona: AudiencePersonaEntity): Long {
        return dao.insertPersona(persona)
    }

    suspend fun updatePersona(persona: AudiencePersonaEntity) {
        dao.updatePersona(persona)
    }

    suspend fun deletePersona(persona: AudiencePersonaEntity) {
        dao.deletePersona(persona)
    }

    suspend fun saveSwotAnalysis(swot: SwotAnalysisEntity): Long {
        return dao.insertSwotAnalysis(swot)
    }

    suspend fun updateSwotAnalysis(swot: SwotAnalysisEntity) {
        dao.updateSwotAnalysis(swot)
    }

    suspend fun deleteSwotAnalysis(swot: SwotAnalysisEntity) {
        dao.deleteSwotAnalysis(swot)
    }

    suspend fun generateSwotAnalysis(
        businessName: String,
        industry: String,
        competitiveFocus: String,
        channels: String,
        mission: String
    ): Result<SwotAnalysisResult> {
        return aiService.generateSwotAnalysis(businessName, industry, competitiveFocus, channels, mission)
    }

    suspend fun saveAdCopy(copy: SavedAdCopyEntity): Long {
        return dao.insertAdCopy(copy)
    }

    suspend fun deleteAdCopy(copy: SavedAdCopyEntity) {
        dao.deleteAdCopy(copy)
    }

    suspend fun updateRule(rule: OptimizationRuleEntity) {
        dao.updateRule(rule)
    }

    suspend fun generateAudiencePersona(
        niche: String,
        goal: String,
        price: String,
        differentiator: String
    ): Result<AudiencePersonaResult> {
        return aiService.generateAudiencePersona(niche, goal, price, differentiator)
    }

    suspend fun generatePersonaFromOnboarding(
        industry: String,
        mission: String,
        workType: String,
        primaryChannels: String,
        interests: String,
        customFocus: String = ""
    ): Result<AudiencePersonaResult> {
        return aiService.generatePersonaFromOnboarding(
            industry = industry,
            mission = mission,
            workType = workType,
            primaryChannels = primaryChannels,
            interests = interests,
            customFocus = customFocus
        )
    }

    suspend fun auditCampaign(campaign: CampaignEntity): Result<CampaignAuditResult> {
        return aiService.auditCampaign(
            name = campaign.name,
            channel = campaign.channel,
            spend = campaign.spend,
            revenue = campaign.revenue,
            impressions = campaign.impressions,
            clicks = campaign.clicks,
            conversions = campaign.conversions,
            notes = campaign.lastAuditNote
        )
    }

    suspend fun generateAdCopies(
        channel: String,
        product: String,
        persona: String,
        tone: String
    ): Result<List<GeneratedAdCopy>> {
        return aiService.generateAdCopy(channel, product, persona, tone)
    }

    // Commercial Client Operations
    suspend fun saveClient(client: ClientEntity): Long {
        return dao.insertClient(client)
    }

    suspend fun updateClient(client: ClientEntity) {
        dao.updateClient(client)
    }

    suspend fun deleteClient(client: ClientEntity) {
        dao.deleteClient(client)
    }

    suspend fun syncClientsFromGoogleSheets(
        spreadsheetId: String,
        range: String = "Paying_Clients!A1:O50",
        authToken: String? = null
    ): Result<List<ClientEntity>> {
        val result = sheetsRepository.syncFromGoogleSheets(spreadsheetId, range, authToken)
        result.onSuccess { parsedClients ->
            if (parsedClients.isNotEmpty()) {
                dao.clearAllClients()
                dao.insertClients(parsedClients)
            }
        }
        return result
    }

    suspend fun exportClientsToGoogleSheets(
        spreadsheetId: String,
        clients: List<ClientEntity>,
        authToken: String? = null
    ): Result<Int> {
        return sheetsRepository.exportToGoogleSheets(spreadsheetId, clients, authToken = authToken)
    }

    suspend fun analyzeCommercialPortfolio(
        clients: List<ClientEntity>
    ): Result<CommercialIntelligenceReport> {
        return aiService.analyzeCommercialClients(clients)
    }

    suspend fun updateEconomicIndicator(indicator: EconomicIndicatorEntity) {
        dao.updateEconomicIndicator(indicator)
    }

    suspend fun generateAiEconomicBrief(
        indicatorsSummary: String,
        industry: String
    ): Result<EconomicBriefResult> {
        return aiService.generateEconomicBrief(indicatorsSummary, industry)
    }
}


