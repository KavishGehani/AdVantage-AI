package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.data.model.AudiencePersonaEntity
import com.example.data.model.SwotAnalysisEntity
import com.example.ui.AiTaskState
import com.example.ui.components.AudiencePersonaDemographicsCategorizer
import com.example.ui.components.SwotAnalysisStudioSection
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PersonaAndSwotComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `AudiencePersonaDemographicsCategorizer renders, filters categories, and opens custom builder`() {
        var selectedCat = "All Segments"
        val samplePersonas = listOf(
            AudiencePersonaEntity(
                id = 1L,
                niche = "Enterprise Cloud Security",
                title = "The Risk-Conscious CISO",
                demographics = "Age 35-49 • $150k+ • North America",
                psychographics = "Values SOC-2 and zero-downtime deployment",
                corePainPoints = "Alert fatigue and compliance audits",
                deepDesires = "Automated threat remediation",
                primaryObjections = "Integration time",
                metaHook = "Eliminate 78% of false-positive SOC alerts.",
                tikTokHook = "Why CISOs are replacing legacy SIEMs:",
                googleSearchHook = "Zero-Trust Cloud Security | Instant SOC-2 Readiness",
                engagementPlaybook = "Interactive sandbox demo",
                demographicCategory = "B2B Decision Makers",
                ageGroup = "35-49",
                incomeBracket = "$150k+",
                locationRegion = "North America & Europe",
                buyingIntentStage = "High-Intent Evaluators"
            )
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    AudiencePersonaDemographicsCategorizer(
                        personas = samplePersonas,
                        selectedCategory = selectedCat,
                        onSelectCategory = { selectedCat = it },
                        onSaveCustomPersona = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
                        onUpdateCategory = { _, _ -> },
                        onDeletePersona = {},
                        onCopyHook = { _, _ -> }
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        // Verify categorizer header and persona card render
        composeTestRule.onNodeWithTag("audience_persona_demographics_categorizer").assertExists()
        composeTestRule.onNodeWithText("Target Demographic Categorizer").assertIsDisplayed()
        composeTestRule.onNodeWithText("The Risk-Conscious CISO").assertExists()

        // Click a demographic filter chip
        composeTestRule.onNodeWithTag("demographic_filter_b2b_decision_makers").performClick()
        composeTestRule.waitForIdle()
        assertEquals("B2B Decision Makers", selectedCat)

        // Open custom persona builder form
        composeTestRule.onNodeWithTag("toggle_define_persona_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("custom_persona_builder_card").assertExists()
    }

    @Test
    fun `SwotAnalysisStudioSection renders 4-quadrant matrix and toggles custom SWOT form`() {
        val sampleSwot = listOf(
            SwotAnalysisEntity(
                id = 1L,
                businessName = "AdVantage Growth Practice",
                industry = "Direct Response E-Commerce",
                competitiveFocus = "Full-Funnel Paid Social",
                strengths = "High-converting 3s video hooks\n3.9x blended ROAS",
                weaknesses = "High reliance on Meta auction CPMs",
                opportunities = "Launch $1,500/mo Creative Hook Retainer",
                threats = "Q4 auction CPM inflation (+14%)",
                strategicActionPlan = "1. Package video hooks into retainer upsell.",
                overallPositionScore = 89
            )
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    SwotAnalysisStudioSection(
                        userBusinessName = "AdVantage Growth Practice",
                        userIndustry = "Direct Response E-Commerce",
                        userMission = "Scale ROAS",
                        swotAiState = AiTaskState.Idle,
                        savedSwotList = sampleSwot,
                        onGenerateAiSwot = { _, _, _ -> },
                        onSaveAiSwot = {},
                        onSaveCustomSwot = { _, _, _, _, _, _, _, _, _ -> },
                        onDeleteSwot = {},
                        onCopyText = { _, _ -> }
                    )
                }
            }
        }

        composeTestRule.waitForIdle()

        // Verify SWOT studio header and 4-quadrant card exist in hierarchy
        composeTestRule.onNodeWithTag("swot_analysis_studio_section").assertExists()
        composeTestRule.onNodeWithText("SWOT Strategic Intelligence Matrix").assertIsDisplayed()
        composeTestRule.onNodeWithText("STRENGTHS").assertExists()
        composeTestRule.onNodeWithText("WEAKNESSES").assertExists()
        composeTestRule.onNodeWithText("OPPORTUNITIES").assertExists()
        composeTestRule.onNodeWithText("THREATS").assertExists()

        // Toggle custom SWOT matrix form
        composeTestRule.onNodeWithTag("toggle_manual_swot_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("manual_swot_builder_card").assertExists()
    }

    @Test
    fun `ShareAppLinkDialog displays public shareable URL and deep-link tab resolver maps tabs accurately`() {
        assertEquals(0, com.example.ui.resolveDeepLinkTabIndex(null))
        assertEquals(1, com.example.ui.resolveDeepLinkTabIndex("advisor"))
        assertEquals(2, com.example.ui.resolveDeepLinkTabIndex("clients"))
        assertEquals(3, com.example.ui.resolveDeepLinkTabIndex("economy"))
        assertEquals(4, com.example.ui.resolveDeepLinkTabIndex("personas"))
        assertEquals(4, com.example.ui.resolveDeepLinkTabIndex("swot"))
        assertEquals(5, com.example.ui.resolveDeepLinkTabIndex("campaigns"))
        assertEquals(6, com.example.ui.resolveDeepLinkTabIndex("studio"))

        composeTestRule.setContent {
            MyApplicationTheme {
                com.example.ui.ShareAppLinkDialog(onDismiss = {})
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Share App via Public Link").assertIsDisplayed()
        composeTestRule.onNodeWithTag("shareable_app_url_box").assertExists()
        composeTestRule.onNodeWithTag("copy_shareable_link_button").assertExists()
        composeTestRule.onNodeWithTag("system_share_sheet_button").assertExists()
    }
}

