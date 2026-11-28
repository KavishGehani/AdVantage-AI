package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.ai.SwotAnalysisResult
import com.example.data.model.AudiencePersonaEntity
import com.example.data.model.SwotAnalysisEntity
import com.example.ui.AiTaskState
import com.example.ui.theme.CyanAccent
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

val DEMOGRAPHIC_CATEGORIES = listOf(
    "All Segments",
    "B2B Decision Makers",
    "High-Income Consumers",
    "Millennials & Gen-Z",
    "Enterprise Buyers",
    "SMB & Solopreneurs",
    "Parents & Families"
)

val ASSIGNABLE_DEMOGRAPHIC_CATEGORIES = DEMOGRAPHIC_CATEGORIES.drop(1)

val AGE_GROUP_OPTIONS = listOf("18-24", "25-34", "35-49", "50-64", "All Adults")
val INCOME_BRACKET_OPTIONS = listOf("$50k-$85k", "$75k-$120k", "$120k-$180k", "$150k+", "Enterprise Budget")
val REGION_OPTIONS = listOf("North America & UK", "Tier-1 Metro Hubs", "North America & Europe", "APAC & Global", "Nationwide")
val INTENT_STAGE_OPTIONS = listOf("High-Intent Evaluators", "In-Market Buyers", "Problem-Aware Researchers", "Repeat VIPs")

/**
 * Dedicated Composable function to define, categorize, filter, and display user audience personas
 * by target demographics.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AudiencePersonaDemographicsCategorizer(
    personas: List<AudiencePersonaEntity>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    onSaveCustomPersona: (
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
    ) -> Unit,
    onUpdateCategory: (AudiencePersonaEntity, String) -> Unit,
    onDeletePersona: (AudiencePersonaEntity) -> Unit,
    onCopyHook: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDefineBuilder by remember { mutableStateOf(false) }

    // Custom Persona Definition state
    var title by remember { mutableStateOf("") }
    var niche by remember { mutableStateOf("") }
    var selectedCategoryForNew by remember { mutableStateOf(ASSIGNABLE_DEMOGRAPHIC_CATEGORIES.first()) }
    var selectedAge by remember { mutableStateOf("25-34") }
    var selectedIncome by remember { mutableStateOf("$75k-$120k") }
    var selectedRegion by remember { mutableStateOf("Tier-1 Metro Hubs") }
    var selectedIntent by remember { mutableStateOf("High-Intent Evaluators") }
    var psychographics by remember { mutableStateOf("") }
    var corePainPoints by remember { mutableStateOf("") }
    var deepDesires by remember { mutableStateOf("") }
    var primaryObjections by remember { mutableStateOf("") }
    var metaHook by remember { mutableStateOf("") }
    var tikTokHook by remember { mutableStateOf("") }
    var googleSearchHook by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("audience_persona_demographics_categorizer"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Demographic Categorization Header & Define Toggle Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF1E1738),
                            Color(0xFF131D31)
                        )
                    )
                )
                .border(1.dp, ElectricViolet.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(CyanAccent.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Groups,
                                contentDescription = null,
                                tint = CyanAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Target Demographic Categorizer",
                                color = TextIceWhite,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Define, segment & organize audience personas by demographic cohort",
                                color = TextMutedSlate,
                                fontSize = 10.5.sp
                            )
                        }
                    }

                    Button(
                        onClick = { showDefineBuilder = !showDefineBuilder },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (showDefineBuilder) ElectricCoral else ElectricViolet
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("toggle_define_persona_button")
                    ) {
                        Icon(
                            imageVector = if (showDefineBuilder) Icons.Default.ExpandLess else Icons.Default.PersonAdd,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (showDefineBuilder) "Hide Builder" else "Define Persona",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Demographic Category Filter Chips with Counts
                Text(
                    text = "FILTER BY TARGET DEMOGRAPHIC SEGMENT",
                    color = CyanAccent,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DEMOGRAPHIC_CATEGORIES.forEach { category ->
                        val isSelected = selectedCategory.equals(category, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) CyanAccent.copy(alpha = 0.22f) else DarkSlateCardElevated
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) CyanAccent else DarkSlateBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { onSelectCategory(category) }
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                                .testTag("demographic_filter_${category.lowercase().replace(" ", "_")}")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Category,
                                    contentDescription = null,
                                    tint = if (isSelected) CyanAccent else TextMutedSlate,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = category,
                                    color = if (isSelected) TextIceWhite else TextMutedSlate,
                                    fontSize = 10.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // Interactive Custom Persona & Demographic Builder Form
        if (showDefineBuilder) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSlateCard)
                    .border(1.dp, CyanAccent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
                    .testTag("custom_persona_builder_card")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PersonAdd,
                            contentDescription = null,
                            tint = CyanAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "DEFINE & CATEGORIZE NEW AUDIENCE PERSONA",
                            color = CyanAccent,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.6.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Persona Archetype Title", fontSize = 11.sp) },
                            placeholder = { Text("e.g. The Scaling Agency Founder", fontSize = 11.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("custom_persona_title_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanAccent,
                                unfocusedBorderColor = DarkSlateBorder,
                                focusedTextColor = TextIceWhite,
                                unfocusedTextColor = TextIceWhite,
                                focusedContainerColor = DarkSlateCardElevated,
                                unfocusedContainerColor = DarkSlateCardElevated,
                                focusedLabelColor = CyanAccent,
                                unfocusedLabelColor = TextMutedSlate
                            ),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = niche,
                            onValueChange = { niche = it },
                            label = { Text("Product / Niche", fontSize = 11.sp) },
                            placeholder = { Text("e.g. B2B MarTech", fontSize = 11.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("custom_persona_niche_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanAccent,
                                unfocusedBorderColor = DarkSlateBorder,
                                focusedTextColor = TextIceWhite,
                                unfocusedTextColor = TextIceWhite,
                                focusedContainerColor = DarkSlateCardElevated,
                                unfocusedContainerColor = DarkSlateCardElevated,
                                focusedLabelColor = CyanAccent,
                                unfocusedLabelColor = TextMutedSlate
                            ),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )
                    }

                    // Target Demographic Category Selector
                    Text(
                        text = "1. TARGET DEMOGRAPHIC SEGMENT CATEGORY",
                        color = ElectricVioletLight,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ASSIGNABLE_DEMOGRAPHIC_CATEGORIES.forEach { cat ->
                            val selected = selectedCategoryForNew == cat
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) ElectricViolet.copy(alpha = 0.3f) else DarkSlateCardElevated)
                                    .border(1.dp, if (selected) ElectricViolet else DarkSlateBorder, RoundedCornerShape(8.dp))
                                    .clickable { selectedCategoryForNew = cat }
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = cat,
                                    color = if (selected) TextIceWhite else TextMutedSlate,
                                    fontSize = 10.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Age Group & Income Bracket Selectors
                    Text(
                        text = "2. AGE BRACKET & HOUSEHOLD / BUDGET TIER",
                        color = ElectricVioletLight,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AGE_GROUP_OPTIONS.forEach { age ->
                            val selected = selectedAge == age
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) EmeraldGrowth.copy(alpha = 0.22f) else DarkSlateCardElevated)
                                    .border(1.dp, if (selected) EmeraldGrowth else DarkSlateBorder, RoundedCornerShape(8.dp))
                                    .clickable { selectedAge = age }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Age $age",
                                    color = if (selected) EmeraldGrowth else TextMutedSlate,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        INCOME_BRACKET_OPTIONS.forEach { inc ->
                            val selected = selectedIncome == inc
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) SunsetAmber.copy(alpha = 0.22f) else DarkSlateCardElevated)
                                    .border(1.dp, if (selected) SunsetAmber else DarkSlateBorder, RoundedCornerShape(8.dp))
                                    .clickable { selectedIncome = inc }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = inc,
                                    color = if (selected) SunsetAmber else TextMutedSlate,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Geographic Region & Buying Intent Stage
                    Text(
                        text = "3. GEOGRAPHIC REGION & BUYING INTENT STAGE",
                        color = ElectricVioletLight,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        REGION_OPTIONS.forEach { reg ->
                            val selected = selectedRegion == reg
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) CyanAccent.copy(alpha = 0.2f) else DarkSlateCardElevated)
                                    .border(1.dp, if (selected) CyanAccent else DarkSlateBorder, RoundedCornerShape(8.dp))
                                    .clickable { selectedRegion = reg }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = reg,
                                    color = if (selected) CyanAccent else TextMutedSlate,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        INTENT_STAGE_OPTIONS.forEach { stage ->
                            val selected = selectedIntent == stage
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) ElectricCoral.copy(alpha = 0.22f) else DarkSlateCardElevated)
                                    .border(1.dp, if (selected) ElectricCoral else DarkSlateBorder, RoundedCornerShape(8.dp))
                                    .clickable { selectedIntent = stage }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = stage,
                                    color = if (selected) ElectricCoral else TextMutedSlate,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Core Pain Points & Desires
                    OutlinedTextField(
                        value = corePainPoints,
                        onValueChange = { corePainPoints = it },
                        label = { Text("Core Pain Points & Frustrations", fontSize = 11.sp) },
                        placeholder = { Text("e.g. Wasted ad spend, manual reporting, high CPA...", fontSize = 11.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_persona_pain_points_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanAccent,
                            unfocusedBorderColor = DarkSlateBorder,
                            focusedTextColor = TextIceWhite,
                            unfocusedTextColor = TextIceWhite,
                            focusedContainerColor = DarkSlateCardElevated,
                            unfocusedContainerColor = DarkSlateCardElevated,
                            focusedLabelColor = CyanAccent,
                            unfocusedLabelColor = TextMutedSlate
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = deepDesires,
                            onValueChange = { deepDesires = it },
                            label = { Text("Deep Desires / Goals", fontSize = 11.sp) },
                            placeholder = { Text("Predictable 4x ROAS...", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanAccent,
                                unfocusedBorderColor = DarkSlateBorder,
                                focusedTextColor = TextIceWhite,
                                unfocusedTextColor = TextIceWhite,
                                focusedContainerColor = DarkSlateCardElevated,
                                unfocusedContainerColor = DarkSlateCardElevated,
                                focusedLabelColor = CyanAccent,
                                unfocusedLabelColor = TextMutedSlate
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )

                        OutlinedTextField(
                            value = metaHook,
                            onValueChange = { metaHook = it },
                            label = { Text("Primary Ad Hook", fontSize = 11.sp) },
                            placeholder = { Text("Stop wasting budget on...", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanAccent,
                                unfocusedBorderColor = DarkSlateBorder,
                                focusedTextColor = TextIceWhite,
                                unfocusedTextColor = TextIceWhite,
                                focusedContainerColor = DarkSlateCardElevated,
                                unfocusedContainerColor = DarkSlateCardElevated,
                                focusedLabelColor = CyanAccent,
                                unfocusedLabelColor = TextMutedSlate
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    Button(
                        onClick = {
                            val effectiveTitle = title.trim().ifBlank { "Target $selectedCategoryForNew Persona" }
                            val effectiveNiche = niche.trim().ifBlank { "Custom Demographic Segment" }
                            val demoSummary = "Segment: $selectedCategoryForNew • Age $selectedAge • Income/Tier: $selectedIncome • Region: $selectedRegion • Stage: $selectedIntent"
                            onSaveCustomPersona(
                                effectiveTitle,
                                effectiveNiche,
                                selectedCategoryForNew,
                                selectedAge,
                                selectedIncome,
                                selectedRegion,
                                selectedIntent,
                                demoSummary,
                                psychographics.trim(),
                                corePainPoints.trim(),
                                deepDesires.trim(),
                                primaryObjections.trim(),
                                metaHook.trim(),
                                tikTokHook.trim(),
                                googleSearchHook.trim()
                            )
                            title = ""
                            niche = ""
                            corePainPoints = ""
                            deepDesires = ""
                            metaHook = ""
                            showDefineBuilder = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGrowth),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("save_custom_persona_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = DarkSlateBg,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Save & Categorize under $selectedCategoryForNew",
                            color = DarkSlateBg,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }

        // Saved Personas Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (selectedCategory == "All Segments") {
                    "Categorized Audience Personas (${personas.size})"
                } else {
                    "$selectedCategory (${personas.size})"
                },
                color = TextIceWhite,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            if (selectedCategory != "All Segments") {
                Text(
                    text = "Show All",
                    color = CyanAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onSelectCategory("All Segments") }
                )
            }
        }

        if (personas.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSlateCard)
                    .border(1.dp, DarkSlateBorder, RoundedCornerShape(12.dp))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No personas categorized under '$selectedCategory' yet. Tap 'Define Persona' or generate one with AI!",
                    color = TextMutedSlate,
                    fontSize = 12.sp
                )
            }
        } else {
            personas.forEach { persona ->
                CategorizedPersonaCard(
                    persona = persona,
                    onUpdateCategory = { newCat -> onUpdateCategory(persona, newCat) },
                    onDelete = { onDeletePersona(persona) },
                    onCopyHook = onCopyHook
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategorizedPersonaCard(
    persona: AudiencePersonaEntity,
    onUpdateCategory: (String) -> Unit,
    onDelete: () -> Unit,
    onCopyHook: (String, String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var showCategorySwitcher by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkSlateCard)
            .border(1.dp, DarkSlateBorder, RoundedCornerShape(12.dp))
            .padding(12.dp)
            .testTag("categorized_persona_card_${persona.id}")
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    // Demographic Category Badge + Quick Recategorize
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CyanAccent.copy(alpha = 0.18f))
                                .border(0.8.dp, CyanAccent.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .clickable { showCategorySwitcher = !showCategorySwitcher }
                                .padding(horizontal = 7.dp, vertical = 2.5.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Category,
                                    contentDescription = null,
                                    tint = CyanAccent,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = persona.demographicCategory,
                                    color = CyanAccent,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(ElectricCoral.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.5.dp)
                        ) {
                            Text(
                                text = persona.buyingIntentStage,
                                color = ElectricCoral,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = persona.title,
                        color = TextIceWhite,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = persona.niche,
                        color = ElectricVioletLight,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showCategorySwitcher = !showCategorySwitcher },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Change Demographic Category",
                            tint = CyanAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Persona",
                            tint = ElectricCoral,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(onClick = { expanded = !expanded }, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Expand Persona",
                            tint = TextMutedSlate,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Demographic Pill Row (Age, Income, Location)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DemographicMetadataChip(
                    label = "Age: ${persona.ageGroup}",
                    color = EmeraldGrowth
                )
                DemographicMetadataChip(
                    label = "Income: ${persona.incomeBracket}",
                    color = SunsetAmber
                )
                DemographicMetadataChip(
                    label = persona.locationRegion,
                    color = ElectricVioletLight
                )
            }

            // Optional inline category switcher
            if (showCategorySwitcher) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkSlateCardElevated)
                        .border(1.dp, CyanAccent.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Column {
                        Text(
                            text = "ASSIGN TARGET DEMOGRAPHIC CATEGORY:",
                            color = CyanAccent,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ASSIGNABLE_DEMOGRAPHIC_CATEGORIES.forEach { cat ->
                                val isCurrent = persona.demographicCategory.equals(cat, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isCurrent) CyanAccent.copy(alpha = 0.25f) else DarkSlateCard)
                                        .border(1.dp, if (isCurrent) CyanAccent else DarkSlateBorder, RoundedCornerShape(6.dp))
                                        .clickable {
                                            onUpdateCategory(cat)
                                            showCategorySwitcher = false
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = cat,
                                        color = if (isCurrent) TextIceWhite else TextMutedSlate,
                                        fontSize = 10.sp,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))

                PersonaInfoDetailBlock("DEMOGRAPHICS PROFILE", persona.demographics, SunsetAmber)
                Spacer(modifier = Modifier.height(6.dp))
                PersonaInfoDetailBlock("PSYCHOGRAPHICS & DRIVERS", persona.psychographics, ElectricVioletLight)
                Spacer(modifier = Modifier.height(6.dp))
                PersonaInfoDetailBlock("CORE PAIN POINTS", persona.corePainPoints, ElectricCoral)
                Spacer(modifier = Modifier.height(6.dp))
                PersonaInfoDetailBlock("DEEP ASPIRATIONAL DESIRES", persona.deepDesires, EmeraldGrowth)
                Spacer(modifier = Modifier.height(6.dp))
                PersonaInfoDetailBlock("PRIMARY OBJECTIONS", persona.primaryObjections, SunsetAmber)

                if (persona.statisticalData.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    PersonaInfoDetailBlock("STATISTICAL BENCHMARKS", persona.statisticalData, TikTokCyan)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Copyable Channel Hooks
                CopyableHookRow(
                    channel = "Meta Hook",
                    hookText = persona.metaHook,
                    color = MetaBlue,
                    onCopy = { onCopyHook("Meta Hook", persona.metaHook) }
                )
                Spacer(modifier = Modifier.height(6.dp))
                CopyableHookRow(
                    channel = "TikTok 3s Hook",
                    hookText = persona.tikTokHook,
                    color = TikTokCyan,
                    onCopy = { onCopyHook("TikTok Hook", persona.tikTokHook) }
                )
                Spacer(modifier = Modifier.height(6.dp))
                CopyableHookRow(
                    channel = "Google Search Hook",
                    hookText = persona.googleSearchHook,
                    color = GoogleYellow,
                    onCopy = { onCopyHook("Google Hook", persona.googleSearchHook) }
                )
            }
        }
    }
}

@Composable
private fun DemographicMetadataChip(label: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.12f))
            .border(0.6.dp, color.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun PersonaInfoDetailBlock(title: String, content: String, color: Color) {
    Column {
        Text(
            text = title,
            color = color,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.4.sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = content,
            color = TextIceWhite,
            fontSize = 11.5.sp,
            lineHeight = 15.sp
        )
    }
}

@Composable
private fun CopyableHookRow(
    channel: String,
    hookText: String,
    color: Color,
    onCopy: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(DarkSlateCardElevated)
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = channel, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(text = "\"$hookText\"", color = TextIceWhite, fontSize = 11.5.sp)
            }
            IconButton(onClick = onCopy, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy Hook",
                    tint = color,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

/**
 * SWOT Analysis Studio Composable — helps marketers and businesses identify and act on
 * Strengths, Weaknesses, Opportunities to Grow, and Threats.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SwotAnalysisStudioSection(
    userBusinessName: String,
    userIndustry: String,
    userMission: String,
    swotAiState: AiTaskState<SwotAnalysisResult>,
    savedSwotList: List<SwotAnalysisEntity>,
    onGenerateAiSwot: (businessName: String, industry: String, competitiveFocus: String) -> Unit,
    onSaveAiSwot: (SwotAnalysisResult) -> Unit,
    onSaveCustomSwot: (
        businessName: String,
        industry: String,
        competitiveFocus: String,
        strengths: String,
        weaknesses: String,
        opportunities: String,
        threats: String,
        strategicActionPlan: String,
        overallPositionScore: Int
    ) -> Unit,
    onDeleteSwot: (SwotAnalysisEntity) -> Unit,
    onCopyText: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var businessName by remember(userBusinessName) {
        mutableStateOf(userBusinessName.ifBlank { "AdVantage Growth Practice" })
    }
    var industry by remember(userIndustry) {
        mutableStateOf(userIndustry.ifBlank { "Direct Response E-Commerce & SaaS" })
    }
    var competitiveFocus by remember(userMission) {
        mutableStateOf(userMission.ifBlank { "Full-Funnel Paid Acquisition, Video Hooks & Attribution" })
    }

    var showManualMatrixBuilder by remember { mutableStateOf(false) }

    // Manual SWOT form state
    var manualStrengths by remember {
        mutableStateOf("High-converting 3s video hooks\nStrong client retention & ROAS tracking")
    }
    var manualWeaknesses by remember {
        mutableStateOf("High dependence on Meta/Google auction CPMs\nCreative production bottlenecks")
    }
    var manualOpportunities by remember {
        mutableStateOf("Expand into untapped B2B & Gen-Z demographics\nLaunch $1,500/mo creative hook retainer upsell")
    }
    var manualThreats by remember {
        mutableStateOf("Q4 seasonal CPM inflation (+14%)\nRapid ad fatigue & privacy signal loss")
    }
    var manualActionPlan by remember {
        mutableStateOf("1. Package top-performing video hooks into a recurring retainer tier.\n2. Deploy automated Fatigue Shield rules to pause high-frequency ads.")
    }
    var manualScore by remember { mutableFloatStateOf(88f) }

    val focusPresets = listOf(
        "Paid Social & Creative Velocity",
        "B2B SaaS Lead Gen & Pipeline",
        "DTC E-Commerce Scaling & LTV",
        "Agency Retainer Expansion"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("swot_analysis_studio_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // SWOT Generator & Strategy Header Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF192628),
                            Color(0xFF15192E)
                        )
                    )
                )
                .border(1.dp, EmeraldGrowth.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmeraldGrowth.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = EmeraldGrowth,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "SWOT Strategic Intelligence Matrix",
                                color = TextIceWhite,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Identify Strengths, Weaknesses, Opportunities to Grow & Threats",
                                color = TextMutedSlate,
                                fontSize = 10.5.sp
                            )
                        }
                    }

                    Button(
                        onClick = { showManualMatrixBuilder = !showManualMatrixBuilder },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (showManualMatrixBuilder) ElectricCoral else DarkSlateCardElevated
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("toggle_manual_swot_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = TextIceWhite,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (showManualMatrixBuilder) "Close Form" else "Custom SWOT",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextIceWhite
                        )
                    }
                }

                // Business & Competitive Focus Inputs for AI Synthesis
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = businessName,
                        onValueChange = { businessName = it },
                        label = { Text("Marketer / Business Name", fontSize = 10.5.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("swot_business_name_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldGrowth,
                            unfocusedBorderColor = DarkSlateBorder,
                            focusedTextColor = TextIceWhite,
                            unfocusedTextColor = TextIceWhite,
                            focusedContainerColor = DarkSlateCardElevated,
                            unfocusedContainerColor = DarkSlateCardElevated,
                            focusedLabelColor = EmeraldGrowth,
                            unfocusedLabelColor = TextMutedSlate
                        ),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = industry,
                        onValueChange = { industry = it },
                        label = { Text("Industry / Sector", fontSize = 10.5.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("swot_industry_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldGrowth,
                            unfocusedBorderColor = DarkSlateBorder,
                            focusedTextColor = TextIceWhite,
                            unfocusedTextColor = TextIceWhite,
                            focusedContainerColor = DarkSlateCardElevated,
                            unfocusedContainerColor = DarkSlateCardElevated,
                            focusedLabelColor = EmeraldGrowth,
                            unfocusedLabelColor = TextMutedSlate
                        ),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                }

                OutlinedTextField(
                    value = competitiveFocus,
                    onValueChange = { competitiveFocus = it },
                    label = { Text("Core Offering, Funnel Focus or Growth Goal", fontSize = 10.5.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("swot_focus_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldGrowth,
                        unfocusedBorderColor = DarkSlateBorder,
                        focusedTextColor = TextIceWhite,
                        unfocusedTextColor = TextIceWhite,
                        focusedContainerColor = DarkSlateCardElevated,
                        unfocusedContainerColor = DarkSlateCardElevated,
                        focusedLabelColor = EmeraldGrowth,
                        unfocusedLabelColor = TextMutedSlate
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    focusPresets.forEach { preset ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (competitiveFocus == preset) EmeraldGrowth.copy(alpha = 0.25f) else DarkSlateCardElevated
                                )
                                .border(
                                    1.dp,
                                    if (competitiveFocus == preset) EmeraldGrowth else DarkSlateBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { competitiveFocus = preset }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = preset,
                                color = if (competitiveFocus == preset) TextIceWhite else TextMutedSlate,
                                fontSize = 10.5.sp
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        onGenerateAiSwot(
                            businessName.trim(),
                            industry.trim(),
                            competitiveFocus.trim()
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("generate_ai_swot_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Synthesize AI SWOT Analysis & Growth Roadmap",
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Manual Custom SWOT Matrix Builder
        if (showManualMatrixBuilder) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSlateCard)
                    .border(1.dp, ElectricCoral.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
                    .testTag("manual_swot_builder_card")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "BUILD CUSTOM 4-QUADRANT SWOT MATRIX",
                        color = ElectricCoral,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.6.sp
                    )

                    OutlinedTextField(
                        value = manualStrengths,
                        onValueChange = { manualStrengths = it },
                        label = { Text("Strengths (Internal Advantages - 1 per line)", fontSize = 10.5.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldGrowth,
                            unfocusedBorderColor = DarkSlateBorder,
                            focusedTextColor = TextIceWhite,
                            unfocusedTextColor = TextIceWhite,
                            focusedContainerColor = DarkSlateCardElevated,
                            unfocusedContainerColor = DarkSlateCardElevated,
                            focusedLabelColor = EmeraldGrowth,
                            unfocusedLabelColor = TextMutedSlate
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = manualWeaknesses,
                        onValueChange = { manualWeaknesses = it },
                        label = { Text("Weaknesses (Internal Bottlenecks - 1 per line)", fontSize = 10.5.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SunsetAmber,
                            unfocusedBorderColor = DarkSlateBorder,
                            focusedTextColor = TextIceWhite,
                            unfocusedTextColor = TextIceWhite,
                            focusedContainerColor = DarkSlateCardElevated,
                            unfocusedContainerColor = DarkSlateCardElevated,
                            focusedLabelColor = SunsetAmber,
                            unfocusedLabelColor = TextMutedSlate
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = manualOpportunities,
                        onValueChange = { manualOpportunities = it },
                        label = { Text("Opportunities to Grow (External Levers - 1 per line)", fontSize = 10.5.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanAccent,
                            unfocusedBorderColor = DarkSlateBorder,
                            focusedTextColor = TextIceWhite,
                            unfocusedTextColor = TextIceWhite,
                            focusedContainerColor = DarkSlateCardElevated,
                            unfocusedContainerColor = DarkSlateCardElevated,
                            focusedLabelColor = CyanAccent,
                            unfocusedLabelColor = TextMutedSlate
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = manualThreats,
                        onValueChange = { manualThreats = it },
                        label = { Text("Threats (External Risks & Competition - 1 per line)", fontSize = 10.5.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCoral,
                            unfocusedBorderColor = DarkSlateBorder,
                            focusedTextColor = TextIceWhite,
                            unfocusedTextColor = TextIceWhite,
                            focusedContainerColor = DarkSlateCardElevated,
                            unfocusedContainerColor = DarkSlateCardElevated,
                            focusedLabelColor = ElectricCoral,
                            unfocusedLabelColor = TextMutedSlate
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = manualActionPlan,
                        onValueChange = { manualActionPlan = it },
                        label = { Text("Strategic Action Plan (TOWS Execution)", fontSize = 10.5.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricViolet,
                            unfocusedBorderColor = DarkSlateBorder,
                            focusedTextColor = TextIceWhite,
                            unfocusedTextColor = TextIceWhite,
                            focusedContainerColor = DarkSlateCardElevated,
                            unfocusedContainerColor = DarkSlateCardElevated,
                            focusedLabelColor = ElectricVioletLight,
                            unfocusedLabelColor = TextMutedSlate
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Strategic Readiness Score: ${manualScore.toInt()}/100",
                            color = EmeraldGrowth,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Slider(
                        value = manualScore,
                        onValueChange = { manualScore = it },
                        valueRange = 55f..99f,
                        colors = SliderDefaults.colors(
                            thumbColor = EmeraldGrowth,
                            activeTrackColor = EmeraldGrowth
                        )
                    )

                    Button(
                        onClick = {
                            onSaveCustomSwot(
                                businessName.trim(),
                                industry.trim(),
                                competitiveFocus.trim(),
                                manualStrengths.trim(),
                                manualWeaknesses.trim(),
                                manualOpportunities.trim(),
                                manualThreats.trim(),
                                manualActionPlan.trim(),
                                manualScore.toInt()
                            )
                            showManualMatrixBuilder = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGrowth),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("save_manual_swot_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = DarkSlateBg,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Save Custom SWOT Matrix",
                            color = DarkSlateBg,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }

        // AI Generation Output / Loading / Error
        when (swotAiState) {
            is AiTaskState.Loading -> {
                AiLoadingIndicator(
                    message = "Evaluating internal Strengths & Weaknesses and mapping external Growth Opportunities & Threats..."
                )
            }
            is AiTaskState.Error -> {
                AiErrorBanner(message = swotAiState.message)
            }
            is AiTaskState.Success -> {
                val result = swotAiState.data
                var savedAiResult by remember(result) { mutableStateOf(false) }

                SwotMatrixFourQuadrantCard(
                    businessName = result.businessName,
                    industry = result.industry,
                    competitiveFocus = result.competitiveFocus,
                    strengths = result.strengths,
                    weaknesses = result.weaknesses,
                    opportunities = result.opportunities,
                    threats = result.threats,
                    strategicActionPlan = result.strategicActionPlan,
                    overallScore = result.overallPositionScore,
                    isAiGeneratedPreview = true,
                    isSaved = savedAiResult,
                    onSave = {
                        if (!savedAiResult) {
                            onSaveAiSwot(result)
                            savedAiResult = true
                        }
                    },
                    onDelete = null,
                    onCopySummary = { summary -> onCopyText("SWOT Analysis", summary) }
                )
            }
            is AiTaskState.Idle -> Unit
        }

        // Saved SWOT Analyses Library
        Text(
            text = "Saved SWOT Strategy Matrices (${savedSwotList.size})",
            color = TextIceWhite,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )

        savedSwotList.forEach { swot ->
            SwotMatrixFourQuadrantCard(
                businessName = swot.businessName,
                industry = swot.industry,
                competitiveFocus = swot.competitiveFocus,
                strengths = swot.strengthsList,
                weaknesses = swot.weaknessesList,
                opportunities = swot.opportunitiesList,
                threats = swot.threatsList,
                strategicActionPlan = swot.strategicActionPlan,
                overallScore = swot.overallPositionScore,
                isAiGeneratedPreview = false,
                isSaved = true,
                onSave = null,
                onDelete = { onDeleteSwot(swot) },
                onCopySummary = { summary -> onCopyText("SWOT Matrix", summary) }
            )
        }
    }
}

@Composable
fun SwotMatrixFourQuadrantCard(
    businessName: String,
    industry: String,
    competitiveFocus: String,
    strengths: List<String>,
    weaknesses: List<String>,
    opportunities: List<String>,
    threats: List<String>,
    strategicActionPlan: String,
    overallScore: Int,
    isAiGeneratedPreview: Boolean,
    isSaved: Boolean,
    onSave: (() -> Unit)?,
    onDelete: (() -> Unit)?,
    onCopySummary: (String) -> Unit
) {
    val formattedSummary = remember(businessName, strengths, weaknesses, opportunities, threats, strategicActionPlan) {
        buildString {
            appendLine("SWOT ANALYSIS: $businessName ($industry)")
            appendLine("Focus: $competitiveFocus | Position Score: $overallScore/100")
            appendLine("\nSTRENGTHS:")
            strengths.forEach { appendLine("• $it") }
            appendLine("\nWEAKNESSES:")
            weaknesses.forEach { appendLine("• $it") }
            appendLine("\nOPPORTUNITIES TO GROW:")
            opportunities.forEach { appendLine("• $it") }
            appendLine("\nTHREATS:")
            threats.forEach { appendLine("• $it") }
            appendLine("\nSTRATEGIC ACTION PLAN:")
            appendLine(strategicActionPlan)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isAiGeneratedPreview) {
                    Brush.linearGradient(listOf(Color(0xFF192436), Color(0xFF121828)))
                } else {
                    Brush.linearGradient(listOf(DarkSlateCard, DarkSlateCard))
                }
            )
            .border(
                1.dp,
                if (isAiGeneratedPreview) EmeraldGrowth.copy(alpha = 0.6f) else DarkSlateBorder,
                RoundedCornerShape(14.dp)
            )
            .padding(12.dp)
            .testTag("swot_matrix_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Card Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = businessName,
                            color = TextIceWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(EmeraldGrowth.copy(alpha = 0.18f))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "$overallScore/100 SCORE",
                                color = EmeraldGrowth,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = "$industry • $competitiveFocus",
                        color = ElectricVioletLight,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onCopySummary(formattedSummary) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy SWOT",
                            tint = CyanAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    if (onSave != null) {
                        Button(
                            onClick = onSave,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSaved) EmeraldGrowth.copy(alpha = 0.25f) else EmeraldGrowth
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("save_swot_button")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = null,
                                tint = if (isSaved) EmeraldGrowth else DarkSlateBg,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isSaved) "Saved" else "Save",
                                color = if (isSaved) EmeraldGrowth else DarkSlateBg,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (onDelete != null) {
                        IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete SWOT",
                                tint = ElectricCoral,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }

            // 2x2 Quadrant Grid: Row 1 (Strengths & Weaknesses)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SwotQuadrantBox(
                    badge = "S",
                    title = "STRENGTHS",
                    subtitle = "Internal Advantages",
                    items = strengths,
                    accentColor = EmeraldGrowth,
                    icon = Icons.Default.CheckCircle,
                    modifier = Modifier.weight(1f)
                )
                SwotQuadrantBox(
                    badge = "W",
                    title = "WEAKNESSES",
                    subtitle = "Internal Bottlenecks",
                    items = weaknesses,
                    accentColor = SunsetAmber,
                    icon = Icons.Default.Warning,
                    modifier = Modifier.weight(1f)
                )
            }

            // 2x2 Quadrant Grid: Row 2 (Opportunities to Grow & Threats)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SwotQuadrantBox(
                    badge = "O",
                    title = "OPPORTUNITIES",
                    subtitle = "External Growth Levers",
                    items = opportunities,
                    accentColor = CyanAccent,
                    icon = Icons.Default.RocketLaunch,
                    modifier = Modifier.weight(1f)
                )
                SwotQuadrantBox(
                    badge = "T",
                    title = "THREATS",
                    subtitle = "External Risks & Auction",
                    items = threats,
                    accentColor = ElectricCoral,
                    icon = Icons.Default.Shield,
                    modifier = Modifier.weight(1f)
                )
            }

            // Strategic Action Plan (TOWS Synthesis)
            if (strategicActionPlan.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkSlateCardElevated)
                        .border(1.dp, ElectricViolet.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = ElectricVioletLight,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "STRATEGIC GROWTH & DEFENSE PLAYBOOK (TOWS)",
                                color = ElectricVioletLight,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strategicActionPlan,
                            color = TextIceWhite,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SwotQuadrantBox(
    badge: String,
    title: String,
    subtitle: String,
    items: List<String>,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(DarkSlateCardElevated)
            .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badge,
                        color = accentColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = title,
                        color = accentColor,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = subtitle,
                        color = TextMutedSlate,
                        fontSize = 8.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            items.forEach { point ->
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = "• ",
                        color = accentColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = point,
                        color = TextIceWhite,
                        fontSize = 10.8.sp,
                        lineHeight = 14.5.sp
                    )
                }
            }
        }
    }
}
