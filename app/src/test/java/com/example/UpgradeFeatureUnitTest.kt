package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.core.PracticeEngine
import com.example.data.AiNoteType
import com.example.data.AiTutorRepository
import com.example.data.AppLanguage
import com.example.data.BiText
import com.example.data.BoardType
import com.example.data.ContentProvenance
import com.example.data.CustomTestSeries
import com.example.data.ImportantQuestionItem
import com.example.data.ImportantQuestionType
import com.example.data.LocalGyanStore
import com.example.data.LocalWorkspaceSnapshot
import com.example.data.MainTrack
import com.example.data.QuizAttempt
import com.example.data.QuizFilter
import com.example.data.QuizQuestion
import com.example.data.SavedAiNote
import com.example.data.SavedRevisionQuestion
import com.example.data.StudentPreferences
import com.example.data.WeakTopicStat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class UpgradeFeatureUnitTest {

    @Test
    fun prepareQuizQuestions_optionShufflePreservesGroundTruthCorrectIndex() {
        val q = QuizQuestion(
            id = "q_shuffle",
            track = MainTrack.SCHOOL,
            filter = QuizFilter.MIXED,
            subject = BiText("Science", "विज्ञान"),
            prompt = BiText("SI unit of resistance?", "प्रतिरोध का SI मात्रक?"),
            options = listOf(
                BiText("Volt", "वोल्ट"),
                BiText("Ampere", "ऐम्पियर"),
                BiText("Ohm", "ओम"),
                BiText("Watt", "वाट")
            ),
            correctIndex = 2,
            explanation = BiText("1 Ohm = 1 V/A", "1 ओम = 1 V/A")
        )
        repeat(15) { seed ->
            val shuffled = PracticeEngine.prepareQuizQuestions(
                questions = listOf(q),
                shuffleQuestions = true,
                shuffleOptions = true,
                random = Random(seed)
            )
            assertEquals(1, shuffled.size)
            assertEquals("Ohm", shuffled[0].options[shuffled[0].correctIndex].en)
            assertEquals("ओम", shuffled[0].options[shuffled[0].correctIndex].hi)
        }
    }

    @Test
    fun dailyChallengePicker_isDeterministicPerDate() {
        val pool = (1..20).map { i ->
            QuizQuestion(
                id = "q_$i",
                track = MainTrack.SCHOOL,
                filter = QuizFilter.MIXED,
                subject = BiText("Math", "गणित"),
                prompt = BiText("Q$i", "प्र$i"),
                options = listOf(BiText("A", "A"), BiText("B", "B"), BiText("C", "C"), BiText("D", "D")),
                correctIndex = 0,
                explanation = BiText("E$i", "व्या$i")
            )
        }
        val day1a = PracticeEngine.pickDailyChallengeQuestions(pool, "2026-12-27", 5).map { it.id }
        val day1b = PracticeEngine.pickDailyChallengeQuestions(pool, "2026-12-27", 5).map { it.id }
        val day2 = PracticeEngine.pickDailyChallengeQuestions(pool, "2026-12-28", 5).map { it.id }

        assertEquals(5, day1a.size)
        assertEquals(day1a, day1b)
        assertTrue(day1a != day2)
    }

    @Test
    fun localStore_persistsUncappedNotesAttemptsQuestionsAndReminders() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val store = LocalGyanStore(app)
        store.clearAll()

        val notes = (1..75).map { i ->
            SavedAiNote(
                id = "note_$i",
                title = "Note $i",
                subject = "Science",
                classOrExam = "Class 10",
                noteType = AiNoteType.SHORT_NOTES,
                content = "Content $i"
            )
        }
        val attempts = (1..70).map { i ->
            QuizAttempt(
                id = "att_$i",
                track = "MIXED",
                score = 4L,
                totalQuestions = 5L,
                accuracyPercent = 80L,
                dateKey = "2026-12-27"
            )
        }
        val revQs = listOf(
            SavedRevisionQuestion(
                id = "rq_1",
                sourceId = "imp_10_sci_ohm_short",
                subject = "Science",
                prompt = "State Ohm's Law",
                answerOrExplanation = "V = IR",
                provenance = ContentProvenance.SAMPLE_PRACTICE
            )
        )
        val adminQs = listOf(
            ImportantQuestionItem(
                id = "adm_1",
                board = BoardType.MP_BOARD,
                classLevel = 10,
                subject = BiText("Physics", "भौतिकी"),
                chapter = BiText("Electricity", "विद्युत"),
                type = ImportantQuestionType.SHORT_ANSWER,
                question = BiText("Define 1 Watt", "1 वाट परिभाषित करें"),
                answer = BiText("1 Joule per second", "1 जूल प्रति सेकंड"),
                provenance = ContentProvenance.ORIGINAL_LICENSED,
                sourceLabel = "Teacher Original"
            )
        )
        val series = listOf(
            CustomTestSeries(
                id = "ts_1",
                title = "MP Board Practice Set A",
                category = "MP_BOARD",
                classLevel = 10,
                durationMinutes = 20,
                questionIds = listOf("adm_1")
            )
        )
        val snapshot = LocalWorkspaceSnapshot(
            preferences = StudentPreferences(
                onboardingCompleted = true,
                dailyAiLimit = 45,
                reminderEnabled = true,
                reminderHour = 20,
                reminderMinute = 30
            ),
            savedAiNotes = notes,
            quizAttempts = attempts,
            savedRevisionQuestions = revQs,
            customImportantQuestions = adminQs,
            customTestSeries = series
        )

        store.save(snapshot)
        val loaded = store.load()

        assertEquals(75, loaded.savedAiNotes.size)
        assertEquals(70, loaded.quizAttempts.size)
        assertEquals(1, loaded.savedRevisionQuestions.size)
        assertEquals(1, loaded.customImportantQuestions.size)
        assertEquals(1, loaded.customTestSeries.size)
        assertEquals(45, loaded.preferences.dailyAiLimit)
        assertTrue(loaded.preferences.reminderEnabled)
        assertEquals(20, loaded.preferences.reminderHour)
        assertEquals(30, loaded.preferences.reminderMinute)
    }

    @Test
    fun parseImportantQuestions_tagsOutputStrictlyAsAiPractice() {
        val repo = AiTutorRepository()
        val raw = """
            {
              "items": [
                {
                  "type": "MCQ",
                  "question": "Value of sin 90°?",
                  "answer": "1",
                  "explanation": "Standard trigonometric value.",
                  "marks": 1,
                  "options": ["0", "0.5", "1", "2"],
                  "correctIndex": 2
                }
              ]
            }
        """.trimIndent()
        val parsed = repo.parseImportantQuestions(raw, BoardType.MP_BOARD, 10, "Mathematics", "Trigonometry")
        assertEquals(1, parsed.size)
        assertEquals(ContentProvenance.AI_PRACTICE, parsed[0].provenance)
        assertEquals(2, parsed[0].correctIndex)
        assertTrue(parsed[0].sourceLabel.contains("AI Practice"))
    }

    @Test
    fun weeklyProgressReport_andPrivacySafeShareText_behaveCorrectly() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val attempts = listOf(
            QuizAttempt(id = "a1", score = 4L, totalQuestions = 5L, accuracyPercent = 80L, dateKey = today),
            QuizAttempt(id = "a2", score = 3L, totalQuestions = 5L, accuracyPercent = 60L, dateKey = today)
        )
        val weak = mapOf(
            "Science" to WeakTopicStat("Science", 10, 8),
            "Mathematics" to WeakTopicStat("Mathematics", 10, 4)
        )
        val report = PracticeEngine.computeWeeklyProgressReport(attempts, weak)
        assertEquals(7, report.days.size)
        assertEquals(1, report.activeDays)
        assertEquals(2, report.totalAttempts)
        assertEquals(10, report.totalQuestions)
        assertEquals(70, report.overallAccuracyPercent)
        assertEquals("Mathematics", report.weakestSubject)

        val shareHi = PracticeEngine.buildPrivacySafeShareText("Daily 5-Q", 4, 5, 80, AppLanguage.HI)
        assertTrue(shareHi.contains("4/5"))
        assertTrue(shareHi.contains("80%"))
        assertFalse(shareHi.contains("@gmail.com"))
    }
}
