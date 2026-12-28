package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.core.ConnectivityObserver
import com.example.data.AiTutorRepository
import com.example.data.LocalGyanStore
import com.example.data.QuizFilter
import com.example.viewmodel.SmGyanViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExamModeRedesignUnitTest {

    private fun createVm(): SmGyanViewModel {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        return SmGyanViewModel(
            localStore = LocalGyanStore(ctx),
            connectivityObserver = ConnectivityObserver(ctx),
            aiRepository = AiTutorRepository(),
            cloudRepository = null,
            signedInUserId = null,
            signedInDisplayName = "Test Student"
        )
    }

    @Test
    fun examModeAllowsEditingAnswersAndJumpingWithoutEarlySubmit() {
        val vm = createVm()
        vm.startQuiz(QuizFilter.MIXED, timedMode = true, shuffleQuestions = false, shuffleOptions = false)
        val initial = vm.quizSession.value
        assertTrue("Quiz should start in Exam Mode", initial.examMode)
        assertTrue("Quiz should have questions", initial.questions.size >= 2)

        val q0Correct = initial.questions[0].correctIndex
        val q0Wrong = (q0Correct + 1) % initial.questions[0].options.size

        // Pick wrong first, then change to correct — should overwrite cleanly
        vm.selectQuizOption(q0Wrong)
        assertEquals(q0Wrong, vm.quizSession.value.answers[0])
        vm.selectQuizOption(q0Correct)
        assertEquals(q0Correct, vm.quizSession.value.answers[0])
        assertFalse("Should not auto-complete before submit", vm.quizSession.value.completed)

        // Jump to last question, verify next does not finish early in Exam Mode
        val lastIdx = initial.questions.lastIndex
        vm.jumpToQuizQuestion(lastIdx)
        assertEquals(lastIdx, vm.quizSession.value.currentIndex)
        vm.nextQuizQuestion()
        assertFalse("Next on last question in Exam Mode should not auto-submit", vm.quizSession.value.completed)

        // Move back via previousQuizQuestion and verify saved answer restores
        vm.jumpToQuizQuestion(1)
        vm.previousQuizQuestion()
        assertEquals(0, vm.quizSession.value.currentIndex)
        assertEquals(q0Correct, vm.quizSession.value.selectedOption)
    }

    @Test
    fun submitQuizNowGradesAllAnswersInSinglePass() {
        val vm = createVm()
        vm.startQuiz(QuizFilter.MIXED, timedMode = false, shuffleQuestions = false, shuffleOptions = false)
        val session = vm.quizSession.value
        assertTrue(session.questions.size >= 2)

        // Answer Q0 correctly and Q1 incorrectly
        val q0Correct = session.questions[0].correctIndex
        val q1Wrong = (session.questions[1].correctIndex + 1) % session.questions[1].options.size

        vm.jumpToQuizQuestion(0)
        vm.selectQuizOption(q0Correct)
        vm.jumpToQuizQuestion(1)
        vm.selectQuizOption(q1Wrong)

        vm.submitQuizNow()
        val done = vm.quizSession.value
        assertTrue(done.completed)
        assertEquals(1, done.score)
        assertEquals(1, vm.workspace.value.quizAttempts.size)
        assertEquals(1L, vm.workspace.value.quizAttempts.first().score)
        assertTrue(session.questions[1].id in vm.workspace.value.incorrectQuestionIds)
    }

    @Test
    fun lastStudiedChapterIdUpdatesAndPersistsInLocalStore() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        val vm = createVm()

        vm.markChapterStudied("mp10_sci_ch1")
        assertEquals("mp10_sci_ch1", vm.workspace.value.preferences.lastStudiedChapterId)

        val reloaded = LocalGyanStore(ctx).load()
        assertEquals("mp10_sci_ch1", reloaded.preferences.lastStudiedChapterId)
    }
}

