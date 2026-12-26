package com.example.data

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SmGyanRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to sync your SM GYAN progress.")

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayKey(): String {
        val cal = java.util.Calendar.getInstance()
        cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun <T> Flow<T>.logAndRethrow(uid: String, op: OperationType, path: String): Flow<T> =
        this.catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val logTarget = fsError ?: (error as? Exception)
            if (logTarget != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(logTarget, op, path)
            }
            throw error
        }

    // --- Profile ---
    fun observeProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            userDoc(uid).snapshots()
                .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.GET, path)
        )
    }

    suspend fun ensureProfile(displayName: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid)
            path = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val cleanName = displayName.trim().take(80).ifBlank { "Student" }
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "language" to AppLanguage.EN.code,
                    "preferredTrack" to MainTrack.SCHOOL.id,
                    "streakCount" to 0L,
                    "lastQuizDate" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateLanguage(language: AppLanguage): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid)
            path = docRef.path
            docRef.update(
                mapOf(
                    "language" to language.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferredTrack(track: MainTrack): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid)
            path = docRef.path
            docRef.update(
                mapOf(
                    "preferredTrack" to track.id,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Chapter Progress ---
    fun observeChapterProgress(): Flow<List<ChapterProgress>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/chapterProgress"
        emitAll(
            userDoc(uid).collection("chapterProgress").snapshots()
                .map { snap ->
                    snap.toObjects(
                        ChapterProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun setChapterState(
        chapter: ChapterNote,
        completed: Boolean,
        bookmarked: Boolean
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/chapterProgress/${chapter.id}"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("chapterProgress").document(chapter.id)
            path = docRef.path
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "completed" to completed,
                        "bookmarked" to bookmarked,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "chapterId" to chapter.id.take(80),
                    "track" to chapter.track.id,
                    "subject" to chapter.subject.en.take(60),
                    "completed" to completed,
                    "bookmarked" to bookmarked,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Quiz Attempts & Streak ---
    fun observeQuizAttempts(): Flow<List<QuizAttempt>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/quizAttempts"
        emitAll(
            userDoc(uid).collection("quizAttempts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        QuizAttempt::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun recordQuizAttempt(
        filter: QuizFilter,
        score: Int,
        totalQuestions: Int,
        language: AppLanguage,
        currentProfile: UserProfile?
    ): Result<Int> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/quizAttempts"
        return try {
            val uid = requireUserId()
            val safeTotal = totalQuestions.coerceIn(1, 100)
            val safeScore = score.coerceIn(0, safeTotal)
            val accuracy = ((safeScore.toDouble() / safeTotal.toDouble()) * 100.0).toInt().coerceIn(0, 100)
            val today = todayKey()

            val attemptRef = userDoc(uid).collection("quizAttempts").document()
            path = attemptRef.path
            attemptRef.set(
                mapOf(
                    "userId" to uid,
                    "track" to filter.id,
                    "score" to safeScore.toLong(),
                    "totalQuestions" to safeTotal.toLong(),
                    "accuracyPercent" to accuracy.toLong(),
                    "language" to language.code,
                    "dateKey" to today,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val prevDate = currentProfile?.lastQuizDate.orEmpty()
            val prevStreak = (currentProfile?.streakCount ?: 0L).toInt().coerceAtLeast(0)
            val newStreak = when (prevDate) {
                today -> prevStreak.coerceAtLeast(1)
                yesterdayKey() -> (prevStreak + 1).coerceAtMost(10000)
                else -> 1
            }

            userDoc(uid).update(
                mapOf(
                    "streakCount" to newStreak.toLong(),
                    "lastQuizDate" to today,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(newStreak)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Timetable ---
    fun observeTimetable(): Flow<List<TimetableSlot>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/timetable"
        emitAll(
            userDoc(uid).collection("timetable")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        TimetableSlot::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(compareBy({ it.dayOfWeek }, { it.startTime }))
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun addTimetableSlot(
        title: String,
        subject: String,
        track: MainTrack,
        dayOfWeek: Int,
        startTime: String,
        endTime: String
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/timetable"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("timetable").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to title.trim().take(100).ifBlank { "Study Session" },
                    "subject" to subject.trim().take(60).ifBlank { "General" },
                    "track" to track.id,
                    "dayOfWeek" to dayOfWeek.coerceIn(0, 6).toLong(),
                    "startTime" to startTime.trim().take(20).ifBlank { "06:00 AM" },
                    "endTime" to endTime.trim().take(20).ifBlank { "07:00 AM" },
                    "completed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTimetableSlot(
        slotId: String,
        title: String,
        subject: String,
        track: MainTrack,
        dayOfWeek: Int,
        startTime: String,
        endTime: String,
        completed: Boolean
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/timetable/$slotId"
        return try {
            val uid = requireUserId()
            require(slotId.isNotBlank()) { "Slot ID cannot be blank" }
            val docRef = userDoc(uid).collection("timetable").document(slotId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "title" to title.trim().take(100).ifBlank { "Study Session" },
                    "subject" to subject.trim().take(60).ifBlank { "General" },
                    "track" to track.id,
                    "dayOfWeek" to dayOfWeek.coerceIn(0, 6).toLong(),
                    "startTime" to startTime.trim().take(20).ifBlank { "06:00 AM" },
                    "endTime" to endTime.trim().take(20).ifBlank { "07:00 AM" },
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleTimetableDone(slotId: String, completed: Boolean): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/timetable/$slotId"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("timetable").document(slotId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTimetableSlot(slotId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/timetable/$slotId"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("timetable").document(slotId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Solved Doubts ---
    fun observeSolvedDoubts(): Flow<List<SolvedDoubt>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/solvedDoubts"
        emitAll(
            userDoc(uid).collection("solvedDoubts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(25)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        SolvedDoubt::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveSolvedDoubt(
        source: DoubtSource,
        track: MainTrack,
        questionText: String,
        solutionText: String,
        language: AppLanguage
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/solvedDoubts"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("solvedDoubts").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "source" to source.id,
                    "track" to track.id,
                    "questionText" to questionText.trim().take(1000).ifBlank { "Photo Question" },
                    "solutionText" to solutionText.trim().take(8000).ifBlank { "Solution saved" },
                    "language" to language.code,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSolvedDoubt(doubtId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/solvedDoubts/$doubtId"
        return try {
            val uid = requireUserId()
            userDoc(uid).collection("solvedDoubts").document(doubtId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- AI Teacher Chat Messages ---
    fun observeAiMessages(): Flow<List<AiChatMessage>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/aiMessages"
        emitAll(
            userDoc(uid).collection("aiMessages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limit(60)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        AiChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveAiMessage(
        role: ChatRole,
        text: String,
        trackContext: String,
        language: AppLanguage
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/aiMessages"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("aiMessages").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "role" to role.id,
                    "text" to text.trim().take(8000).ifBlank { "..." },
                    "trackContext" to trackContext.trim().take(40).ifBlank { "SCHOOL" },
                    "language" to language.code,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearAiMessages(): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/aiMessages"
        return try {
            val uid = requireUserId()
            val col = userDoc(uid).collection("aiMessages")
            val snap = col.get().await()
            if (snap.isEmpty) return Result.success(Unit)
            val batch = db.batch()
            snap.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAllUserData(): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}"
        return try {
            val uid = requireUserId()
            val rootDoc = userDoc(uid)
            val subCollections = listOf(
                "chapterProgress",
                "quizAttempts",
                "timetable",
                "solvedDoubts",
                "aiMessages"
            )
            for (sub in subCollections) {
                path = "users/$uid/$sub"
                val snap = rootDoc.collection(sub).get().await()
                if (!snap.isEmpty) {
                    val chunks = snap.documents.chunked(400)
                    for (chunk in chunks) {
                        val batch = db.batch()
                        chunk.forEach { batch.delete(it.reference) }
                        batch.commit().await()
                    }
                }
            }
            path = rootDoc.path
            rootDoc.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
