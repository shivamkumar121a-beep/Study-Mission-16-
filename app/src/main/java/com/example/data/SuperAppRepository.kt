package com.example.data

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

class SuperAppRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireMatchingUid(expectedUid: String): String {
        val current = auth.currentUser?.uid
            ?: throw IllegalStateException("क्लाउड सुविधा के लिए पहले Google से साइन इन करें।")
        check(current == expectedUid) { "सक्रिय उपयोगकर्ता सत्र बदल गया है।" }
        return current
    }

    private fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    // 1. Spaced Repetition Revision Cards
    fun observeRevisionCards(userId: String): Flow<List<RevisionCard>> = flow {
        val path = "users/$userId/revision_cards"
        emitAll(
            db.collection("users").document(userId).collection("revision_cards")
                .orderBy("nextReviewDateKey", Query.Direction.ASCENDING)
                .snapshots()
                .map { it.toObjects(RevisionCard::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun saveRevisionCard(userId: String, card: RevisionCard): Result<Unit> {
        val col = db.collection("users").document(userId).collection("revision_cards")
        val isCreate = card.id.isBlank()
        val docRef = if (isCreate) col.document() else col.document(card.id)
        return try {
            requireMatchingUid(userId)
            val validSource = if (card.sourceType in listOf("NOTE", "MCQ", "PDF", "FLASHCARD", "MANUAL")) {
                card.sourceType
            } else "MANUAL"
            if (isCreate) {
                docRef.set(
                    mapOf(
                        "userId" to userId,
                        "title" to card.title.trim().ifBlank { "रिवीजन बिंदु" }.take(160),
                        "content" to card.content.trim().ifBlank { "अध्ययन सारांश" }.take(4000),
                        "subject" to card.subject.trim().ifBlank { "भूगोल (Geography)" }.take(60),
                        "sourceType" to validSource,
                        "intervalDays" to card.intervalDays.coerceIn(1L, 365L),
                        "repetitions" to card.repetitions.coerceIn(0L, 500L),
                        "nextReviewDateKey" to card.nextReviewDateKey.ifBlank { todayDateKey() }.take(20),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to card.title.trim().ifBlank { "रिवीजन बिंदु" }.take(160),
                        "content" to card.content.trim().ifBlank { "अध्ययन सारांश" }.take(4000),
                        "subject" to card.subject.trim().ifBlank { "भूगोल (Geography)" }.take(60),
                        "intervalDays" to card.intervalDays.coerceIn(1L, 365L),
                        "repetitions" to card.repetitions.coerceIn(0L, 500L),
                        "nextReviewDateKey" to card.nextReviewDateKey.ifBlank { todayDateKey() }.take(20),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteRevisionCard(userId: String, cardId: String): Result<Unit> {
        val path = "users/$userId/revision_cards/$cardId"
        return try {
            requireMatchingUid(userId)
            db.collection("users").document(userId).collection("revision_cards").document(cardId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // 2. Bookmarked & Wrong-Answer Notebook MCQs
    fun observeQuestionBookmarks(userId: String): Flow<List<QuestionBookmark>> = flow {
        val path = "users/$userId/question_bookmarks"
        emitAll(
            db.collection("users").document(userId).collection("question_bookmarks")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(QuestionBookmark::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun upsertQuestionBookmark(userId: String, item: QuestionBookmark): Result<Unit> {
        val safeDocId = item.questionId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "q_1" }.take(100)
        val docRef = db.collection("users").document(userId).collection("question_bookmarks").document(safeDocId)
        return try {
            requireMatchingUid(userId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "wrongAnswer" to item.wrongAnswer,
                        "bookmarked" to item.bookmarked,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to userId,
                        "questionId" to item.questionId.ifBlank { safeDocId }.take(100),
                        "question" to item.question.trim().ifBlank { "प्रश्न" }.take(1000),
                        "options" to item.options.take(6),
                        "correctIndex" to item.correctIndex.coerceIn(0L, 5L),
                        "explanation" to item.explanation.take(2500),
                        "topic" to item.topic.trim().ifBlank { "सामान्य अध्ययन" }.take(80),
                        "examTag" to item.examTag.trim().take(80),
                        "wrongAnswer" to item.wrongAnswer,
                        "bookmarked" to item.bookmarked,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    // 3. User PDF Library Documents (Bookmarks & Annotations)
    fun observePdfLibrary(userId: String): Flow<List<PdfLibraryDoc>> = flow {
        val path = "users/$userId/pdf_library"
        emitAll(
            db.collection("users").document(userId).collection("pdf_library")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(PdfLibraryDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun savePdfDoc(userId: String, doc: PdfLibraryDoc): Result<String> {
        val col = db.collection("users").document(userId).collection("pdf_library")
        val isCreate = doc.id.isBlank()
        val docRef = if (isCreate) col.document() else col.document(doc.id)
        return try {
            requireMatchingUid(userId)
            if (isCreate) {
                docRef.set(
                    mapOf(
                        "userId" to userId,
                        "title" to doc.title.trim().ifBlank { "अध्ययन PDF" }.take(160),
                        "uriString" to doc.uriString.trim().take(1000),
                        "category" to doc.category.trim().ifBlank { "भूगोल (Geography)" }.take(60),
                        "totalPages" to doc.totalPages.coerceIn(0L, 5000L),
                        "lastPage" to doc.lastPage.coerceIn(0L, 5000L),
                        "bookmarkedPages" to doc.bookmarkedPages.distinct().take(100),
                        "annotations" to doc.annotations.take(100),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to doc.title.trim().ifBlank { "अध्ययन PDF" }.take(160),
                        "category" to doc.category.trim().ifBlank { "भूगोल (Geography)" }.take(60),
                        "totalPages" to doc.totalPages.coerceIn(0L, 5000L),
                        "lastPage" to doc.lastPage.coerceIn(0L, 5000L),
                        "bookmarkedPages" to doc.bookmarkedPages.distinct().take(100),
                        "annotations" to doc.annotations.take(100),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isCreate) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deletePdfDoc(userId: String, pdfId: String): Result<Unit> {
        val path = "users/$userId/pdf_library/$pdfId"
        return try {
            requireMatchingUid(userId)
            db.collection("users").document(userId).collection("pdf_library").document(pdfId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // 4. Study Community Posts (Authenticated students)
    fun observeCommunityPosts(): Flow<List<CommunityPost>> = flow {
        val path = "community_posts"
        emitAll(
            db.collection("community_posts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { it.toObjects(CommunityPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val uid = auth.currentUser?.uid
                    if (uid != null) logIfActiveUser(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun createCommunityPost(
        userId: String,
        authorName: String,
        groupTag: String,
        title: String,
        body: String
    ): Result<Unit> {
        val docRef = db.collection("community_posts").document()
        return try {
            requireMatchingUid(userId)
            docRef.set(
                mapOf(
                    "authorId" to userId,
                    "authorName" to authorName.trim().ifBlank { "विद्यार्थी" }.take(80),
                    "groupTag" to groupTag.trim().ifBlank { "भूगोल (Geography)" }.take(60),
                    "title" to title.trim().ifBlank { "अध्ययन चर्चा" }.take(160),
                    "body" to body.trim().take(3000),
                    "likesCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun likeCommunityPost(postId: String, currentLikes: Long): Result<Unit> {
        val docRef = db.collection("community_posts").document(postId)
        return try {
            check(auth.currentUser != null) { "साइन इन आवश्यक है।" }
            docRef.update("likesCount", currentLikes + 1L).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCommunityPost(postId: String): Result<Unit> {
        val docRef = db.collection("community_posts").document(postId)
        return try {
            check(auth.currentUser != null) { "साइन इन आवश्यक है।" }
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    // 5. Broken Link & Community Moderation Reports
    fun observeReports(isAdmin: Boolean, userId: String): Flow<List<ContentReport>> = flow {
        val path = "content_reports"
        val query = if (isAdmin) {
            db.collection("content_reports").orderBy("createdAt", Query.Direction.DESCENDING).limit(50)
        } else {
            db.collection("content_reports").whereEqualTo("reporterId", userId)
        }
        emitAll(
            query.snapshots()
                .map { it.toObjects(ContentReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun submitContentReport(
        userId: String,
        targetType: String,
        targetRef: String,
        reason: String
    ): Result<Unit> {
        val docRef = db.collection("content_reports").document()
        return try {
            requireMatchingUid(userId)
            val safeType = if (targetType in listOf("BROKEN_LINK", "COMMUNITY_POST", "QUESTION_ISSUE")) {
                targetType
            } else "BROKEN_LINK"
            docRef.set(
                mapOf(
                    "reporterId" to userId,
                    "targetType" to safeType,
                    "targetRef" to targetRef.trim().ifBlank { "unknown" }.take(200),
                    "reason" to reason.trim().ifBlank { "जाँच हेतु रिपोर्ट" }.take(500),
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun resolveReportAsAdmin(reportId: String, status: String): Result<Unit> {
        val docRef = db.collection("content_reports").document(reportId)
        return try {
            val safeStatus = if (status in listOf("OPEN", "REVIEWED", "RESOLVED")) status else "RESOLVED"
            docRef.update("status", safeStatus).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    // 6. Admin Curated Verified Resources
    fun observeCuratedResources(): Flow<List<CuratedResource>> = flow {
        val path = "curated_resources"
        emitAll(
            db.collection("curated_resources")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { it.toObjects(CuratedResource::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val uid = auth.currentUser?.uid
                    if (uid != null) logIfActiveUser(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun addCuratedResourceAsAdmin(userId: String, resource: CuratedResource): Result<Unit> {
        val docRef = db.collection("curated_resources").document()
        return try {
            requireMatchingUid(userId)
            val safeType = if (resource.resourceType in listOf("TEACHER", "CHANNEL", "PDF", "ANNOUNCEMENT", "SCHOLARSHIP")) {
                resource.resourceType
            } else "TEACHER"
            val safePricing = if (resource.pricingType in listOf("FREE", "FREEMIUM", "PAID", "SCHOLARSHIP")) {
                resource.pricingType
            } else "FREE"
            docRef.set(
                mapOf(
                    "createdBy" to userId,
                    "resourceType" to safeType,
                    "title" to resource.title.trim().ifBlank { "शैक्षणिक संसाधन" }.take(180),
                    "subtitle" to resource.subtitle.trim().take(300),
                    "category" to resource.category.trim().ifBlank { "सामान्य अध्ययन" }.take(60),
                    "url" to resource.url.trim().take(500),
                    "pricingType" to safePricing,
                    "verified" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // 6B. Admin-Managed Remote Subscription Config (Free Now -> Toggle Subscriptions Later)
    fun observeSubscriptionConfig(): Flow<AdminSubscriptionConfig?> = flow {
        val path = "app_config/subscription"
        emitAll(
            db.collection("app_config").document("subscription")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            AdminSubscriptionConfig::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val uid = auth.currentUser?.uid
                    if (uid != null) logIfActiveUser(error, uid, OperationType.GET, path)
                    throw error
                }
        )
    }

    suspend fun updateSubscriptionConfigAsAdmin(
        userId: String,
        config: AdminSubscriptionConfig
    ): Result<Unit> {
        val docRef = db.collection("app_config").document("subscription")
        return try {
            requireMatchingUid(userId)
            val payload = mapOf(
                "subscriptionEnabled" to config.subscriptionEnabled,
                "plannedLaunchLabel" to config.plannedLaunchLabel.trim().take(140),
                "monthlyPriceInr" to config.monthlyPriceInr.coerceIn(0L, 9999L),
                "quarterlyPriceInr" to config.quarterlyPriceInr.coerceIn(0L, 29999L),
                "yearlyPriceInr" to config.yearlyPriceInr.coerceIn(0L, 99999L),
                "freeTrialDays" to config.freeTrialDays.coerceIn(0L, 90L),
                "scholarshipPassCode" to config.scholarshipPassCode.trim().take(40),
                "ewsScholarshipAlwaysFree" to config.ewsScholarshipAlwaysFree,
                "proModules" to config.proModules.map { it.trim() }.filter { it.isNotEmpty() }.take(15),
                "announcementBanner" to config.announcementBanner.trim().take(300),
                "updatedBy" to userId,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    // 7. Full Account Deletion (Deletes owner's Firestore documents + Firebase Auth account)
    suspend fun deleteAccountAndData(userId: String): Result<Unit> {
        return try {
            requireMatchingUid(userId)
            val userDoc = db.collection("users").document(userId)
            val subCollections = listOf(
                "notes",
                "study_sessions",
                "test_attempts",
                "calendar_tasks",
                "saved_items",
                "revision_cards",
                "question_bookmarks",
                "pdf_library"
            )
            for (sub in subCollections) {
                val snap = userDoc.collection(sub).get().await()
                for (doc in snap.documents) {
                    doc.reference.delete().await()
                }
            }
            userDoc.delete().await()
            auth.currentUser?.delete()?.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$userId")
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
