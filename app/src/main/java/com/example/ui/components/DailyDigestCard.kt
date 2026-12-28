package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.DailyDigest
import com.example.data.LocalizedStrings.tr
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.viewmodel.AiTaskState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyDigestCard(
    language: AppLanguage,
    isOnline: Boolean,
    digest: DailyDigest?,
    digestState: AiTaskState,
    onGenerate: (forceRefresh: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSection by remember { mutableIntStateOf(0) } // 0=Current Affairs, 1=Daily GK, 2=Vocab
    val isLoading = digestState is AiTaskState.Loading

    ElevatedBrandCard(
        cornerRadius = 18.dp,
        borderColor = BrandPurple.copy(alpha = 0.25f),
        modifier = modifier.fillMaxWidth().testTag("daily_digest_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Newspaper, contentDescription = null, tint = BrandPurple)
                    Column {
                        Text(
                            text = tr(language, "Daily AI Learning Digest", "दैनिक AI लर्निंग डाइजेस्ट"),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = if (digest != null) {
                                tr(
                                    language,
                                    "Cached locally • ${digest.dateKey}",
                                    "स्थानीय कैश • ${digest.dateKey}"
                                )
                            } else {
                                tr(
                                    language,
                                    "Real Gemini Current Affairs, GK & Vocabulary",
                                    "रियल Gemini करंट अफेयर्स, GK और शब्दावली"
                                )
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (digest != null) {
                    OutlinedButton(
                        onClick = { onGenerate(true) },
                        enabled = !isLoading,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("daily_digest_refresh_btn")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        } else {
                            Icon(Icons.Rounded.Refresh, contentDescription = tr(language, "Refresh digest", "रीफ़्रेश"), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(tr(language, "Refresh", "नया"))
                        }
                    }
                }
            }

            if (!isOnline && digestState !is AiTaskState.Error) {
                ErrorStateBanner(
                    message = tr(
                        language,
                        if (digest != null) "Offline: Showing your cached digest. Reconnect to refresh."
                        else "Offline: Connect to the internet to generate today's digest.",
                        if (digest != null) "ऑफ़लाइन: सहेजा गया डाइजेस्ट दिख रहा है। नया लाने हेतु इंटरनेट जोड़ें।"
                        else "ऑफ़लाइन: आज का डाइजेस्ट बनाने के लिए इंटरनेट से जुड़ें।"
                    ),
                    retryLabel = tr(language, "Retry", "पुनः प्रयास"),
                    onRetry = { onGenerate(true) }
                )
            } else if (digestState is AiTaskState.Error) {
                ErrorStateBanner(
                    message = digestState.message,
                    retryLabel = tr(language, "Retry", "पुनः प्रयास"),
                    onRetry = { onGenerate(true) }
                )
            }

            if (digest == null) {
                Text(
                    text = tr(
                        language,
                        "No cached digest yet. Generate today's fresh Current Affairs, Static GK Q&A, and English-Hindi Vocabulary using Gemini AI.",
                        "अभी आज का डाइजेस्ट तैयार नहीं है। Gemini AI से आज के करंट अफेयर्स, स्टैटिक GK और अंग्रेज़ी-हिंदी शब्दावली बनाएँ।"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = { onGenerate(false) },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPurple, contentColor = PureWhite),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("daily_digest_generate_btn")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = PureWhite, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(tr(language, "Generating Digest...", "डाइजेस्ट तैयार हो रहा है..."))
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(tr(language, "Generate Today's Digest", "आज का डाइजेस्ट बनाएँ"))
                    }
                }
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FilterChip(
                        selected = activeSection == 0,
                        onClick = { activeSection = 0 },
                        leadingIcon = { Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(tr(language, "Affairs (${digest.currentAffairs.size})", "करंट (${digest.currentAffairs.size})")) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("digest_tab_affairs")
                    )
                    FilterChip(
                        selected = activeSection == 1,
                        onClick = { activeSection = 1 },
                        leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(tr(language, "GK (${digest.gkItems.size})", "GK (${digest.gkItems.size})")) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("digest_tab_gk")
                    )
                    FilterChip(
                        selected = activeSection == 2,
                        onClick = { activeSection = 2 },
                        leadingIcon = { Icon(Icons.Rounded.Translate, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(tr(language, "Vocab (${digest.vocabItems.size})", "शब्द (${digest.vocabItems.size})")) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("digest_tab_vocab")
                    )
                }

                when (activeSection) {
                    0 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        digest.currentAffairs.forEach { item ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    ContentBadgePill(item.category, isSample = false)
                                    Text(item.headline, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text(item.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                    1 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        digest.gkItems.forEachIndexed { idx, item ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("Q${idx + 1}. ${item.question}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text(
                                        text = "${tr(language, "Ans:", "उत्तर:")} ${item.answer}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = EmeraldSuccess
                                    )
                                    if (item.explanation.isNotBlank()) {
                                        Text(item.explanation, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                    else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        digest.vocabItems.forEach { item ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.40f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(item.word, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = BrandBlue)
                                        if (item.hindiMeaning.isNotBlank()) {
                                            Text(item.hindiMeaning, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = BrandPurple)
                                        }
                                    }
                                    Text(item.meaning, style = MaterialTheme.typography.bodySmall)
                                    if (item.example.isNotBlank()) {
                                        Text(
                                            text = "\"${item.example}\"",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))
                Text(
                    text = tr(
                        language,
                        "AI-generated study brief. Always verify official exam notifications & dates.",
                        "AI द्वारा जनित अध्ययन सार। आधिकारिक परीक्षा तिथियों की पुष्टि अवश्य करें।"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
