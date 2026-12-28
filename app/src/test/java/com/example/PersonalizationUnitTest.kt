package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.core.PersonalizationEngine
import com.example.data.AppLanguage
import com.example.data.BiText
import com.example.data.BoardType
import com.example.data.ChapterNote
import com.example.data.ChapterProgress
import com.example.data.LearningLevel
import com.example.data.LocalGyanStore
import com.example.data.MainTrack
import com.example.data.QuizAttempt
import com.example.data.SavedAiAnswer
import com.example.data.StudentPreferences
import com.example.data.WeakTopicStat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PersonalizationUnitTest {

    private fun sampleChapter(
        id: String,
        chapterNumber: Int,
        subject: BiText,
        title: BiText,
        summary: BiText
    ) = ChapterNote(
        id = id,
        track = MainTrack.SCHOOL,
        classLevel = 10,
        govtCategory = null,
        subject = subject,
        chapterNumber = chapterNumber,
        title = title,
        summary = summary,
        keyPoints = emptyList(),
        formulas = emptyList(),
        examTip = BiText("Revise formulas", "सूत्र दोहराएँ"),
        estimatedMinutes = 20,
        supportedBoards = listOf(BoardType.MP_BOARD)
    )

    @Test
    fun memoryDefaultsOffAndSummaryCapsCleanly() {
        val prefs = StudentPreferences()
        assertFalse("AI session memory must default to OFF (opt-in)", prefs.aiMemoryEnabled)
        assertEquals("", prefs.aiMemorySummary)
        assertEquals(LearningLevel.AUTO, prefs.learningLevel)

        var summary = ""
        repeat(15) { i ->
            summary = PersonalizationEngine.updateMemorySummary(
                existing = summary,
                newPrompt = "Explain chapter topic number $i with worked exam steps and key formula",
                maxLength = 180
            )
        }
        assertTrue("Summary must be bounded <= 180 chars", summary.length <= 180)
        assertTrue("Latest topic should remain in rolling summary", summary.contains("14"))
    }

    @Test
    fun effectiveLearningLevelAdaptsFromRealAttempts() {
        val noData = PersonalizationEngine.deriveEffectiveLearningLevel(LearningLevel.AUTO, emptyList(), emptyMap())
        assertEquals(LearningLevel.STANDARD, noData)

        val lowAttempts = listOf(
            QuizAttempt(id = "a1", track = "SCHOOL", score = 4L, totalQuestions = 10L, accuracyPercent = 40L)
        )
        assertEquals(
            LearningLevel.BEGINNER,
            PersonalizationEngine.deriveEffectiveLearningLevel(LearningLevel.AUTO, lowAttempts, emptyMap())
        )

        val highAttempts = listOf(
            QuizAttempt(id = "a2", track = "SCHOOL", score = 9L, totalQuestions = 10L, accuracyPercent = 90L)
        )
        assertEquals(
            LearningLevel.EXAM_PRO,
            PersonalizationEngine.deriveEffectiveLearningLevel(LearningLevel.AUTO, highAttempts, emptyMap())
        )

        assertEquals(
            LearningLevel.BEGINNER,
            PersonalizationEngine.deriveEffectiveLearningLevel(LearningLevel.BEGINNER, highAttempts, emptyMap())
        )
    }

    @Test
    fun smartLearningPathHighlightsRecommendedNextAndWeakSubject() {
        val ch1 = sampleChapter(
            id = "m1",
            chapterNumber = 1,
            subject = BiText("Mathematics", "गणित"),
            title = BiText("Real Numbers", "वास्तविक संख्याएँ"),
            summary = BiText("Euclid division lemma", "यूक्लिड विभाजन")
        )
        val ch2 = ch1.copy(id = "m2", chapterNumber = 2, title = BiText("Polynomials", "बहुपद"))
        val progress = listOf(ChapterProgress(chapterId = "m1", completed = true))
        val weak = mapOf(
            "Mathematics" to WeakTopicStat(subject = "Mathematics", totalAttempted = 5, correctCount = 2)
        )

        val steps = PersonalizationEngine.buildSmartLearningPath(
            allChapters = listOf(ch2, ch1),
            progressList = progress,
            weakTopics = weak,
            selectedClass = 10,
            selectedBoard = BoardType.MP_BOARD
        )
        assertEquals(2, steps.size)
        assertEquals("m1", steps[0].chapter.id)
        assertTrue(steps[0].completed)
        assertFalse(steps[0].isRecommendedNext)
        assertEquals("m2", steps[1].chapter.id)
        assertTrue(steps[1].isRecommendedNext)
        assertTrue(steps[1].isWeakSubject)
        assertEquals(40, steps[1].weakAccuracyPercent)
    }

    @Test
    fun dailyStudyMissionTracksFourTasksAndResetsOnNewDate() {
        val today = "2026-12-27"
        val ch = sampleChapter(
            id = "c1",
            chapterNumber = 1,
            subject = BiText("Science", "विज्ञान"),
            title = BiText("Chemical Reactions", "रासायनिक अभिक्रियाएँ"),
            summary = BiText("Balancing equations", "समीकरण संतुलन")
        )
        val prefsToday = StudentPreferences(
            streakCount = 4,
            lastDailyChallengeDate = today,
            missionDateKey = today,
            missionChapterRevised = true,
            missionWeakPracticed = true
        )
        val missionToday = PersonalizationEngine.buildDailyStudyMission(
            prefs = prefsToday,
            todayKey = today,
            allChapters = listOf(ch),
            chapterProgress = emptyList(),
            timetableSlots = emptyList(),
            weakTopics = emptyMap(),
            incorrectCount = 0,
            language = AppLanguage.EN
        )
        assertEquals(4, missionToday.totalCount)
        assertEquals(4, missionToday.completedCount)
        assertEquals(4, missionToday.streakCount)

        val missionNextDay = PersonalizationEngine.buildDailyStudyMission(
            prefs = prefsToday,
            todayKey = "2026-12-28",
            allChapters = listOf(ch),
            chapterProgress = emptyList(),
            timetableSlots = emptyList(),
            weakTopics = emptyMap(),
            incorrectCount = 0,
            language = AppLanguage.EN
        )
        assertEquals(0, missionNextDay.completedCount)
    }

    @Test
    fun localStorePersistsNewPersonalizationFieldsAndSavedAnswers() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val store = LocalGyanStore(ctx)
        val original = store.load()
        val updated = original.copy(
            preferences = original.preferences.copy(
                aiMemoryEnabled = true,
                aiMemorySummary = "Quadratic equations",
                learningLevel = LearningLevel.EXAM_PRO,
                missionDateKey = "2026-12-27",
                missionChapterRevised = true,
                missionWeakPracticed = false
            ),
            savedAiAnswers = listOf(
                SavedAiAnswer(id = "sa1", title = "Ohm's Law", contextTag = "Class 10", content = "V = I × R")
            )
        )
        store.save(updated)
        val reloaded = store.load()
        assertTrue(reloaded.preferences.aiMemoryEnabled)
        assertEquals("Quadratic equations", reloaded.preferences.aiMemorySummary)
        assertEquals(LearningLevel.EXAM_PRO, reloaded.preferences.learningLevel)
        assertEquals("2026-12-27", reloaded.preferences.missionDateKey)
        assertTrue(reloaded.preferences.missionChapterRevised)
        assertFalse(reloaded.preferences.missionWeakPracticed)
        assertEquals(1, reloaded.savedAiAnswers.size)
        assertEquals("Ohm's Law", reloaded.savedAiAnswers[0].title)
    }
}
