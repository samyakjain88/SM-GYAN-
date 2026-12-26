package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.core.AdminConfig
import com.example.core.onGoogleSignInClicked
import com.example.data.AppLanguage
import com.example.data.BadgeItem
import com.example.data.BoardType
import com.example.data.ChapterProgress
import com.example.data.ExtendedCatalog
import com.example.data.GovtExamCategory
import com.example.data.LocalizedStrings
import com.example.data.LocalizedStrings.tr
import com.example.data.QuizAttempt
import com.example.data.StudentPreferences
import com.example.data.StudyStream
import com.example.data.WeakTopicStat
import com.example.ui.components.ContentBadgePill
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.SoftSectionCard
import com.example.ui.components.ThemeToggleIconButton
import com.example.ui.components.XpBadgeChip
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBlueTint

@Composable
fun ProfileScreen(
    prefs: StudentPreferences,
    signedInEmail: String?,
    syncStatus: String,
    chapterProgress: List<ChapterProgress>,
    offlineCount: Int,
    savedAiNotesCount: Int,
    quizAttempts: List<QuizAttempt>,
    weakTopics: Map<String, WeakTopicStat>,
    badges: List<BadgeItem>,
    onToggleLanguage: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onUpdateProfile: (String, Int, BoardType, StudyStream, GovtExamCategory) -> Unit,
    onToggleLeaderboardOptIn: () -> Unit,
    onManualSync: () -> Unit,
    onGoogleSignedIn: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAllData: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onOpenMonetizationPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val lang = prefs.language
    val isSignedIn = !signedInEmail.isNullOrBlank()
    val isAdmin = AdminConfig.isAdminEmail(signedInEmail)

    val totalChapters = ExtendedCatalog.allChaptersCombined.size.coerceAtLeast(1)
    val completedChapters = chapterProgress.count { it.completed }
    val bookmarkedCount = chapterProgress.count { it.bookmarked }
    val avgAccuracy = if (quizAttempts.isNotEmpty()) quizAttempts.map { it.accuracyPercent }.average().toInt() else 0

    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var signInLoading by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr(lang, "Profile & Progress", "प्रोफ़ाइल व प्रगति"),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ThemeToggleIconButton(darkMode = prefs.darkMode, onToggle = onToggleDarkMode)
                        LanguageTogglePill(language = lang, onToggle = onToggleLanguage)
                    }
                }
            }

            // Identity + Guest/Google Sync card
            item {
                SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = BrandBlue,
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = prefs.displayName.take(1).uppercase(),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = PureWhite
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = prefs.displayName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Class ${prefs.selectedClass} • ${LocalizedStrings.boardLabel(prefs.selectedBoard, lang)} • ${LocalizedStrings.govtExamLabel(prefs.targetGovtExam, lang)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (isSignedIn) signedInEmail!! else tr(lang, "Guest Mode (Local Storage)", "गेस्ट मोड (स्थानीय स्टोरेज)"),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSignedIn) EmeraldSuccess else BrandPurple
                            )
                        }
                        IconButton(onClick = { showEditDialog = true }, modifier = Modifier.testTag("edit_profile_btn")) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit profile")
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        XpBadgeChip(xpPoints = prefs.xpPoints)
                        Surface(shape = RoundedCornerShape(999.dp), color = SoftBlueTint) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = AmberStreak, modifier = Modifier.size(14.dp))
                                Text("${prefs.streakCount}d", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = BrandBlue)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                imageVector = if (isSignedIn) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = if (isSignedIn) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(syncStatus, style = MaterialTheme.typography.labelSmall)
                        }
                        if (isSignedIn) {
                            Row {
                                TextButton(onClick = onManualSync) {
                                    Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(tr(lang, "Sync", "सिंक"))
                                }
                                TextButton(onClick = onSignOut) {
                                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(tr(lang, "Sign Out", "साइन आउट"))
                                }
                            }
                        } else {
                            Button(
                                onClick = {
                                    signInLoading = true
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = {
                                            signInLoading = false
                                            onGoogleSignedIn()
                                        },
                                        onAuthError = { signInLoading = false },
                                        scope = scope,
                                        onAuthCancelled = { signInLoading = false }
                                    )
                                },
                                enabled = !signInLoading,
                                modifier = Modifier.heightIn(min = 48.dp).testTag("profile_google_signin_btn")
                            ) {
                                if (signInLoading) {
                                    CircularProgressIndicator(color = PureWhite, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                } else {
                                    Text(tr(lang, "Google Sync", "Google सिंक"))
                                }
                            }
                        }
                    }
                }
            }

            // Progress Stats
            item {
                SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                    Text(tr(lang, "Study Progress", "अध्ययन प्रगति"), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { completedChapters.toFloat() / totalChapters.toFloat() },
                        color = BrandBlue,
                        trackColor = SoftBlueTint,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp))
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MiniStat(tr(lang, "Chapters", "अध्याय"), "$completedChapters/$totalChapters")
                        MiniStat(tr(lang, "Accuracy", "सटीकता"), "$avgAccuracy%")
                        MiniStat(tr(lang, "Bookmarks", "बुकमार्क"), "$bookmarkedCount")
                        MiniStat(tr(lang, "Offline", "ऑफ़लाइन"), "$offlineCount")
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.DownloadDone, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                            Text(tr(lang, "$offlineCount offline notes", "$offlineCount ऑफ़लाइन नोट्स"), style = MaterialTheme.typography.labelSmall)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = BrandPurple, modifier = Modifier.size(16.dp))
                            Text(tr(lang, "$savedAiNotesCount AI notes saved", "$savedAiNotesCount AI नोट्स"), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Strong & Weak Subjects
            if (weakTopics.isNotEmpty()) {
                item {
                    SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                        Text(tr(lang, "Strong & Weak Topics", "मजबूत व कमज़ोर विषय"), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Spacer(modifier = Modifier.height(8.dp))
                        weakTopics.values.sortedBy { it.accuracyPercent }.forEach { stat ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(stat.subject, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "${stat.accuracyPercent}% (${stat.correctCount}/${stat.totalAttempted})",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (stat.accuracyPercent < 60) CoralError else EmeraldSuccess
                                )
                            }
                        }
                    }
                }
            }

            // Badges
            item {
                SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                    Text(tr(lang, "Badges & Milestones", "बैज व उपलब्धियाँ"), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        badges.forEach { badge ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (badge.unlocked) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (badge.unlocked) BrandPurple.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline),
                                modifier = Modifier.width(142.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(
                                        Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = if (badge.unlocked) BrandPurple else MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(badge.title.get(lang), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                    Text(badge.description.get(lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            // Privacy-friendly opt-in leaderboard preview
            item {
                SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Leaderboard, contentDescription = null, tint = BrandBlue)
                            Column {
                                Text(tr(lang, "Leaderboard (Preview)", "लीडरबोर्ड (प्रीव्यू)"), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text(
                                    tr(lang, "Opt-in only. Global ranking requires multi-user backend setup.", "केवल सहमति पर। वैश्विक रैंकिंग के लिए बैकएंड सेटअप आवश्यक है।"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(checked = prefs.leaderboardOptIn, onCheckedChange = { onToggleLeaderboardOptIn() })
                    }
                    if (prefs.leaderboardOptIn) {
                        Spacer(modifier = Modifier.height(6.dp))
                        ContentBadgePill(tr(lang, "Your Local Rank: #1 • ${prefs.xpPoints} XP", "आपका स्थानीय स्कोर: ${prefs.xpPoints} XP"), isSample = true)
                    }
                }
            }

            // Membership preview + Admin Panel + Delete Data
            item {
                SoftSectionCard(containerColor = MaterialTheme.colorScheme.surface) {
                    OutlinedButton(
                        onClick = onOpenMonetizationPreview,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("open_monetization_preview_btn")
                    ) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = BrandPurple)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(tr(lang, "Membership Plans (Disabled Preview)", "सदस्यता प्लान (निष्क्रिय प्रीव्यू)"))
                    }

                    if (isAdmin) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onOpenAdminPanel,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPurple, contentColor = PureWhite),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("open_admin_panel_btn")
                        ) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(tr(lang, "Open Admin Panel", "एडमिन पैनल खोलें"))
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("delete_data_btn")
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = CoralError)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr(lang, "Delete Account & Personal Data", "खाता और व्यक्तिगत डेटा हटाएँ"), color = CoralError)
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        var name by remember { mutableStateOf(prefs.displayName) }
        var cls by remember { mutableIntStateOf(prefs.selectedClass) }
        var board by remember { mutableStateOf(prefs.selectedBoard) }
        var stream by remember { mutableStateOf(prefs.selectedStream) }
        var exam by remember { mutableStateOf(prefs.targetGovtExam) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text(tr(lang, "Edit Study Profile", "अध्ययन प्रोफ़ाइल संपादित करें")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(tr(lang, "Name", "नाम")) }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        listOf(9, 10, 11, 12).forEach { c ->
                            FilterChip(selected = cls == c, onClick = { cls = c }, label = { Text("$c") })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        BoardType.entries.forEach { b ->
                            FilterChip(selected = board == b, onClick = { board = b }, label = { Text(LocalizedStrings.boardLabel(b, lang)) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        GovtExamCategory.entries.forEach { g ->
                            FilterChip(selected = exam == g, onClick = { exam = g }, label = { Text(LocalizedStrings.govtExamLabel(g, lang)) })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateProfile(name, cls, board, stream, exam)
                    showEditDialog = false
                }) { Text(tr(lang, "Save", "सहेजें")) }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text(tr(lang, "Cancel", "रद्द करें")) }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(tr(lang, "Delete All Personal Data?", "सभी व्यक्तिगत डेटा हटाएँ?")) },
            text = {
                Text(
                    tr(
                        lang,
                        "This permanently removes your saved progress, notes, chats, planner tasks, and (if signed in) cloud-synced records.",
                        "यह आपकी सहेजी प्रगति, नोट्स, चैट, प्लानर और (यदि साइन इन हैं तो) क्लाउड डेटा को स्थायी रूप से हटा देगा।"
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onDeleteAllData()
                }) { Text(tr(lang, "Delete", "हटाएँ"), color = CoralError) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text(tr(lang, "Cancel", "रद्द करें")) }
            }
        )
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = BrandBlue)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
