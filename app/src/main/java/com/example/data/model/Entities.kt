package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey
    val id: Int = 1,
    val userName: String = "",
    val workType: String = "", // "Freelancer / Consultant", "Company / In-House", "Agency Owner", "Solopreneur / Creator"
    val industry: String = "", // "E-commerce & DTC", "B2B SaaS & Tech", "Professional Services", etc.
    val mission: String = "", // "Scale client acquisition", "Maximize ROAS", etc.
    val interests: String = "", // Comma-separated list
    val primaryChannels: String = "", // "Meta, Google, TikTok"
    val isOnboardingCompleted: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "industry_updates")
data class IndustryUpdateEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val industry: String, // Specific industry or "Cross-Industry"
    val headline: String,
    val source: String,
    val summary: String,
    val aiActionTakeaway: String,
    val impactBadge: String, // "Algorithm Shift", "High Impact", "Growth Opportunity", "Policy Alert"
    val channelTag: String, // "Meta", "Google", "TikTok", "Cross-Channel"
    val publishedAgo: String = "Today",
    val isBookmarked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "campaigns")
data class CampaignEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val channel: String, // "Meta", "Google", "TikTok"
    val objective: String, // "Conversions", "Lead Gen", "Traffic", "Brand Awareness"
    val status: String, // "Scaling", "Optimizing", "Fatigued", "Paused"
    val spend: Double,
    val impressions: Long,
    val clicks: Long,
    val conversions: Long,
    val revenue: Double,
    val lastAuditNote: String = "",
    val healthScore: Int = 85,
    val createdAt: Long = System.currentTimeMillis()
) {
    val roas: Double
        get() = if (spend > 0) revenue / spend else 0.0

    val cpa: Double
        get() = if (conversions > 0) spend / conversions else 0.0

    val ctr: Double
        get() = if (impressions > 0) (clicks.toDouble() / impressions) * 100.0 else 0.0

    val cvr: Double
        get() = if (clicks > 0) (conversions.toDouble() / clicks) * 100.0 else 0.0
}

@Entity(tableName = "audience_personas")
data class AudiencePersonaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val niche: String,
    val title: String,
    val demographics: String,
    val psychographics: String,
    val corePainPoints: String,
    val deepDesires: String,
    val primaryObjections: String,
    val metaHook: String,
    val tikTokHook: String,
    val googleSearchHook: String,
    val engagementPlaybook: String,
    val demographicCategory: String = "B2B Decision Makers",
    val ageGroup: String = "25-44",
    val incomeBracket: String = "$100k-$150k",
    val locationRegion: String = "North America & UK",
    val buyingIntentStage: String = "High-Intent Evaluators",
    val statisticalData: String = "",
    val scientificFramework: String = "",
    val sourceMaterial: String = "",
    val privacyAndEthicsNote: String = "",
    val industry: String = "",
    val mission: String = "",
    val workType: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_ad_copies")
data class SavedAdCopyEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val channel: String,
    val angleType: String,
    val headline: String,
    val bodyText: String,
    val callToAction: String,
    val score: Int = 90,
    val rationale: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "optimization_rules")
data class OptimizationRuleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val conditionText: String,
    val actionText: String,
    val channel: String,
    val isEnabled: Boolean = true,
    val impactEstimate: String
)

@Entity(tableName = "economic_indicators")
data class EconomicIndicatorEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val code: String, // "FED_RATE", "CPI_INFLATION", "CONSUMER_SENTIMENT", "AD_CPM_INDEX", "ECOM_RETAIL", "CAC_INDEX", "DXY_DOLLAR", "NFIB_OPTIMISM"
    val title: String,
    val category: String, // "Monetary Policy & Rates", "Inflation & Cost of Living", "Consumer & Retail", "Ad Auction Economics", "Currency & Trade", "Business Confidence"
    val currentValue: Double,
    val previousValue: Double,
    val unit: String,
    val changePercent: Double,
    val trendDirection: String, // "FALLING", "RISING", "STABLE"
    val trendStatus: String, // e.g. "Dovish Easing", "Cooling Inflation", "Bullish Demand"
    val impactLevel: String, // "Critical", "High Impact", "Moderate"
    val impactSummary: String,
    val actionRecommendation: String,
    val historicalTrendPoints: String, // comma-separated e.g. "5.50,5.50,5.25,5.25,5.00,4.75"
    val frequency: String = "Monthly",
    val lastUpdated: String = "October 2026",
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val trendPointList: List<Double>
        get() = try {
            historicalTrendPoints.split(",")
                .mapNotNull { it.trim().toDoubleOrNull() }
                .ifEmpty { listOf(previousValue, currentValue) }
        } catch (e: Exception) {
            listOf(previousValue, currentValue)
        }
}

@Entity(tableName = "swot_analyses")
data class SwotAnalysisEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val businessName: String,
    val industry: String,
    val competitiveFocus: String,
    val strengths: String, // Newline or || separated items
    val weaknesses: String,
    val opportunities: String,
    val threats: String,
    val strategicActionPlan: String,
    val overallPositionScore: Int = 86,
    val createdAt: Long = System.currentTimeMillis()
) {
    val strengthsList: List<String>
        get() = strengths.split("\n").map { it.trim().removePrefix("•").removePrefix("-").trim() }.filter { it.isNotBlank() }

    val weaknessesList: List<String>
        get() = weaknesses.split("\n").map { it.trim().removePrefix("•").removePrefix("-").trim() }.filter { it.isNotBlank() }

    val opportunitiesList: List<String>
        get() = opportunities.split("\n").map { it.trim().removePrefix("•").removePrefix("-").trim() }.filter { it.isNotBlank() }

    val threatsList: List<String>
        get() = threats.split("\n").map { it.trim().removePrefix("•").removePrefix("-").trim() }.filter { it.isNotBlank() }
}


