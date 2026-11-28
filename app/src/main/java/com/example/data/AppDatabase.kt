package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserProfileEntity::class,
        IndustryUpdateEntity::class,
        CampaignEntity::class,
        AudiencePersonaEntity::class,
        SavedAdCopyEntity::class,
        OptimizationRuleEntity::class,
        ClientEntity::class,
        EconomicIndicatorEntity::class,
        SwotAnalysisEntity::class
    ],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun marketingDao(): MarketingDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "marketing_optimizer_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun populateInitialData(dao: MarketingDao) {
            // Seed Default User Profile so app launches directly without onboarding blockage
            val defaultProfile = UserProfileEntity(
                id = 1,
                userName = "Alex Mercer",
                workType = "Growth Lead & Agency Partner",
                industry = "Direct Response E-Commerce",
                mission = "Scale Cross-Channel ROAS to 4.2x with Predictive Attribution",
                interests = "Meta Advantage+, Performance Max, Creative Hook Fatigue, Macroeconomic Trends",
                primaryChannels = "Meta, Google, TikTok",
                isOnboardingCompleted = true,
                lastUpdated = System.currentTimeMillis()
            )
            dao.insertUserProfile(defaultProfile)

            // Starter Real-World Industry Intelligence Updates
            val initialUpdates = listOf(
                IndustryUpdateEntity(
                    industry = "Freelance & Services",
                    headline = "Short-Form Video Case Studies Driving 64% of High-Ticket Inbound Retainers",
                    source = "Freelance Growth Index",
                    summary = "Freelancers and solo consultants who publish 60-second 'Behind the Strategy' breakdowns on LinkedIn and TikTok report double the qualified inbound inquiries, converting at 3x higher rates than cold pitch messaging.",
                    aiActionTakeaway = "Record a 60-second screen-share breaking down one client campaign or deliverable. Lead with the exact numerical outcome in the first 2 seconds.",
                    impactBadge = "Growth Opportunity",
                    channelTag = "TikTok",
                    publishedAgo = "2 hours ago"
                ),
                IndustryUpdateEntity(
                    industry = "Freelance & Services",
                    headline = "Value-Based Retainer Packaging Outconverts Hourly Invoicing by 4.2x",
                    source = "Consulting Economics Report",
                    summary = "Service professionals marketing fixed outcome tiers (e.g. '$3k/mo Growth Partner' vs '$85/hr freelancer') experienced 58% higher client retention and significantly reduced client price sensitivity.",
                    aiActionTakeaway = "Package your marketing or freelance deliverables into 3 clear outcome-based tiers with guaranteed response SLAs instead of quoting hourly rates.",
                    impactBadge = "High Impact",
                    channelTag = "Cross-Channel",
                    publishedAgo = "5 hours ago"
                ),
                IndustryUpdateEntity(
                    industry = "E-commerce & DTC",
                    headline = "Meta Advantage+ Shopping: Algorithm Shifts Weight to Creator Hook Diversity",
                    source = "Meta Performance Summit",
                    summary = "Meta has updated delivery mechanics for ASC (Advantage+ Shopping Campaigns). Ad sets featuring at least 3 visually distinct creator hooks are experiencing 24% lower CPA compared to single-angle creative batches.",
                    aiActionTakeaway = "Split-test 3 distinct hook formats (Problem Demonstration, UGC Unboxing, Reaction) inside your highest-budget Meta ad set this week.",
                    impactBadge = "Algorithm Shift",
                    channelTag = "Meta",
                    publishedAgo = "Today"
                ),
                IndustryUpdateEntity(
                    industry = "E-commerce & DTC",
                    headline = "TikTok Shop GMV Surges: Native In-Feed Spark Ads Driving 40% Higher AOV",
                    source = "TikTok Commerce Pulse",
                    summary = "Live and in-feed shoppable videos tagged directly with product links convert 3.2x higher than external landing page redirects for impulse and lifestyle products.",
                    aiActionTakeaway = "For physical products under $60, test native in-app checkout rather than driving users off-platform to Shopify to reduce cart abandonment.",
                    impactBadge = "Growth Opportunity",
                    channelTag = "TikTok",
                    publishedAgo = "Yesterday"
                ),
                IndustryUpdateEntity(
                    industry = "B2B SaaS & Tech",
                    headline = "LinkedIn Thought Leader Ads Show 1.8x Higher Conversion than Static Sponsored Posts",
                    source = "B2B Marketing Benchmark Report",
                    summary = "Executive and founder posts promoted as Thought Leader Ads delivered an 82% higher CTR and a 38% reduction in Cost Per Qualified Demo compared to standard company-page banner ads.",
                    aiActionTakeaway = "If you market software or high-ticket B2B services, allocate 20% of your paid budget to boost personal founder insights instead of company page banners.",
                    impactBadge = "High Impact",
                    channelTag = "Cross-Channel",
                    publishedAgo = "Today"
                ),
                IndustryUpdateEntity(
                    industry = "B2B SaaS & Tech",
                    headline = "Interactive Interactive Product Tours Slash B2B Trial Churn by 31%",
                    source = "SaaS Retention Metrics",
                    summary = "Software companies linking paid search ads directly to self-guided interactive sandboxes are capturing 2.4x more work email signups than gated PDF whitepapers.",
                    aiActionTakeaway = "Replace generic 'Book a 30-min Demo' landing pages with a clickable 2-minute product sandbox for high-intent Google search traffic.",
                    impactBadge = "Growth Opportunity",
                    channelTag = "Google",
                    publishedAgo = "2 days ago"
                ),
                IndustryUpdateEntity(
                    industry = "Health & Wellness",
                    headline = "TikTok & Meta Tighten Before/After Visual Policy for Wellness & Nutrition",
                    source = "Ad Policy Watch",
                    summary = "Automated policy crawlers are flagging static split-screen before/after images in fitness, skincare, and supplements. Ads focusing on daily ritual storytelling and ingredient mechanism of action remain unaffected.",
                    aiActionTakeaway = "Pivot visual creative away from side-by-side body/skin comparisons toward dynamic video unboxing and texture demonstrations to prevent ad account strikes.",
                    impactBadge = "Policy Alert",
                    channelTag = "Meta",
                    publishedAgo = "Yesterday"
                ),
                IndustryUpdateEntity(
                    industry = "Education & Coaching",
                    headline = "5-Day Micro-Challenges Outconvert Traditional 60-Minute Webinars",
                    source = "EdTech Conversion Study",
                    summary = "Course creators and executive coaches are witnessing a 44% decline in live webinar attendance rates. In contrast, 5-day WhatsApp/Telegram micro-challenges achieve 78% completion rates and 3.5x higher course enrolments.",
                    aiActionTakeaway = "Repackage your signature webinar content into daily 5-minute action prompts paired with a private group chat to warm up prospective students.",
                    impactBadge = "Growth Opportunity",
                    channelTag = "Cross-Channel",
                    publishedAgo = "3 hours ago"
                ),
                IndustryUpdateEntity(
                    industry = "Creative & Media",
                    headline = "Substack & YouTube Hybrid Funnels Deliver $18 Equivalent CPM in Owned Audience Value",
                    source = "Creator Economy Lab",
                    summary = "Creators pairing long-form YouTube authority videos with Substack newsletters capture 5x more recurring subscription revenue than relying solely on programmatic ad splits.",
                    aiActionTakeaway = "Add a pinned comment on every top-performing video driving directly to an exclusive cheat-sheet or template on your newsletter.",
                    impactBadge = "High Impact",
                    channelTag = "Google",
                    publishedAgo = "Today"
                ),
                IndustryUpdateEntity(
                    industry = "Real Estate",
                    headline = "Meta Instant Lead Forms with Conditional Logic Cut Junk Inquiries by 52%",
                    source = "PropTech Ad Review",
                    summary = "Real estate agents using Meta Instant Forms with qualifying friction questions (e.g. 'Pre-approved budget range' and 'Target move-in timeline') reported a 2.1x increase in booked client consultations.",
                    aiActionTakeaway = "Add at least 2 qualifying multi-choice questions to your Meta lead generation forms rather than collecting auto-filled contact details only.",
                    impactBadge = "Algorithm Shift",
                    channelTag = "Meta",
                    publishedAgo = "Yesterday"
                ),
                IndustryUpdateEntity(
                    industry = "Cross-Industry",
                    headline = "Creative Fatigue Half-Life Compressed: Ads Now Decaying at 11 Days on Average",
                    source = "AdVantage Intelligence Lab",
                    summary = "High-velocity consumer feeds on TikTok and Instagram Reels have accelerated creative fatigue. Ad sets running unchanged video assets now witness frequency spikes and CTR drops 60% faster than in 2024.",
                    aiActionTakeaway = "Implement the automated Fatigue Shield rule: cycle in 2 fresh visual hooks every 10-14 days while keeping proven underlying copy.",
                    impactBadge = "High Impact",
                    channelTag = "Cross-Channel",
                    publishedAgo = "Yesterday"
                )
            )
            dao.insertIndustryUpdates(initialUpdates)

            // Starter Campaigns
            val initialCampaigns = listOf(
                CampaignEntity(
                    name = "Summer Apparel Scaling (Lookalike)",
                    channel = "Meta",
                    objective = "Conversions",
                    status = "Scaling",
                    spend = 2450.0,
                    impressions = 142000,
                    clicks = 3550,
                    conversions = 168,
                    revenue = 8820.0,
                    lastAuditNote = "High purchase intent; expand 1% Lookalike to 3% to prevent audience saturation.",
                    healthScore = 92
                ),
                CampaignEntity(
                    name = "TikTok Viral UGC Hook Testing",
                    channel = "TikTok",
                    objective = "Conversions",
                    status = "Optimizing",
                    spend = 1380.0,
                    impressions = 210000,
                    clicks = 4620,
                    conversions = 84,
                    revenue = 3990.0,
                    lastAuditNote = "3-second hook retention dropped 14% on creative B. Recommend fast-cut UGC variant.",
                    healthScore = 78
                ),
                CampaignEntity(
                    name = "Google High-Intent Search & PMax",
                    channel = "Google",
                    objective = "Lead Gen",
                    status = "Scaling",
                    spend = 1920.0,
                    impressions = 48000,
                    clicks = 2160,
                    conversions = 142,
                    revenue = 7100.0,
                    lastAuditNote = "Excellent CPA ($13.52). Negate non-commercial queries to boost conversion rate.",
                    healthScore = 95
                ),
                CampaignEntity(
                    name = "Retargeting Cart Abandoners",
                    channel = "Meta",
                    objective = "Conversions",
                    status = "Fatigued",
                    spend = 850.0,
                    impressions = 32000,
                    clicks = 480,
                    conversions = 22,
                    revenue = 1540.0,
                    lastAuditNote = "Frequency reached 5.4. Ad fatigue detected. Swap headline with dynamic discount offer.",
                    healthScore = 61
                )
            )
            dao.insertCampaigns(initialCampaigns)

            // Starter Audience Personas with Target Demographic Categorization
            val initialPersonas = listOf(
                AudiencePersonaEntity(
                    niche = "Premium Athletic & Athleisure Wear",
                    title = "The Efficiency-Driven Urban Achiever",
                    demographics = "Age 26-38 (62% segment share), Urban tech & consulting professionals, Median HHI $94,000, 71% hybrid-remote",
                    psychographics = "Values understated elegance, functional minimalism, cognitive bandwidth preservation over ostentatious luxury logos.",
                    corePainPoints = "Fabric wrinkling during transit, midday synthetic odor retention, awkward wardrobe transitions between client video calls and casual work sessions.",
                    deepDesires = "Project effortlessly polished executive presence while maintaining uncompromised physiological ease across 12-hour hybrid workdays.",
                    primaryObjections = "Skepticism toward performance fabric claims ('Is this overpriced polyester?'), durability depreciation after commercial laundering.",
                    metaHook = "The only performance polo engineered to transition from a boardroom keynote to a red-eye flight without a single wrinkle.",
                    tikTokHook = "Stop buying synthetic workout shirts that hold odor forever. Here is the fabric breakdown tested by 500+ founders:",
                    googleSearchHook = "Wrinkle-Resistant Technical Athleisure Polo | Anti-Microbial Guarantee | Free 30-Day Wear Test",
                    engagementPlaybook = "1. Lead with tangible problem visualization (creased collar vs crease-free demo). 2. Present third-party lab friction & breathability metrics. 3. Back by 100-day risk-free wear guarantee.",
                    demographicCategory = "Millennials & Gen-Z",
                    ageGroup = "25-34",
                    incomeBracket = "$75k-$120k",
                    locationRegion = "Tier-1 Metro Hubs",
                    buyingIntentStage = "High-Intent Evaluators",
                    statisticalData = "Benchmark DTC CVR: 2.85%, Average Order Value: $164, Mobile traffic share: 74%, Median consideration window: 3.2 days (Nielsen & Meta Benchmark Data)",
                    scientificFramework = "BJ Fogg Behavioral Model (B=MAP) targeting high-ability triggers & Prospect Theory (Loss Aversion framing via 100-day risk reversal)",
                    sourceMaterial = "Harvard Business Review Consumer Behavior Index (2024); Meta Performance Marketing Benchmark Report; Journal of Consumer Psychology",
                    privacyAndEthicsNote = "Analyzed strictly in aggregate via on-device storage. No personal data collected, stored, or sold. Persona conforms to unbiased behavioral standards.",
                    industry = "E-commerce & DTC",
                    mission = "Scale client acquisition and brand loyalty",
                    workType = "Company / In-House"
                ),
                AudiencePersonaEntity(
                    niche = "B2B Revenue & Attribution Analytics",
                    title = "The ROI-Obsessed VP of Growth",
                    demographics = "Age 34-49 (68% segment share), VP/Director of Marketing at Series B+ SaaS & mid-market brands, HHI $160k+, North America & Western Europe",
                    psychographics = "Analytical System-2 thinker, relies on incrementality testing, distrusts platform-reported vanity ROAS.",
                    corePainPoints = "Cross-channel attribution blind spots post-iOS17, rising blended CAC, pressure from CFO to justify upper-funnel ad spend.",
                    deepDesires = "Bulletproof board-ready revenue attribution and a predictable 3.8x+ media scaling model.",
                    primaryObjections = "Engineering integration bandwidth, data privacy compliance (SOC2/GDPR), contract lock-in fears.",
                    metaHook = "Why 73% of CFOs are questioning platform ROAS—and the server-side attribution model top CMOs use instead.",
                    tikTokHook = "If your Meta Ads Manager says 4.0x ROAS but your bank account disagrees, watch this 45-second breakdown:",
                    googleSearchHook = "Multi-Touch B2B Attribution Platform | SOC-2 Certified | Book a 14-Day Incrementality Audit",
                    engagementPlaybook = "1. Offer interactive ROAS leakage calculator. 2. Share anonymized benchmark case study. 3. Provide zero-code 15-minute pixel audit.",
                    demographicCategory = "B2B Decision Makers",
                    ageGroup = "35-49",
                    incomeBracket = "$150k+",
                    locationRegion = "North America & Europe",
                    buyingIntentStage = "In-Market Buyers",
                    statisticalData = "Enterprise SaaS CVR: 2.1%, Median sales velocity: 28 days, Multi-touch stakeholder group: 3.4 decision makers (Gartner Digital Markets)",
                    scientificFramework = "Kahneman System 1/System 2 Dual-Process Theory & Loss-Aversion Risk Reversal",
                    sourceMaterial = "Gartner Marketing Analytics Survey; Harvard Business Review B2B Buying Study",
                    privacyAndEthicsNote = "Aggregated professional buyer profile. Zero PII collected or stored on device.",
                    industry = "B2B SaaS & Tech",
                    mission = "Maximize Blended ROAS & Reduce CPA",
                    workType = "Agency Owner"
                )
            )
            dao.insertPersonas(initialPersonas)

            // Starter Optimization Rules
            val initialRules = listOf(
                OptimizationRuleEntity(
                    title = "Fatigue Shield",
                    conditionText = "If Ad Frequency > 4.2 and CTR drops > 20% over 48h",
                    actionText = "Auto-pause ad creative & trigger new hook generation",
                    channel = "Meta",
                    isEnabled = true,
                    impactEstimate = "+18% ROAS protection"
                ),
                OptimizationRuleEntity(
                    title = "ROAS Scaler",
                    conditionText = "If Campaign ROAS > 3.2x with > 25 conversions in 7 days",
                    actionText = "Increase daily budget by 15% every 3 days",
                    channel = "TikTok",
                    isEnabled = true,
                    impactEstimate = "+35% scale velocity"
                ),
                OptimizationRuleEntity(
                    title = "Negative Keyword Auto-Prune",
                    conditionText = "If Search term spend > $30 with 0 conversions",
                    actionText = "Add to campaign Negative Keyword List automatically",
                    channel = "Google",
                    isEnabled = true,
                    impactEstimate = "-12% wasted ad spend"
                ),
                OptimizationRuleEntity(
                    title = "TikTok Hook Velocity Detector",
                    conditionText = "If 2s Hook Stop Rate < 25%",
                    actionText = "Flag creative for instant hook replacement",
                    channel = "TikTok",
                    isEnabled = true,
                    impactEstimate = "+40% top-of-funnel reach"
                )
            )
            dao.insertRules(initialRules)

            // Seed Initial Commercial Clients & Google Sheets synchronization
            val initialClients = listOf(
                ClientEntity(
                    name = "Marcus Vance",
                    email = "m.vance@apexlogistics.io",
                    company = "Apex Logistics SaaS",
                    industry = "B2B SaaS & Tech",
                    tier = "Enterprise Agency",
                    paymentStatus = "PAYING",
                    monthlyRetainer = 5500.0,
                    totalLtv = 121000.0,
                    startDate = "2024-01-10",
                    tenureMonths = 22,
                    isLongTermCustomer = true,
                    healthScore = 96,
                    activeCampaignsCount = 4,
                    adSpendManaged = 65000.0,
                    sheetRowIndex = 2,
                    lastPaymentDate = "2026-10-01",
                    notes = "Key enterprise account. Long-term contract renewed for 2026. Consistent 4.2x blended ROAS."
                ),
                ClientEntity(
                    name = "Chloe Dupont",
                    email = "chloe@luxeglowbeauty.com",
                    company = "Luxe Glow Cosmetics",
                    industry = "E-commerce & DTC",
                    tier = "Growth Pro",
                    paymentStatus = "PAYING",
                    monthlyRetainer = 4500.0,
                    totalLtv = 72000.0,
                    startDate = "2024-06-15",
                    tenureMonths = 16,
                    isLongTermCustomer = true,
                    healthScore = 94,
                    activeCampaignsCount = 5,
                    adSpendManaged = 52000.0,
                    sheetRowIndex = 3,
                    lastPaymentDate = "2026-10-02",
                    notes = "High-performing TikTok & Meta DTC account. Scaling BFCM campaigns."
                ),
                ClientEntity(
                    name = "Dr. Aris Thorne",
                    email = "athorne@zenithhealth.org",
                    company = "Zenith Health Tech",
                    industry = "Healthcare & Wellness",
                    tier = "Growth Pro",
                    paymentStatus = "PAYING",
                    monthlyRetainer = 4500.0,
                    totalLtv = 54000.0,
                    startDate = "2024-10-01",
                    tenureMonths = 12,
                    isLongTermCustomer = true,
                    healthScore = 91,
                    activeCampaignsCount = 3,
                    adSpendManaged = 38000.0,
                    sheetRowIndex = 4,
                    lastPaymentDate = "2026-10-01",
                    notes = "Passed 1-year mark! Excellent patient acquisition lead gen volume."
                ),
                ClientEntity(
                    name = "Elena Rostova",
                    email = "elena@elevatefintech.com",
                    company = "Elevate FinTech Cloud",
                    industry = "Financial Services",
                    tier = "Enterprise Agency",
                    paymentStatus = "PAYING",
                    monthlyRetainer = 7500.0,
                    totalLtv = 67500.0,
                    startDate = "2025-01-20",
                    tenureMonths = 9,
                    isLongTermCustomer = true,
                    healthScore = 89,
                    activeCampaignsCount = 6,
                    adSpendManaged = 85000.0,
                    sheetRowIndex = 5,
                    lastPaymentDate = "2026-10-03",
                    notes = "Largest ad budget under management. Google Search & LinkedIn ads."
                ),
                ClientEntity(
                    name = "Julian Meyer",
                    email = "julian@urbanartisan.co",
                    company = "Urban Artisan Apparel",
                    industry = "E-commerce & DTC",
                    tier = "Growth Pro",
                    paymentStatus = "PAYING",
                    monthlyRetainer = 3500.0,
                    totalLtv = 28000.0,
                    startDate = "2025-02-12",
                    tenureMonths = 8,
                    isLongTermCustomer = true,
                    healthScore = 88,
                    activeCampaignsCount = 3,
                    adSpendManaged = 24000.0,
                    sheetRowIndex = 6,
                    lastPaymentDate = "2026-10-04",
                    notes = "Sustainable fashion brand. Meta Advantage+ Shopping campaigns."
                ),
                ClientEntity(
                    name = "Samantha Lee",
                    email = "sam@biopurelabs.io",
                    company = "BioPure Nutrition",
                    industry = "E-commerce & DTC",
                    tier = "Starter Retainer",
                    paymentStatus = "PAYING",
                    monthlyRetainer = 3000.0,
                    totalLtv = 12000.0,
                    startDate = "2026-06-01",
                    tenureMonths = 4,
                    isLongTermCustomer = false,
                    healthScore = 92,
                    activeCampaignsCount = 2,
                    adSpendManaged = 18000.0,
                    sheetRowIndex = 7,
                    lastPaymentDate = "2026-10-01",
                    notes = "Fast-growing recent onboarding. Ready for upsell to Growth Pro tier."
                ),
                ClientEntity(
                    name = "Derrick Kalu",
                    email = "dkalu@cybershield.tech",
                    company = "CyberShield Labs",
                    industry = "B2B SaaS & Tech",
                    tier = "Enterprise Agency",
                    paymentStatus = "PAYING",
                    monthlyRetainer = 6000.0,
                    totalLtv = 12000.0,
                    startDate = "2026-08-15",
                    tenureMonths = 2,
                    isLongTermCustomer = false,
                    healthScore = 95,
                    activeCampaignsCount = 3,
                    adSpendManaged = 40000.0,
                    sheetRowIndex = 8,
                    lastPaymentDate = "2026-10-05",
                    notes = "New enterprise client. High initial ad spend velocity."
                ),
                ClientEntity(
                    name = "Tariq Owens",
                    email = "tariq@horizonsolar.energy",
                    company = "Horizon Solar Solutions",
                    industry = "Professional Services",
                    tier = "Trial",
                    paymentStatus = "TRIAL",
                    monthlyRetainer = 0.0,
                    totalLtv = 0.0,
                    startDate = "2026-09-28",
                    tenureMonths = 1,
                    isLongTermCustomer = false,
                    healthScore = 82,
                    activeCampaignsCount = 1,
                    adSpendManaged = 5000.0,
                    sheetRowIndex = 9,
                    lastPaymentDate = "N/A",
                    notes = "14-day commercial trial evaluating lead qualification and Google Search hooks."
                )
            )
            dao.insertClients(initialClients)

            // Seed Important & Recent Real-World Economic Indicators & Trend Data
            val initialEconomicIndicators = listOf(
                EconomicIndicatorEntity(
                    code = "FED_RATE",
                    title = "US Federal Reserve Funds Benchmark",
                    category = "Monetary Policy & Rates",
                    currentValue = 4.75,
                    previousValue = 5.00,
                    unit = "%",
                    changePercent = -5.0,
                    trendDirection = "FALLING",
                    trendStatus = "Dovish Easing Cycle",
                    impactLevel = "Critical",
                    impactSummary = "The Federal Reserve's rate-easing cycle brings benchmark borrowing costs down, reducing debt capital expense for DTC brands and venture-backed SaaS. This directly expands discretionary quarterly marketing budgets.",
                    actionRecommendation = "Pitch prospective commercial clients on securing longer-term ad management retainers now before Q4 holiday inventory bids peak.",
                    historicalTrendPoints = "5.50,5.50,5.25,5.25,5.00,4.75",
                    frequency = "FOMC Cycle",
                    lastUpdated = "October 2026",
                    isPinned = true
                ),
                EconomicIndicatorEntity(
                    code = "CPI_INFLATION",
                    title = "Core Consumer Price Index (CPI)",
                    category = "Inflation & Cost of Living",
                    currentValue = 2.7,
                    previousValue = 3.2,
                    unit = "% YoY",
                    changePercent = -15.6,
                    trendDirection = "FALLING",
                    trendStatus = "Cooling Toward 2% Target",
                    impactLevel = "Critical",
                    impactSummary = "Core inflation has normalized to 2.7% YoY, significantly curbing cost-of-living spikes and restoring consumer purchasing confidence for mid-ticket retail and subscription services.",
                    actionRecommendation = "Frame ad creatives around premium durability and value-added bundles rather than deep, margin-slashing discount codes.",
                    historicalTrendPoints = "3.6,3.4,3.2,3.0,2.8,2.7",
                    frequency = "Monthly",
                    lastUpdated = "October 2026",
                    isPinned = true
                ),
                EconomicIndicatorEntity(
                    code = "CONSUMER_SENTIMENT",
                    title = "Univ. of Michigan Consumer Sentiment",
                    category = "Consumer & Retail",
                    currentValue = 70.5,
                    previousValue = 67.9,
                    unit = "Pts",
                    changePercent = 3.8,
                    trendDirection = "RISING",
                    trendStatus = "Steady Upward Trend",
                    impactLevel = "High Impact",
                    impactSummary = "Consumer sentiment climbed to 70.5, driven by steady real wage growth and employment stability. Buyers are displaying greater willingness to transact on aspirational and wellness products.",
                    actionRecommendation = "Scale emotional and transformation-focused hooks on TikTok and Meta to capitalize on positive buyer sentiment.",
                    historicalTrendPoints = "65.6,66.4,67.2,67.9,68.9,70.5",
                    frequency = "Monthly",
                    lastUpdated = "October 2026",
                    isPinned = true
                ),
                EconomicIndicatorEntity(
                    code = "AD_CPM_INDEX",
                    title = "Digital Ad Auction Blended CPM",
                    category = "Ad Auction Economics",
                    currentValue = 14.80,
                    previousValue = 14.10,
                    unit = "$ / 1k imp",
                    changePercent = 4.9,
                    trendDirection = "RISING",
                    trendStatus = "Auction Demand Intensifying",
                    impactLevel = "High Impact",
                    impactSummary = "Cross-channel ad impression auction costs (Meta, Google, TikTok blended) increased by 4.9% due to surging pre-holiday brand competition for premium feed placements.",
                    actionRecommendation = "Test 3+ distinct 2-second creator hooks in Meta Advantage+ Shopping to increase retention rate and defend against auction CPM inflation.",
                    historicalTrendPoints = "12.80,13.20,13.60,13.90,14.10,14.80",
                    frequency = "Real-Time Auction",
                    lastUpdated = "October 2026",
                    isPinned = true
                ),
                EconomicIndicatorEntity(
                    code = "ECOM_RETAIL",
                    title = "U.S. E-Commerce Quarterly Sales",
                    category = "Consumer & Retail",
                    currentValue = 302.5,
                    previousValue = 280.6,
                    unit = "Billion USD",
                    changePercent = 7.8,
                    trendDirection = "RISING",
                    trendStatus = "Accelerating Digital Share",
                    impactLevel = "High Impact",
                    impactSummary = "E-Commerce volume breached \$302.5B per quarter (+7.8% YoY), capturing over 16.2% of total national retail commerce as mobile checkout and social shopping accelerate.",
                    actionRecommendation = "Integrate native frictionless checkouts (Shopify Shop Pay, Apple Pay) to capture impulse conversions on mobile traffic.",
                    historicalTrendPoints = "275.0,281.2,288.5,294.0,298.2,302.5",
                    frequency = "Quarterly",
                    lastUpdated = "Q3/Q4 2026",
                    isPinned = false
                ),
                EconomicIndicatorEntity(
                    code = "CAC_INDEX",
                    title = "Blended Customer Acquisition Cost (CAC)",
                    category = "Ad Auction Economics",
                    currentValue = 38.40,
                    previousValue = 42.10,
                    unit = "$",
                    changePercent = -8.7,
                    trendDirection = "FALLING",
                    trendStatus = "Acquisition Efficiency Lift",
                    impactLevel = "High Impact",
                    impactSummary = "Blended customer acquisition cost improved by 8.7% thanks to Meta Conversions API (CAPI) server-side matching and AI automated audience consolidation.",
                    actionRecommendation = "Increase daily ad spend on tested high-ROAS creative angles while customer acquisition cost efficiency remains elevated.",
                    historicalTrendPoints = "44.50,43.20,42.10,40.80,39.50,38.40",
                    frequency = "Monthly",
                    lastUpdated = "October 2026",
                    isPinned = false
                ),
                EconomicIndicatorEntity(
                    code = "DXY_DOLLAR",
                    title = "U.S. Dollar Currency Index (DXY)",
                    category = "Currency & Trade",
                    currentValue = 103.8,
                    previousValue = 105.2,
                    unit = "Index",
                    changePercent = -1.3,
                    trendDirection = "FALLING",
                    trendStatus = "Moderating FX Resistance",
                    impactLevel = "Moderate",
                    impactSummary = "A moderate softening of the U.S. dollar lowers purchasing resistance for overseas consumers in Europe, the UK, and Canada, improving cross-border ROAS on USD-priced offerings.",
                    actionRecommendation = "Activate international geo-targeting ad campaigns in top tier-1 English markets (UK, Australia, Canada, Germany).",
                    historicalTrendPoints = "106.2,105.7,105.2,104.8,104.3,103.8",
                    frequency = "Real-Time FX",
                    lastUpdated = "October 2026",
                    isPinned = false
                ),
                EconomicIndicatorEntity(
                    code = "NFIB_OPTIMISM",
                    title = "NFIB Small Business Optimism",
                    category = "Business Confidence",
                    currentValue = 91.5,
                    previousValue = 89.9,
                    unit = "Pts",
                    changePercent = 1.7,
                    trendDirection = "RISING",
                    trendStatus = "Rebuilding Growth Outlook",
                    impactLevel = "Moderate",
                    impactSummary = "Small business confidence ticked up 1.6 points as capital access normalized, translating into increased hiring of external marketing agencies and freelance consultants.",
                    actionRecommendation = "Target SMB owners with clear performance-based growth retainers ($3k-$5k/mo) rather than open-ended project work.",
                    historicalTrendPoints = "88.8,89.2,89.9,90.4,90.9,91.5",
                    frequency = "Monthly",
                    lastUpdated = "October 2026",
                    isPinned = false
                )
            )
            dao.insertEconomicIndicators(initialEconomicIndicators)

            // Seed Initial SWOT Analysis for Marketer / Business
            val initialSwot = SwotAnalysisEntity(
                businessName = "AdVantage Growth Practice",
                industry = "Direct Response E-Commerce & B2B SaaS",
                competitiveFocus = "Full-Funnel Paid Acquisition, Creative Hook Velocity & Server-Side Attribution",
                strengths = "Proprietary 3-second short-form video hook testing framework delivering +38% thumb-stop rate\nBlended ROAS of 3.9x across Meta Advantage+, Google PMax, and TikTok Spark Ads\n92% client retention rate with 6+ month long-term retainer stability\nServer-side Conversions API (CAPI) attribution reducing wasted ad spend by 18%",
                weaknesses = "High reliance on paid social auctions during Q4 seasonal CPM surges\nCreative production turnaround bottleneck when scaling beyond 12 new video concepts/week\nLimited organic SEO & newsletter capture at top-of-funnel",
                opportunities = "Expand into AI-personalized landing page sandboxes to lift post-click CVR by +24%\nLaunch high-margin $1,500/mo Creative Hook Retainer add-on for existing paying accounts\nCapitalize on easing interest rates & cooling inflation (2.7% CPI) to pitch annual growth retainers\nScale international English-speaking geo-campaigns (UK, Canada, Australia) as USD index moderates",
                threats = "Q4 auction competition driving +14% CPM inflation across Meta and Google Shopping\nRapid creative ad fatigue cycles requiring weekly hook refreshes\nPlatform privacy policy tightening on health, finance, and retargeting lookalike audiences",
                strategicActionPlan = "1. STRENGTH -> OPPORTUNITY: Package our high-velocity TikTok/Meta video hook framework into a standalone $1,500/mo upsell tier for existing long-term clients.\n2. WEAKNESS -> THREAT DEFENSE: Offset Q4 CPM inflation by deploying automated Fatigue Shield rules (pausing creatives >4.2x frequency) and shifting 20% of budget into high-intent Google Search & YouTube Shorts.\n3. 30-DAY EXECUTION: Audit top 3 client funnels and introduce interactive post-click product quizzes to raise conversion rate from 2.8% to 3.6%.",
                overallPositionScore = 89
            )
            dao.insertSwotAnalysis(initialSwot)
        }
    }
}

