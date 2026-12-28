package com.example.core

import com.example.data.AppLanguage
import com.example.data.QuizAttempt
import com.example.data.QuizQuestion
import com.example.data.WeakTopicStat
import com.example.data.WeeklyProgressDay
import com.example.data.WeeklyProgressReport
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

/**
 * Pure, deterministic helpers for repeatable quiz practice, option-safe shuffling,
 * Daily 5-Question Challenge selection, weekly progress aggregation, and
 * privacy-safe quiz challenge sharing.
 */
object PracticeEngine {

    /**
     * Optionally shuffles question order and/or answer option order while strictly
     * remapping [QuizQuestion.correctIndex] to match the new position of the correct choice.
     */
    fun prepareQuizQuestions(
        questions: List<QuizQuestion>,
        shuffleQuestions: Boolean,
        shuffleOptions: Boolean,
        random: Random = Random.Default
    ): List<QuizQuestion> {
        val ordered = if (shuffleQuestions) questions.shuffled(random) else questions
        if (!shuffleOptions) return ordered

        return ordered.map { q ->
            if (q.options.size <= 1) return@map q
            val indexed = q.options.mapIndexed { idx, text -> idx to text }.shuffled(random)
            val newCorrectIndex = indexed.indexOfFirst { it.first == q.correctIndex }.coerceAtLeast(0)
            q.copy(
                options = indexed.map { it.second },
                correctIndex = newCorrectIndex
            )
        }
    }

    /**
     * Deterministically selects [count] questions for the given yyyy-MM-dd [dateKey]
     * so every student sees a stable Daily 5-Question Challenge all day.
     */
    fun pickDailyChallengeQuestions(
        pool: List<QuizQuestion>,
        dateKey: String,
        count: Int = 5
    ): List<QuizQuestion> {
        if (pool.isEmpty()) return emptyList()
        val seed = dateKey.hashCode().toLong()
        return pool.shuffled(Random(seed)).take(count.coerceAtMost(pool.size))
    }

    /**
     * Builds a rolling 7-day progress summary from unlimited local [QuizAttempt] history.
     */
    fun computeWeeklyProgressReport(
        attempts: List<QuizAttempt>,
        weakTopics: Map<String, WeakTopicStat>,
        referenceMillis: Long = System.currentTimeMillis()
    ): WeeklyProgressReport {
        val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val labelFmt = SimpleDateFormat("EEE", Locale.US)
        val attemptsByDay = attempts.groupBy { it.dateKey }

        val days = mutableListOf<WeeklyProgressDay>()
        for (offset in 6 downTo 0) {
            val cal = Calendar.getInstance().apply {
                timeInMillis = referenceMillis
                add(Calendar.DAY_OF_YEAR, -offset)
            }
            val key = dateFmt.format(cal.time)
            val dayAttempts = attemptsByDay[key].orEmpty()
            val qCount = dayAttempts.sumOf { it.totalQuestions.toInt() }
            val scoreSum = dayAttempts.sumOf { it.score.toInt() }
            val acc = if (qCount > 0) ((scoreSum * 100f) / qCount).toInt().coerceIn(0, 100) else 0
            days.add(
                WeeklyProgressDay(
                    dateKey = key,
                    shortLabel = labelFmt.format(cal.time),
                    attemptsCount = dayAttempts.size,
                    questionsAnswered = qCount,
                    avgAccuracyPercent = acc
                )
            )
        }

        val totalAttempts = days.sumOf { it.attemptsCount }
        val totalQuestions = days.sumOf { it.questionsAnswered }
        val activeDays = days.count { it.attemptsCount > 0 }
        val windowKeys = days.map { it.dateKey }.toSet()
        val windowScore = attempts.filter { it.dateKey in windowKeys }.sumOf { it.score.toInt() }
        val overallAcc = if (totalQuestions > 0) ((windowScore * 100f) / totalQuestions).toInt().coerceIn(0, 100) else 0
        val weakest = weakTopics.values
            .filter { it.totalAttempted > 0 }
            .minByOrNull { it.accuracyPercent }
            ?.subject

        return WeeklyProgressReport(
            days = days,
            totalAttempts = totalAttempts,
            totalQuestions = totalQuestions,
            overallAccuracyPercent = overallAcc,
            activeDays = activeDays,
            weakestSubject = weakest
        )
    }

    /**
     * Generates a privacy-safe challenge summary containing only the quiz title,
     * score, question count, and percentage — never personal name, email, or history.
     */
    fun buildPrivacySafeShareText(
        quizTitle: String,
        score: Int,
        totalQuestions: Int,
        accuracyPercent: Int,
        language: AppLanguage
    ): String {
        val safeTitle = quizTitle.trim().ifBlank { "SM GYAN Quiz" }
        return if (language == AppLanguage.HI) {
            "SM GYAN क्विज़ चैलेंज!\n" +
                "विषय: $safeTitle\n" +
                "स्कोर: $score/$totalQuestions ($accuracyPercent%)\n" +
                "क्या आप यह स्कोर पार कर सकते हैं? रोज़ाना अभ्यास करें SM GYAN के साथ।"
        } else {
            "SM GYAN Quiz Challenge!\n" +
                "Topic: $safeTitle\n" +
                "Score: $score/$totalQuestions ($accuracyPercent%)\n" +
                "Can you beat this score? Practice daily on SM GYAN."
        }
    }
}
