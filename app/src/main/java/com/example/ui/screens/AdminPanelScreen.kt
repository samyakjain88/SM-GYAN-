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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AdminConfig
import com.example.data.AdminAnnouncement
import com.example.data.AppLanguage
import com.example.data.CustomAdminLesson
import com.example.data.ExtendedCatalog
import com.example.data.LocalizedStrings.tr
import com.example.data.QuestionReport
import com.example.ui.components.ContentBadgePill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SoftSectionCard
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldSuccess

@Composable
fun AdminPanelScreen(
    signedInEmail: String?,
    language: AppLanguage,
    announcements: List<AdminAnnouncement>,
    customLessons: List<CustomAdminLesson>,
    reports: List<QuestionReport>,
    aiUsageToday: Int,
    completedChaptersCount: Int,
    quizAttemptsCount: Int,
    onAddAnnouncement: (title: String, body: String, audience: String, isPremium: Boolean) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onAddLesson: (title: String, subject: String, track: String, classLevel: Int, summary: String, isPremium: Boolean) -> Unit,
    onDeleteLesson: (String) -> Unit,
    onToggleReportResolved: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val isAuthorized = AdminConfig.isAdminEmail(signedInEmail)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text(
                        text = tr(language, "Admin Panel", "एडमिन पैनल"),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = tr(language, "Allowlist-Gated Management (Local Drafts)", "अनुमति-सूची नियंत्रित प्रबंधन"),
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandPurple
                    )
                }
            }

            if (!isAuthorized) {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    EmptyStateCard(
                        icon = Icons.Rounded.Lock,
                        title = tr(language, "Access Restricted", "पहुंच प्रतिबंधित"),
                        subtitle = tr(
                            language,
                            "Admin Panel is restricted to authorized administrators only. Sign in with an allowlisted admin Google account.",
                            "एडमिन पैनल केवल अधिकृत प्रशासकों के लिए उपलब्ध है। कृपया अधिकृत Google खाते से साइन इन करें।"
                        )
                    )
                }
                return@Column
            }

            var tabIdx by remember { mutableIntStateOf(0) }
            TabRow(selectedTabIndex = tabIdx) {
                Tab(selected = tabIdx == 0, onClick = { tabIdx = 0 }, text = { Text(tr(language, "Stats", "आँकड़े")) })
                Tab(selected = tabIdx == 1, onClick = { tabIdx = 1 }, text = { Text(tr(language, "Lessons", "पाठ")) })
                Tab(selected = tabIdx == 2, onClick = { tabIdx = 2 }, text = { Text(tr(language, "Notices", "सूचनाएँ")) })
                Tab(selected = tabIdx == 3, onClick = { tabIdx = 3 }, text = { Text(tr(language, "Reports", "रिपोर्ट")) })
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    ContentBadgePill(
                        tr(
                            language,
                            "Local Admin Preview • Shared multi-user publish requires backend UID rules",
                            "लोकल एडमिन प्रीव्यू • सभी यूज़र्स को पब्लिश करने हेतु बैकएंड सेटअप आवश्यक है"
                        ),
                        isSample = true
                    )
                }

                when (tabIdx) {
                    0 -> {
                        item {
                            SoftSectionCard {
                                Text(
                                    text = tr(language, "Basic Usage Snapshot (This Device)", "बेसिक उपयोग सारांश"),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                AdminStatRow(tr(language, "Bundled Chapters", "उपलब्ध अध्याय"), "${ExtendedCatalog.allChaptersCombined.size}")
                                AdminStatRow(tr(language, "Bundled Practice MCQs", "अभ्यास MCQ प्रश्न"), "${ExtendedCatalog.allQuizzesCombined.size}")
                                AdminStatRow(tr(language, "Custom Draft Lessons", "कस्टम पाठ ड्राफ्ट"), "${customLessons.size}")
                                AdminStatRow(tr(language, "AI Requests Today", "आज के AI प्रश्न"), "$aiUsageToday")
                                AdminStatRow(tr(language, "Chapters Completed", "पूर्ण अध्याय"), "$completedChaptersCount")
                                AdminStatRow(tr(language, "Quiz Attempts", "क्विज़ प्रयास"), "$quizAttemptsCount")
                                AdminStatRow(tr(language, "Open Reports", "खुली रिपोर्ट्स"), "${reports.count { it.status == "OPEN" }}")
                            }
                        }
                    }

                    1 -> {
                        item {
                            var title by remember { mutableStateOf("") }
                            var subject by remember { mutableStateOf("Science") }
                            var summary by remember { mutableStateOf("") }
                            var isPrem by remember { mutableStateOf(false) }

                            SoftSectionCard {
                                Text(
                                    text = tr(language, "Add Lesson Draft", "नया पाठ ड्राफ्ट जोड़ें"),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = title,
                                    onValueChange = { title = it },
                                    label = { Text(tr(language, "Lesson Title", "पाठ शीर्षक")) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = subject,
                                    onValueChange = { subject = it },
                                    label = { Text(tr(language, "Subject", "विषय")) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = summary,
                                    onValueChange = { summary = it },
                                    label = { Text(tr(language, "Short Summary / Notes", "संक्षिप्त नोट्स")) },
                                    minLines = 2,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = isPrem, onCheckedChange = { isPrem = it })
                                    Text(tr(language, "Mark as Premium Flag (Preview Only)", "प्रीमियम फ़्लैग (केवल प्रीव्यू)"))
                                }
                                Button(
                                    onClick = {
                                        if (title.isNotBlank()) {
                                            onAddLesson(title, subject, "SCHOOL", 10, summary, isPrem)
                                            title = ""
                                            summary = ""
                                            isPrem = false
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                ) {
                                    Text(tr(language, "Save Draft Lesson", "ड्राफ्ट सहेजें"))
                                }
                            }
                        }

                        items(customLessons, key = { it.id }) { lesson ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(lesson.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        Text(
                                            "${lesson.subject} • Class ${lesson.classLevel} • ${if (lesson.isPremiumFlag) "Premium Flag" else "Free"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (lesson.summary.isNotBlank()) Text(lesson.summary, style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { onDeleteLesson(lesson.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete lesson", tint = CoralError)
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        item {
                            var aTitle by remember { mutableStateOf("") }
                            var aBody by remember { mutableStateOf("") }
                            SoftSectionCard {
                                Text(
                                    text = tr(language, "Publish Local Announcement", "स्थानीय सूचना प्रकाशित करें"),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = aTitle,
                                    onValueChange = { aTitle = it },
                                    label = { Text(tr(language, "Headline", "शीर्षक")) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = aBody,
                                    onValueChange = { aBody = it },
                                    label = { Text(tr(language, "Message", "संदेश")) },
                                    minLines = 2,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        if (aTitle.isNotBlank() && aBody.isNotBlank()) {
                                            onAddAnnouncement(aTitle, aBody, "ALL", false)
                                            aTitle = ""
                                            aBody = ""
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                ) {
                                    Text(tr(language, "Publish to Dashboard", "डैशबोर्ड पर दिखाएँ"))
                                }
                            }
                        }
                        items(announcements, key = { it.id }) { ann ->
                            SoftSectionCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ann.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        Text(ann.body, style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { onDeleteAnnouncement(ann.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete notice", tint = CoralError)
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        if (reports.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.AdminPanelSettings,
                                    title = tr(language, "No reported issues", "कोई रिपोर्ट प्राप्त नहीं"),
                                    subtitle = tr(language, "Reports submitted from chapters or quizzes appear here.", "छात्रों द्वारा भेजी गई रिपोर्ट यहाँ दिखेंगी।")
                                )
                            }
                        } else {
                            items(reports, key = { it.id }) { rep ->
                                SoftSectionCard {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(rep.itemTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                            Text(rep.reason, style = MaterialTheme.typography.bodySmall)
                                        }
                                        TextButton(onClick = { onToggleReportResolved(rep.id) }) {
                                            Icon(
                                                Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = if (rep.status == "RESOLVED") EmeraldSuccess else MaterialTheme.colorScheme.outline
                                            )
                                            Spacer(modifier = Modifier.padding(2.dp))
                                            Text(rep.status)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
    }
}
