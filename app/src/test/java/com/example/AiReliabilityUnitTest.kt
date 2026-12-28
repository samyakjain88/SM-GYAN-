package com.example

import com.example.core.AiErrorKind
import com.example.core.AiErrorMapper
import com.example.data.AiChatMessage
import com.example.data.AiTutorRepository
import com.example.data.AppLanguage
import com.example.data.ChatRole
import com.example.ui.components.FormattedBlock
import com.example.ui.components.MathMarkdownParser
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AiReliabilityUnitTest {

    @Test
    fun errorMapper_returnsClearHindiMessagesAndRefundFlag() {
        val offline = AiErrorMapper.fromThrowable(IOException("No network"), AppLanguage.HI)
        assertEquals(AiErrorKind.OFFLINE, offline.kind)
        assertTrue(offline.isRetryable)
        assertTrue(offline.shouldRefundQuota)
        assertTrue(offline.message.contains("नेटवर्क") || offline.message.contains("इंटरनेट"))

        val auth403 = AiErrorMapper.fromThrowable(IllegalStateException("HTTP 403 App Check token rejected"), AppLanguage.HI)
        assertEquals(AiErrorKind.APP_CHECK_OR_AUTH, auth403.kind)
        assertTrue(auth403.message.contains("App Check"))

        val quota = AiErrorMapper.fromThrowable(RuntimeException("HTTP 429 quota exceeded"), AppLanguage.HI)
        assertEquals(AiErrorKind.QUOTA, quota.kind)
        assertTrue(quota.message.contains("429"))

        var timeoutErr: Throwable? = null
        runCatching {
            runBlocking {
                withTimeout(10L) { kotlinx.coroutines.delay(500L) }
            }
        }.onFailure { timeoutErr = it }
        val mappedTimeout = AiErrorMapper.fromThrowable(timeoutErr!!, AppLanguage.HI)
        assertEquals(AiErrorKind.TIMEOUT, mappedTimeout.kind)
    }

    @Test
    fun chatHistorySanitizer_enforcesAlternatingUserModelTurns() {
        val repo = AiTutorRepository()
        val raw = listOf(
            AiChatMessage(id = "1", role = ChatRole.MODEL.id, text = "leading model"),
            AiChatMessage(id = "2", role = ChatRole.USER.id, text = "First Q"),
            AiChatMessage(id = "3", role = ChatRole.USER.id, text = "Retried Q"),
            AiChatMessage(id = "4", role = ChatRole.MODEL.id, text = "Answer 1"),
            AiChatMessage(id = "5", role = ChatRole.USER.id, text = "Trailing unanswered")
        )
        val safe = repo.buildSafeChatHistory(raw)
        assertEquals(2, safe.size)
        assertEquals("user", safe[0].role)
        assertEquals("model", safe[1].role)
    }

    @Test
    fun structuredJsonParsers_parseSchemaObjectsCleanly() {
        val repo = AiTutorRepository()
        val cards = repo.parseFlashcards("""{"cards":[{"front":"Ohm's Law","back":"V = I × R"}]}""")
        assertEquals(1, cards.size)
        assertEquals("Ohm's Law", cards[0].front)

        val quiz = repo.parseQuizQuestions(
            """{"questions":[{"subject":"Math","question":"2+2?","options":["1","2","3","4"],"correctIndex":3,"explanation":"2+2=4"}]}"""
        )
        assertEquals(1, quiz.size)
        assertEquals(3, quiz[0].correctIndex)
    }

    @Test
    fun mathMarkdownParser_normalizesLatexAndExtractsEquations() {
        val normalized = MathMarkdownParser.normalizeMath("""\frac{a}{b} + \sqrt{x} = \pi \times r^2""")
        assertTrue(normalized.contains("(a)/(b)"))
        assertTrue(normalized.contains("√(x)"))
        assertTrue(normalized.contains("π"))
        assertTrue(normalized.contains("×"))
        assertTrue(normalized.contains("r²"))

        val blocks = MathMarkdownParser.parseBlocks(
            """
            ## Quadratic Formula
            1. Compute the **discriminant**
            D = b^2 - 4ac
            """.trimIndent()
        )
        assertTrue(blocks[0] is FormattedBlock.Heading)
        assertTrue(blocks[1] is FormattedBlock.Bullet)
        assertTrue(blocks[2] is FormattedBlock.Equation)
    }
}
