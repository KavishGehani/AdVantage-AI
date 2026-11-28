package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.GeneratedAdCopy
import com.example.data.model.SavedAdCopyEntity
import com.example.ui.AiTaskState
import com.example.ui.MarketingViewModel
import com.example.ui.components.AiErrorBanner
import com.example.ui.components.AiLoadingIndicator
import com.example.ui.components.ChannelBadge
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

@Composable
fun CopyStudioScreen(
    viewModel: MarketingViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val copyState by viewModel.copyStudioState.collectAsState()
    val savedCopies by viewModel.savedCopies.collectAsState()
    val rules by viewModel.rules.collectAsState()
    val isProQuotaExceeded by viewModel.isProQuotaExceeded.collectAsState()

    var selectedChannel by remember { mutableStateOf("Meta") }
    var productDescription by remember { mutableStateOf("Noise-Cancelling Sleep Earbuds with ultra-thin profile for side-sleepers") }
    var targetPersona by remember { mutableStateOf("Light Sleepers & Shift Workers struggling with city noise") }
    var selectedTone by remember { mutableStateOf("High-Urgency") }

    val channelOptions = listOf("Meta", "TikTok", "Google")
    val toneOptions = listOf("High-Urgency", "Story-Driven", "Analytical", "Direct Offer")

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "$label copied to clipboard!", Toast.LENGTH_SHORT).show()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkSlateBg)
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ElectricViolet.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.EditNote,
                        contentDescription = null,
                        tint = ElectricVioletLight,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "AI Ad Copy & Hook Studio",
                        color = TextIceWhite,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isProQuotaExceeded) {
                            "Synthesize multi-framework angles with Adaptive Engine (Fast Fallback)"
                        } else {
                            "Synthesize multi-framework angles with Deep Reasoning Engine"
                        },
                        color = TextMutedSlate,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Generator Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(DarkSlateCard)
                    .border(1.dp, DarkSlateBorder, RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Text(
                        text = "SELECT AD CHANNEL FORMAT",
                        color = ElectricVioletLight,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(5.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        channelOptions.forEach { ch ->
                            val isSelected = selectedChannel == ch
                            val color = when (ch) {
                                "Meta" -> MetaBlue
                                "Google" -> GoogleYellow
                                "TikTok" -> TikTokCyan
                                else -> ElectricViolet
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) color.copy(alpha = 0.25f) else DarkSlateCardElevated)
                                    .border(1.dp, if (isSelected) color else DarkSlateBorder, RoundedCornerShape(8.dp))
                                    .clickable { selectedChannel = ch }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ch,
                                    color = if (isSelected) TextIceWhite else TextMutedSlate,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "PRODUCT / OFFER DETAILS",
                        color = ElectricVioletLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = productDescription,
                        onValueChange = { productDescription = it },
                        modifier = Modifier.fillMaxWidth().testTag("copy_product_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextIceWhite,
                            unfocusedTextColor = TextIceWhite,
                            focusedBorderColor = ElectricViolet,
                            unfocusedBorderColor = DarkSlateBorder
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "TARGET AUDIENCE PERSONA",
                        color = ElectricVioletLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = targetPersona,
                        onValueChange = { targetPersona = it },
                        modifier = Modifier.fillMaxWidth().testTag("copy_persona_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextIceWhite,
                            unfocusedTextColor = TextIceWhite,
                            focusedBorderColor = ElectricViolet,
                            unfocusedBorderColor = DarkSlateBorder
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "COPYWRITING TONE",
                        color = ElectricVioletLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        toneOptions.forEach { tone ->
                            val isSelected = selectedTone == tone
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) ElectricCoral.copy(alpha = 0.25f) else DarkSlateCardElevated)
                                    .border(1.dp, if (isSelected) ElectricCoral else DarkSlateBorder, RoundedCornerShape(8.dp))
                                    .clickable { selectedTone = tone }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tone,
                                    color = if (isSelected) TextIceWhite else TextMutedSlate,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val canGenerate = productDescription.isNotBlank() && targetPersona.isNotBlank()

                    Button(
                        onClick = {
                            if (canGenerate) {
                                viewModel.generateAdCopies(
                                    channel = selectedChannel,
                                    product = productDescription.trim(),
                                    persona = targetPersona.trim(),
                                    tone = selectedTone
                                )
                            }
                        },
                        enabled = canGenerate,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricViolet,
                            disabledContainerColor = DarkSlateCardElevated
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("generate_copy_button")
                    ) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isProQuotaExceeded) "Generate 4 Strategic Variations" else "Generate 4 Strategic Variations (Deep Reasoning)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // AI Copy State
        when (val state = copyState) {
            is AiTaskState.Loading -> {
                item {
                    AiLoadingIndicator(
                        message = if (isProQuotaExceeded) {
                            "AI is formulating 4 distinct copywriting frameworks..."
                        } else {
                            "Deep Reasoning Engine is formulating 4 distinct copywriting frameworks..."
                        }
                    )
                }
            }
            is AiTaskState.Error -> {
                item {
                    AiErrorBanner(message = state.message)
                }
            }
            is AiTaskState.Success -> {
                item {
                    Text(
                        text = "Generated Ad Copy Variations (Ready for A/B Testing)",
                        color = TextIceWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(state.data) { copyItem ->
                    GeneratedCopyCard(
                        channel = selectedChannel,
                        copy = copyItem,
                        onSave = { viewModel.saveAdCopy(selectedChannel, copyItem) },
                        onCopyText = { copyToClipboard("Ad Copy", "${copyItem.headline}\n\n${copyItem.bodyText}\n\nCTA: ${copyItem.callToAction}") }
                    )
                }
            }
            is AiTaskState.Idle -> Unit
        }

        // Saved Copy Library
        item {
            Text(
                text = "Saved Ad Copy Library (${savedCopies.size})",
                color = TextIceWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (savedCopies.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(DarkSlateCard)
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No saved copy angles yet. Generate and save variations above!", color = TextMutedSlate, fontSize = 12.sp)
                }
            }
        } else {
            items(savedCopies) { copy ->
                SavedAdCopyCard(
                    copy = copy,
                    onDelete = { viewModel.deleteAdCopy(copy) },
                    onCopyText = { copyToClipboard("Saved Copy", "${copy.headline}\n\n${copy.bodyText}\n\nCTA: ${copy.callToAction}") }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun GeneratedCopyCard(
    channel: String,
    copy: GeneratedAdCopy,
    onSave: () -> Unit,
    onCopyText: () -> Unit
) {
    var isSaved by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(DarkSlateCard)
            .border(1.dp, DarkSlateBorder, RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ElectricCoral.copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = copy.angleType.uppercase(),
                            color = ElectricCoral,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    ChannelBadge(channel = channel)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = SunsetAmber,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${copy.predictedEngagementScore}% Fit",
                        color = SunsetAmber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = copy.headline,
                color = TextIceWhite,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = copy.bodyText,
                color = TextMutedSlate,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // CTA Button Mock
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkSlateCardElevated)
                    .border(1.dp, ElectricVioletLight.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "CTA: ${copy.callToAction}",
                    color = ElectricVioletLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Reasoning: ${copy.rationale}",
                color = TextSubtleSlate,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onCopyText,
                    colors = ButtonDefaults.buttonColors(containerColor = DarkSlateCardElevated),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, tint = TextIceWhite, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy", fontSize = 11.sp, color = TextIceWhite)
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = {
                        if (!isSaved) {
                            onSave()
                            isSaved = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSaved) EmeraldGrowth.copy(alpha = 0.2f) else ElectricViolet
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = null,
                        tint = if (isSaved) EmeraldGrowth else Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isSaved) "Saved" else "Save",
                        fontSize = 11.sp,
                        color = if (isSaved) EmeraldGrowth else Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun SavedAdCopyCard(
    copy: SavedAdCopyEntity,
    onDelete: () -> Unit,
    onCopyText: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(DarkSlateCard)
            .border(1.dp, DarkSlateBorder, RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ChannelBadge(channel = copy.channel)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = copy.angleType,
                        color = ElectricCoral,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row {
                    IconButton(onClick = onCopyText, modifier = Modifier.size(32.dp)) {
                        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", tint = TextMutedSlate, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = ElectricCoral, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(text = copy.headline, color = TextIceWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = copy.bodyText, color = TextMutedSlate, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = "CTA: ${copy.callToAction}", color = ElectricVioletLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}
