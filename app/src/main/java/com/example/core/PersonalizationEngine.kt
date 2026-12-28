package com.example.core

import com.example.data.AppLanguage
import com.example.data.BoardType
import com.example.data.ChapterNote
import com.example.data.ChapterProgress
import com.example.data.DailyStudyMission
import com.example.data.LearningLevel
import com.example.data.MainTrack
import com.example.data.QuizAttempt
import com.example.data.RoadmapStep
import com.example.data.StudentPreferences
import com.example.data.StudyMissionTask
import com.example.data.TimetableSlot
import com.example.data.WeakTopicStat

/**
 * Pure personalization helpers driven strictly by actual student activity.
 */
object PersonalizationEngine {

    fun deriveEffectiveLearningLevel(
        selected: LearningLevel,
        attempts: List<QuizAttempt>,
        weakTopics: Map<String, WeakTopicStat>
    ): LearningLevel {
        if (selected != LearningLevel.AUTO) return selected
        if (attempts.isEmpty() && weakTopics.values.none { it.totalAttempted > 0 }) {
            return LearningLevel.STANDARD
        }
        val avg = if (attempts.isNotEmpty()) {
            attempts.takeLast(10).map { it.accuracyPercent }.average()
        } else {
            weakTopics.values.filter { it.totalAttempted > 0 }.map { it.accuracyPercent }.average()
        }
        return when {
            avg < 55.0 -> LearningLevel.BEGINNER
            avg >= 80.0 -> LearningLevel.EXAM_PRO
            else -> LearningLevel.STANDARD
        }
    }

    fun learningLevelDirective(level: LearningLevel): String = when (level) {
        LearningLevel.BEGINNER -> "Student level: Beginner — use extra-simple language, small steps, and reassuring everyday examples."
        LearningLevel.EXAM_PRO -> "Student level: Advanced / Exam-focused — highlight fast exam shortcuts, edge cases, and high-weightage traps."
        else -> "Student level: Standard — balance clear concept building with worked exam examples."
    }

    fun updateMemorySummary(
        existing: String,
        newPrompt: String,
        maxLength: Int = 420
    ): String {
        val cleanNew = newPrompt.replace(Regex("\\s+"), " ").trim().take(72)
        if (cleanNew.isEmpty()) return existing.trim().take(maxLength)
        val entries = existing
            .split(" | ")
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.equals(cleanNew, ignoreCase = true) }
            .toMutableList()
        entries.add(cleanNew)
        var joined = entries.joinToString(" | ")
        while (joined.length > maxLength && entries.size > 1) {
            entries.removeAt(0)
            joined = entries.joinToString(" | ")
        }
        return joined.take(maxLength)
    }

    fun buildSmartLearningPath(
        allChapters: List<ChapterNote>,
        progressList: List<ChapterProgress>,
        weakTopics: Map<String, WeakTopicStat>,
        selectedClass: Int,
        selectedBoard: BoardType,
        track: MainTrack = MainTrack.SCHOOL,
        subjectFilter: String? = null
    ): List<RoadmapStep> {
        val progressMap = progressList.associateBy { it.chapterId }
        val filtered = allChapters.filter { ch ->
            val trackOk = when (track) {
                MainTrack.GOVT -> ch.track == MainTrack.GOVT
                MainTrack.MP_BOARD -> ch.track == MainTrack.MP_BOARD || (ch.track == MainTrack.SCHOOL && (ch.classLevel == null || ch.classLevel == selectedClass))
                MainTrack.SCHOOL -> ch.track == MainTrack.SCHOOL && ch.classLevel == selectedClass &&
                    (ch.supportedBoards.isEmpty() || selectedBoard == BoardType.OTHER || selectedBoard in ch.supportedBoards)
            }
            val subjOk = subjectFilter.isNullOrBlank() ||
                ch.subject.en.contains(subjectFilter, ignoreCase = true) ||
                (subjectFilter.equals("Mathematics", ignoreCase = true) && ch.subject.en.contains("Math", ignoreCase = true))
            trackOk && subjOk
        }.ifEmpty {
            allChapters.filter { ch ->
                subjectFilter.isNullOrBlank() || ch.subject.en.contains(subjectFilter, ignoreCase = true)
            }
        }

        val ordered = filtered.sortedWith(compareBy({ it.subject.en }, { it.chapterNumber }, { it.title.en }))
        val firstIncompleteId = ordered.firstOrNull { progressMap[it.id]?.completed != true }?.id

        return ordered.mapIndexed { idx, ch ->
            val prog = progressMap[ch.id]
            val weak = weakTopics.entries.firstOrNull { (k, v) ->
                v.totalAttempted >= 1 && (k.equals(ch.subject.en, ignoreCase = true) || ch.subject.en.contains(k, ignoreCase = true))
            }?.value
            val isWeak = weak != null && weak.accuracyPercent < 70
            RoadmapStep(
                stepNumber = idx + 1,
                chapter = ch,
                completed = prog?.completed == true,
                bookmarked = prog?.bookmarked == true,
                isRecommendedNext = ch.id == firstIncompleteId,
                isWeakSubject = isWeak,
                weakAccuracyPercent = weak?.accuracyPercent
            )
        }
    }

    fun buildDailyStudyMission(
        prefs: StudentPreferences,
        todayKey: String,
        allChapters: List<ChapterNote>,
        chapterProgress: List<ChapterProgress>,
        timetableSlots: List<TimetableSlot>,
        weakTopics: Map<String, WeakTopicStat>,
        incorrectCount: Int,
        language: AppLanguage
    ): DailyStudyMission {
        val hi = language == AppLanguage.HI
        val doneIds = chapterProgress.filter { it.completed }.map { it.chapterId }.toSet()
        val weakest = weakTopics.values
            .filter { it.totalAttempted >= 1 }
            .minByOrNull { it.accuracyPercent }

        // Recommend a chapter: weak subject first if incomplete, else next incomplete for class/board
        val classChapters = allChapters.filter { it.classLevel == prefs.selectedClass }
            .ifEmpty { allChapters }
        val weakChapter = weakest?.let { w ->
            classChapters.firstOrNull { it.id !in doneIds && it.subject.en.contains(w.subject, ignoreCase = true) }
        }
        val recommendedChapter = weakChapter
            ?: classChapters.firstOrNull { it.id !in doneIds }
            ?: allChapters.firstOrNull { it.id !in doneIds }
            ?: allChapters.firstOrNull()

        val slotsDone = timetableSlots.count { it.completed }
        val targetDone = if (timetableSlots.isNotEmpty()) {
            slotsDone >= timetableSlots.size
        } else {
            prefs.lastDailyChallengeDate == todayKey && prefs.missionDateKey == todayKey && prefs.missionChapterRevised
        }
        val targetSubtitle = if (timetableSlots.isNotEmpty()) {
            if (hi) "$slotsDone/${timetableSlots.size} आज के टाइमटेबल लक्ष्य पूर्ण" else "$slotsDone/${timetableSlots.size} study slots done"
        } else {
            if (hi) "स्टडी प्लानर में दैनिक लक्ष्य जोड़ें" else "Add a target in Study Planner"
        }

        val quizDone = prefs.lastDailyChallengeDate == todayKey
        val missionToday = prefs.missionDateKey == todayKey
        val chapterDone = missionToday && prefs.missionChapterRevised
        val weakDone = missionToday && prefs.missionWeakPracticed

        val weakTaskSubtitle = when {
            incorrectCount > 0 -> if (hi) "$incorrectCount गलत प्रश्नों का पुनः अभ्यास" else "Retry $incorrectCount missed question(s)"
            weakest != null && weakest.accuracyPercent < 70 -> if (hi) "${weakest.subject} (${weakest.accuracyPercent}% सटीकता)" else "${weakest.subject} (${weakest.accuracyPercent}% accuracy)"
            else -> if (hi) "कमज़ोर विषय पहचानने हेतु 1 क्विज़ दें" else "Take a quick check quiz to spot weak areas"
        }

        val chapterSubtitle = recommendedChapter?.let { ch ->
            if (hi) "${ch.subject.hi}: ${ch.title.hi}" else "${ch.subject.en}: ${ch.title.en}"
        } ?: if (hi) "एक अध्याय चुनें" else "Pick any chapter to revise"

        val tasks = listOf(
            StudyMissionTask(
                id = "target",
                title = if (hi) "दैनिक अध्ययन लक्ष्य" else "Daily Learning Target",
                subtitle = targetSubtitle,
                completed = targetDone
            ),
            StudyMissionTask(
                id = "quiz5",
                title = if (hi) "5 अभ्यास प्रश्न हल करें" else "5 Practice Questions",
                subtitle = if (quizDone) {
                    if (hi) "आज का चैलेंज पूर्ण (+30 XP)" else "Today's challenge completed"
                } else {
                    if (hi) "दैनिक 5-प्रश्न क्विज़ शुरू करें" else "Start today's 5-Q challenge"
                },
                completed = quizDone
            ),
            StudyMissionTask(
                id = "chapter",
                title = if (hi) "एक अध्याय रिवीज़न" else "One Chapter Revision",
                subtitle = chapterSubtitle,
                completed = chapterDone
            ),
            StudyMissionTask(
                id = "weak",
                title = if (hi) "कमज़ोर विषय अभ्यास" else "Weak-Topic Practice Task",
                subtitle = weakTaskSubtitle,
                completed = weakDone
            )
        )

        return DailyStudyMission(
            tasks = tasks,
            completedCount = tasks.count { it.completed },
            totalCount = tasks.size,
            streakCount = prefs.streakCount,
            recommendedChapter = recommendedChapter,
            weakSubject = weakest?.subject,
            weakAccuracyPercent = weakest?.accuracyPercent
        )
    }
}
