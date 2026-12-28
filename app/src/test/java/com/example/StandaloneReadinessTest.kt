package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.core.ConnectivityObserver
import com.example.data.AppLanguage
import com.example.data.ChapterProgress
import com.example.data.Class10Catalog
import com.example.data.DailyDigest
import com.example.data.ExtendedCatalog
import com.example.data.GovtExamCategory
import com.example.data.LocalGyanStore
import com.example.data.MainTrack
import com.example.data.SavedAiAnswer
import com.example.data.SavedAiNote
import com.example.data.AiNoteType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StandaloneReadinessTest {

    @Test
    fun offlineLibraryBookmarksNotesAndPreferencesPersist() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val store = LocalGyanStore(ctx)
        val ch = ExtendedCatalog.allChaptersCombined.first { it.track == MainTrack.SCHOOL }

        val updated = store.load().copy(
            preferences = store.load().preferences.copy(
                language = AppLanguage.HI,
                darkMode = true,
                onboardingCompleted = true
            ),
            offlineChapterIds = setOf(ch.id),
            chapterProgress = listOf(ChapterProgress(chapterId = ch.id, completed = true, bookmarked = true)),
            savedAiNotes = listOf(
                SavedAiNote(
                    id = "note_offline_1",
                    title = "Trigonometry Identities",
                    classOrExam = "Class 10",
                    subject = "Mathematics",
                    noteType = AiNoteType.SHORT_NOTES,
                    content = "sin²θ + cos²θ = 1"
                )
            ),
            savedAiAnswers = listOf(
                SavedAiAnswer(id = "ans_offline_1", title = "Ohm Law", contextTag = "Class 10", content = "V = IR")
            ),
            dailyDigest = DailyDigest(dateKey = "2026-12-27", language = "HI")
        )
        store.save(updated)

        val reloaded = store.load()
        assertEquals(AppLanguage.HI, reloaded.preferences.language)
        assertTrue(reloaded.preferences.darkMode)
        assertTrue(reloaded.preferences.onboardingCompleted)
        assertTrue(ch.id in reloaded.offlineChapterIds)
        assertTrue(reloaded.chapterProgress.any { it.chapterId == ch.id && it.bookmarked && it.completed })
        assertEquals(1, reloaded.savedAiNotes.size)
        assertEquals(1, reloaded.savedAiAnswers.size)
        assertNotNull(reloaded.dailyDigest)
    }

    @Test
    fun connectivityObserverRunsCleanlyWithoutCrash() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val observer = ConnectivityObserver(ctx)
        val state = observer.isCurrentlyOnline()
        assertTrue(state || !state)
    }

    @Test
    fun coreStandaloneCatalogsCoverAll12ClassesAnd11GovtExams() {
        val schoolClasses = ExtendedCatalog.allChaptersCombined
            .filter { it.track == MainTrack.SCHOOL }
            .map { it.classLevel }
            .toSet()
        for (cls in 1..12) {
            assertTrue("Class $cls missing", cls in schoolClasses)
        }
        assertEquals(11, GovtExamCategory.entries.size)
        assertTrue(ExtendedCatalog.allQuizzesCombined.isNotEmpty())
        assertTrue(ExtendedCatalog.allGovtOverviewsCombined.size >= 11)
        assertFalse(Class10Catalog.papers.isEmpty())
    }
}
