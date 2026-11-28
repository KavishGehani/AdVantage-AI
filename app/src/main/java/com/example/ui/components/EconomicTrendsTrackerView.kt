package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.EconomicBriefResult
import com.example.data.model.EconomicIndicatorEntity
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
import com.example.ui.theme.SunsetAmber
import com.example.ui.theme.TextIceWhite
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.TextSubtleSlate

/**
 * State of the Art Interactive Trend Sparkline Canvas.
 * Renders smooth historical trajectory curves with gradient area fill and pulsing current endpoint.
 */
@Composable
fun TrendSparklineChart(
    points: List<Double>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    if (points.size < 2) return

    val minVal = points.minOrNull() ?: 0.0
    val maxVal = points.maxOrNull() ?: 1.0
    val range = (maxVal - minVal).coerceAtLeast(0.0001)

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val padding = 4.dp.toPx()
        val availableHeight = height - (padding * 2)

        val path = Path()
        val fillPath = Path()

        val stepX = width / (points.size - 1)

        points.forEachIndexed { index, value ->
            val x = index * stepX
            val normalizedY = ((value - minVal) / range).toFloat()
            // Invert Y so higher values are higher on the screen
            val y = height - padding - (normalizedY * availableHeight)

            if (index == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, height)
                fillPath.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fillPath.lineTo(x, y)
            }

            if (index == points.size - 1) {
                fillPath.lineTo(x, height)
                fillPath.close()
            }
        }

        // Draw gradient area underneath
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    lineColor.copy(alpha = 0.35f),
                    lineColor.copy(alpha = 0.02f)
                ),
                startY = 0f,
                endY = height
            )
        )

        // Draw trend line
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        )

        // Draw endpoint circle for current reading
        val lastIndex = points.size - 1
        val lastX = lastIndex * stepX
        val lastNormalizedY = ((points[lastIndex] - minVal) / range).toFloat()
        val lastY = height - padding - (lastNormalizedY * availableHeight)

        drawCircle(
            color = lineColor,
            radius = 3.5.dp.toPx(),
            center = Offset(lastX, lastY)
        )
        drawCircle(
            color = Color.White,
            radius = 1.5.dp.toPx(),
            center = Offset(lastX, lastY)
        )
    }
}

/**
 * State of the Art Economic Trends & Macro Intelligence View.
 * Contains Macro Health scorecard, category filters, trend sparkline cards, and AI forecasting.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EconomicTrendsTrackerView(
    indicators: List<EconomicIndicatorEntity>,
    selectedCategory: String,
    macroHealthScore: Int,
    briefState: AiTaskState<EconomicBriefResult>,
    onSelectCategory: (String) -> Unit,
    onTogglePin: (EconomicIndicatorEntity) -> Unit,
    onForceRefresh: () -> Unit,
    onGenerateAiBrief: () -> Unit,
    onDismissBrief: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedIndicatorDetail by remember { mutableStateOf<EconomicIndicatorEntity?>(null) }
    var showBriefSheet by remember { mutableStateOf(false) }

    val categories = listOf(
        "All Macro",
        "Ad Auction Economics",
        "Monetary Policy & Rates",
        "Inflation & Cost of Living",
        "Consumer & Retail",
        "Currency & Trade",
        "Business Confidence"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Macroeconomic Health Score & Live Command Hero Box
        Card(
            colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
            shape = RoundedCornerShape(10.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, ElectricViolet.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth().testTag("macro_health_hero_card")
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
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
                                .background(ElectricViolet.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = null,
                                tint = ElectricVioletLight,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "MACROECONOMIC CLIMATE",
                                    color = ElectricCoral,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(EmeraldGrowth.copy(alpha = 0.18f))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "EXPANSIONARY",
                                        color = EmeraldGrowth,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = "Live Economic Indicators & Market Trends",
                                color = TextIceWhite,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Score Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(DarkSlateCardElevated)
                            .border(1.dp, EmeraldGrowth.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$macroHealthScore",
                                color = EmeraldGrowth,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "HEALTH",
                                color = TextMutedSlate,
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 4 Pillars Snapshot Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MacroPillarPill(
                        label = "Fed Benchmark",
                        value = "4.75% (Dovish)",
                        isPositive = true,
                        modifier = Modifier.weight(1f)
                    )
                    MacroPillarPill(
                        label = "Core Inflation",
                        value = "2.7% (Cooling)",
                        isPositive = true,
                        modifier = Modifier.weight(1f)
                    )
                    MacroPillarPill(
                        label = "Consumer Sent.",
                        value = "70.5 (+3.8)",
                        isPositive = true,
                        modifier = Modifier.weight(1f)
                    )
                    MacroPillarPill(
                        label = "Blended CAC",
                        value = "$38.40 (-8.7%)",
                        isPositive = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Action Buttons: AI Macro Brief & Live Ping
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = {
                            onGenerateAiBrief()
                            showBriefSheet = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(30.dp)
                            .testTag("generate_economic_brief_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "AI Macro Brief",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(DarkSlateCardElevated)
                            .clickable { onForceRefresh() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("refresh_economic_telemetry_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh",
                                tint = CyanAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Live Ping",
                                color = CyanAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Domain Category Filter Pills Carousel
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(categories) { category ->
                val isSelected = selectedCategory == category
                val accent = when (category) {
                    "Ad Auction Economics" -> ElectricCoral
                    "Monetary Policy & Rates" -> ElectricViolet
                    "Consumer & Retail" -> EmeraldGrowth
                    "Inflation & Cost of Living" -> SunsetAmber
                    "Currency & Trade" -> CyanAccent
                    "Business Confidence" -> GoogleYellow
                    else -> ElectricViolet
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) accent.copy(alpha = 0.25f) else DarkSlateCard)
                        .border(
                            1.dp,
                            if (isSelected) accent else DarkSlateBorder,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onSelectCategory(category) }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .testTag("category_pill_${category.lowercase().replace(" ", "_").replace("&", "and")}")
                ) {
                    Text(
                        text = category,
                        color = if (isSelected) TextIceWhite else TextMutedSlate,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        // Economic Indicators Grid
        if (indicators.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(DarkSlateCard)
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No indicators found for $selectedCategory.",
                    color = TextMutedSlate,
                    fontSize = 12.sp
                )
            }
        } else {
            indicators.forEach { indicator ->
                EconomicIndicatorCard(
                    indicator = indicator,
                    onTogglePin = { onTogglePin(indicator) },
                    onOpenDetail = { selectedIndicatorDetail = indicator }
                )
            }
        }
    }

    // Indicator Detail Modal Bottom Sheet
    if (selectedIndicatorDetail != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedIndicatorDetail = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DarkSlateCard
        ) {
            IndicatorDetailSheetContent(
                indicator = selectedIndicatorDetail!!,
                onClose = { selectedIndicatorDetail = null }
            )
        }
    }

    // AI Macro Strategic Forecast Brief Bottom Sheet
    if (showBriefSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showBriefSheet = false
                onDismissBrief()
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DarkSlateCard
        ) {
            AiEconomicBriefSheetContent(
                state = briefState,
                onClose = {
                    showBriefSheet = false
                    onDismissBrief()
                },
                onRegenerate = { onGenerateAiBrief() }
            )
        }
    }
}

@Composable
private fun MacroPillarPill(
    label: String,
    value: String,
    isPositive: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(DarkSlateCardElevated)
            .padding(horizontal = 6.dp, vertical = 5.dp)
    ) {
        Column {
            Text(
                text = label,
                color = TextSubtleSlate,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
            Text(
                text = value,
                color = if (isPositive) EmeraldGrowth else ElectricCoral,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

/**
 * Compact, high-information Economic Indicator Card with embedded Sparkline trend chart.
 */
@Composable
fun EconomicIndicatorCard(
    indicator: EconomicIndicatorEntity,
    onTogglePin: () -> Unit,
    onOpenDetail: () -> Unit
) {
    val isFavorable = when (indicator.trendDirection) {
        "FALLING" -> indicator.code in listOf("FED_RATE", "CPI_INFLATION", "CAC_INDEX", "DXY_DOLLAR")
        "RISING" -> indicator.code in listOf("CONSUMER_SENTIMENT", "ECOM_RETAIL", "NFIB_OPTIMISM")
        else -> true
    }

    val trendColor = if (isFavorable) EmeraldGrowth else SunsetAmber

    Card(
        colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (indicator.isPinned) ElectricCoral.copy(alpha = 0.5f) else DarkSlateBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenDetail() }
            .testTag("economic_indicator_card_${indicator.code.lowercase()}")
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Header: Code Badge, Category, Pin
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(ElectricViolet.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = indicator.code,
                            color = ElectricVioletLight,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = indicator.category,
                        color = TextSubtleSlate,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = indicator.frequency,
                        color = TextMutedSlate,
                        fontSize = 9.sp
                    )
                    IconButton(
                        onClick = onTogglePin,
                        modifier = Modifier.size(26.dp)
                    ) {
                        Icon(
                            imageVector = if (indicator.isPinned) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Pin indicator",
                            tint = if (indicator.isPinned) ElectricCoral else TextMutedSlate,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Title
            Text(
                text = indicator.title,
                color = TextIceWhite,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Metric & Trend Row + Sparkline
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Value and Trend Pill
                Column(modifier = Modifier.weight(1.1f)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        val displayVal = if (indicator.currentValue % 1.0 == 0.0) {
                            indicator.currentValue.toInt().toString()
                        } else {
                            indicator.currentValue.toString()
                        }
                        Text(
                            text = if (indicator.unit.startsWith("$")) "$displayVal" else "$displayVal ${indicator.unit}",
                            color = TextIceWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when (indicator.trendDirection) {
                                "RISING" -> Icons.Default.TrendingUp
                                "FALLING" -> Icons.Default.TrendingDown
                                else -> Icons.Default.TrendingFlat
                            },
                            contentDescription = null,
                            tint = trendColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${if (indicator.changePercent > 0) "+" else ""}${indicator.changePercent}% (${indicator.trendStatus})",
                            color = trendColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // 6-Month Trend Sparkline Canvas
                Column(
                    modifier = Modifier.weight(0.9f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "6-Mo Trend",
                        color = TextSubtleSlate,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    TrendSparklineChart(
                        points = indicator.trendPointList,
                        lineColor = trendColor,
                        modifier = Modifier
                            .width(110.dp)
                            .height(30.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Impact Summary Note
            Text(
                text = indicator.impactSummary,
                color = TextMutedSlate,
                fontSize = 10.5.sp,
                lineHeight = 14.5.sp,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Actionable Marketing Recommendation Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(DarkSlateCardElevated)
                    .border(0.5.dp, trendColor.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = trendColor,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = indicator.actionRecommendation,
                        color = TextIceWhite,
                        fontSize = 10.sp,
                        lineHeight = 13.5.sp
                    )
                }
            }
        }
    }
}

/**
 * Deep Indicator Dossier Modal Bottom Sheet
 */
@Composable
private fun IndicatorDetailSheetContent(
    indicator: EconomicIndicatorEntity,
    onClose: () -> Unit
) {
    val isFavorable = when (indicator.trendDirection) {
        "FALLING" -> indicator.code in listOf("FED_RATE", "CPI_INFLATION", "CAC_INDEX", "DXY_DOLLAR")
        "RISING" -> indicator.code in listOf("CONSUMER_SENTIMENT", "ECOM_RETAIL", "NFIB_OPTIMISM")
        else -> true
    }
    val trendColor = if (isFavorable) EmeraldGrowth else SunsetAmber

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = indicator.category.uppercase(),
                    color = ElectricCoral,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = indicator.title,
                    color = TextIceWhite,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMutedSlate)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Large Trend Sparkline Canvas in Detail
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(DarkSlateCardElevated)
                .padding(12.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Historical Trajectory (Past 6 Cycles)",
                        color = TextSubtleSlate,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Last: ${indicator.lastUpdated}",
                        color = CyanAccent,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                TrendSparklineChart(
                    points = indicator.trendPointList,
                    lineColor = trendColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(65.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Min: ${indicator.trendPointList.minOrNull()} ${indicator.unit}",
                        color = TextMutedSlate,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "Current: ${indicator.currentValue} ${indicator.unit}",
                        color = trendColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Max: ${indicator.trendPointList.maxOrNull()} ${indicator.unit}",
                        color = TextMutedSlate,
                        fontSize = 10.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Macroeconomic Impact
        Text(
            text = "MACROECONOMIC IMPACT ANALYSIS",
            color = ElectricVioletLight,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = indicator.impactSummary,
            color = TextIceWhite,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Marketer Playbook
        Text(
            text = "RECOMMENDED CAMPAIGN & CLIENT ACTION",
            color = trendColor,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(DarkSlateCardElevated)
                .border(1.dp, trendColor.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) {
            Text(
                text = indicator.actionRecommendation,
                color = TextIceWhite,
                fontSize = 11.5.sp,
                lineHeight = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

/**
 * AI Macroeconomic Strategy Brief Bottom Sheet
 */
@Composable
private fun AiEconomicBriefSheetContent(
    state: AiTaskState<EconomicBriefResult>,
    onClose: () -> Unit,
    onRegenerate: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(ElectricViolet.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = ElectricVioletLight,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "AI Macroeconomic Strategy Brief",
                        color = TextIceWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Synthesis powered by Real-Time Intelligence Engine",
                        color = TextMutedSlate,
                        fontSize = 10.5.sp
                    )
                }
            }

            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMutedSlate)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (state) {
            is AiTaskState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AiLoadingIndicator(message = "Analyzing interest rates, inflation trends, and ad CPM auction dynamics...")
                }
            }
            is AiTaskState.Error -> {
                AiErrorBanner(message = state.message)
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onRegenerate,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Retry Economic Brief")
                }
            }
            is AiTaskState.Success -> {
                val brief = state.data
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Macro Climate Summary
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(DarkSlateCardElevated)
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(
                                text = "1. MACRO CLIMATE & MONETARY OUTLOOK",
                                color = ElectricCoral,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = brief.macroClimateSummary,
                                color = TextIceWhite,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    // Ad Budget & CPA Impact
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(DarkSlateCardElevated)
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(
                                text = "2. AD AUCTION & BUDGET ALLOCATION",
                                color = CyanAccent,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = brief.adBudgetImpact,
                                color = TextIceWhite,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "CPA Projection: ${brief.projectedCpaTrend}",
                                color = EmeraldGrowth,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Client Retainer Advice
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(DarkSlateCardElevated)
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(
                                text = "3. CLIENT RETAINER & COMMERCIAL STRATEGY",
                                color = SunsetAmber,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = brief.clientRetainerAdvice,
                                color = TextIceWhite,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    // Pricing Power Playbook
                    Column {
                        Text(
                            text = "PRICING POWER & MARGIN PLAYBOOK",
                            color = ElectricVioletLight,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        brief.pricingPowerPlaybook.forEach { play ->
                            Row(
                                modifier = Modifier.padding(vertical = 2.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text("• ", color = EmeraldGrowth, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(play, color = TextMutedSlate, fontSize = 11.sp, lineHeight = 15.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
            AiTaskState.Idle -> Unit
        }
    }
}
