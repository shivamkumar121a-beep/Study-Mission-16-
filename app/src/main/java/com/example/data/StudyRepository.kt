package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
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

class StudyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireMatchingUid(expectedUid: String): String {
        val current = auth.currentUser?.uid
            ?: throw IllegalStateException("Firestore उपयोग करने से पहले Google से साइन इन करें।")
        check(current == expectedUid) { "सक्रिय उपयोगकर्ता सत्र बदल गया है।" }
        return current
    }

    private fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    // 1. User Profile
    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.GET, path)
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(
        userId: String,
        displayName: String,
        email: String,
        photoUrl: String?
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            requireMatchingUid(userId)
            val docRef = db.collection("users").document(userId)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = displayName.trim().ifBlank { "विद्यार्थी" }.take(80)
                val safeEmail = email.trim().take(120)
                val rawMap = mutableMapOf<String, Any?>(
                    "userId" to userId,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "photoUrl" to photoUrl?.take(500),
                    "examGoal" to "UGC NET/JRF भूगोल + UPSC",
                    "dailyTargetHours" to 16L,
                    "language" to "hi",
                    "darkThemeMode" to "system",
                    "notificationsEnabled" to true,
                    "focusDndEnabled" to false,
                    "streakDays" to 0L,
                    "lastStudyDate" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                @Suppress("UNCHECKED_CAST")
                val payload = rawMap.filterValues { it != null } as Map<String, Any>
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        userId: String,
        displayName: String? = null,
        examGoal: String? = null,
        dailyTargetHours: Long? = null,
        language: String? = null,
        darkThemeMode: String? = null,
        notificationsEnabled: Boolean? = null,
        focusDndEnabled: Boolean? = null,
        streakDays: Long? = null,
        lastStudyDate: String? = null
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            requireMatchingUid(userId)
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            displayName?.trim()?.takeIf { it.isNotEmpty() }?.let { updates["displayName"] = it.take(80) }
            examGoal?.trim()?.takeIf { it.isNotEmpty() }?.let { updates["examGoal"] = it.take(80) }
            dailyTargetHours?.let { updates["dailyTargetHours"] = it.coerceIn(1L, 24L) }
            language?.takeIf { it in listOf("hi", "hi-en", "en", "regional") }?.let { updates["language"] = it }
            darkThemeMode?.takeIf { it in listOf("system", "light", "dark") }?.let { updates["darkThemeMode"] = it }
            notificationsEnabled?.let { updates["notificationsEnabled"] = it }
            focusDndEnabled?.let { updates["focusDndEnabled"] = it }
            streakDays?.let { updates["streakDays"] = it.coerceIn(0L, 3650L) }
            lastStudyDate?.let { updates["lastStudyDate"] = it.take(20) }

            db.collection("users").document(userId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // 2. Personal Notes
    fun observeNotes(userId: String): Flow<List<StudyNote>> = flow {
        val path = "users/$userId/notes"
        emitAll(
            db.collection("users").document(userId).collection("notes")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudyNote::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun saveNote(userId: String, note: StudyNote): Result<String> {
        val colRef = db.collection("users").document(userId).collection("notes")
        val isCreate = note.id.isBlank()
        val docRef = if (isCreate) colRef.document() else colRef.document(note.id)
        val path = docRef.path
        return try {
            requireMatchingUid(userId)
            val safeTitle = note.title.trim().ifBlank { "अनाम नोट" }.take(160)
            val safeContent = note.content.take(20000)
            val safeFolder = note.folder.trim().ifBlank { "सामान्य अध्ययन" }.take(60)
            val safeTopic = note.topic.trim().take(100)
            val safePoints = note.importantPoints.map { it.trim() }.filter { it.isNotEmpty() }.take(20)
            val safeImages = note.imageUris.filter { it.isNotBlank() }.take(10)
            val safeDate = note.dateKey.ifBlank { todayDateKey() }.take(20)

            if (isCreate) {
                val payload = mapOf(
                    "userId" to userId,
                    "title" to safeTitle,
                    "content" to safeContent,
                    "folder" to safeFolder,
                    "topic" to safeTopic,
                    "importantPoints" to safePoints,
                    "imageUris" to safeImages,
                    "bookmarked" to note.bookmarked,
                    "diaryEntry" to note.diaryEntry,
                    "dateKey" to safeDate,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "title" to safeTitle,
                    "content" to safeContent,
                    "folder" to safeFolder,
                    "topic" to safeTopic,
                    "importantPoints" to safePoints,
                    "imageUris" to safeImages,
                    "bookmarked" to note.bookmarked,
                    "diaryEntry" to note.diaryEntry,
                    "dateKey" to safeDate,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(userId: String, noteId: String): Result<Unit> {
        val path = "users/$userId/notes/$noteId"
        return try {
            requireMatchingUid(userId)
            require(noteId.isNotBlank())
            db.collection("users").document(userId).collection("notes").document(noteId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // 3. 16-Hour Study Sessions
    fun observeStudySessions(userId: String): Flow<List<StudySession>> = flow {
        val path = "users/$userId/study_sessions"
        emitAll(
            db.collection("users").document(userId).collection("study_sessions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudySession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun recordStudySession(
        userId: String,
        subject: String,
        focusSeconds: Long,
        breakSeconds: Long,
        focusModeUsed: Boolean,
        summary: String
    ): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("study_sessions").document()
        val path = docRef.path
        return try {
            requireMatchingUid(userId)
            val payload = mapOf(
                "userId" to userId,
                "subject" to subject.trim().ifBlank { "सामान्य अध्ययन" }.take(60),
                "focusSeconds" to focusSeconds.coerceIn(0L, 86400L),
                "breakSeconds" to breakSeconds.coerceIn(0L, 86400L),
                "dateKey" to todayDateKey(),
                "focusModeUsed" to focusModeUsed,
                "summary" to summary.trim().take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // 4. Test Attempts
    fun observeTestAttempts(userId: String): Flow<List<TestAttempt>> = flow {
        val path = "users/$userId/test_attempts"
        emitAll(
            db.collection("users").document(userId).collection("test_attempts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TestAttempt::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun saveTestAttempt(userId: String, attempt: TestAttempt): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("test_attempts").document()
        val path = docRef.path
        return try {
            requireMatchingUid(userId)
            val payload = mapOf(
                "userId" to userId,
                "testId" to attempt.testId.ifBlank { "custom_test" }.take(80),
                "testTitle" to attempt.testTitle.ifBlank { "अभ्यास टेस्ट" }.take(160),
                "category" to attempt.category.ifBlank { "दैनिक टेस्ट" }.take(60),
                "subject" to attempt.subject.ifBlank { "सामान्य अध्ययन" }.take(60),
                "totalQuestions" to attempt.totalQuestions.coerceIn(1L, 200L),
                "correctCount" to attempt.correctCount.coerceIn(0L, 200L),
                "incorrectCount" to attempt.incorrectCount.coerceIn(0L, 200L),
                "unansweredCount" to attempt.unansweredCount.coerceIn(0L, 200L),
                "negativeMarking" to attempt.negativeMarking.coerceIn(0.0, 2.0),
                "score" to attempt.score.coerceIn(-400.0, 400.0),
                "accuracyPercent" to attempt.accuracyPercent.coerceIn(0L, 100L),
                "durationSeconds" to attempt.durationSeconds.coerceIn(0L, 21600L),
                "weakTopics" to attempt.weakTopics.distinct().take(20),
                "dateKey" to attempt.dateKey.ifBlank { todayDateKey() }.take(20),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // 5. Smart Study Calendar Tasks
    fun observeCalendarTasks(userId: String): Flow<List<CalendarTask>> = flow {
        val path = "users/$userId/calendar_tasks"
        emitAll(
            db.collection("users").document(userId).collection("calendar_tasks")
                .orderBy("dateKey", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CalendarTask::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun addCalendarTask(userId: String, task: CalendarTask): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("calendar_tasks").document()
        val path = docRef.path
        return try {
            requireMatchingUid(userId)
            val validCat = if (task.category in listOf("TARGET", "EXAM", "LIVE_CLASS", "TEST", "REVISION")) {
                task.category
            } else "TARGET"
            val payload = mapOf(
                "userId" to userId,
                "title" to task.title.trim().ifBlank { "अध्ययन लक्ष्य" }.take(160),
                "category" to validCat,
                "subject" to task.subject.trim().take(60),
                "dateKey" to task.dateKey.ifBlank { todayDateKey() }.take(20),
                "timeLabel" to task.timeLabel.trim().take(30),
                "completed" to task.completed,
                "reminderEnabled" to task.reminderEnabled,
                "notes" to task.notes.trim().take(500),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleCalendarTaskCompleted(
        userId: String,
        taskId: String,
        completed: Boolean
    ): Result<Unit> {
        val path = "users/$userId/calendar_tasks/$taskId"
        return try {
            requireMatchingUid(userId)
            require(taskId.isNotBlank())
            db.collection("users").document(userId)
                .collection("calendar_tasks").document(taskId)
                .update(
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

    suspend fun deleteCalendarTask(userId: String, taskId: String): Result<Unit> {
        val path = "users/$userId/calendar_tasks/$taskId"
        return try {
            requireMatchingUid(userId)
            require(taskId.isNotBlank())
            db.collection("users").document(userId)
                .collection("calendar_tasks").document(taskId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // 6. Saved Lectures & Current Affairs Bookmarks
    fun observeSavedItems(userId: String): Flow<List<SavedLearningItem>> = flow {
        val path = "users/$userId/saved_items"
        emitAll(
            db.collection("users").document(userId).collection("saved_items")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavedLearningItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun upsertSavedItem(userId: String, item: SavedLearningItem): Result<Unit> {
        val safeDocId = item.refId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "item_1" }.take(100)
        val docRef = db.collection("users").document(userId).collection("saved_items").document(safeDocId)
        val path = docRef.path
        return try {
            requireMatchingUid(userId)
            val existing = docRef.get().await()
            val safeType = if (item.itemType in listOf("LECTURE", "CURRENT_AFFAIRS", "PDF", "NEWSPAPER", "GHATNA_CHAKRA")) item.itemType else "LECTURE"
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "title" to item.title.trim().ifBlank { "अध्ययन सामग्री" }.take(200),
                        "subtitle" to item.subtitle.trim().take(160),
                        "category" to item.category.trim().ifBlank { "सामान्य अध्ययन" }.take(60),
                        "externalUrl" to item.externalUrl.trim().take(500),
                        "favorite" to item.favorite,
                        "progressPercent" to item.progressPercent.coerceIn(0L, 100L),
                        "videoNote" to item.videoNote.take(2000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to userId,
                        "itemType" to safeType,
                        "refId" to item.refId.ifBlank { safeDocId }.take(120),
                        "title" to item.title.trim().ifBlank { "अध्ययन सामग्री" }.take(200),
                        "subtitle" to item.subtitle.trim().take(160),
                        "category" to item.category.trim().ifBlank { "सामान्य अध्ययन" }.take(60),
                        "externalUrl" to item.externalUrl.trim().take(500),
                        "favorite" to item.favorite,
                        "progressPercent" to item.progressPercent.coerceIn(0L, 100L),
                        "videoNote" to item.videoNote.take(2000),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun logIfActiveUser(
        error: Throwable,
        uid: String,
        operationType: OperationType,
        path: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }
}
