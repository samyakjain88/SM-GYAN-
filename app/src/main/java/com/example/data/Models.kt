package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val code: String, val label: String) {
    EN("EN", "EN"),
    HI("HI", "हिं"),
    HINGLISH("HINGLISH", "Hing");

    fun next(): AppLanguage = when (this) {
        EN -> HI
        HI -> HINGLISH
        HINGLISH -> EN
    }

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
    CBSE("CBSE"),
    OTHER("OTHER");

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

enum class GovtExamCategory(val id: String, val negativeMarkPerWrong: Double = 0.25) {
    UPSC("UPSC", 0.33),
    MPPSC("MPPSC", 0.0),
    SSC("SSC", 0.25),
    RAILWAY("RAILWAY", 0.33),
    BANKING("BANKING", 0.25),
    POLICE("POLICE", 0.0),
    ARMY("ARMY", 0.25),
    PATWARI("PATWARI", 0.0),
    MP_GROUP_2_4("MP_GROUP_2_4", 0.0),
    TEACHING("TEACHING", 0.0),
    OTHER("OTHER", 0.25);

    companion object {
        fun fromRaw(raw: String?): GovtExamCategory =
            entries.firstOrNull { it.name == raw || it.id == raw } ?: SSC
    }
}

enum class QuizFilter(val id: String, val negativeMarkPerWrong: Double = 0.0) {
    MIXED("MIXED", 0.0),
    SCHOOL("SCHOOL", 0.0),
    MP_BOARD("MP_BOARD", 0.0),
    UPSC("UPSC", 0.33),
    MPPSC("MPPSC", 0.0),
    SSC("SSC", 0.25),
    RAILWAY("RAILWAY", 0.33),
    BANKING("BANKING", 0.25),
    POLICE("POLICE", 0.0),
    ARMY("ARMY", 0.25),
    PATWARI("PATWARI", 0.0),
    MP_GROUP_2_4("MP_GROUP_2_4", 0.0),
    TEACHING("TEACHING", 0.0),
    OTHER("OTHER", 0.25);

    // Maps extended filters to Firestore-safe values when syncing cloud QuizAttempts
    fun toCloudSafeId(): String = when (this) {
        UPSC, MPPSC, ARMY, MP_GROUP_2_4, TEACHING, OTHER -> "GOVT"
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
    TEACH_ME("TEACH_ME"),
    EXPLAIN_SIMPLY("EXPLAIN_SIMPLY"),
    STEP_BY_STEP("STEP_BY_STEP"),
    WHITEBOARD("WHITEBOARD"),
    SHORT_ANSWER("SHORT_ANSWER"),
    DETAILED_ANSWER("DETAILED_ANSWER"),
    EXAM_PREP("EXAM_PREP"),
    PRACTICE_WITH_ME("PRACTICE_WITH_ME"),
    QUICK_REVISION("QUICK_REVISION"),
    PRACTICE_HINTS("PRACTICE_HINTS"),
    CHECK_UNDERSTANDING("CHECK_UNDERSTANDING"),
    ENGLISH_COACH("ENGLISH_COACH")
}

enum class LearningLevel(val id: String) {
    AUTO("AUTO"),
    BEGINNER("BEGINNER"),
    STANDARD("STANDARD"),
    EXAM_PRO("EXAM_PRO");

    companion object {
        fun fromRaw(raw: String?): LearningLevel =
            entries.firstOrNull { it.name == raw || it.id == raw } ?: AUTO
    }
}

data class SavedAiAnswer(
    val id: String,
    val title: String,
    val contextTag: String,
    val content: String,
    val language: String = "EN",
    val createdAtMs: Long = System.currentTimeMillis()
)

data class RoadmapStep(
    val stepNumber: Int,
    val chapter: ChapterNote,
    val completed: Boolean,
    val bookmarked: Boolean,
    val isRecommendedNext: Boolean,
    val isWeakSubject: Boolean,
    val weakAccuracyPercent: Int? = null
)

data class StudyMissionTask(
    val id: String,
    val title: String,
    val subtitle: String,
    val completed: Boolean
)

data class DailyStudyMission(
    val tasks: List<StudyMissionTask>,
    val completedCount: Int,
    val totalCount: Int,
    val streakCount: Int,
    val recommendedChapter: ChapterNote?,
    val weakSubject: String?,
    val weakAccuracyPercent: Int?
)

data class DailyCurrentAffair(
    val headline: String,
    val summary: String,
    val category: String = "India"
)

data class DailyGkItem(
    val question: String,
    val answer: String,
    val explanation: String = ""
)

data class DailyVocabItem(
    val word: String,
    val meaning: String,
    val hindiMeaning: String = "",
    val example: String = ""
)

data class DailyDigest(
    val dateKey: String,
    val language: String = "EN",
    val currentAffairs: List<DailyCurrentAffair> = emptyList(),
    val gkItems: List<DailyGkItem> = emptyList(),
    val vocabItems: List<DailyVocabItem> = emptyList(),
    val generatedAtMs: Long = System.currentTimeMillis()
)

data class ExamReadinessSummary(
    val exam: GovtExamCategory,
    val totalChapters: Int,
    val completedChapters: Int,
    val quizAttemptsCount: Int,
    val avgAccuracyPercent: Int,
    val readinessPercent: Int,
    val weakestSubject: String? = null
)

enum class PhotoSolveMode(val id: String) {
    GENERAL("GENERAL"),
    MATH_EQUATION("MATH_EQUATION"),
    SCIENCE_DIAGRAM("SCIENCE_DIAGRAM")
}

enum class AiNoteType(val id: String) {
    SHORT_NOTES("SHORT_NOTES"),
    MEDIUM_NOTES("MEDIUM_NOTES"),
    DETAILED_NOTES("DETAILED_NOTES"),
    CHAPTER_SUMMARY("CHAPTER_SUMMARY"),
    IMPORTANT_QA("IMPORTANT_QA"),
    FORMULA_SHEET("FORMULA_SHEET"),
    REVISION_SHEET("REVISION_SHEET"),
    PRACTICE_WORKSHEET("PRACTICE_WORKSHEET"),
    MIND_MAP("MIND_MAP"),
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

enum class ContentProvenance(val id: String) {
    VERIFIED_PYQ("VERIFIED_PYQ"),
    ORIGINAL_LICENSED("ORIGINAL_LICENSED"),
    SAMPLE_PRACTICE("SAMPLE_PRACTICE"),
    AI_PRACTICE("AI_PRACTICE");

    companion object {
        fun fromRaw(raw: String?): ContentProvenance =
            entries.firstOrNull { it.name == raw || it.id == raw } ?: SAMPLE_PRACTICE
    }
}

enum class ImportantQuestionType(val id: String) {
    SHORT_ANSWER("SHORT_ANSWER"),
    LONG_ANSWER("LONG_ANSWER"),
    MCQ("MCQ"),
    REVISION("REVISION"),
    FORMULA_DEFINITION("FORMULA_DEFINITION"),
    COMMON_MISTAKE("COMMON_MISTAKE");

    companion object {
        fun fromRaw(raw: String?): ImportantQuestionType =
            entries.firstOrNull { it.name == raw || it.id == raw } ?: SHORT_ANSWER
    }
}

data class ImportantQuestionItem(
    val id: String,
    val board: BoardType = BoardType.MP_BOARD,
    val classLevel: Int = 10, // 9..12 (0 indicates Govt exam)
    val subject: BiText,
    val chapter: BiText,
    val type: ImportantQuestionType,
    val question: BiText,
    val answer: BiText,
    val explanation: BiText = BiText("", ""),
    val options: List<BiText> = emptyList(),
    val correctIndex: Int = 0,
    val marks: Int = 2,
    val provenance: ContentProvenance = ContentProvenance.SAMPLE_PRACTICE,
    val sourceLabel: String = "Sample Practice • Not Verified Official",
    val sourceYear: Int? = null,
    val createdAtMs: Long = System.currentTimeMillis()
)

data class SavedRevisionQuestion(
    val id: String,
    val sourceId: String,
    val subject: String,
    val prompt: String,
    val answerOrExplanation: String,
    val provenance: ContentProvenance = ContentProvenance.SAMPLE_PRACTICE,
    val savedAtMs: Long = System.currentTimeMillis()
)

data class CustomTestSeries(
    val id: String,
    val title: String,
    val category: String, // e.g., MP_BOARD, CBSE, SSC, RAILWAY, BANKING, POLICE, PATWARI, MPPSC
    val classLevel: Int = 10,
    val durationMinutes: Int = 15,
    val questionIds: List<String> = emptyList(),
    val provenance: ContentProvenance = ContentProvenance.ORIGINAL_LICENSED,
    val sourceAttribution: String = "Admin Original / Licensed Draft",
    val createdAtMs: Long = System.currentTimeMillis()
)

data class WeeklyProgressDay(
    val dateKey: String,
    val shortLabel: String,
    val attemptsCount: Int,
    val questionsAnswered: Int,
    val avgAccuracyPercent: Int
)

data class WeeklyProgressReport(
    val days: List<WeeklyProgressDay> = emptyList(),
    val totalAttempts: Int = 0,
    val totalQuestions: Int = 0,
    val overallAccuracyPercent: Int = 0,
    val activeDays: Int = 0,
    val weakestSubject: String? = null
)

data class MindMapBranch(
    val title: String,
    val points: List<String> = emptyList()
)

data class MindMapData(
    val id: String,
    val centralTopic: String,
    val subject: String,
    val classLevel: Int = 10,
    val branches: List<MindMapBranch> = emptyList(),
    val createdAtMs: Long = System.currentTimeMillis()
)

data class AiModelPaperSection(
    val sectionTitle: String,
    val marksEach: Int,
    val questions: List<String>
)

data class AiModelPaper(
    val id: String,
    val title: String,
    val board: BoardType = BoardType.MP_BOARD,
    val classLevel: Int = 10,
    val subject: String,
    val durationMinutes: Int = 180,
    val totalMarks: Int = 80,
    val sections: List<AiModelPaperSection> = emptyList(),
    val provenance: ContentProvenance = ContentProvenance.AI_PRACTICE,
    val createdAtMs: Long = System.currentTimeMillis()
)

data class DescriptiveEvaluation(
    val question: String,
    val studentAnswer: String,
    val score: Int,
    val maxMarks: Int,
    val strengths: List<String> = emptyList(),
    val mistakesToFix: List<String> = emptyList(),
    val improvedModelAnswer: String = "",
    val feedbackSummary: String = ""
)

data class UserFeedbackItem(
    val id: String,
    val category: String, // FEEDBACK, AI_ERROR, BUG, SUPPORT
    val message: String,
    val relatedContext: String = "",
    val status: String = "OPEN",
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
    val lastDailyChallengeDate: String = "",
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 19,
    val reminderMinute: Int = 0,
    val leaderboardOptIn: Boolean = false,
    val lastStudiedChapterId: String = "",
    val aiMemoryEnabled: Boolean = false,
    val aiMemorySummary: String = "",
    val learningLevel: LearningLevel = LearningLevel.AUTO,
    val missionDateKey: String = "",
    val missionChapterRevised: Boolean = false,
    val missionWeakPracticed: Boolean = false,
    val referralCode: String = "",
    val sharedResultsCount: Int = 0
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
