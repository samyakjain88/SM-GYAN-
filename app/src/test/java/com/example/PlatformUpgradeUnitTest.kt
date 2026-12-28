package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.data.AiModelPaper
import com.example.data.AiModelPaperSection
import com.example.data.AiTutorRepository
import com.example.data.AppLanguage
import com.example.data.BoardType
import com.example.data.Classes6To8Catalog
import com.example.data.ContentProvenance
import com.example.data.ExtendedCatalog
import com.example.data.LocalGyanStore
import com.example.data.LocalWorkspaceSnapshot
import com.example.data.MindMapBranch
import com.example.data.MindMapData
import com.example.data.StudentPreferences
import com.example.data.UserFeedbackItem
import com.example.ui.components.WhiteboardParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PlatformUpgradeUnitTest {

    @Test
    fun languageCycleIncludesHinglish() {
        assertEquals(AppLanguage.HI, AppLanguage.EN.next())
        assertEquals(AppLanguage.HINGLISH, AppLanguage.HI.next())
        assertEquals(AppLanguage.EN, AppLanguage.HINGLISH.next())
    }

    @Test
    fun classes6To8StarterCatalogMergedAndMarkedSample() {
        assertTrue(Classes6To8Catalog.starterChapters.isNotEmpty())
        assertTrue(Classes6To8Catalog.starterChapters.all { it.isSampleContent })
        assertTrue(Classes6To8Catalog.starterChapters.all { it.classLevel in 6..8 })
        val allIds = ExtendedCatalog.allChaptersCombined.map { it.id }.toSet()
        Classes6To8Catalog.starterChapters.forEach { ch ->
            assertTrue("Missing starter chapter ${ch.id}", ch.id in allIds)
        }
    }

    @Test
    fun whiteboardParserExtractsOrderedSteps() {
        val raw = """
            Let's solve this together!
            Step 1: Identify Knowns
            We know u = 0 m/s and a = 2 m/s².
            Step 2: Apply Formula
            v = u + at = 0 + 2(5) = 10 m/s
            **Key Takeaway:** Always check SI units first.
        """.trimIndent()
        val steps = WhiteboardParser.parseSteps(raw)
        assertEquals(2, steps.size)
        assertEquals("Identify Knowns", steps[0].title)
        assertTrue(steps[1].body.contains("10 m/s"))
    }

    @Test
    fun aiRepositoryParsesMindMapModelPaperAndEvaluation() {
        val repo = AiTutorRepository()

        val mmJson = """
            {"centralTopic":"Light Reflection","branches":[
              {"title":"Laws","points":["i = r","Same plane"]},
              {"title":"Mirrors","points":["Concave","Convex"]}
            ]}
        """.trimIndent()
        val mm = repo.parseMindMap(mmJson, "Science", 8)
        assertNotNull(mm)
        assertEquals("Light Reflection", mm?.centralTopic)
        assertEquals(2, mm?.branches?.size)
        assertNull(repo.parseMindMap("""{"centralTopic":""}""", "Science", 8))

        val mpJson = """
            {"title":"Class 10 Science Practice Paper","durationMinutes":180,"sections":[
              {"sectionTitle":"Section A - Objective","marksEach":1,"questions":["Define pH.","State Ohm's law."]},
              {"sectionTitle":"Section B - Long Answer","marksEach":5,"questions":["Explain refraction through a prism."]}
            ]}
        """.trimIndent()
        val paper = repo.parseModelPaper(mpJson, BoardType.MP_BOARD, 10, "Science", 80)
        assertNotNull(paper)
        assertEquals(ContentProvenance.AI_PRACTICE, paper?.provenance)
        assertEquals(2, paper?.sections?.size)

        val evalJson = """
            {"score":4,"feedbackSummary":"Good structure and example.","strengths":["Clear formula"],"mistakesToFix":["Add SI unit"],"improvedModelAnswer":"Ohm's law states V = IR."}
        """.trimIndent()
        val eval = repo.parseDescriptiveEvaluation(evalJson, "State Ohm's law", "V is proportional to I", 5)
        assertNotNull(eval)
        assertEquals(4, eval?.score)
        assertEquals(5, eval?.maxMarks)
        assertEquals(listOf("Add SI unit"), eval?.mistakesToFix)
    }

    @Test
    fun localGyanStoreRoundTripsClass6AndNewCollections() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val store = LocalGyanStore(ctx)
        store.clearAll()

        val snapshot = LocalWorkspaceSnapshot(
            preferences = StudentPreferences(
                selectedClass = 6,
                selectedBoard = BoardType.OTHER,
                language = AppLanguage.HINGLISH
            ),
            savedMindMaps = listOf(
                MindMapData("mm_1", "Fractions", "Mathematics", 6, listOf(MindMapBranch("Types", listOf("Proper", "Improper"))))
            ),
            savedModelPapers = listOf(
                AiModelPaper("mp_1", "Class 6 Maths Practice", BoardType.OTHER, 6, "Mathematics", 90, 40, listOf(AiModelPaperSection("Sec A", 2, listOf("Add 1/2 + 1/4"))))
            ),
            feedbackItems = listOf(
                UserFeedbackItem("fb_1", "AI_ERROR", "Check step 2 calculation", "AI Teacher Reply")
            )
        )
        store.save(snapshot)
        val loaded = store.load()

        assertEquals(6, loaded.preferences.selectedClass)
        assertEquals(BoardType.OTHER, loaded.preferences.selectedBoard)
        assertEquals(AppLanguage.HINGLISH, loaded.preferences.language)
        assertEquals(1, loaded.savedMindMaps.size)
        assertEquals("Fractions", loaded.savedMindMaps.first().centralTopic)
        assertEquals(1, loaded.savedModelPapers.size)
        assertEquals("Class 6 Maths Practice", loaded.savedModelPapers.first().title)
        assertEquals(1, loaded.feedbackItems.size)
        assertEquals("AI_ERROR", loaded.feedbackItems.first().category)
    }
}
