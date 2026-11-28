package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.model.AudiencePersonaEntity
import com.example.data.model.CampaignEntity
import com.example.data.model.IndustryUpdateEntity
import com.example.data.model.UserProfileEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var db: AppDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun `verify app name string resource`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("AdVantage AI", appName)
    }

    @Test
    fun `campaign math calculations are accurate`() {
        val campaign = CampaignEntity(
            name = "Test Scaling",
            channel = "Meta",
            objective = "Conversions",
            status = "Scaling",
            spend = 1000.0,
            impressions = 50000,
            clicks = 1500,
            conversions = 50,
            revenue = 3500.0
        )

        assertEquals(3.5, campaign.roas, 0.001)
        assertEquals(20.0, campaign.cpa, 0.001)
        assertEquals(3.0, campaign.ctr, 0.001)
        assertEquals(3.333, campaign.cvr, 0.01)
    }

    @Test
    fun `insert and retrieve audience persona in Room database`() = runBlocking {
        val persona = AudiencePersonaEntity(
            niche = "Ergonomic Chairs",
            title = "The Work-From-Home Developer",
            demographics = "Age 25-40, remote engineers",
            psychographics = "Cares about spine health and longevity",
            corePainPoints = "Lower back stiffness after 8 hours",
            deepDesires = "Zero pain during marathon coding sessions",
            primaryObjections = "Will it fit my body height?",
            metaHook = "Say goodbye to 3PM lower back cramps.",
            tikTokHook = "The chair 100k programmers swear by:",
            googleSearchHook = "Ergonomic Developer Chair | 100-Day Risk-Free Trial",
            engagementPlaybook = "Highlight Lumbar MRI comparison"
        )

        val id = db.marketingDao().insertPersona(persona)
        assertTrue(id > 0)

        val list = db.marketingDao().getAllPersonas().first()
        assertEquals(1, list.size)
        assertEquals("The Work-From-Home Developer", list[0].title)
    }

    @Test
    fun `save and retrieve user onboarding profile`() = runBlocking {
        val profile = UserProfileEntity(
            id = 1,
            userName = "Sarah Miller",
            workType = "Freelancer / Consultant",
            industry = "E-commerce & DTC",
            mission = "Scale High-Paying Clients",
            interests = "Meta, TikTok",
            primaryChannels = "Meta, TikTok",
            isOnboardingCompleted = true
        )

        db.marketingDao().insertUserProfile(profile)

        val retrieved = db.marketingDao().getUserProfile().first()
        assertNotNull(retrieved)
        assertEquals("Sarah Miller", retrieved?.userName)
        assertEquals("Freelancer / Consultant", retrieved?.workType)
        assertEquals("E-commerce & DTC", retrieved?.industry)
        assertTrue(retrieved?.isOnboardingCompleted == true)
    }

    @Test
    fun `insert and filter real-world industry updates`() = runBlocking {
        val updates = listOf(
            IndustryUpdateEntity(
                industry = "E-commerce & DTC",
                headline = "Meta Advantage+ Shopping update",
                source = "Meta Summit",
                summary = "ASC algorithm shifts weight to creator hooks.",
                aiActionTakeaway = "Test 3 hooks.",
                impactBadge = "Algorithm Shift",
                channelTag = "Meta"
            ),
            IndustryUpdateEntity(
                industry = "B2B SaaS & Tech",
                headline = "LinkedIn Thought Leader Ad Growth",
                source = "B2B Index",
                summary = "Founder posts outperform company ads.",
                aiActionTakeaway = "Boost founder posts.",
                impactBadge = "High Impact",
                channelTag = "Cross-Channel"
            )
        )

        db.marketingDao().insertIndustryUpdates(updates)

        val all = db.marketingDao().getAllIndustryUpdates().first()
        assertEquals(2, all.size)

        val filtered = db.marketingDao().getUpdatesForIndustry("E-commerce & DTC").first()
        assertEquals(1, filtered.size)
        assertEquals("Meta Advantage+ Shopping update", filtered[0].headline)
    }

    @Test
    fun `verify freelancer role profile and services industry queries`() = runBlocking {
        val freelancerProfile = UserProfileEntity(
            id = 1,
            userName = "Jordan Freelance Growth",
            workType = "Freelancer / Consultant",
            industry = "Freelance & Services",
            mission = "Acquire High-Paying Clients & Retainers",
            interests = "Video Hook Psychology, Retainer Packaging",
            primaryChannels = "LinkedIn Ads, TikTok",
            isOnboardingCompleted = true
        )

        db.marketingDao().insertUserProfile(freelancerProfile)
        val profile = db.marketingDao().getUserProfile().first()

        assertNotNull(profile)
        assertEquals("Freelancer / Consultant", profile?.workType)
        assertEquals("Freelance & Services", profile?.industry)
        assertEquals("Acquire High-Paying Clients & Retainers", profile?.mission)
        assertTrue(profile?.isOnboardingCompleted == true)
    }

    @Test
    fun `verify company in-house marketer profile`() = runBlocking {
        val companyProfile = UserProfileEntity(
            id = 1,
            userName = "Acme Growth Team",
            workType = "Company / In-House Marketer",
            industry = "B2B SaaS & Tech",
            mission = "Maximize Blended ROAS & Reduce CPA",
            interests = "Automated Optimization Rules, Google Search",
            primaryChannels = "Google Ads & PMax, Meta",
            isOnboardingCompleted = true
        )

        db.marketingDao().insertUserProfile(companyProfile)
        val profile = db.marketingDao().getUserProfile().first()

        assertNotNull(profile)
        assertEquals("Company / In-House Marketer", profile?.workType)
        assertEquals("B2B SaaS & Tech", profile?.industry)
    }

    @Test
    fun `verify audience persona persists scientific framework and statistical benchmarks`() = runBlocking {
        val evidencePersona = AudiencePersonaEntity(
            niche = "B2B SaaS & Tech • Enterprise Growth",
            title = "The Risk-Averse Enterprise Buyer",
            demographics = "Ages 34-48 (58% segment), VP of Infrastructure, Median Budget $250k+",
            psychographics = "System 2 analytical evaluator, highly motivated by career loss-aversion",
            corePainPoints = "Compliance review bottlenecks, unbudgeted seat expansions",
            deepDesires = "Guaranteed deployment SLAs and executive peace-of-mind",
            primaryObjections = "Security certifications and hidden migration switching costs",
            metaHook = "Why 84% of IT Directors reject SaaS migrations before Phase 2",
            tikTokHook = "The single slide that convinced 40 enterprise CIOs to switch",
            googleSearchHook = "SOC-2 Certified Enterprise Cloud Migration | Zero-Downtime Guarantee",
            engagementPlaybook = "1. Deliver audited security whitepaper. 2. Offer proof-of-concept sandbox.",
            statisticalData = "Median enterprise consideration cycle: 46 days, CVR: 1.8%, Benchmark CAC: $1,420 (Gartner Index)",
            scientificFramework = "Kahneman System 1 vs System 2 Dual-Process Theory & Prospect Theory Loss Aversion",
            sourceMaterial = "Harvard Business Review B2B Buyer Dynamics (2024); Gartner Enterprise Tech Survey",
            privacyAndEthicsNote = "Aggregated cognitive decision modeling. Zero PII collected or stored. Unbiased analysis.",
            industry = "B2B SaaS & Tech",
            mission = "Scale pipeline velocity and enterprise contract value",
            workType = "Company / In-House"
        )

        val id = db.marketingDao().insertPersona(evidencePersona)
        assertTrue(id > 0)

        val personas = db.marketingDao().getAllPersonas().first()
        assertEquals(1, personas.size)
        val loaded = personas[0]

        assertEquals("The Risk-Averse Enterprise Buyer", loaded.title)
        assertEquals("B2B SaaS & Tech", loaded.industry)
        assertTrue(loaded.statisticalData.contains("Gartner Index"))
        assertTrue(loaded.scientificFramework.contains("Dual-Process Theory"))
        assertTrue(loaded.sourceMaterial.contains("Harvard Business Review"))
        assertTrue(loaded.privacyAndEthicsNote.contains("Zero PII"))
    }

    @Test
    fun `verify Gemini 4 quota detection identifies 429 and resource exhausted errors`() {
        // Quota exceeded scenarios
        assertTrue(com.example.ai.AiMarketingService.isQuotaExceededError(RuntimeException("HTTP 429: Too Many Requests")))
        assertTrue(com.example.ai.AiMarketingService.isQuotaExceededError(IllegalStateException("RESOURCE_EXHAUSTED: Quota exceeded for quota metric")))
        assertTrue(com.example.ai.AiMarketingService.isQuotaExceededError(Exception("Daily quota limit has been exceeded for gemini-4-argon")))
        assertTrue(com.example.ai.AiMarketingService.isQuotaExceededError(Exception("Rate limit reached, please retry later")))

        // Standard non-quota scenarios
        assertFalse(com.example.ai.AiMarketingService.isQuotaExceededError(NullPointerException("Missing field 'metaHook'")))
        assertFalse(com.example.ai.AiMarketingService.isQuotaExceededError(IllegalArgumentException("Invalid URL format")))
    }

    @Test
    fun `verify when Gemini 4 quota is exceeded, app switches to 3_8 Flash for everything that follows`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Ensure clean initial state
        com.example.ai.AiMarketingService.resetQuotaStateForTesting(context)
        assertFalse(com.example.ai.AiMarketingService.isProQuotaExceeded.get())
        assertEquals("gemini-4-argon", com.example.ai.AiMarketingService.getActiveModelName())

        // Simulate quota exceeded
        com.example.ai.AiMarketingService.markProQuotaExceeded(context, "Testing quota tripwire")

        // Must now be true and model must be 3.8 Flash for everything that follows
        assertTrue(com.example.ai.AiMarketingService.isProQuotaExceeded.get())
        assertEquals("gemini-3.8-flash", com.example.ai.AiMarketingService.getActiveModelName())
        assertEquals("gemini-3.8-flash", com.example.ai.AiMarketingService.activeEngineFlow.value)
        assertTrue(com.example.ai.AiMarketingService.isQuotaExceededFlow.value)

        // Reset state
        com.example.ai.AiMarketingService.resetQuotaStateForTesting(context)
        assertFalse(com.example.ai.AiMarketingService.isProQuotaExceeded.get())
        assertEquals("gemini-4-argon", com.example.ai.AiMarketingService.getActiveModelName())
    }

    @Test
    fun `commercial clients database filters paying clients and long term customers accurately`() = runBlocking {
        val client1 = com.example.data.model.ClientEntity(
            name = "Marcus Vance",
            email = "m.vance@apex.io",
            company = "Apex Logistics",
            industry = "B2B SaaS",
            paymentStatus = "PAYING",
            monthlyRetainer = 5500.0,
            totalLtv = 110000.0,
            tenureMonths = 20,
            isLongTermCustomer = true
        )
        val client2 = com.example.data.model.ClientEntity(
            name = "Chloe Dupont",
            email = "chloe@luxe.com",
            company = "Luxe Glow",
            industry = "E-commerce",
            paymentStatus = "PAYING",
            monthlyRetainer = 4000.0,
            totalLtv = 16000.0,
            tenureMonths = 4,
            isLongTermCustomer = false
        )
        val client3 = com.example.data.model.ClientEntity(
            name = "Trial User",
            email = "trial@test.com",
            company = "Beta Labs",
            industry = "Tech",
            paymentStatus = "TRIAL",
            monthlyRetainer = 0.0,
            totalLtv = 0.0,
            tenureMonths = 1,
            isLongTermCustomer = false
        )

        db.marketingDao().insertClients(listOf(client1, client2, client3))

        val all = db.marketingDao().getAllClients().first()
        val paying = db.marketingDao().getPayingClients().first()
        val longTerm = db.marketingDao().getLongTermCustomers().first()

        assertEquals(3, all.size)
        assertEquals(2, paying.size)
        assertTrue(paying.all { it.isPaying })
        assertEquals("Apex Logistics", paying[0].company) // Highest retainer first

        assertEquals(1, longTerm.size)
        assertEquals("Apex Logistics", longTerm[0].company)
        assertTrue(longTerm[0].isLongTerm)
        assertEquals(20, longTerm[0].tenureMonths)
    }

    @Test
    fun `Google Sheets repository correctly formats and parses client rows`() {
        val repo = com.example.data.remote.GoogleSheetsRepository()
        val clients = listOf(
            com.example.data.model.ClientEntity(
                name = "Elena Rostova",
                email = "elena@elevate.com",
                company = "Elevate FinTech",
                industry = "Financial Services",
                tier = "Enterprise Agency",
                paymentStatus = "PAYING",
                monthlyRetainer = 7500.0,
                totalLtv = 67500.0,
                startDate = "2025-01-20",
                tenureMonths = 9,
                isLongTermCustomer = true,
                healthScore = 89,
                adSpendManaged = 85000.0
            )
        )

        val formattedRows = repo.formatClientsForSheets(clients)
        assertEquals(2, formattedRows.size) // 1 Header row + 1 Data row
        assertEquals("Client Name", formattedRows[0][0])
        assertEquals("Elena Rostova", formattedRows[1][0])
        assertEquals("Elevate FinTech", formattedRows[1][2])
        assertEquals("PAYING", formattedRows[1][5])

        val parsedClients = repo.parseRowsToClients(formattedRows)
        assertEquals(1, parsedClients.size)
        val parsed = parsedClients[0]
        assertEquals("Elena Rostova", parsed.name)
        assertEquals("Elevate FinTech", parsed.company)
        assertEquals("PAYING", parsed.paymentStatus)
        assertEquals(7500.0, parsed.monthlyRetainer, 0.01)
        assertTrue(parsed.isLongTerm)
    }

    @Test
    fun `audience personas can be saved, categorized, and filtered by target demographic segment`() = runBlocking {
        val genZPersona = AudiencePersonaEntity(
            niche = "DTC Skincare",
            title = "The Ingredient-Conscious Gen-Z Shopper",
            demographics = "Ages 20-29, Urban Metro",
            psychographics = "Values transparency and creator reviews",
            corePainPoints = "Harsh synthetics and greenwashing",
            deepDesires = "Clear glass skin in 14 days",
            primaryObjections = "Does it actually work on sensitive skin?",
            metaHook = "Stop putting 12-step synthetics on your barrier.",
            tikTokHook = "3 ingredients dermatologists actually use:",
            googleSearchHook = "Clinical Barrier Repair Serum | Dermatologist Tested",
            engagementPlaybook = "Creator UGC before/afters",
            demographicCategory = "Millennials & Gen-Z",
            ageGroup = "18-24",
            incomeBracket = "$50k-$85k",
            locationRegion = "Tier-1 Metro Hubs",
            buyingIntentStage = "In-Market Buyers"
        )

        val b2bPersona = AudiencePersonaEntity(
            niche = "Cloud FinOps SaaS",
            title = "The ROI-Driven VP of Engineering",
            demographics = "Ages 35-49, Enterprise Tech",
            psychographics = "Risk-averse, demands SOC-2 and fast payback",
            corePainPoints = "Unpredictable AWS/GCP cloud spend spikes",
            deepDesires = "Automated 28% cloud cost reduction",
            primaryObjections = "Engineering implementation bandwidth",
            metaHook = "Cut AWS waste by 28% without touching production code.",
            tikTokHook = "How Series B CTOs trim $40k/mo in cloud bills:",
            googleSearchHook = "Automated Cloud FinOps Platform | Zero-Agent Setup",
            engagementPlaybook = "Interactive ROI calculator",
            demographicCategory = "B2B Decision Makers",
            ageGroup = "35-49",
            incomeBracket = "$150k+",
            locationRegion = "North America & Europe",
            buyingIntentStage = "High-Intent Evaluators"
        )

        db.marketingDao().insertPersonas(listOf(genZPersona, b2bPersona))

        val allPersonas = db.marketingDao().getAllPersonas().first()
        assertEquals(2, allPersonas.size)

        val b2bFiltered = db.marketingDao().getPersonasByDemographicCategory("B2B Decision Makers").first()
        assertEquals(1, b2bFiltered.size)
        assertEquals("The ROI-Driven VP of Engineering", b2bFiltered[0].title)
        assertEquals("35-49", b2bFiltered[0].ageGroup)
        assertEquals("$150k+", b2bFiltered[0].incomeBracket)

        // Re-categorize B2B persona to Enterprise Buyers and verify update
        val updatedPersona = b2bFiltered[0].copy(demographicCategory = "Enterprise Buyers")
        db.marketingDao().updatePersona(updatedPersona)

        val enterpriseFiltered = db.marketingDao().getPersonasByDemographicCategory("Enterprise Buyers").first()
        assertEquals(1, enterpriseFiltered.size)
        assertEquals("The ROI-Driven VP of Engineering", enterpriseFiltered[0].title)
    }

    @Test
    fun `SWOT analysis entity persists and parses strengths, weaknesses, opportunities, and threats`() = runBlocking {
        val swot = com.example.data.model.SwotAnalysisEntity(
            businessName = "Apex Growth Studio",
            industry = "B2B SaaS & DTC E-Commerce",
            competitiveFocus = "Paid Social Creative Velocity & Attribution",
            strengths = "Proprietary 3-second hook library\n4.2x blended client ROAS\n92% 12-month client retention",
            weaknesses = "High dependency on Meta auction CPMs\nManual video editing bottleneck",
            opportunities = "Expand into B2B LinkedIn Video Ads\nLaunch $2,000/mo creative testing retainer",
            threats = "Q4 auction CPM inflation (+18%)\nSignal loss from privacy browser updates",
            strategicActionPlan = "1. Productize creative hook retainers for B2B SaaS.\n2. Automate ad fatigue rules at 2.8x frequency.",
            overallPositionScore = 89
        )

        val id = db.marketingDao().insertSwotAnalysis(swot)
        assertTrue(id > 0)

        val allSwot = db.marketingDao().getAllSwotAnalyses().first()
        assertEquals(1, allSwot.size)

        val loaded = allSwot[0]
        assertEquals("Apex Growth Studio", loaded.businessName)
        assertEquals(89, loaded.overallPositionScore)
        assertEquals(3, loaded.strengthsList.size)
        assertEquals("Proprietary 3-second hook library", loaded.strengthsList[0])
        assertEquals(2, loaded.weaknessesList.size)
        assertEquals(2, loaded.opportunitiesList.size)
        assertEquals(2, loaded.threatsList.size)
        assertTrue(loaded.strategicActionPlan.contains("Productize creative hook retainers"))

        db.marketingDao().deleteSwotAnalysis(loaded)
        val afterDelete = db.marketingDao().getAllSwotAnalyses().first()
        assertTrue(afterDelete.isEmpty())
    }

    @Test
    fun `populateInitialData seeds all tables including categorized personas and SWOT analysis without issues`() = runBlocking {
        val dao = db.marketingDao()
        AppDatabase.populateInitialData(dao)

        val profile = dao.getUserProfile().first()
        assertNotNull(profile)
        assertTrue(profile?.isOnboardingCompleted == true)

        val campaigns = dao.getAllCampaigns().first()
        assertTrue(campaigns.isNotEmpty())

        val personas = dao.getAllPersonas().first()
        assertTrue(personas.size >= 2)
        assertTrue(personas.any { it.demographicCategory == "Millennials & Gen-Z" })
        assertTrue(personas.any { it.demographicCategory == "B2B Decision Makers" })

        val swotList = dao.getAllSwotAnalyses().first()
        assertTrue(swotList.isNotEmpty())
        val firstSwot = swotList.first()
        assertEquals("AdVantage Growth Practice", firstSwot.businessName)
        assertTrue(firstSwot.strengthsList.isNotEmpty())
        assertTrue(firstSwot.weaknessesList.isNotEmpty())
        assertTrue(firstSwot.opportunitiesList.isNotEmpty())
        assertTrue(firstSwot.threatsList.isNotEmpty())

        val clients = dao.getAllClients().first()
        assertTrue(clients.isNotEmpty())

        val indicators = dao.getAllEconomicIndicators().first()
        assertTrue(indicators.isNotEmpty())
    }
}

