package com.example.ai

import android.content.Context
import android.util.Log
import com.example.data.model.FirestoreChatMessage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerateContentResponse
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

data class GroundingCitation(
    val title: String,
    val url: String
)

data class ChatResponseResult(
    val text: String,
    val modelEngine: String,
    val citations: List<GroundingCitation> = emptyList(),
    val isGrounded: Boolean = false
)

enum class ChatStrategistRole(
    val id: String,
    val title: String,
    val modelName: String,
    val badgeLabel: String,
    val description: String,
    val systemPrompt: String
) {
    DEEP_STRATEGY(
        id = "argon",
        title = "Deep Strategy",
        modelName = "gemini-4-argon",
        badgeLabel = "Executive Reasoning AI",
        description = "Complex market reasoning, attribution modeling & cross-channel budget synthesis.",
        systemPrompt = "You are the AdVantage Senior Chief Marketing Strategist & Econometric Architect. Solve complex marketing problems: ROAS diagnostics, blended CAC modeling, cross-channel budget allocation, full-funnel attribution, and macroeconomic positioning."
    ),
    GENERAL_MARKETING(
        id = "flash",
        title = "General Marketing",
        modelName = "gemini-3.8-flash",
        badgeLabel = "Adaptive Marketing AI",
        description = "Versatile campaign creation, ad copywriting, audience personas & real-time grounded intelligence.",
        systemPrompt = "You are the AdVantage Marketing Advisor. You provide versatile, end-to-end guidance across Meta Ads, Google Ads, TikTok, email nurture, and conversion rate optimization."
    ),
    FAST_EXECUTION(
        id = "lite",
        title = "Fast Assist",
        modelName = "gemini-3.1-flash-lite",
        badgeLabel = "High-Velocity AI",
        description = "Ultra-fast headline generation, taglines, ad angles & instant answers.",
        systemPrompt = "You are the AdVantage Rapid Copy & Execution Assistant. You deliver high-velocity creative hooks, viral headline options, snappy taglines, and punchy value propositions with zero fluff."
    )
}

enum class GroundingMode(val label: String, val iconDesc: String) {
    NONE("Direct AI", "Pure Model Reasoning"),
    GOOGLE_SEARCH("Google Search", "Live Real-Time Web Data"),
    GOOGLE_MAPS("Google Maps", "Geospatial & Local Business Data")
}

class AiChatService(private val context: Context) {

    private val TAG = "AiChatService"

    private val argonModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-argon",
            systemInstruction = content { text(ChatStrategistRole.DEEP_STRATEGY.systemPrompt) }
        )
    }

    private val flashModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content { text(ChatStrategistRole.GENERAL_MARKETING.systemPrompt) }
        )
    }

    private val flashLiteModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.1-flash-lite",
            systemInstruction = content { text(ChatStrategistRole.FAST_EXECUTION.systemPrompt) }
        )
    }

    private val searchGroundedModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text("You are the AdVantage Grounded Intelligence Advisor with real-time Google Search access. Base answers on verified, current web content and recent advertising trends.")
            },
            tools = listOf(Tool.googleSearch())
        )
    }

    private val mapsGroundedModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text("You are the AdVantage Local Business & Geospatial Strategist with real-time Google Maps access. Provide hyper-local competitive intelligence, location demographics, venue density, and local marketing tactics.")
            },
            tools = listOf(Tool.googleMaps())
        )
    }

    suspend fun sendMessage(
        userMessage: String,
        role: ChatStrategistRole,
        groundingMode: GroundingMode,
        history: List<FirestoreChatMessage>,
        appContextSummary: String = ""
    ): ChatResponseResult = withContext(Dispatchers.IO) {
        val (activeModel: GenerativeModel, engineName: String) = when (groundingMode) {
            GroundingMode.GOOGLE_SEARCH -> Pair(searchGroundedModel, "Search-Grounded Intelligence")
            GroundingMode.GOOGLE_MAPS -> Pair(mapsGroundedModel, "Geospatial Intelligence")
            GroundingMode.NONE -> when (role) {
                ChatStrategistRole.DEEP_STRATEGY -> Pair(argonModel, "Executive Reasoning Engine")
                ChatStrategistRole.GENERAL_MARKETING -> Pair(flashModel, "Adaptive Intelligence Engine")
                ChatStrategistRole.FAST_EXECUTION -> Pair(flashLiteModel, "High-Velocity Engine")
            }
        }

        val contents = mutableListOf<Content>()

        if (appContextSummary.isNotBlank()) {
            contents.add(content("user") {
                text("Context about my current marketing workspace:\n$appContextSummary")
            })
            contents.add(content("model") {
                text("Understood. I have integrated your active marketing context, campaign stats, and commercial benchmarks into my strategy.")
            })
        }

        val recentHistory = history.takeLast(8)
        for (msg in recentHistory) {
            contents.add(content(if (msg.role == "user") "user" else "model") {
                text(msg.text)
            })
        }

        contents.add(content("user") { text(userMessage) })

        try {
            val response: GenerateContentResponse = withTimeout(60_000L) {
                activeModel.generateContent(contents)
            }

            val text = response.text ?: "I analyzed your request, but could not produce a strategic output. Please rephrase."

            val citations = mutableListOf<GroundingCitation>()
            val candidate = response.candidates.firstOrNull()
            val groundingMetadata = candidate?.groundingMetadata

            groundingMetadata?.groundingChunks?.forEach { chunk ->
                val web = chunk.web
                if (web != null && !web.title.isNullOrBlank()) {
                    citations.add(
                        GroundingCitation(
                            title = web.title.orEmpty(),
                            url = web.uri.orEmpty()
                        )
                    )
                }
                val maps = chunk.maps
                if (maps != null && !maps.title.isNullOrBlank()) {
                    citations.add(
                        GroundingCitation(
                            title = maps.title.orEmpty(),
                            url = maps.uri.orEmpty()
                        )
                    )
                }
            }

            ChatResponseResult(
                text = text,
                modelEngine = engineName,
                citations = citations,
                isGrounded = groundingMode != GroundingMode.NONE
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Chat generation timed out", e)
            ChatResponseResult(
                text = "The AI strategy engine timed out after 60 seconds. Please try again with a shorter prompt.",
                modelEngine = engineName
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Chat generation error with $engineName", e)
            if (role == ChatStrategistRole.DEEP_STRATEGY && groundingMode == GroundingMode.NONE) {
                Log.w(TAG, "Cascading to gemini-3.8-flash fallback for chat.")
                try {
                    val fallbackResponse: GenerateContentResponse = withTimeout(60_000L) {
                        flashModel.generateContent(contents)
                    }
                    ChatResponseResult(
                        text = fallbackResponse.text ?: "Strategy synthesized.",
                        modelEngine = "Adaptive Engine (Fallback)"
                    )
                } catch (fallbackEx: Exception) {
                    ChatResponseResult(
                        text = "Unable to complete request: ${fallbackEx.localizedMessage ?: "Unknown AI error"}",
                        modelEngine = "Adaptive Strategy Engine"
                    )
                }
            } else {
                ChatResponseResult(
                    text = "Strategy request failed: ${e.localizedMessage ?: "Please check your network and try again."}",
                    modelEngine = engineName
                )
            }
        }
    }
}
