package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.LocalizedStrings.tr
import com.example.ui.components.ContentBadgePill
import com.example.ui.components.SoftSectionCard
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.EmeraldSuccess

@Composable
fun MonetizationPreviewScreen(
    language: AppLanguage,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("monetization_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = tr(language, "Membership & Plans (Preview)", "सदस्यता व प्लान (प्रीव्यू)"),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, BrandPurple.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Block, contentDescription = null, tint = BrandPurple)
                            Column {
                                Text(
                                    text = tr(language, "Billing & Ads Are Disabled", "बिलिंग एवं विज्ञापन निष्क्रिय हैं"),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = BrandPurple
                                )
                                Text(
                                    text = tr(
                                        language,
                                        "No payments, subscriptions, or ads are active. All core study tools remain free until you approve and configure Google Play Billing.",
                                        "कोई भुगतान, सब्सक्रिप्शन या विज्ञापन सक्रिय नहीं है। जब तक आप मंज़ूरी नहीं देते सभी अध्ययन सुविधाएँ निशुल्क हैं।"
                                    ),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                item {
                    SoftSectionCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tr(language, "Free Student Plan", "निशुल्क छात्र प्लान"),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            ContentBadgePill(tr(language, "Active Now", "सक्रिय"), isAi = false)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        PlanFeatureRow(tr(language, "All Classes 9–12 & Govt Exam sample lessons", "कक्षा 9–12 व सरकारी परीक्षा सैंपल पाठ"))
                        PlanFeatureRow(tr(language, "Class 10 syllabus tracker & offline downloads", "कक्षा 10 सिलेबस ट्रैकर व ऑफ़लाइन डाउनलोड"))
                        PlanFeatureRow(tr(language, "Daily AI Teacher, Photo Solver & Notes Maker (25/day)", "दैनिक AI गुरु, फ़ोटो हल व नोट्स मेकर (25/दिन)"))
                        PlanFeatureRow(tr(language, "Timed quizzes, study planner & PDF export", "टाइम्ड क्विज़, स्टडी प्लानर व PDF एक्सपोर्ट"))
                    }
                }

                item {
                    SoftSectionCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = BrandPurple, modifier = Modifier.size(20.dp))
                                Text(
                                    text = tr(language, "Premium Plan (Future)", "प्रीमियम प्लान (भविष्य)"),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            ContentBadgePill(tr(language, "Disabled", "निष्क्रिय"), isSample = true)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        PlanFeatureRow(tr(language, "Higher daily AI usage limit (configurable)", "उच्च दैनिक AI उपयोग सीमा"))
                        PlanFeatureRow(tr(language, "Premium curated notes & mock test series", "प्रीमियम नोट्स व मॉक टेस्ट सीरीज़"))
                        PlanFeatureRow(tr(language, "Ad-free experience if ads are ever enabled", "विज्ञापन-मुक्त अनुभव (यदि विज्ञापन लागू हों)"))
                        PlanFeatureRow(tr(language, "Transparent cancellation anytime via Google Play", "Google Play से कभी भी रद्द करने की सुविधा"))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = tr(
                                language,
                                "Pricing: Not configured yet (Requires Play Console setup & owner approval).",
                                "मूल्य: अभी निर्धारित नहीं (Play Console सेटअप व आपकी मंज़ूरी आवश्यक)।"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanFeatureRow(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(vertical = 3.dp)
    ) {
        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
        Text(text, style = MaterialTheme.typography.bodySmall)
    }
}
