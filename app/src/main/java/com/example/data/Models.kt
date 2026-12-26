package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val code: String, val label: String) {
    EN("EN", "EN"),
    HI("HI", "हिं");

    companion object {
        fun fromCode(raw: String?): AppLanguage =
            entries.firstOrNull { it.name == raw || it.code == raw } ?: EN
    }
}

enum class MainTrack(val id: String) {
    SCHOOL("SCHOOL"),
    MP_BOARD("MP_BOARD"),
    GOVT("GOVT");

    companion object {
        fun fromRaw(raw: String?): MainTrack =
            entries.firstOrNull { it.name == raw } ?: SCHOOL
    }
}

enum class BoardType(val id: String) {
    MP_BOARD("MP_BOARD"),
    CBSE("CBSE");

    companion object {
        fun fromRaw(raw: String?): BoardType =
            entries.firstOrNull { it.name == raw } ?: MP_BOARD
    }
}

enum class StudyStream(val id: String) {
    GENERAL("GENERAL"),
    PCM("PCM"),
    PCB("PCB"),
    COMMERCE("COMMERCE"),
    ARTS("ARTS");

    companion object {
        fun fromRaw(raw: String?): StudyStream =
            entries.firstOrNull { it.name == raw } ?: GENERAL
    }
}

enum class GovtExamCategory(val id: String) {
    SSC("SSC"),
    RAILWAY("RAILWAY"),
    POLICE("POLICE"),
    PATWARI("PATWARI"),
    BANKING("BANKING"),
    MPPSC("MPPSC"),
    OTHER("OTHER");

    companion object {
        fun fromRaw(raw: String?): GovtExamCategory =
            entries.firstOrNull { it.name == raw } ?: SSC
    }
}

enum class QuizFilter(val id: String) {
    MIXED("MIXED"),
    SCHOOL("SCHOOL"),
    MP_BOARD("MP_BOARD"),
    SSC("SSC"),
    RAILWAY("RAILWAY"),
    POLICE("POLICE"),
    PATWARI("PATWARI"),
    BANKING("BANKING"),
    MPPSC("MPPSC"),
    OTHER("OTHER");

    // Maps extended filters to Firestore-safe values when syncing cloud QuizAttempts
    fun toCloudSafeId(): String = when (this) {
        MPPSC, OTHER -> "GOVT"
        else -> id
    }
}

enum class DoubtSource(val id: String) {
    PHOTO("PHOTO"),
    CHAT("CHAT"),
    VOICE("VOICE")
}

enum class ChatRole(val id: String) {
    USER("USER"),
    MODEL("MODEL")
}

enum class AiLearningMode(val id: String) {
    EXPLAIN_SIMPLY("EXPLAIN_SIMPLY"),
    STEP_BY_STEP("STEP_BY_STEP"),
    SHORT_ANSWER("SHORT_ANSWER"),
    DETAILED_ANSWER("DETAILED_ANSWER"),
    EXAM_PREP("EXAM_PREP"),
    PRACTICE_HINTS("PRACTICE_HINTS")
}

enum class AiNoteType(val id: String) {
    SHORT_NOTES("SHORT_NOTES"),
    MEDIUM_NOTES("MEDIUM_NOTES"),
    DETAILED_NOTES("DETAILED_NOTES"),
    IMPORTANT_QA("IMPORTANT_QA"),
    FORMULA_SHEET("FORMULA_SHEET"),
    REVISION_SHEET("REVISION_SHEET"),
    FLASHCARDS("FLASHCARDS")
}

data class BiText(val en: String, val hi: String) {
    fun get(lang: AppLanguage): String = if (lang == AppLanguage.HI) hi else en
}

// --- Bundled Bilingual Catalog Models ---
data class ChapterNote(
    val id: String,
    val track: MainTrack,
    val classLevel: Int?, // 9, 10, 11, 12 for School/MP Board; null for Govt
    val govtCategory: GovtExamCategory?,
    val subject: BiText,
    val chapterNumber: Int,
    val title: BiText,
    val summary: BiText,
    val keyPoints: List<BiText>,
    val formulas: List<BiText>,
    val examTip: BiText,
    val estimatedMinutes: Int,
    val isSampleContent: Boolean = true,
    val supportedBoards: List<BoardType> = listOf(BoardType.MP_BOARD, BoardType.CBSE),
    val stream: StudyStream = StudyStream.GENERAL
)

data class PaperQuestion(
    val number: Int,
    val marks: Int,
    val question: BiText,
    val answer: BiText
)

data class PreviousYearPaper(
    val id: String,
    val track: MainTrack,
    val categoryLabel: BiText,
    val classLevel: Int?,
    val govtCategory: GovtExamCategory?,
    val year: Int,
    val durationMinutes: Int,
    val totalMarks: Int,
    val title: BiText,
    val questions: List<PaperQuestion>,
    val sourceLabel: BiText = BiText("Sample Practice Paper (Illustrative)", "सैंपल अभ्यास पेपर (उदाहरण हेतु)"),
    val isVerifiedOfficial: Boolean = false
)

data class QuizQuestion(
    val id: String,
    val track: MainTrack,
    val filter: QuizFilter,
    val subject: BiText,
    val prompt: BiText,
    val options: List<BiText>,
    val correctIndex: Int,
    val explanation: BiText,
    val isAiGenerated: Boolean = false
)

data class MpBoardBlueprintItem(
    val id: String,
    val classLevel: Int,
    val subject: BiText,
    val unitName: BiText,
    val marks: Int,
    val questionBreakdown: BiText
)

data class GovtExamOverview(
    val category: GovtExamCategory,
    val title: BiText,
    val subtitle: BiText,
    val stages: BiText,
    val syllabusTopics: List<BiText>,
    val eligibilityNote: BiText = BiText(
        "Check the official commission notification for latest age/education criteria.",
        "नवीनतम आयु व योग्यता हेतु आधिकारिक आयोग की अधिसूचना देखें।"
    ),
    val lastUpdatedLabel: String = "Sample Guide • Verify Official Notification"
)

data class Class10SyllabusChapter(
    val chapterId: String,
    val number: Int,
    val unit: BiText,
    val title: BiText,
    val weightageLabel: String
)

data class Class10SyllabusSubject(
    val key: String,
    val name: BiText,
    val totalMarks: Int,
    val examPattern: BiText,
    val chapters: List<Class10SyllabusChapter>
)

// --- Enhanced Local & AI Workspace Models ---
data class FlashcardItem(
    val front: String,
    val back: String
)

data class SavedAiNote(
    val id: String,
    val title: String,
    val subject: String,
    val classOrExam: String,
    val noteType: AiNoteType,
    val content: String,
    val flashcards: List<FlashcardItem> = emptyList(),
    val language: String = "EN",
    val bookmarked: Boolean = false,
    val isAiGenerated: Boolean = true,
    val createdAtMs: Long = System.currentTimeMillis()
)

data class ChatThread(
    val id: String,
    val title: String,
    val contextTag: String,
    val messages: List<AiChatMessage> = emptyList(),
    val updatedAtMs: Long = System.currentTimeMillis()
)

data class ExamGoal(
    val id: String,
    val title: String,
    val targetDateIso: String, // yyyy-MM-dd
    val dailyTargetMinutes: Int = 120,
    val prioritySubject: String = "Mathematics"
)

data class AdminAnnouncement(
    val id: String,
    val title: String,
    val body: String,
    val audience: String, // ALL, SCHOOL, MP_BOARD, GOVT
    val isPremiumPreview: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis(),
    val isLocalDraft: Boolean = true
)

data class QuestionReport(
    val id: String,
    val itemId: String,
    val itemTitle: String,
    val reason: String,
    val status: String = "OPEN", // OPEN, RESOLVED
    val createdAtMs: Long = System.currentTimeMillis()
)

data class CustomAdminLesson(
    val id: String,
    val title: String,
    val subject: String,
    val track: String,
    val classLevel: Int,
    val summary: String,
    val isPremiumFlag: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis()
)

data class StudentPreferences(
    val onboardingCompleted: Boolean = false,
    val darkMode: Boolean = false,
    val language: AppLanguage = AppLanguage.EN,
    val displayName: String = "SM GYAN Learner",
    val selectedClass: Int = 10,
    val selectedBoard: BoardType = BoardType.MP_BOARD,
    val selectedStream: StudyStream = StudyStream.GENERAL,
    val targetGovtExam: GovtExamCategory = GovtExamCategory.SSC,
    val dailyAiLimit: Int = 25,
    val aiRequestsToday: Int = 0,
    val aiUsageDateKey: String = "",
    val xpPoints: Int = 0,
    val streakCount: Int = 0,
    val lastQuizDate: String = "",
    val leaderboardOptIn: Boolean = false
)

data class BadgeItem(
    val id: String,
    val title: BiText,
    val description: BiText,
    val unlocked: Boolean
)

data class WeakTopicStat(
    val subject: String,
    val totalAttempted: Int,
    val correctCount: Int
) {
    val accuracyPercent: Int
        get() = if (totalAttempted <= 0) 0 else ((correctCount * 100f) / totalAttempted).toInt()
}

// --- Firestore Models (Strict Parity with firestore.rules) ---
@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val language: String = "EN",
    val preferredTrack: String = "SCHOOL",
    val streakCount: Long = 0L,
    val lastQuizDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChapterProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val chapterId: String = "",
    val track: String = "SCHOOL",
    val subject: String = "",
    val completed: Boolean = false,
    val bookmarked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val track: String = "MIXED",
    val score: Long = 0L,
    val totalQuestions: Long = 1L,
    val accuracyPercent: Long = 0L,
    val language: String = "EN",
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TimetableSlot(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "",
    val track: String = "SCHOOL",
    val dayOfWeek: Long = 0L,
    val startTime: String = "",
    val endTime: String = "",
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SolvedDoubt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val source: String = "PHOTO",
    val track: String = "SCHOOL",
    val questionText: String = "",
    val solutionText: String = "",
    val language: String = "EN",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "USER",
    val text: String = "",
    val trackContext: String = "SCHOOL",
    val language: String = "EN",
    @ServerTimestamp val createdAt: Timestamp? = null
)
