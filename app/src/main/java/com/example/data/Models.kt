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

enum class GovtExamCategory(val id: String) {
    SSC("SSC"),
    RAILWAY("RAILWAY"),
    POLICE("POLICE"),
    PATWARI("PATWARI"),
    BANKING("BANKING")
}

enum class QuizFilter(val id: String) {
    MIXED("MIXED"),
    SCHOOL("SCHOOL"),
    MP_BOARD("MP_BOARD"),
    SSC("SSC"),
    RAILWAY("RAILWAY"),
    POLICE("POLICE"),
    PATWARI("PATWARI"),
    BANKING("BANKING")
}

enum class DoubtSource(val id: String) {
    PHOTO("PHOTO"),
    CHAT("CHAT")
}

enum class ChatRole(val id: String) {
    USER("USER"),
    MODEL("MODEL")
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
    val estimatedMinutes: Int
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
    val questions: List<PaperQuestion>
)

data class QuizQuestion(
    val id: String,
    val track: MainTrack,
    val filter: QuizFilter,
    val subject: BiText,
    val prompt: BiText,
    val options: List<BiText>,
    val correctIndex: Int,
    val explanation: BiText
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
    val syllabusTopics: List<BiText>
)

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
