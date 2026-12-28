package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.DailyCurrentAffair
import com.example.data.DailyDigest
import com.example.data.DailyGkItem
import com.example.data.DailyVocabItem
import com.example.data.ExtendedCatalog
import com.example.data.GovtExamCategory
import com.example.data.LocalGyanStore
import com.example.data.MainTrack
import com.example.data.QuizFilter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AllInOneUpgradeUnitTest {

    @Test
    fun allClasses1To12HaveChapters() {
        val chapters = ExtendedCatalog.allChaptersCombined.filter { it.track == MainTrack.SCHOOL }
        for (cls in 1..12) {
            val count = chapters.count { it.classLevel == cls }
            assertTrue("Expected at least 1 chapter for Class $cls, found $count", count >= 1)
        }
    }

    @Test
    fun all11GovtExamsHaveOverviewChaptersAndNegativeMarking() {
        val categories = GovtExamCategory.entries
        assertEquals(11, categories.size)

        val overviews = ExtendedCatalog.allGovtOverviewsCombined
        val chapters = ExtendedCatalog.allChaptersCombined.filter { it.track == MainTrack.GOVT }

        categories.forEach { exam ->
            assertTrue(
                "Missing GovtExamOverview for $exam",
                overviews.any { it.category == exam }
            )
            assertTrue(
                "Missing chapter for $exam",
                chapters.any { it.govtCategory == exam }
            )
        }

        assertEquals(0.33, GovtExamCategory.UPSC.negativeMarkPerWrong, 0.001)
        assertEquals(0.33, GovtExamCategory.RAILWAY.negativeMarkPerWrong, 0.001)
        assertEquals(0.25, GovtExamCategory.SSC.negativeMarkPerWrong, 0.001)
        assertEquals(0.25, GovtExamCategory.BANKING.negativeMarkPerWrong, 0.001)
        assertEquals(0.25, GovtExamCategory.ARMY.negativeMarkPerWrong, 0.001)
        assertEquals(0.25, GovtExamCategory.OTHER.negativeMarkPerWrong, 0.001)
        assertEquals(0.0, GovtExamCategory.MPPSC.negativeMarkPerWrong, 0.001)
        assertEquals(0.0, GovtExamCategory.POLICE.negativeMarkPerWrong, 0.001)
        assertEquals(0.0, GovtExamCategory.PATWARI.negativeMarkPerWrong, 0.001)
        assertEquals(0.0, GovtExamCategory.MP_GROUP_2_4.negativeMarkPerWrong, 0.001)
        assertEquals(0.0, GovtExamCategory.TEACHING.negativeMarkPerWrong, 0.001)
    }

    @Test
    fun quizFiltersMapToCloudSafeFirestoreIds() {
        val allowed = setOf("MIXED", "SCHOOL", "MP_BOARD", "SSC", "RAILWAY", "POLICE", "PATWARI", "BANKING", "GOVT")
        QuizFilter.entries.forEach { filter ->
            val safe = filter.toCloudSafeId()
            assertTrue("Unsafe cloud ID '$safe' for $filter", allowed.contains(safe))
        }
    }

    @Test
    fun localStorePersistsClass1DailyDigestAndReferralFields() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val store = LocalGyanStore(ctx)
        val base = store.load()

        val digest = DailyDigest(
            dateKey = "2026-12-27",
            language = "EN",
            currentAffairs = listOf(
                DailyCurrentAffair(
                    headline = "National Education Update",
                    summary = "Focus on foundational literacy and numeracy across Classes 1-5.",
                    category = "Education"
                )
            ),
            gkItems = listOf(
                DailyGkItem(
                    question = "Which river is known as the lifeline of Madhya Pradesh?",
                    answer = "Narmada",
                    explanation = "It originates from Amarkantak."
                )
            ),
            vocabItems = listOf(
                DailyVocabItem(
                    word = "Resilient",
                    meaning = "Able to recover quickly",
                    hindiMeaning = "लचीला / सशक्त",
                    example = "Resilient learners improve steadily."
                )
            )
        )

        val updated = base.copy(
            preferences = base.preferences.copy(
                selectedClass = 1,
                referralCode = "SMGYAN-4821",
                sharedResultsCount = 3
            ),
            dailyDigest = digest
        )
        store.save(updated)

        val reloaded = store.load()
        assertEquals(1, reloaded.preferences.selectedClass)
        assertEquals("SMGYAN-4821", reloaded.preferences.referralCode)
        assertEquals(3, reloaded.preferences.sharedResultsCount)
        assertNotNull(reloaded.dailyDigest)
        assertEquals("2026-12-27", reloaded.dailyDigest?.dateKey)
        assertEquals(1, reloaded.dailyDigest?.currentAffairs?.size)
        assertEquals("Narmada", reloaded.dailyDigest?.gkItems?.firstOrNull()?.answer)
        assertEquals("Resilient", reloaded.dailyDigest?.vocabItems?.firstOrNull()?.word)
    }

    @Test
    fun aiUsageNoLongerBlockedByLocalCap() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val store = LocalGyanStore(ctx)
        val base = store.load()
        val highUsagePrefs = base.preferences.copy(
            aiRequestsToday = 50,
            dailyAiLimit = 25
        )
        store.save(base.copy(preferences = highUsagePrefs))
        val reloaded = store.load()
        assertTrue(
            "Local store should preserve real AI usage count even above legacy 25 limit",
            reloaded.preferences.aiRequestsToday >= reloaded.preferences.dailyAiLimit
        )
    }
}
