package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AudiencePersonaEntity
import com.example.data.model.CampaignEntity
import com.example.data.model.IndustryUpdateEntity
import com.example.data.model.OptimizationRuleEntity
import com.example.data.model.SavedAdCopyEntity
import com.example.data.model.UserProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MarketingDao {

    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfileEntity)

    // Industry Updates
    @Query("SELECT * FROM industry_updates ORDER BY createdAt DESC")
    fun getAllIndustryUpdates(): Flow<List<IndustryUpdateEntity>>

    @Query("SELECT * FROM industry_updates WHERE industry = :industry OR industry = 'Cross-Industry' ORDER BY createdAt DESC")
    fun getUpdatesForIndustry(industry: String): Flow<List<IndustryUpdateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIndustryUpdates(updates: List<IndustryUpdateEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIndustryUpdate(update: IndustryUpdateEntity): Long

    @Update
    suspend fun updateIndustryUpdate(update: IndustryUpdateEntity)

    @Delete
    suspend fun deleteIndustryUpdate(update: IndustryUpdateEntity)

    // Campaigns
    @Query("SELECT * FROM campaigns ORDER BY createdAt DESC")
    fun getAllCampaigns(): Flow<List<CampaignEntity>>

    @Query("SELECT * FROM campaigns WHERE channel = :channel ORDER BY createdAt DESC")
    fun getCampaignsByChannel(channel: String): Flow<List<CampaignEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaign(campaign: CampaignEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaigns(campaigns: List<CampaignEntity>)

    @Update
    suspend fun updateCampaign(campaign: CampaignEntity)

    @Delete
    suspend fun deleteCampaign(campaign: CampaignEntity)

    // Personas
    @Query("SELECT * FROM audience_personas ORDER BY createdAt DESC")
    fun getAllPersonas(): Flow<List<AudiencePersonaEntity>>

    @Query("SELECT * FROM audience_personas WHERE demographicCategory = :category ORDER BY createdAt DESC")
    fun getPersonasByDemographicCategory(category: String): Flow<List<AudiencePersonaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPersona(persona: AudiencePersonaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPersonas(personas: List<AudiencePersonaEntity>)

    @Update
    suspend fun updatePersona(persona: AudiencePersonaEntity)

    @Delete
    suspend fun deletePersona(persona: AudiencePersonaEntity)

    // Saved Ad Copies
    @Query("SELECT * FROM saved_ad_copies ORDER BY createdAt DESC")
    fun getAllAdCopies(): Flow<List<SavedAdCopyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdCopy(adCopy: SavedAdCopyEntity): Long

    @Delete
    suspend fun deleteAdCopy(adCopy: SavedAdCopyEntity)

    // Optimization Rules
    @Query("SELECT * FROM optimization_rules ORDER BY id ASC")
    fun getAllRules(): Flow<List<OptimizationRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRules(rules: List<OptimizationRuleEntity>)

    @Update
    suspend fun updateRule(rule: OptimizationRuleEntity)

    // Commercial Clients & Google Sheets synchronization
    @Query("SELECT * FROM clients ORDER BY monthlyRetainer DESC, id ASC")
    fun getAllClients(): Flow<List<com.example.data.model.ClientEntity>>

    @Query("SELECT * FROM clients WHERE paymentStatus = 'PAYING' ORDER BY monthlyRetainer DESC")
    fun getPayingClients(): Flow<List<com.example.data.model.ClientEntity>>

    @Query("SELECT * FROM clients WHERE (isLongTermCustomer = 1 OR tenureMonths >= 6) ORDER BY tenureMonths DESC, totalLtv DESC")
    fun getLongTermCustomers(): Flow<List<com.example.data.model.ClientEntity>>

    @Query("SELECT * FROM clients WHERE id = :id LIMIT 1")
    suspend fun getClientById(id: Long): com.example.data.model.ClientEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClient(client: com.example.data.model.ClientEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClients(clients: List<com.example.data.model.ClientEntity>)

    @Update
    suspend fun updateClient(client: com.example.data.model.ClientEntity)

    @Delete
    suspend fun deleteClient(client: com.example.data.model.ClientEntity)

    @Query("DELETE FROM clients")
    suspend fun clearAllClients()

    // Economic Indicators & Macro Trends
    @Query("SELECT * FROM economic_indicators ORDER BY isPinned DESC, id ASC")
    fun getAllEconomicIndicators(): Flow<List<com.example.data.model.EconomicIndicatorEntity>>

    @Query("SELECT * FROM economic_indicators WHERE category = :category ORDER BY id ASC")
    fun getEconomicIndicatorsByCategory(category: String): Flow<List<com.example.data.model.EconomicIndicatorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEconomicIndicators(indicators: List<com.example.data.model.EconomicIndicatorEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEconomicIndicator(indicator: com.example.data.model.EconomicIndicatorEntity): Long

    @Update
    suspend fun updateEconomicIndicator(indicator: com.example.data.model.EconomicIndicatorEntity)

    @Delete
    suspend fun deleteEconomicIndicator(indicator: com.example.data.model.EconomicIndicatorEntity)

    // SWOT Analyses
    @Query("SELECT * FROM swot_analyses ORDER BY createdAt DESC")
    fun getAllSwotAnalyses(): Flow<List<com.example.data.model.SwotAnalysisEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSwotAnalysis(swot: com.example.data.model.SwotAnalysisEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSwotAnalyses(swots: List<com.example.data.model.SwotAnalysisEntity>)

    @Update
    suspend fun updateSwotAnalysis(swot: com.example.data.model.SwotAnalysisEntity)

    @Delete
    suspend fun deleteSwotAnalysis(swot: com.example.data.model.SwotAnalysisEntity)
}

