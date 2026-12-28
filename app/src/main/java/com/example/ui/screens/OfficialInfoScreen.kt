package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContactMail
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.LocalizedStrings.tri

enum class OfficialInfoTab(val labelEn: String, val labelHi: String) {
    ABOUT("About", "परिचय"),
    HELP("Help & FAQ", "सहायता"),
    CONTACT("Contact", "संपर्क"),
    FEEDBACK("Feedback", "फ़ीडबैक"),
    PRIVACY("Privacy", "गोपनीयता"),
    TERMS("Terms", "नियम")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficialInfoScreen(
    language: AppLanguage,
    onSubmitFeedback: (category: String, message: String, context: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var activeTab by remember { mutableStateOf(OfficialInfoTab.ABOUT) }
    var feedbackCategory by remember { mutableStateOf("FEEDBACK") }
    var feedbackText by remember { mutableStateOf("") }
    var feedbackSubmitted by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        tri(language, "SM GYAN Info & Support", "SM GYAN जानकारी व सहायता", "Info & Support"),
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("official_info_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .testTag("official_info_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(OfficialInfoTab.entries) { tab ->
                            FilterChip(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                label = { Text(if (language == AppLanguage.HI) tab.labelHi else tab.labelEn) },
                                modifier = Modifier.testTag("info_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                item {
                    when (activeTab) {
                        OfficialInfoTab.ABOUT -> InfoCard(
                            icon = { Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                            title = tri(language, "About SM GYAN", "SM GYAN के बारे में", "SM GYAN ke baare me"),
                            paragraphs = listOf(
                                tri(
                                    language,
                                    "SM GYAN is a bilingual (English, Hindi & Hinglish) AI learning companion built for Classes 6–12 (MP Board, CBSE & State Boards) and competitive government exams (SSC, Railway, Banking, Police, MP Patwari & MPPSC).",
                                    "SM GYAN कक्षा 6–12 (MP Board, CBSE व अन्य बोर्ड) और सरकारी परीक्षाओं (SSC, Railway, Banking, Police, MP Patwari व MPPSC) हेतु हिंदी-अंग्रेज़ी AI शिक्षा ऐप है।",
                                    "SM GYAN Classes 6–12 aur Government Exams ke liye Ek bilingual AI learning platform hai."
                                ),
                                tri(
                                    language,
                                    "Content transparency: Bundled guides marked 'Sample' are illustrative learning aids, and AI-generated model papers/questions are marked 'AI Practice'. Always verify official exam dates, notifications, and syllabuses on respective board or commission websites.",
                                    "सामग्री पारदर्शिता: 'सैंपल' नोट्स और 'AI अभ्यास' प्रश्न केवल अभ्यास हेतु हैं। आधिकारिक तिथियों व पाठ्यक्रम की पुष्टि संबंधित बोर्ड की वेबसाइट से अवश्य करें।",
                                    "Sample guides aur AI Practice questions sirf practice ke liye hain. Official dates board website se verify karein."
                                )
                            )
                        )

                        OfficialInfoTab.HELP -> InfoCard(
                            icon = { Icon(Icons.Filled.HelpOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                            title = tri(language, "Help & Frequently Asked Questions", "सहायता एवं सामान्य प्रश्न", "Help & FAQ"),
                            paragraphs = listOf(
                                "1. ${tri(language, "Why is AI Teacher unavailable sometimes?", "AI शिक्षक कभी-कभी क्यों उपलब्ध नहीं होता?", "AI Teacher kabhi busy kyu hota hai?")}\n${tri(language, "Check your internet connection or daily AI usage limit in Profile. Saved notes, bookmarks, and quizzes always remain accessible offline.", "अपना इंटरनेट या प्रोफ़ाइल में दैनिक AI सीमा जाँचें। सहेजे गए नोट्स व क्विज़ ऑफ़लाइन भी खुलते हैं।", "Internet aur daily AI limit check karein. Saved notes aur quizzes offline hamesha available hain.")}",
                                "2. ${tri(language, "How do Photo Solver & Voice Coach work?", "फ़ोटो सॉल्वर और वॉइस कोच कैसे काम करते हैं?", "Photo Solver & Voice Coach kaise use karein?")}\n${tri(language, "Pick a photo from camera/gallery, choose General, Math Equation, or Science Diagram mode, verify the extracted text, then solve step-by-step. Voice features use your device's Speech Recognition & TTS.", "कैमरा या गैलरी से फ़ोटो चुनें, मोड चुनें, निकाले गए टेक्स्ट की जाँच करें और हल करें।", "Photo pick karo, mode select karo, extracted text check karke solve karo.")}",
                                "3. ${tri(language, "How do I delete my account data?", "अपना डेटा कैसे हटाएँ?", "Apna data kaise delete karein?")}\n${tri(language, "Go to Profile → Privacy & Account Controls → Delete All Personal Data.", "प्रोफ़ाइल → गोपनीयता व खाता नियंत्रण → सभी व्यक्तिगत डेटा हटाएँ पर जाएँ।", "Profile me jakar Delete All Personal Data select karein.")}"
                            )
                        )

                        OfficialInfoTab.CONTACT -> InfoCard(
                            icon = { Icon(Icons.Filled.ContactMail, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                            title = tri(language, "Contact & Support Status", "संपर्क एवं सहायता स्थिति", "Contact & Support"),
                            paragraphs = listOf(
                                tri(
                                    language,
                                    "Use the Feedback tab in this screen to log bug reports, incorrect AI answers, or feature suggestions directly inside the app's Admin Review queue.",
                                    "बग रिपोर्ट, गलत AI उत्तर या सुझाव दर्ज करने के लिए इस स्क्रीन के 'फ़ीडबैक' टैब का उपयोग करें।",
                                    "Bug reports aur suggestions ke liye Feedback tab use karein."
                                ),
                                tri(
                                    language,
                                    "Note: No external live support email/ticket server is configured in this build yet. Submitted feedback items are stored safely on this device and visible in the authorized Admin Panel.",
                                    "नोट: इस बिल्ड में अभी बाहरी ईमेल सहायता सर्वर नहीं जुड़ा है। आपका फ़ीडबैक इस डिवाइस पर सहेजा जाता है और एडमिन पैनल में दिखता है।",
                                    "Note: Live email server abhi connect nahi hai. Feedback local device par save hokar Admin Panel me dikhta hai."
                                )
                            )
                        )

                        OfficialInfoTab.FEEDBACK -> Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Filled.Feedback, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text(
                                        tri(language, "Send Feedback / Report Issue", "फ़ीडबैक / समस्या रिपोर्ट करें", "Feedback / Report Karo"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val categories = listOf("FEEDBACK", "AI_ERROR", "BUG", "SUPPORT")
                                    items(categories) { cat ->
                                        FilterChip(
                                            selected = feedbackCategory == cat,
                                            onClick = { feedbackCategory = cat },
                                            label = { Text(cat.replace('_', ' ')) }
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = feedbackText,
                                    onValueChange = {
                                        feedbackText = it
                                        feedbackSubmitted = false
                                    },
                                    label = {
                                        Text(tri(language, "Describe your feedback or issue", "अपना सुझाव या समस्या लिखें", "Apna feedback likho"))
                                    },
                                    minLines = 3,
                                    modifier = Modifier.fillMaxWidth().testTag("feedback_message_input")
                                )
                                Button(
                                    onClick = {
                                        if (feedbackText.isNotBlank()) {
                                            onSubmitFeedback(feedbackCategory, feedbackText, "OfficialInfoScreen")
                                            feedbackText = ""
                                            feedbackSubmitted = true
                                        }
                                    },
                                    enabled = feedbackText.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth().testTag("feedback_submit_btn")
                                ) {
                                    Text(tri(language, "Submit Feedback", "फ़ीडबैक सबमिट करें", "Submit Feedback"))
                                }
                                if (feedbackSubmitted) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.tertiaryContainer
                                    ) {
                                        Text(
                                            tri(
                                                language,
                                                "Saved locally for review in the Admin Panel. Thank you for helping improve SM GYAN!",
                                                "एडमिन समीक्षा हेतु सहेजा गया। SM GYAN को बेहतर बनाने के लिए धन्यवाद!",
                                                "Admin review ke liye save ho gaya. Thank you!"
                                            ),
                                            modifier = Modifier.padding(10.dp),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }

                        OfficialInfoTab.PRIVACY -> InfoCard(
                            icon = { Icon(Icons.Filled.PrivacyTip, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                            title = tri(language, "Privacy Policy", "गोपनीयता नीति", "Privacy Policy"),
                            paragraphs = listOf(
                                tri(
                                    language,
                                    "Local-First Data: Notes, bookmarks, quizzes, study planner slots, mind maps, and feedback are saved locally on your device. When you choose Google Sign-In, profile and progress data sync securely to Firebase Firestore under your account UID.",
                                    "लोकल-फ़र्स्ट डेटा: नोट्स, बुकमार्क, क्विज़ व टाइमटेबल आपके डिवाइस पर सहेजे जाते हैं। Google साइन-इन करने पर प्रगति आपके सुरक्षित खाते से सिंक होती है।",
                                    "Aapka data device par safe save hota hai. Google Sign-In karne par Firebase me sync hota hai."
                                ),
                                tri(
                                    language,
                                    "AI Processing: Questions, edited OCR text, and photos submitted to the Photo Solver are sent securely through Firebase AI Logic to Gemini to generate answers. API keys are never embedded in the app client.",
                                    "AI प्रोसेसिंग: आपके प्रश्न और फ़ोटो सुरक्षित Firebase AI Logic के माध्यम से Gemini को भेजे जाते हैं। ऐप में कोई API कुंजी नहीं रखी जाती।",
                                    "AI queries Firebase AI Logic ke through securely process hoti hain. App me koi API key nahi hai."
                                ),
                                tri(
                                    language,
                                    "Permissions & Deletion: SM GYAN uses Android's zero-permission Photo Picker for gallery images and only requests microphone or notification permission when you tap Voice or enable Revision Reminders. You can delete all personal data anytime from Profile.",
                                    "अनुमतियाँ व डेटा हटाना: गैलरी के लिए किसी अतिरिक्त स्टोरेज अनुमति की आवश्यकता नहीं है। आप प्रोफ़ाइल से अपना सारा डेटा कभी भी हटा सकते हैं।",
                                    "Broad storage permission nahi li jati. Profile se aap kabhi bhi data delete kar sakte hain."
                                )
                            )
                        )

                        OfficialInfoTab.TERMS -> InfoCard(
                            icon = { Icon(Icons.Filled.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                            title = tri(language, "Terms of Use", "उपयोग की शर्तें", "Terms of Use"),
                            paragraphs = listOf(
                                tri(
                                    language,
                                    "Educational Assistance Only: SM GYAN provides AI-generated explanations, summaries, mind maps, and model papers for self-study and practice. AI outputs can occasionally contain errors — verify critical formulas and answers with textbooks or teachers.",
                                    "केवल शैक्षणिक सहायता हेतु: AI द्वारा जनित उत्तर व मॉडल पेपर केवल स्व-अध्ययन के लिए हैं। महत्वपूर्ण सूत्रों की पाठ्यपुस्तक या शिक्षक से पुष्टि करें।",
                                    "AI answers sirf self-study ke liye hain; critical formulas textbook se verify karein."
                                ),
                                tri(
                                    language,
                                    "No Exam Guarantees: Practice questions and AI model papers do not guarantee appearance in MP Board, CBSE, or Government exams. Official notifications always prevail.",
                                    "परीक्षा की कोई गारंटी नहीं: अभ्यास प्रश्न या AI मॉडल पेपर किसी भी परीक्षा में आने की गारंटी नहीं देते।",
                                    "Practice questions aur model papers exam me aane ki guarantee nahi dete."
                                ),
                                tri(
                                    language,
                                    "Fair Usage: Daily AI limits help keep service usage predictable within configured provider quotas. No paid billing is activated without your explicit approval.",
                                    "उचित उपयोग: दैनिक AI सीमाएँ सेवा उपयोग को नियंत्रित रखती हैं। आपकी अनुमति के बिना कोई सशुल्क बिलिंग चालू नहीं की जाती।",
                                    "Daily AI limits quota safe rakhti hain. Bina approval ke koi paid billing nahi hoti."
                                )
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoCard(
    icon: @Composable () -> Unit,
    title: String,
    paragraphs: List<String>
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                icon()
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(2.dp))
            paragraphs.forEach { para ->
                Text(para, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
