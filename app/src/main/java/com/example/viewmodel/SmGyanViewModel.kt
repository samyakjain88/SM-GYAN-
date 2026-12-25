package com.example.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiChatMessage
import com.example.data.AiTutorRepository
import com.example.data.AppLanguage
import com.example.data.ChapterNote
import com.example.data.ChapterProgress
import com.example.data.ChatRole
import com.example.data.DoubtSource
import com.example.data.EducationalCatalog
import com.example.data.MainTrack
import com.example.data.QuizAttempt
import com.example.data.QuizFilter
import com.example.data.QuizQuestion
import com.example.data.SmGyanRepository
import com.example.data.SolvedDoubt
import com.example.data.TimetableSlot
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "SmGyanViewModel"

sealed interface StreamState<out T> {
    data object Loading : StreamState<Nothing>
    data class Success<T>(val data: T) : StreamState<T>
    data class Error(val message: String) : StreamState<Nothing>
}

sealed interface AiTaskState {
    data object Idle : AiTaskState
    data object Loading : AiTaskState
    data class Streaming(val text: String) : AiTaskState
    data class Success(val text: String) : AiTaskState
    data class Error(val message: String) : AiTaskState
}

data class QuizSessionState(
    val filter: QuizFilter = QuizFilter.MIXED,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val answers: Map<Int, Int> = emptyMap(),
    val completed: Boolean = false,
    val score: Int = 0,
    val updatedStreak: Int? = null,
    val isSaving: Boolean = false
)

class SmGyanViewModel(
    private val userId: String,
    private val displayName: String,
    private val repository: SmGyanRepository,
    private val aiRepository: AiTutorRepository = AiTutorRepository()
) : ViewModel() {

    private fun <T> Flow<T>.toStreamState(fallbackMsg: String): StateFlow<StreamState<T>> =
        this.map<T, StreamState<T>> { StreamState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val rootError = fsError ?: error
                emit(StreamState.Error(rootError.message ?: fallbackMsg))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = StreamState.Loading
            )

    val profileState: StateFlow<StreamState<UserProfile?>> =
        repository.observeProfile().toStreamState("Unable to load profile.")

    val chapterProgressState: StateFlow<StreamState<List<ChapterProgress>>> =
        repository.observeChapterProgress().toStreamState("Unable to load chapter progress.")

    val quizAttemptsState: StateFlow<StreamState<List<QuizAttempt>>> =
        repository.observeQuizAttempts().toStreamState("Unable to load quiz history.")

    val timetableState: StateFlow<StreamState<List<TimetableSlot>>> =
        repository.observeTimetable().toStreamState("Unable to load study timetable.")

    val solvedDoubtsState: StateFlow<StreamState<List<SolvedDoubt>>> =
        repository.observeSolvedDoubts().toStreamState("Unable to load solved doubts.")

    val aiMessagesState: StateFlow<StreamState<List<AiChatMessage>>> =
        repository.observeAiMessages().toStreamState("Unable to load AI Teacher messages.")

    // Optimistic local language synced with Firestore profile
    private val _language = MutableStateFlow(AppLanguage.EN)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _aiTrackContext = MutableStateFlow("SCHOOL")
    val aiTrackContext: StateFlow<String> = _aiTrackContext.asStateFlow()

    private val _aiChatState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val aiChatState: StateFlow<AiTaskState> = _aiChatState.asStateFlow()

    private val _photoSolverState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val photoSolverState: StateFlow<AiTaskState> = _photoSolverState.asStateFlow()

    private val _pendingChatDraft = MutableStateFlow("")
    val pendingChatDraft: StateFlow<String> = _pendingChatDraft.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _quizSession = MutableStateFlow(QuizSessionState())
    val quizSession: StateFlow<QuizSessionState> = _quizSession.asStateFlow()

    private var profileLanguageSynced = false

    init {
        viewModelScope.launch {
            repository.ensureProfile(displayName)
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Could not sync profile."
                }
        }
        viewModelScope.launch {
            profileState.collect { state ->
                if (state is StreamState.Success && state.data != null && !profileLanguageSynced) {
                    profileLanguageSynced = true
                    _language.value = AppLanguage.fromCode(state.data.language)
                }
            }
        }
        startQuiz(QuizFilter.MIXED)
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun setLanguage(newLang: AppLanguage) {
        if (_language.value == newLang) return
        _language.value = newLang
        viewModelScope.launch {
            repository.updateLanguage(newLang)
                .onFailure { err ->
                    Log.w(TAG, "Language sync failed", err)
                    _snackbarMessage.value = err.localizedMessage ?: "Failed to save language preference."
                }
        }
    }

    fun toggleLanguage() {
        setLanguage(if (_language.value == AppLanguage.EN) AppLanguage.HI else AppLanguage.EN)
    }

    fun setAiTrackContext(context: String) {
        _aiTrackContext.value = context
    }

    fun setPendingChatDraft(draft: String) {
        _pendingChatDraft.value = draft
    }

    fun consumePendingChatDraft() {
        _pendingChatDraft.value = ""
    }

    // --- Chapter Notes Progress ---
    fun toggleChapterCompleted(chapter: ChapterNote, current: ChapterProgress?) {
        val nextCompleted = !(current?.completed ?: false)
        val keepBookmarked = current?.bookmarked ?: false
        viewModelScope.launch {
            repository.setChapterState(chapter, completed = nextCompleted, bookmarked = keepBookmarked)
                .onSuccess {
                    _snackbarMessage.value = if (_language.value == AppLanguage.HI) {
                        if (nextCompleted) "अध्याय पूर्ण चिह्नित किया गया" else "अध्याय अपूर्ण चिह्नित किया गया"
                    } else {
                        if (nextCompleted) "Chapter marked complete" else "Chapter marked incomplete"
                    }
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Failed to save progress."
                }
        }
    }

    fun toggleChapterBookmarked(chapter: ChapterNote, current: ChapterProgress?) {
        val keepCompleted = current?.completed ?: false
        val nextBookmarked = !(current?.bookmarked ?: false)
        viewModelScope.launch {
            repository.setChapterState(chapter, completed = keepCompleted, bookmarked = nextBookmarked)
                .onSuccess {
                    _snackbarMessage.value = if (_language.value == AppLanguage.HI) {
                        if (nextBookmarked) "नोट बुकमार्क किए गए" else "बुकमार्क हटाया गया"
                    } else {
                        if (nextBookmarked) "Note bookmarked" else "Bookmark removed"
                    }
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Failed to update bookmark."
                }
        }
    }

    // --- Daily Quiz Engine ---
    fun startQuiz(filter: QuizFilter) {
        val pool = if (filter == QuizFilter.MIXED) {
            EducationalCatalog.quizQuestions.shuffled().take(8)
        } else {
            val matched = EducationalCatalog.quizQuestions.filter { it.filter == filter }
            if (matched.isNotEmpty()) matched else EducationalCatalog.quizQuestions.take(5)
        }
        _quizSession.value = QuizSessionState(
            filter = filter,
            questions = pool,
            currentIndex = 0,
            selectedOption = null,
            answers = emptyMap(),
            completed = false,
            score = 0,
            updatedStreak = null,
            isSaving = false
        )
    }

    fun selectQuizOption(optionIndex: Int) {
        val session = _quizSession.value
        if (session.selectedOption != null || session.completed) return
        val currentQ = session.questions.getOrNull(session.currentIndex) ?: return
        val isCorrect = optionIndex == currentQ.correctIndex
        _quizSession.update {
            it.copy(
                selectedOption = optionIndex,
                answers = it.answers + (it.currentIndex to optionIndex),
                score = if (isCorrect) it.score + 1 else it.score
            )
        }
    }

    fun nextQuizQuestion() {
        val session = _quizSession.value
        if (session.questions.isEmpty()) return
        if (session.currentIndex + 1 < session.questions.size) {
            _quizSession.update {
                it.copy(currentIndex = it.currentIndex + 1, selectedOption = null)
            }
        } else {
            finishQuiz()
        }
    }

    private fun finishQuiz() {
        val session = _quizSession.value
        if (session.completed) return
        _quizSession.update { it.copy(completed = true, isSaving = true) }
        val profile = (profileState.value as? StreamState.Success)?.data
        viewModelScope.launch {
            repository.recordQuizAttempt(
                filter = session.filter,
                score = session.score,
                totalQuestions = session.questions.size,
                language = _language.value,
                currentProfile = profile
            ).onSuccess { newStreak ->
                _quizSession.update { it.copy(isSaving = false, updatedStreak = newStreak) }
            }.onFailure { err ->
                _quizSession.update { it.copy(isSaving = false) }
                _snackbarMessage.value = err.localizedMessage ?: "Quiz score could not be synced."
            }
        }
    }

    // --- Timetable CRUD ---
    fun addTimetableSlot(
        title: String,
        subject: String,
        track: MainTrack,
        dayOfWeek: Int,
        startTime: String,
        endTime: String
    ) {
        viewModelScope.launch {
            repository.addTimetableSlot(title, subject, track, dayOfWeek, startTime, endTime)
                .onSuccess {
                    _snackbarMessage.value = if (_language.value == AppLanguage.HI) {
                        "टाइमटेबल में जोड़ा गया"
                    } else {
                        "Added to study timetable"
                    }
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Failed to add study slot."
                }
        }
    }

    fun updateTimetableSlot(
        slot: TimetableSlot,
        title: String,
        subject: String,
        track: MainTrack,
        dayOfWeek: Int,
        startTime: String,
        endTime: String
    ) {
        viewModelScope.launch {
            repository.updateTimetableSlot(
                slotId = slot.id,
                title = title,
                subject = subject,
                track = track,
                dayOfWeek = dayOfWeek,
                startTime = startTime,
                endTime = endTime,
                completed = slot.completed
            ).onSuccess {
                _snackbarMessage.value = if (_language.value == AppLanguage.HI) {
                    "अध्ययन समय अपडेट हुआ"
                } else {
                    "Study slot updated"
                }
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to update slot."
            }
        }
    }

    fun toggleTimetableDone(slot: TimetableSlot) {
        viewModelScope.launch {
            repository.toggleTimetableDone(slot.id, !slot.completed)
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Failed to update status."
                }
        }
    }

    fun deleteTimetableSlot(slotId: String) {
        viewModelScope.launch {
            repository.deleteTimetableSlot(slotId)
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Failed to delete slot."
                }
        }
    }

    // --- AI Teacher Chat ---
    fun sendAiMessage(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty()) return
        if (_aiChatState.value is AiTaskState.Loading || _aiChatState.value is AiTaskState.Streaming) return

        val lang = _language.value
        val trackCtx = _aiTrackContext.value
        val history = (aiMessagesState.value as? StreamState.Success)?.data.orEmpty()

        viewModelScope.launch {
            _aiChatState.value = AiTaskState.Loading
            repository.saveAiMessage(ChatRole.USER, clean, trackCtx, lang)
            try {
                val reply = aiRepository.streamChatReply(
                    historyMessages = history,
                    userPrompt = clean,
                    trackContext = trackCtx,
                    language = lang,
                    onPartialText = { partial ->
                        _aiChatState.value = AiTaskState.Streaming(partial)
                    }
                )
                if (reply.isNotBlank()) {
                    _aiChatState.value = AiTaskState.Success(reply)
                    repository.saveAiMessage(ChatRole.MODEL, reply, trackCtx, lang)
                    _aiChatState.value = AiTaskState.Idle
                } else {
                    _aiChatState.value = AiTaskState.Error(
                        if (lang == AppLanguage.HI) "AI गुरु से कोई उत्तर नहीं मिला। कृपया पुनः प्रयास करें।"
                        else "AI Teacher returned an empty response. Please try again."
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Teacher timed out", e)
                _aiChatState.value = AiTaskState.Error(
                    if (lang == AppLanguage.HI) "अनुरोध का समय समाप्त हो गया। कृपया पुनः प्रयास करें।"
                    else "Request timed out. Please check your connection and try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Teacher error", e)
                _aiChatState.value = AiTaskState.Error(
                    e.localizedMessage ?: "AI Teacher failed to answer right now."
                )
            }
        }
    }

    fun clearAiChatError() {
        if (_aiChatState.value is AiTaskState.Error) {
            _aiChatState.value = AiTaskState.Idle
        }
    }

    fun clearAiChatHistory() {
        viewModelScope.launch {
            repository.clearAiMessages()
                .onSuccess {
                    _aiChatState.value = AiTaskState.Idle
                    _snackbarMessage.value = if (_language.value == AppLanguage.HI) {
                        "चैट इतिहास साफ हो गया"
                    } else {
                        "Chat history cleared"
                    }
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Failed to clear chat."
                }
        }
    }

    // --- Photo Question Solver ---
    fun solveQuestionPhoto(bitmap: Bitmap, note: String, track: MainTrack) {
        if (_photoSolverState.value is AiTaskState.Loading || _photoSolverState.value is AiTaskState.Streaming) return
        val lang = _language.value
        viewModelScope.launch {
            _photoSolverState.value = AiTaskState.Loading
            try {
                val solution = aiRepository.solvePhotoQuestionStream(
                    bitmap = bitmap,
                    userNote = note,
                    track = track,
                    language = lang,
                    onPartialText = { partial ->
                        _photoSolverState.value = AiTaskState.Streaming(partial)
                    }
                )
                if (solution.isNotBlank()) {
                    _photoSolverState.value = AiTaskState.Success(solution)
                } else {
                    _photoSolverState.value = AiTaskState.Error(
                        if (lang == AppLanguage.HI) "फ़ोटो से उत्तर उत्पन्न नहीं हो सका। अधिक स्पष्ट फ़ोटो आज़माएँ।"
                        else "Could not generate a solution from this photo. Try a clearer image."
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Photo solver timed out", e)
                _photoSolverState.value = AiTaskState.Error(
                    if (lang == AppLanguage.HI) "समय समाप्त हो गया। कृपया पुनः प्रयास करें।"
                    else "Photo analysis timed out. Please try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Photo solver error", e)
                _photoSolverState.value = AiTaskState.Error(
                    e.localizedMessage ?: "Photo analysis failed."
                )
            }
        }
    }

    fun resetPhotoSolver() {
        _photoSolverState.value = AiTaskState.Idle
    }

    fun saveSolvedPhotoDoubt(track: MainTrack, note: String, solution: String) {
        val questionLabel = note.trim().ifBlank {
            if (_language.value == AppLanguage.HI) "फ़ोटो प्रश्न हल" else "Photo Question Solution"
        }
        viewModelScope.launch {
            repository.saveSolvedDoubt(
                source = DoubtSource.PHOTO,
                track = track,
                questionText = questionLabel,
                solutionText = solution,
                language = _language.value
            ).onSuccess {
                _snackbarMessage.value = if (_language.value == AppLanguage.HI) {
                    "हल आपके डाउट इतिहास में सहेजा गया"
                } else {
                    "Saved to your doubt history"
                }
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to save doubt."
            }
        }
    }

    fun deleteSolvedDoubt(doubtId: String) {
        viewModelScope.launch {
            repository.deleteSolvedDoubt(doubtId)
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Failed to delete doubt."
                }
        }
    }
}
