package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

@Composable
fun ChannelBadge(channel: String, modifier: Modifier = Modifier) {
    val (bgColor, textColor, label) = when (channel.lowercase()) {
        "meta", "facebook", "instagram" -> Triple(MetaBlue.copy(alpha = 0.18f), Color(0xFF60A5FA), "Meta")
        "google" -> Triple(GoogleYellow.copy(alpha = 0.18f), Color(0xFFF87171), "Google")
        "tiktok" -> Triple(TikTokCyan.copy(alpha = 0.18f), TikTokCyan, "TikTok")
        else -> Triple(ElectricViolet.copy(alpha = 0.18f), ElectricVioletLight, channel)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .border(0.8.dp, textColor.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.3.sp
        )
    }
}

@Composable
fun StatusPill(status: String, modifier: Modifier = Modifier) {
    val (pillBg, pillText) = when (status.lowercase()) {
        "scaling" -> Pair(EmeraldGrowth.copy(alpha = 0.2f), EmeraldGrowth)
        "optimizing" -> Pair(SunsetAmber.copy(alpha = 0.2f), SunsetAmber)
        "fatigued" -> Pair(ElectricCoral.copy(alpha = 0.2f), ElectricCoral)
        else -> Pair(DarkSlateCardElevated, TextMutedSlate)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(pillBg)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(pillText)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = status,
                color = pillText,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    subValue: String,
    icon: ImageVector = Icons.Default.TrendingUp,
    accentColor: Color = ElectricViolet,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(DarkSlateCard)
            .border(1.dp, DarkSlateBorder, RoundedCornerShape(10.dp))
            .padding(8.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = TextMutedSlate,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium
                )
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                color = TextIceWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = subValue,
                color = accentColor,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun AiEngineBadge(
    activeEngine: String = com.example.ai.AiMarketingService.getActiveModelName(),
    isQuotaExceeded: Boolean = com.example.ai.AiMarketingService.isProQuotaExceeded.get(),
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val isFlash = isQuotaExceeded || activeEngine.contains("flash", ignoreCase = true)
    val bgColor = if (isFlash) ElectricCoral.copy(alpha = 0.16f) else ElectricViolet.copy(alpha = 0.16f)
    val borderColor = if (isFlash) ElectricCoral.copy(alpha = 0.5f) else ElectricViolet.copy(alpha = 0.5f)
    val textColor = if (isFlash) ElectricCoral else ElectricVioletLight
    val label = if (isFlash) "⚡ Adaptive Engine (Fast Mode)" else "✦ Deep Reasoning Engine"

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(5.dp))
            .background(bgColor)
            .border(0.8.dp, borderColor, RoundedCornerShape(5.dp))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 6.dp, vertical = 2.5.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(4.5.dp)
                    .clip(CircleShape)
                    .background(if (isFlash) EmeraldGrowth else ElectricVioletLight)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = textColor,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.2.sp
            )
        }
    }
}

@Composable
fun AiLoadingIndicator(
    message: String = if (com.example.ai.AiMarketingService.isProQuotaExceeded.get()) "Synthesizing with Adaptive Engine..." else "Reasoning with Deep Engine...",
    modifier: Modifier = Modifier
) {
    val isFlash = com.example.ai.AiMarketingService.isProQuotaExceeded.get()
    val accentColor = if (isFlash) ElectricCoral else ElectricViolet
    val badgeLabel = if (isFlash) "⚡ Adaptive Engine Active (Fast Fallback)" else "✦ Deep Reasoning Engine Active"

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        DarkSlateCard,
                        DarkSlateCardElevated
                    )
                )
            )
            .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = accentColor,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = badgeLabel,
                    color = accentColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.3.sp
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = message,
                color = TextIceWhite,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = if (isFlash) {
                    "Ultra-low latency execution via Adaptive Engine active for all operations."
                } else {
                    "Synthesizing deep audience psychology & multi-channel benchmarks..."
                },
                color = TextMutedSlate,
                fontSize = 9.5.sp
            )
        }
    }
}

@Composable
fun AiErrorBanner(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(ElectricCoral.copy(alpha = 0.12f))
            .border(1.dp, ElectricCoral.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = ElectricCoral,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "AI Optimization Notice",
                    color = ElectricCoral,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = message,
                    color = TextIceWhite,
                    fontSize = 11.sp
                )
            }
        }
    }
}
